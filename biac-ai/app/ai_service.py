"""Two-step Google Gemini AI service: Text-to-SQL with repair pass and Answer Synthesis."""

from __future__ import annotations

import json
import logging
import re
import time
from dataclasses import dataclass
from datetime import datetime, timedelta, timezone
from typing import Any
from zoneinfo import ZoneInfo, ZoneInfoNotFoundError

from google import genai
from google.genai import errors as genai_errors
from google.genai import types
import httpcore
import httpx
from pydantic import BaseModel
import sqlglot
from sqlglot import exp
from sqlglot.errors import SqlglotError

from app.config import Settings, get_settings
from app.db import (
    QueryExecutionError,
    QueryTimeoutError,
    UserAccessContext,
    execute_readonly_query,
)
from app.prompts import (
    ANSWER_SYNTHESIS_SYSTEM_INSTRUCTION,
    SQL_GENERATOR_SYSTEM_INSTRUCTION,
)
from app.schema_catalog import schema_catalog_service
from app.sql_guard import (
    BLOCKED_COLUMNS,
    SQLValidationError,
    _is_pure_single_row_aggregate,
    build_overfetch_probe_sql,
    validate_sql,
)

logger = logging.getLogger(__name__)

try:
    IST_TZ = ZoneInfo("Asia/Kolkata")
except ZoneInfoNotFoundError:
    # Fallback for Windows environments without the `tzdata` package (IST is fixed UTC+05:30).
    IST_TZ = timezone(timedelta(hours=5, minutes=30), name="IST")
MAX_HISTORY_MESSAGES = 8  # last 8 user/assistant messages (up to 4 turns)
MAX_HISTORY_MSG_CHARS = 600
_JSON_FENCE_RE = re.compile(r"^```(?:json)?\s*|\s*```$", re.IGNORECASE | re.MULTILINE)
_SQL_SINGLE_QUOTED_RE = re.compile(r"'(?:\\.|''|[^'\\])*'")
_SQL_IDENT_RE = re.compile(r"[A-Za-z_][A-Za-z0-9_]*")
_CONTROL_CHARS_RE = re.compile(r"[\x00-\x08\x0b-\x1f\x7f]")
_COMPANION_COUNT_INTENT_RE = re.compile(
    r"\b(?:how\s+many|total|count|number\s+of)\b", re.IGNORECASE
)
_COMPANION_LIST_INTENT_RE = re.compile(
    r"\b(?:details|detail|list|show|names|who|records|entries)\b", re.IGNORECASE
)
_ISO_DATE_RE = re.compile(r"^\d{4}-\d{2}-\d{2}$")
_INLINE_ISO_DATE_RE = re.compile(r"\b(20\d{2}-\d{2}-\d{2})\b")
_INLINE_DMY_DATE_RE = re.compile(r"\b(\d{1,2})[/-](\d{1,2})[/-](20\d{2})\b")
_MONTH_MAP: dict[str, int] = {
    "jan": 1, "january": 1, "feb": 2, "february": 2, "mar": 3, "march": 3,
    "apr": 4, "april": 4, "may": 5, "jun": 6, "june": 6,
    "jul": 7, "july": 7, "aug": 8, "august": 8, "sep": 9, "sept": 9, "september": 9,
    "oct": 10, "october": 10, "nov": 11, "november": 11, "dec": 12, "december": 12,
}
_MONTH_NAMES_PATTERN = "|".join(sorted(_MONTH_MAP.keys(), key=len, reverse=True))
_MONTH_DAY_RE = re.compile(
    rf"\b({_MONTH_NAMES_PATTERN})\s+(\d{{1,2}})(?:st|nd|rd|th)?(?:,?\s+(20\d{{2}}))?\b",
    re.IGNORECASE,
)
_DAY_MONTH_RE = re.compile(
    rf"\b(\d{{1,2}})(?:st|nd|rd|th)?\s+(?:of\s+)?({_MONTH_NAMES_PATTERN})(?:,?\s+(20\d{{2}}))?\b",
    re.IGNORECASE,
)
_MONTH_YEAR_RE = re.compile(
    rf"\b({_MONTH_NAMES_PATTERN})[,\s]+(20\d{{2}})\b",
    re.IGNORECASE,
)
_RELATIVE_PERIOD_RE = re.compile(
    r"\b(this|last|previous|past|current|next)\s+(week|month|year)\b",
    re.IGNORECASE,
)
_TERMINAL_SENTENCE_RE = re.compile(r"[.!?](?:[\"'*)\]]*)(?=\s|$)")

_DOMAIN_TABLE_GROUPS: tuple[tuple[str, frozenset[str]], ...] = (
    (
        "Registered Contractor/Vendor Pass Logs",
        frozenset(
            {
                "pass_transaction_tbl",
                "pass_generation_tbl",
                "pass_generation_schedule_tbl",
                "unit_pass_transaction_tbl",
                "vehicle_others_tbl",
            }
        ),
    ),
    (
        "Visitor Management / Unregistered Visitor Gate Passes",
        frozenset(
            {
                "visiting_details",
                "visitor_tbl",
                "visiting_schedule_tbl",
                "visitor_gate_transaction_tbl",
                "visitor_unit_transaction_tbl",
                "additional_visitor_tbl",
                "additional_visitor_gate_transaction_tbl",
                "additional_visitor_unit_transaction_tbl",
            }
        ),
    ),
    (
        "Registered Fleet & Statutory Compliance",
        frozenset(
            {
                "vehiclereg_tbl",
                "vehicle_insurance_tbl",
                "vehicle_fitness_tbl",
                "vehicle_permit_tbl",
                "vehicle_pollution_tbl",
                "vehicle_roadtax_tbl",
                "vehicle_inspection_tbl",
                "vehicle_inspection_master_tbl",
                "vehicle_inspection_parameter_tbl",
                "vehicle_parameters_tbl",
            }
        ),
    ),
    (
        "Bus Routes & RFID Gate Scans",
        frozenset(
            {
                "tbl_events",
                "tbl_employees",
                "route_trans_tbl",
                "route_master_tbl",
                "revised_routes_tbl",
                "vendor_buses_tbl",
            }
        ),
    ),
    (
        "Vendor & Contractor Clearances",
        frozenset(
            {
                "contract_agency_tbl",
                "contract_agency_staff_tbl",
                "security_clearance_tbl",
                "vendor_type_master_tbl",
                "contractor_worker_tbl",
                "contractor_driver_tbl",
                "contractor_supervisory_tbl",
            }
        ),
    ),
    (
        "Legacy 2021 Gate Passes",
        frozenset({"vehicle_tbl"}),
    ),
)

_ADMIN_CORE_TABLES: frozenset[str] = frozenset(
    {
        "organization_tbl",
        "employee_tbl",
        "role",
        "access_privilege",
        "config_tbl",
        "config_type_tbl",
        "tbl_department",
        "vehicle_type_master_tbl",
    }
)


def infer_data_source_labels(sql: str | None) -> str:
    """Map tables referenced in validated SQL to clean BIACONE business domain labels."""
    if not sql or not isinstance(sql, str):
        return "BIACONE Operational Data"
    try:
        stripped = _SQL_SINGLE_QUOTED_RE.sub(" ", sql)
        idents = {m.lower() for m in _SQL_IDENT_RE.findall(stripped)}
        matched: list[str] = []
        for label, table_set in _DOMAIN_TABLE_GROUPS:
            if idents & table_set:
                matched.append(label)
        if matched:
            return "; ".join(matched)
        if idents & _ADMIN_CORE_TABLES:
            return "Admin, Units & Employees"
    except Exception:
        pass
    return "BIACONE Operational Data"
TRANSIENT_HTTP_CODES = {429, 503}
TRANSIENT_STATUSES = {"UNAVAILABLE", "RESOURCE_EXHAUSTED"}
MAX_TRANSIENT_ROUNDS = 2  # up to 2 attempts per model (initial + 1 bounded backoff retry)
BUSY_RESPONSE_MESSAGE = (
    "I'm handling a lot of requests right now — please give me a few seconds and try again."
)
LLM_TIMEOUT_RESPONSE_MESSAGE = (
    "That's taking a bit longer than usual on my end — please try again in a moment."
)


def _sleep(seconds: float) -> None:
    """Bounded backoff sleep wrapper (monkeypatchable in tests)."""
    if seconds > 0:
        time.sleep(seconds)


class SQLGenerationPlan(BaseModel):
    """Structured output contract returned by Gemini in Step 1."""

    can_answer: bool
    sql: str | None = None
    reason: str = ""


class AIServiceConfigError(RuntimeError):
    """Raised when Gemini API credentials are missing or invalid."""


class AIServiceBusyError(RuntimeError):
    """Raised when primary and fallback Gemini models are unavailable (503/429)."""


class AIServiceTimeoutError(AIServiceBusyError):
    """Raised when primary and fallback Gemini models exceed read timeouts."""


class RequestDeadlineExceeded(TimeoutError):
    """Raised when the cooperative request deadline budget is exhausted."""

    def __init__(self, message: str = "Request exceeded processing deadline.") -> None:
        super().__init__(message)
        self.code = "request_timeout"


def _check_deadline(deadline: float | None) -> float | None:
    """Return remaining seconds until `deadline`, or raise RequestDeadlineExceeded."""
    if deadline is None:
        return None
    remaining = deadline - time.monotonic()
    if remaining <= 0:
        raise RequestDeadlineExceeded()
    return remaining


def _is_read_timeout_error(exc: BaseException | None) -> bool:
    """Return True if exception (or its immediate cause chain) is an HTTP/core ReadTimeout."""
    seen: set[int] = set()
    current = exc
    while current is not None and id(current) not in seen:
        seen.add(id(current))
        if isinstance(current, (httpx.ReadTimeout, httpcore.ReadTimeout)):
            return True
        current = getattr(current, "__cause__", None) or getattr(current, "__context__", None)
    return False


def _is_transient_capacity_error(exc: Exception) -> bool:
    """Return True if an exception indicates Gemini 503 UNAVAILABLE or 429 RESOURCE_EXHAUSTED."""
    code = getattr(exc, "code", None)
    if code is None:
        code = getattr(exc, "status_code", None)
    try:
        if code is not None and int(code) in TRANSIENT_HTTP_CODES:
            return True
    except (TypeError, ValueError):
        pass

    status_val = str(getattr(exc, "status", "") or "").upper()
    if status_val in TRANSIENT_STATUSES:
        return True

    msg = str(exc).upper()
    if "503 UNAVAILABLE" in msg or "429 RESOURCE_EXHAUSTED" in msg:
        return True
    return isinstance(exc, genai_errors.ServerError) and "503" in msg


def _is_transient_llm_error(exc: Exception) -> bool:
    """Return True for transient capacity errors (503/429) or read timeouts."""
    return _is_transient_capacity_error(exc) or _is_read_timeout_error(exc)


def _transient_chat_result(exc: BaseException) -> ChatResult | None:
    """Map ReadTimeout / capacity errors to user-friendly ChatResult payloads, or return None."""
    if isinstance(exc, AIServiceTimeoutError) or _is_read_timeout_error(exc):
        return ChatResult(
            answer=LLM_TIMEOUT_RESPONSE_MESSAGE,
            sql=None,
            row_count=0,
            execution_ms=0,
            outcome_status="error",
            error_code="llm_timeout",
        )
    if isinstance(exc, AIServiceBusyError) or _is_transient_capacity_error(exc):
        return ChatResult(
            answer=BUSY_RESPONSE_MESSAGE,
            sql=None,
            row_count=0,
            execution_ms=0,
            outcome_status="error",
            error_code="gemini_busy",
        )
    return None


@dataclass
class ChatResult:
    """Normalized AI assistant response returned to FastAPI layer."""

    answer: str
    sql: str | None = None
    row_count: int = 0
    execution_ms: int = 0
    outcome_status: str = "ok"
    error_code: str | None = None


def _strip_json_fences(raw: str) -> str:
    return _JSON_FENCE_RE.sub("", raw.strip()).strip()


def _clean_optional_sql(raw_sql: str | None) -> str | None:
    """Normalize blank or literal 'null'/'none' strings returned by Gemini to None."""
    if raw_sql is None:
        return None
    cleaned = raw_sql.strip()
    if not cleaned or cleaned.lower() in {"null", "none", "n/a"}:
        return None
    return cleaned


def _parse_sql_plan(raw_text: str) -> SQLGenerationPlan:
    cleaned = _strip_json_fences(raw_text)
    try:
        plan = SQLGenerationPlan.model_validate_json(cleaned)
    except Exception:
        data = json.loads(cleaned)
        plan = SQLGenerationPlan.model_validate(data)
    plan.sql = _clean_optional_sql(plan.sql)
    if not plan.can_answer:
        plan.sql = None
    return plan


def escape_prompt_delimiters(text: Any) -> str:
    """Strip non-printable control chars (keeping \\n/\\t) and escape `<` / `>` tag breakouts."""
    if text is None:
        return ""
    raw = text if isinstance(text, str) else str(text)
    normalized = raw.replace("\r\n", "\n").replace("\r", "\n")
    cleaned = _CONTROL_CHARS_RE.sub("", normalized)
    return cleaned.replace("<", "&lt;").replace(">", "&gt;")


def sanitize_history(
    history: Any,
    *,
    max_items: int = 10,
    max_chars: int = 1000,
) -> list[dict[str, str]]:
    """Keep only user/assistant turns, cap length/count, and neutralize delimiter breakouts."""
    if not isinstance(history, (list, tuple)):
        return []

    sanitized: list[dict[str, str]] = []
    for item in history:
        if isinstance(item, dict):
            raw_role = item.get("role")
            raw_content = item.get("content")
        else:
            raw_role = getattr(item, "role", None)
            raw_content = getattr(item, "content", None)

        if not isinstance(raw_role, str) or not isinstance(raw_content, str):
            continue

        role = raw_role.strip().lower()
        if role not in {"user", "assistant"}:
            continue

        content = raw_content.strip()
        if not content:
            continue

        escaped = escape_prompt_delimiters(content)
        if len(escaped) > max_chars:
            if max_chars > 3:
                escaped = escaped[: max_chars - 3].rstrip() + "..."
            else:
                escaped = escaped[:max_chars]

        sanitized.append({"role": role, "content": escaped})

    if max_items > 0 and len(sanitized) > max_items:
        return sanitized[-max_items:]
    return sanitized


def _sanitize_row_value(value: Any) -> Any:
    """Escape string values inside DB result objects recursively."""
    if isinstance(value, str):
        return escape_prompt_delimiters(value)
    if isinstance(value, dict):
        return {escape_prompt_delimiters(str(k)): _sanitize_row_value(v) for k, v in value.items()}
    if isinstance(value, list):
        return [_sanitize_row_value(v) for v in value]
    return value


def _format_history(history: list[dict[str, str]] | None) -> str:
    clean_items = sanitize_history(
        history,
        max_items=MAX_HISTORY_MESSAGES,
        max_chars=MAX_HISTORY_MSG_CHARS,
    )
    if not clean_items:
        return "None"
    lines: list[str] = []
    for item in clean_items:
        label = "Admin" if item["role"] == "user" else "Assistant"
        lines.append(f"{label}: {item['content']}")
    return "\n".join(lines)


def _scrub_sensitive_row_keys(rows: list[dict[str, Any]]) -> list[dict[str, Any]]:
    """Defense-in-depth scrubbing of any accidentally aliased blocked keys before synthesis."""
    safe_rows: list[dict[str, Any]] = []
    for row in rows:
        safe_rows.append(
            {k: v for k, v in row.items() if str(k).strip().lower() not in BLOCKED_COLUMNS}
        )
    return safe_rows


_NON_REPAIRABLE_GUARD_CODES: frozenset[str] = frozenset(
    {
        "blocked_column",
        "blocked_table",
        "blocked_schema",
        "blocked_keyword",
        "not_select",
        "blocked_function",
        "non_ascii_identifier",
        "rbac_table_forbidden",
        "unit_scope_violation",
        "unit_scope_unsupported",
    }
)


def _friendly_guard_refusal(exc: SQLValidationError) -> str:
    if exc.code in {"blocked_column", "blocked_table", "blocked_schema"}:
        return (
            "I can't share sensitive personal details, credentials, OTPs, PINs, ID numbers, "
            "phone numbers, emails, addresses, or uploaded files — I keep those protected. "
            "Ask me about operational counts, schedules, gate activity, or summaries instead!"
        )
    if exc.code in {"blocked_keyword", "not_select", "blocked_function"}:
        return (
            "I can look up, summarise, and analyse your BIACONE data, "
            "while creating, editing, or deleting records needs to be done directly in the BIACONE portal."
        )
    if exc.code == "rbac_table_forbidden":
        return (
            "Your current role doesn't include access to that BIACONE area, "
            "so I can't pull those details for you. Feel free to ask about the areas enabled for your account!"
        )
    if exc.code == "unit_scope_unsupported":
        return (
            "Those older cross-unit logs aren't separated by individual unit, "
            "so they're only available with global access."
        )
    if exc.code in {"unit_scope_violation", "unit_scope_required"}:
        return (
            "Your access is scoped to your assigned unit, so I can only check operational details within your unit. "
            "Try asking about your own unit's activity instead!"
        )
    return (
        "I couldn't quite match that to the operational details available to your account. "
        "Could you share a bit more context, like a specific activity, date range, or category?"
    )


def _execute_with_overfetch_probe(
    validated_sql: str,
    *,
    timeout_seconds: float,
    max_fetch_cap: int,
    settings: Settings,
) -> tuple[list[dict[str, Any]], int, bool, bool]:
    """Execute validated SQL using a +1 row probe when capped to detect truncation accurately."""
    probe_sql, effective_cap, has_group_by = build_overfetch_probe_sql(
        validated_sql,
        max_fetch_cap,
    )
    if effective_cap is None:
        _, fetched_rows, elapsed_ms = execute_readonly_query(
            validated_sql,
            timeout_seconds=timeout_seconds,
            max_rows=max_fetch_cap,
            settings=settings,
        )
        return fetched_rows, elapsed_ms, False, False

    _, fetched_rows, elapsed_ms = execute_readonly_query(
        probe_sql,
        timeout_seconds=timeout_seconds,
        max_rows=effective_cap + 1,
        settings=settings,
    )
    db_truncated = len(fetched_rows) > effective_cap
    return fetched_rows[:effective_cap], elapsed_ms, db_truncated, has_group_by


def _unwrap_sql_parens(node: exp.Expression | None) -> exp.Expression | None:
    while isinstance(node, exp.Paren):
        node = node.this
    return node


def _split_and_conjuncts(node: exp.Expression | None) -> list[exp.Expression]:
    node = _unwrap_sql_parens(node)
    if node is None:
        return []
    if isinstance(node, exp.And):
        return _split_and_conjuncts(node.this) + _split_and_conjuncts(node.expression)
    return [node]


def _extract_iso_date_expr(node: exp.Expression | None) -> str | None:
    """Resolve literal 'YYYY-MM-DD' or DATE_ADD/DATE_SUB('YYYY-MM-DD', INTERVAL n DAY)."""
    node = _unwrap_sql_parens(node)
    if node is None:
        return None
    if isinstance(node, exp.Literal) and node.is_string:
        val = node.name.strip()
        if _ISO_DATE_RE.match(val):
            try:
                datetime.strptime(val, "%Y-%m-%d")
                return val
            except ValueError:
                return None
        return None

    if isinstance(node, (exp.DateSub, exp.DateAdd)):
        base_date = _extract_iso_date_expr(node.this)
        expr_arg = _unwrap_sql_parens(node.expression)
        if base_date is None or expr_arg is None:
            return None
        if isinstance(expr_arg, exp.Interval):
            unit_node = expr_arg.unit
            offset_lit = _unwrap_sql_parens(expr_arg.this)
        else:
            unit_node = node.args.get("unit")
            offset_lit = expr_arg
        unit_text = str(
            getattr(unit_node, "name", None) or getattr(unit_node, "this", unit_node) or ""
        ).strip().upper()
        if unit_text != "DAY" or not isinstance(offset_lit, exp.Literal):
            return None
        try:
            days = int(str(offset_lit.name).strip())
        except ValueError:
            return None
        dt = datetime.strptime(base_date, "%Y-%m-%d")
        delta = timedelta(days=days)
        shifted = dt - delta if isinstance(node, exp.DateSub) else dt + delta
        return shifted.strftime("%Y-%m-%d")

    return None


def _is_ist_rollover_case_expr(node: exp.Expression | None) -> bool:
    """Return True if expression computes `ist_visit_date` from `date` and `gate_checkin_and_checkout`."""
    node = _unwrap_sql_parens(node)
    if not isinstance(node, exp.Case):
        return False
    sql_u = node.sql(dialect="mysql").upper()
    return (
        "GATE_CHECKIN_AND_CHECKOUT" in sql_u
        and "05:30:00" in sql_u
        and "DATE_ADD" in sql_u
    )


def _mask_span(text: str, start: int, end: int) -> str:
    return text[:start] + (" " * (end - start)) + text[end:]


def _extract_distinct_date_scopes(
    question: str,
    *,
    reference_dt: datetime | None = None,
) -> set[str]:
    """Extract normalized distinct calendar dates or coarse periods mentioned in a question."""
    text = str(question or "")
    today_ist = (reference_dt or datetime.now(IST_TZ)).date()
    scopes: set[str] = set()
    masked = text

    for match in list(_INLINE_ISO_DATE_RE.finditer(masked)):
        raw = match.group(1)
        try:
            datetime.strptime(raw, "%Y-%m-%d")
            scopes.add(raw)
            masked = _mask_span(masked, match.start(), match.end())
        except ValueError:
            pass

    for match in list(_INLINE_DMY_DATE_RE.finditer(masked)):
        d_s, m_s, y_s = match.groups()
        parsed_dt: datetime | None = None
        for fmt in ("%d-%m-%Y", "%m-%d-%Y"):
            try:
                parsed_dt = datetime.strptime(f"{d_s}-{m_s}-{y_s}", fmt)
                break
            except ValueError:
                continue
        if parsed_dt is not None:
            scopes.add(parsed_dt.strftime("%Y-%m-%d"))
            masked = _mask_span(masked, match.start(), match.end())

    for pattern, month_idx, day_idx in (
        (_MONTH_DAY_RE, 1, 2),
        (_DAY_MONTH_RE, 2, 1),
    ):
        for match in list(pattern.finditer(masked)):
            month_num = _MONTH_MAP.get(match.group(month_idx).lower())
            day_num = int(match.group(day_idx))
            year_num = int(match.group(3)) if match.group(3) else today_ist.year
            if month_num is not None:
                try:
                    dt_val = datetime(year_num, month_num, day_num)
                    scopes.add(dt_val.strftime("%Y-%m-%d"))
                    masked = _mask_span(masked, match.start(), match.end())
                except ValueError:
                    pass

    for pattern, day_offset in (
        (re.compile(r"\bday\s+before\s+yesterday\b", re.IGNORECASE), -2),
        (re.compile(r"\byesterday\b", re.IGNORECASE), -1),
        (re.compile(r"\btoday\b", re.IGNORECASE), 0),
        (re.compile(r"\btomorrow\b", re.IGNORECASE), 1),
    ):
        for match in list(pattern.finditer(masked)):
            scopes.add((today_ist + timedelta(days=day_offset)).strftime("%Y-%m-%d"))
            masked = _mask_span(masked, match.start(), match.end())

    for match in list(_MONTH_YEAR_RE.finditer(masked)):
        month_num = _MONTH_MAP.get(match.group(1).lower())
        year_num = int(match.group(2))
        if month_num is not None:
            scopes.add(f"{year_num:04d}-{month_num:02d}")
            masked = _mask_span(masked, match.start(), match.end())

    for match in list(_RELATIVE_PERIOD_RE.finditer(masked)):
        mod_raw, unit_raw = match.group(1).lower(), match.group(2).lower()
        mod_norm = "last" if mod_raw in {"last", "previous", "past"} else ("this" if mod_raw == "current" else mod_raw)
        scopes.add(f"period:{mod_norm}_{unit_raw}")
        masked = _mask_span(masked, match.start(), match.end())

    return scopes


def _has_conflicting_date_scopes(
    question: str,
    *,
    reference_dt: datetime | None = None,
) -> bool:
    """Return True when the user prompt explicitly spans two or more distinct date scopes."""
    return len(_extract_distinct_date_scopes(question, reference_dt=reference_dt)) >= 2


def _should_run_visitor_companion_count(question: str, validated_sql: str) -> bool:
    """Trigger companion exact COUNT only on single-scope combined count+list visitor queries."""
    q_txt = str(question or "")
    if _has_conflicting_date_scopes(q_txt):
        return False
    if not (_COMPANION_COUNT_INTENT_RE.search(q_txt) and _COMPANION_LIST_INTENT_RE.search(q_txt)):
        return False
    try:
        expr = sqlglot.parse_one(validated_sql, read="mysql")
    except SqlglotError:
        return False
    if not isinstance(expr, exp.Select):
        return False
    if expr.args.get("group"):
        return False
    if _is_pure_single_row_aggregate(expr) and not any(
        isinstance(n, exp.Window) for n in expr.walk()
    ):
        return False
    return any(
        tbl.name.strip().lower() == "visitor_gate_transaction_tbl"
        for tbl in expr.find_all(exp.Table)
    )


def _build_visitor_companion_count_sql_with_scope(
    validated_sql: str,
    *,
    required_unit_id: int | None = None,
) -> tuple[str, str] | None:
    """Derive exact unique_visits + total_swipes COUNT SQL and filter scope from validated_sql AST."""
    try:
        expr = sqlglot.parse_one(validated_sql, read="mysql")
    except SqlglotError:
        return None
    if not isinstance(expr, exp.Select):
        return None

    # Bail out if HAVING / QUALIFY / unexpected non-main-gate tables exist anywhere in the query.
    if any(True for _ in expr.find_all((exp.Having, exp.Qualify))):
        return None

    cte_names = {
        cte.alias_or_name.strip().lower()
        for cte in expr.find_all(exp.CTE)
        if cte.alias_or_name
    }
    allowed_base_tables = {
        "visitor_gate_transaction_tbl",
        "visiting_schedule_tbl",
        "visiting_details",
        "visitor_tbl",
        "organization_tbl",
    }
    real_tables = {
        tbl.name.strip().lower()
        for tbl in expr.find_all(exp.Table)
        if tbl.name and tbl.name.strip().lower() not in cte_names
    }
    if "visitor_gate_transaction_tbl" not in real_tables or not (real_tables <= allowed_base_tables):
        return None

    # Bail out cleanly if any JOIN ON clause carries non-join literal filters we don't replicate.
    for join_node in expr.find_all(exp.Join):
        on_expr = join_node.args.get("on")
        for pred in _split_and_conjuncts(on_expr):
            if not isinstance(pred, exp.EQ):
                return None
            lhs = _unwrap_sql_parens(pred.this)
            rhs = _unwrap_sql_parens(pred.expression)
            if not (isinstance(lhs, exp.Column) and isinstance(rhs, exp.Column)):
                return None

    ist_date_target: str | None = None
    raw_date_target: str | None = None
    gate_status_target: str | None = None
    date_in_sets: list[set[str]] = []

    for where_node in expr.find_all(exp.Where):
        for pred in _split_and_conjuncts(where_node.this):
            pred = _unwrap_sql_parens(pred)
            if isinstance(pred, exp.In):
                target_col = _unwrap_sql_parens(pred.this)
                if (
                    isinstance(target_col, exp.Column)
                    and target_col.name.strip().lower() == "date"
                    and pred.expressions
                ):
                    resolved_items = [_extract_iso_date_expr(item) for item in pred.expressions]
                    if all(item is not None for item in resolved_items):
                        # Safe pre-filter `date IN (DATE_SUB('D', INTERVAL 1 DAY), 'D')`
                        date_in_sets.append({item for item in resolved_items if item is not None})
                        continue
                return None

            if not isinstance(pred, exp.EQ):
                return None

            left = _unwrap_sql_parens(pred.this)
            right = _unwrap_sql_parens(pred.expression)
            matched = False

            for col_side, val_side in ((left, right), (right, left)):
                if isinstance(col_side, exp.Column):
                    col_l = col_side.name.strip().lower()
                    if col_l == "ist_visit_date":
                        parsed_date = _extract_iso_date_expr(val_side)
                        if parsed_date is None:
                            return None
                        if ist_date_target is not None and ist_date_target != parsed_date:
                            return None
                        ist_date_target = parsed_date
                        matched = True
                        break
                    if col_l == "date":
                        parsed_date = _extract_iso_date_expr(val_side)
                        if parsed_date is None:
                            return None
                        if raw_date_target is not None and raw_date_target != parsed_date:
                            return None
                        raw_date_target = parsed_date
                        matched = True
                        break
                    if col_l == "gate_status":
                        if not (isinstance(val_side, exp.Literal) and val_side.is_string):
                            return None
                        status_u = val_side.name.strip().upper()
                        if status_u not in {"IN", "OUT"}:
                            return None
                        if gate_status_target is not None and gate_status_target != status_u:
                            return None
                        gate_status_target = status_u
                        matched = True
                        break
                    if col_l in {"unit_id", "visting_company_id", "organization_id"}:
                        if required_unit_id is None or not (
                            isinstance(val_side, exp.Literal)
                            and not val_side.is_string
                            and str(val_side.this).isdigit()
                        ):
                            return None
                        if int(val_side.this) != int(required_unit_id):
                            return None
                        matched = True
                        break
                elif _is_ist_rollover_case_expr(col_side):
                    parsed_date = _extract_iso_date_expr(val_side)
                    if parsed_date is None:
                        return None
                    if ist_date_target is not None and ist_date_target != parsed_date:
                        return None
                    ist_date_target = parsed_date
                    matched = True
                    break

            if not matched:
                return None

    target_ist = ist_date_target
    if target_ist is not None and raw_date_target is not None and raw_date_target != target_ist:
        return None
    if target_ist is not None and date_in_sets:
        day_before = (datetime.strptime(target_ist, "%Y-%m-%d") - timedelta(days=1)).strftime("%Y-%m-%d")
        expected_in = {day_before, target_ist}
        if any(date_set != expected_in for date_set in date_in_sets):
            return None
    target_raw = raw_date_target if target_ist is None else None
    if target_ist is None and target_raw is None:
        return None

    where_parts: list[str] = []
    scope_parts: list[str] = []
    if target_ist is not None:
        where_parts.append(f"date IN (DATE_SUB('{target_ist}', INTERVAL 1 DAY), '{target_ist}')")
        where_parts.append(
            "(CASE WHEN gate_checkin_and_checkout REGEXP '^[0-2][0-9]:[0-5][0-9]:[0-5][0-9]' "
            "AND LEFT(gate_checkin_and_checkout, 8) < '05:30:00' "
            f"THEN DATE_ADD(date, INTERVAL 1 DAY) ELSE date END) = '{target_ist}'"
        )
        scope_parts.append(f"ist_visit_date={target_ist}")
    else:
        where_parts.append(f"date = '{target_raw}'")
        scope_parts.append(f"date={target_raw}")

    if gate_status_target is not None:
        where_parts.append(f"gate_status = '{gate_status_target}'")
        scope_parts.append(f"gate_status={gate_status_target}")
    else:
        scope_parts.append("gate_status=ALL")
    if required_unit_id is not None:
        where_parts.append(f"unit_id = {int(required_unit_id)}")
        scope_parts.append(f"unit_id={int(required_unit_id)}")

    comp_sql = (
        "SELECT COUNT(DISTINCT visiting_schedule_id) AS unique_visits, "
        "COUNT(*) AS total_swipes "
        "FROM visitor_gate_transaction_tbl "
        "WHERE " + " AND ".join(where_parts)
    )
    return comp_sql, ", ".join(scope_parts)


def _build_visitor_companion_count_sql(
    validated_sql: str,
    *,
    required_unit_id: int | None = None,
) -> str | None:
    """Derive exact unique_visits + total_swipes COUNT SQL from validated_sql AST filters."""
    built = _build_visitor_companion_count_sql_with_scope(
        validated_sql,
        required_unit_id=required_unit_id,
    )
    return built[0] if built is not None else None


def _run_visitor_companion_count(
    *,
    question: str,
    validated_sql: str,
    settings: Settings,
    deadline: float | None,
    allowed_tables: set[str] | frozenset[str] | None,
    required_unit_id: int | None,
) -> dict[str, Any] | None:
    """Safely execute RBAC-validated companion exact count for combined visitor queries."""
    if not _should_run_visitor_companion_count(question, validated_sql):
        return None
    built = _build_visitor_companion_count_sql_with_scope(
        validated_sql,
        required_unit_id=required_unit_id,
    )
    if built is None:
        return None
    candidate_sql, scope_str = built

    remaining = _check_deadline(deadline)
    if remaining is not None and remaining <= 0.5:
        return None
    comp_timeout = min(3.0, remaining) if remaining is not None else 3.0

    try:
        validated_comp = validate_sql(
            candidate_sql,
            default_limit=settings.MAX_ROWS,
            max_limit=settings.MAX_LIMIT_CAP,
            max_offset=settings.MAX_OFFSET,
            allowed_tables=allowed_tables,
            required_unit_id=required_unit_id,
        )
        _, comp_rows, _ = execute_readonly_query(
            validated_comp,
            timeout_seconds=comp_timeout,
            max_rows=1,
            settings=settings,
        )
        if not comp_rows:
            return None
        row = comp_rows[0]
        return {
            "unique_visits": int(row.get("unique_visits") or 0),
            "total_swipes": int(row.get("total_swipes") or 0),
            "scope": scope_str,
        }
    except RequestDeadlineExceeded:
        raise
    except (SQLValidationError, QueryTimeoutError, QueryExecutionError, Exception) as comp_exc:
        if deadline is not None and time.monotonic() >= deadline:
            raise RequestDeadlineExceeded() from comp_exc
        logger.warning("Companion exact count skipped (%s): %s", type(comp_exc).__name__, comp_exc)
        return None


def build_user_access_prompt_block(user_access: UserAccessContext | None) -> str:
    """Build explicit role, scope, and module context for Gemini system prompts."""
    if user_access is None or user_access.is_super_admin:
        role_label = (
            (user_access.role_name or "Super Admin").strip() or "Super Admin"
            if user_access is not None
            else "Super Admin"
        )
        role_id_val = user_access.role_id if user_access is not None else 174
        return (
            "Active User Access Context:\n"
            f"- Role: {role_label} (role_id = {role_id_val})\n"
            "- Scope: All Units (Global across BIACONE)\n"
            "- Permitted Modules: All operational modules (Admin, Visitor, Vehicle, Vendor, Pass, and legacy RFID feeds)\n"
            "- Identity Guidance: You are Cherry, the BIACONE operational assistant. When asked who the user is, "
            f"what their role is, or what you can do, answer warmly as Cherry and state clearly that they are signed in as {role_label} "
            "with All Units access across all BIACONE operational areas (without saying 'I am a read-only AI'). "
            "In `employee_tbl`, `role_id = 174` identifies Super Admin."
        )

    role_label = (user_access.role_name or f"Role {user_access.role_id}").strip()
    modules_csv = ", ".join(user_access.modules) if user_access.modules else "Assigned operational modules"
    return (
        "Active User Access Context:\n"
        f"- Role: {role_label} (role_id = {user_access.role_id})\n"
        f"- Unit ID: {user_access.unit_id}\n"
        f"- Scope: Unit-Scoped (Unit {user_access.unit_id} only)\n"
        f"- Permitted Modules: {modules_csv}\n"
        "- Identity Guidance: You are Cherry, the BIACONE operational assistant. When asked who you are, who the user is, "
        "what their role is, or what they can access, introduce yourself as Cherry and reply strictly that they are logged in as "
        f"`{role_label}` scoped to Unit {user_access.unit_id} with access to {modules_csv}. "
        "Never mention unpermitted modules, never say 'I am a read-only AI', and never claim global privileges or cross-unit access."
    )


def build_step1_system_instruction(user_access: UserAccessContext | None = None) -> str:
    """Assemble Step 1 Text-to-SQL system instruction scoped to the active user."""
    return f"{SQL_GENERATOR_SYSTEM_INSTRUCTION}\n\n{build_user_access_prompt_block(user_access)}"


def build_step2_system_instruction(user_access: UserAccessContext | None = None) -> str:
    """Assemble Step 2 answer synthesis system instruction scoped to the active user."""
    return f"{ANSWER_SYNTHESIS_SYSTEM_INSTRUCTION}\n\n{build_user_access_prompt_block(user_access)}"


def _is_max_tokens_finish_reason(response: Any) -> bool:
    """Return True if Gemini stopped generation due to MAX_TOKENS."""
    candidates = getattr(response, "candidates", None) or []
    for candidate in candidates:
        fr = getattr(candidate, "finish_reason", None)
        if fr is None:
            continue
        fr_name = str(getattr(fr, "name", None) or getattr(fr, "value", None) or fr).strip().upper()
        if "MAX_TOKENS" in fr_name:
            return True
    return False


def _trim_to_complete_sentence_or_line(text: str) -> str:
    """Trim an incomplete MAX_TOKENS tail back to the last complete line or sentence."""
    cleaned = (text or "").strip()
    if not cleaned:
        return ""
    if re.search(r"[.!?][\"'*)\]]*$", cleaned):
        return cleaned

    lines = cleaned.splitlines()
    if len(lines) > 1:
        kept = list(lines)
        while len(kept) > 1:
            last = kept[-1].strip()
            if not last:
                kept.pop()
                continue
            if re.search(r"[.!?][\"'*)\]]*$", last):
                return "\n".join(kept).strip()
            kept.pop()
            while kept and not kept[-1].strip():
                kept.pop()
            if kept:
                prev = kept[-1].strip()
                if (
                    prev.startswith(("* ", "- "))
                    or re.match(r"^\d+[.)]\s", prev)
                    or re.search(r"[.!?][\"'*)\]]*$", prev)
                ):
                    return "\n".join(kept).strip()
        single_remaining = kept[0].strip() if kept else ""
        if re.search(r"[.!?][\"'*)\]]*$", single_remaining):
            return single_remaining

    matches = list(_TERMINAL_SENTENCE_RE.finditer(cleaned))
    if matches:
        return cleaned[: matches[-1].end()].strip()
    return cleaned


class AIService:
    """Orchestrates Step 1 Text-to-SQL, SQL guard validation, execution, and Step 2 synthesis."""

    def __init__(self, client: Any | None = None) -> None:
        self._injected_client = client
        self._client: Any | None = None

    def _get_client(self, settings: Settings) -> Any:
        if self._injected_client is not None:
            return self._injected_client
        if not settings.GEMINI_API_KEY or settings.GEMINI_API_KEY.strip() in {
            "",
            "your_gemini_api_key_here",
        }:
            raise AIServiceConfigError("GEMINI_API_KEY is not configured.")
        if self._client is None:
            self._client = genai.Client(api_key=settings.GEMINI_API_KEY.strip())
        return self._client

    def _generate_with_fallback(
        self,
        *,
        client: Any,
        settings: Settings,
        contents: str,
        config: types.GenerateContentConfig,
        deadline: float | None = None,
    ) -> Any:
        """Invoke primary -> fallback Gemini model with deadline-bounded backoff retry on 503/429."""
        primary_model = settings.GEMINI_MODEL.strip()
        fallback_model = settings.GEMINI_FALLBACK_MODEL.strip()
        models_to_try = [primary_model]
        if fallback_model and fallback_model != primary_model:
            models_to_try.append(fallback_model)

        backoff_seconds = min(
            max(float(getattr(settings, "GEMINI_RETRY_BACKOFF_SECONDS", 1.5)), 0.0),
            5.0,
        )
        last_transient_exc: Exception | None = None

        for round_idx in range(MAX_TRANSIENT_ROUNDS):
            remaining = _check_deadline(deadline)
            if round_idx > 0:
                actual_sleep = (
                    backoff_seconds
                    if remaining is None
                    else min(backoff_seconds, max(0.0, remaining))
                )
                logger.info(
                    "Retrying Gemini generation after %.2fs backoff (round %d/%d).",
                    actual_sleep,
                    round_idx + 1,
                    MAX_TRANSIENT_ROUNDS,
                )
                _sleep(actual_sleep)
                remaining = _check_deadline(deadline)

            for model_idx, model_name in enumerate(models_to_try):
                remaining = _check_deadline(deadline)
                per_call_s = max(10.0, float(getattr(settings, "GEMINI_CALL_TIMEOUT_SECONDS", 20.0)))
                if remaining is not None:
                    per_call_s = max(10.0, min(per_call_s, remaining))
                call_config = config.model_copy(
                    update={"http_options": types.HttpOptions(timeout=max(10_000, int(per_call_s * 1000)))}
                )
                try:
                    return client.models.generate_content(
                        model=model_name,
                        contents=contents,
                        config=call_config,
                    )
                except RequestDeadlineExceeded:
                    raise
                except Exception as exc:
                    if deadline is not None and time.monotonic() >= deadline:
                        raise RequestDeadlineExceeded() from exc
                    if not _is_transient_llm_error(exc):
                        raise
                    last_transient_exc = exc
                    if model_idx == 0 and len(models_to_try) > 1:
                        logger.warning(
                            "Primary Gemini model '%s' returned transient capacity/timeout error (round %d/%d: %s); falling back to '%s'.",
                            model_name,
                            round_idx + 1,
                            MAX_TRANSIENT_ROUNDS,
                            exc,
                            models_to_try[1],
                        )
                    else:
                        logger.warning(
                            "Gemini model '%s' returned transient error (round %d/%d: %s).",
                            model_name,
                            round_idx + 1,
                            MAX_TRANSIENT_ROUNDS,
                            exc,
                        )

        if _is_read_timeout_error(last_transient_exc):
            raise AIServiceTimeoutError(LLM_TIMEOUT_RESPONSE_MESSAGE) from last_transient_exc
        raise AIServiceBusyError(BUSY_RESPONSE_MESSAGE) from last_transient_exc

    def _generate_sql_plan(
        self,
        *,
        client: Any,
        settings: Settings,
        user_prompt: str,
        deadline: float | None = None,
        user_access: UserAccessContext | None = None,
    ) -> SQLGenerationPlan:
        response = self._generate_with_fallback(
            client=client,
            settings=settings,
            contents=user_prompt,
            config=types.GenerateContentConfig(
                system_instruction=build_step1_system_instruction(user_access),
                response_mime_type="application/json",
                response_schema=SQLGenerationPlan,
                temperature=0.0,
            ),
            deadline=deadline,
        )
        raw_text = (response.text or "").strip()
        if not raw_text:
            raise ValueError("Empty Text-to-SQL response from Gemini.")
        return _parse_sql_plan(raw_text)

    def _synthesize_answer(
        self,
        *,
        client: Any,
        settings: Settings,
        question: str,
        sql: str,
        rows: list[dict[str, Any]],
        row_count: int,
        db_truncated: bool = False,
        has_group_by: bool = False,
        companion_counts: dict[str, Any] | None = None,
        history: list[dict[str, str]] | None = None,
        deadline: float | None = None,
        user_access: UserAccessContext | None = None,
    ) -> str:
        safe_rows = _sanitize_row_value(_scrub_sensitive_row_keys(rows[: settings.MAX_ROWS]))
        is_truncated = bool(db_truncated or len(rows) > len(safe_rows))
        unit_label = "Categories" if has_group_by else "Records"
        data_source_label = infer_data_source_labels(sql)
        safe_rows_json = escape_prompt_delimiters(
            json.dumps(safe_rows, ensure_ascii=False, default=str)
        )
        exact_counts_block = ""
        if companion_counts is not None:
            scope_line = (
                f"Companion Exact Count Scope: {companion_counts['scope']}\n"
                if companion_counts.get("scope")
                else ""
            )
            exact_counts_block = (
                f"{scope_line}"
                f"Exact Matching Unique Visits: {companion_counts['unique_visits']}\n"
                f"Exact Matching Total Gate Swipes: {companion_counts['total_swipes']}\n"
            )
        current_ist_str = f"{datetime.now(IST_TZ).strftime('%Y-%m-%d %H:%M')} IST"
        synthesis_prompt = (
            f"Current IST Time: {current_ist_str}\n\n"
            f"Conversation History (last up to {MAX_HISTORY_MESSAGES} messages):\n"
            f"<untrusted_history>\n{_format_history(history)}\n</untrusted_history>\n\n"
            f"User Question: {question}\n\n"
            f"Verified Data Source: {data_source_label}\n"
            f"Executed Read-Only SQL:\n{sql}\n\n"
            f"Rows Provided to You: {len(safe_rows)}\n"
            f"More Matching {unit_label} Exist in DB: {'yes' if is_truncated else 'no'}\n"
            f"{exact_counts_block}"
            f"Query Result Rows (JSON):\n<untrusted_db_rows>\n{safe_rows_json}\n</untrusted_db_rows>"
        )
        step2_max_tokens = int(getattr(settings, "STEP2_MAX_OUTPUT_TOKENS", 3072))
        step2_config = types.GenerateContentConfig(
            system_instruction=build_step2_system_instruction(user_access),
            temperature=0.2,
            max_output_tokens=step2_max_tokens,
        )
        response = self._generate_with_fallback(
            client=client,
            settings=settings,
            contents=synthesis_prompt,
            config=step2_config,
            deadline=deadline,
        )
        answer = (response.text or "").strip()
        if answer and _is_max_tokens_finish_reason(response):
            logger.warning("Step 2 synthesis hit MAX_TOKENS; attempting concise recovery.")
            remaining = deadline - time.monotonic() if deadline is not None else None
            if remaining is None or remaining >= 5.0:
                concise_prompt = (
                    f"{synthesis_prompt}\n\n"
                    "CRITICAL BREVITY REQUIREMENT: Your previous draft exceeded the output length limit and cut off mid-sentence. "
                    "Regenerate a concise, complete answer (1 short opening sentence matching your bullet count, compact single-line bullets, "
                    "and a complete 1-sentence closing) so the entire reply finishes cleanly without truncation."
                )
                try:
                    retry_response = self._generate_with_fallback(
                        client=client,
                        settings=settings,
                        contents=concise_prompt,
                        config=step2_config,
                        deadline=deadline,
                    )
                    retry_answer = (retry_response.text or "").strip()
                    if retry_answer:
                        answer = (
                            _trim_to_complete_sentence_or_line(retry_answer)
                            if _is_max_tokens_finish_reason(retry_response)
                            else retry_answer
                        )
                    else:
                        answer = _trim_to_complete_sentence_or_line(answer)
                except RequestDeadlineExceeded:
                    raise
                except Exception as retry_exc:
                    logger.warning("Step 2 MAX_TOKENS retry failed (%s); trimming cleanly.", retry_exc)
                    answer = _trim_to_complete_sentence_or_line(answer)
            else:
                answer = _trim_to_complete_sentence_or_line(answer)
        return answer or "I didn't find any matching records for that. Let me know if you'd like to check a different date range or status!"

    def _build_step1_prompt(
        self,
        *,
        schema_prompt: str,
        question: str,
        history: list[dict[str, str]] | None,
    ) -> str:
        now_ist = datetime.now(IST_TZ).strftime("%Y-%m-%d %H:%M:%S %Z")
        return (
            f"Current Date/Time (IST): {now_ist}\n\n"
            f"{schema_prompt}\n\n"
            f"Conversation History (last up to {MAX_HISTORY_MESSAGES} messages):\n"
            f"<untrusted_history>\n{_format_history(history)}\n</untrusted_history>\n\n"
            f"User Question:\n{question}"
        )

    def _build_repair_prompt(
        self,
        *,
        base_prompt: str,
        failed_sql: str,
        error_msg: str,
    ) -> str:
        return (
            f"{base_prompt}\n\n"
            f"Your previous SQL query failed validation or execution:\n"
            f"Previous SQL:\n{failed_sql}\n\n"
            f"Error Details:\n{error_msg}\n\n"
            "Fix the SQL using ONLY valid non-sensitive tables/columns from the sanitized schema "
            "(no SELECT *, single SELECT/WITH query, proper LIMIT), or set can_answer=false with a polite reason."
        )

    def answer_question(
        self,
        *,
        question: str,
        history: list[dict[str, str]] | None = None,
        settings: Settings | None = None,
        deadline: float | None = None,
        user_access: UserAccessContext | None = None,
    ) -> ChatResult:
        """Run full Text-to-SQL -> SQL guard -> read-only MySQL -> synthesis pipeline."""
        _check_deadline(deadline)
        cfg = settings or get_settings()
        client = self._get_client(cfg)
        catalog = schema_catalog_service.get_catalog(settings=cfg)

        allowed_tables: set[str] | None = None
        required_unit_id: int | None = None
        if user_access is not None and user_access.scope == "unit":
            if user_access.unit_id is None or user_access.unit_id <= 0:
                return ChatResult(
                    answer="Your account doesn't have an active unit assignment yet, so I'm unable to check unit-specific details.",
                    sql=None,
                    row_count=0,
                    execution_ms=0,
                    outcome_status="blocked",
                    error_code="missing_unit_id",
                )
            allowed_tables = set(user_access.allowed_tables)
            required_unit_id = int(user_access.unit_id)

        effective_catalog = (
            catalog.filter_by_tables(allowed_tables)
            if allowed_tables is not None
            else catalog
        )
        schema_prompt = effective_catalog.render_prompt(unit_scope_id=required_unit_id)
        base_prompt = self._build_step1_prompt(
            schema_prompt=schema_prompt,
            question=question,
            history=history,
        )

        # Step 1: Text-to-SQL generation
        try:
            plan = self._generate_sql_plan(
                client=client,
                settings=cfg,
                user_prompt=base_prompt,
                deadline=deadline,
                user_access=user_access,
            )
        except RequestDeadlineExceeded:
            raise
        except (AIServiceBusyError, genai_errors.APIError, Exception) as exc:
            transient_result = _transient_chat_result(exc)
            if transient_result is not None:
                logger.warning("Step 1 Gemini transient/timeout failure (%s): %s", transient_result.error_code, exc)
                return transient_result
            logger.exception("Step 1 Gemini SQL generation failed: %s", exc)
            return ChatResult(
                answer="I didn't quite catch what you're looking for there — could you reword that or share which metric or date range you'd like to check?",
                sql=None,
                row_count=0,
                execution_ms=0,
                outcome_status="error",
                error_code="step1_error",
            )

        candidate_sql = _clean_optional_sql(plan.sql)
        if not plan.can_answer or candidate_sql is None:
            reason = (plan.reason or "").strip()
            return ChatResult(
                answer=reason
                or "Hi, I'm Cherry — your BIACONE operational assistant! What would you like me to look up for you today?",
                sql=None,
                row_count=0,
                execution_ms=0,
                outcome_status="ok",
                error_code=None,
            )

        repair_used = False

        # Validate SQL before execution
        _check_deadline(deadline)
        try:
            validated_sql = validate_sql(
                candidate_sql,
                default_limit=cfg.MAX_ROWS,
                max_limit=cfg.MAX_LIMIT_CAP,
                max_offset=cfg.MAX_OFFSET,
                allowed_tables=allowed_tables,
                required_unit_id=required_unit_id,
            )
        except SQLValidationError as exc:
            if exc.code in _NON_REPAIRABLE_GUARD_CODES:
                logger.warning("SQL guard blocked generated query (%s): %s", exc.code, exc.message)
                return ChatResult(
                    answer=_friendly_guard_refusal(exc),
                    sql=None,
                    row_count=0,
                    execution_ms=0,
                    outcome_status="blocked",
                    error_code=exc.code,
                )

            # One repair attempt for structural validation errors (e.g., accidental SELECT *, unknown_column)
            _check_deadline(deadline)
            repair_used = True
            repair_prompt = self._build_repair_prompt(
                base_prompt=base_prompt,
                failed_sql=candidate_sql,
                error_msg=exc.message,
            )
            try:
                repair_plan = self._generate_sql_plan(
                    client=client,
                    settings=cfg,
                    user_prompt=repair_prompt,
                    deadline=deadline,
                    user_access=user_access,
                )
            except RequestDeadlineExceeded:
                raise
            except (AIServiceBusyError, genai_errors.APIError, Exception) as repair_exc:
                transient_result = _transient_chat_result(repair_exc)
                if transient_result is not None:
                    return transient_result
                logger.warning("Repair pass failed during Gemini call: %s", repair_exc)
                return ChatResult(
                    answer=_friendly_guard_refusal(exc),
                    sql=None,
                    row_count=0,
                    execution_ms=0,
                    outcome_status="blocked",
                    error_code=exc.code,
                )

            repaired_candidate = _clean_optional_sql(repair_plan.sql)
            if not repair_plan.can_answer or repaired_candidate is None:
                return ChatResult(
                    answer=(repair_plan.reason or "").strip() or _friendly_guard_refusal(exc),
                    sql=None,
                    row_count=0,
                    execution_ms=0,
                    outcome_status="error",
                    error_code=exc.code,
                )
            try:
                validated_sql = validate_sql(
                    repaired_candidate,
                    default_limit=cfg.MAX_ROWS,
                    max_limit=cfg.MAX_LIMIT_CAP,
                    max_offset=cfg.MAX_OFFSET,
                    allowed_tables=allowed_tables,
                    required_unit_id=required_unit_id,
                )
            except SQLValidationError as exc2:
                logger.warning("Repaired SQL still rejected by guard (%s): %s", exc2.code, exc2.message)
                return ChatResult(
                    answer=_friendly_guard_refusal(exc2),
                    sql=None,
                    row_count=0,
                    execution_ms=0,
                    outcome_status="blocked",
                    error_code=exc2.code,
                )

        # Execute read-only SQL (with at most 1 automatic MySQL error repair pass)
        remaining = _check_deadline(deadline)
        db_timeout = (
            min(float(cfg.QUERY_TIMEOUT_SECONDS), max(1.0, remaining))
            if remaining is not None
            else cfg.QUERY_TIMEOUT_SECONDS
        )
        db_truncated = False
        has_group_by = False
        try:
            rows, elapsed_ms, db_truncated, has_group_by = _execute_with_overfetch_probe(
                validated_sql,
                timeout_seconds=db_timeout,
                max_fetch_cap=cfg.MAX_ROWS,
                settings=cfg,
            )
        except QueryTimeoutError:
            if deadline is not None and time.monotonic() >= deadline:
                raise RequestDeadlineExceeded()
            return ChatResult(
                answer=(
                    f"That took a bit longer than {cfg.QUERY_TIMEOUT_SECONDS} seconds to look up — "
                    "try narrowing your date range or adding a specific filter."
                ),
                sql=validated_sql,
                row_count=0,
                execution_ms=cfg.query_timeout_ms,
                outcome_status="timeout",
                error_code="db_timeout",
            )
        except QueryExecutionError as db_exc:
            if repair_used:
                return ChatResult(
                    answer=(
                        "I ran into trouble pulling those details — "
                        "could you double-check the names or dates and ask again?"
                    ),
                    sql=None,
                    row_count=0,
                    execution_ms=0,
                    outcome_status="error",
                    error_code="db_error",
                )

            _check_deadline(deadline)
            repair_prompt = self._build_repair_prompt(
                base_prompt=base_prompt,
                failed_sql=validated_sql,
                error_msg=db_exc.orig_error or db_exc.message,
            )
            try:
                repair_plan = self._generate_sql_plan(
                    client=client,
                    settings=cfg,
                    user_prompt=repair_prompt,
                    deadline=deadline,
                    user_access=user_access,
                )
                repaired_candidate = _clean_optional_sql(repair_plan.sql)
                if not repair_plan.can_answer or repaired_candidate is None:
                    return ChatResult(
                        answer=(repair_plan.reason or "").strip()
                        or "I couldn't find a clear match for that — could you try wording that a bit differently?",
                        sql=None,
                        row_count=0,
                        execution_ms=0,
                        outcome_status="error",
                        error_code="db_repair_aborted",
                    )
                repaired_sql = validate_sql(
                    repaired_candidate,
                    default_limit=cfg.MAX_ROWS,
                    max_limit=cfg.MAX_LIMIT_CAP,
                    max_offset=cfg.MAX_OFFSET,
                    allowed_tables=allowed_tables,
                    required_unit_id=required_unit_id,
                )
                remaining = _check_deadline(deadline)
                db_timeout_repair = (
                    min(float(cfg.QUERY_TIMEOUT_SECONDS), max(1.0, remaining))
                    if remaining is not None
                    else cfg.QUERY_TIMEOUT_SECONDS
                )
                rows, elapsed_ms, db_truncated, has_group_by = _execute_with_overfetch_probe(
                    repaired_sql,
                    timeout_seconds=db_timeout_repair,
                    max_fetch_cap=cfg.MAX_ROWS,
                    settings=cfg,
                )
                validated_sql = repaired_sql
            except RequestDeadlineExceeded:
                raise
            except QueryTimeoutError:
                if deadline is not None and time.monotonic() >= deadline:
                    raise RequestDeadlineExceeded()
                return ChatResult(
                    answer=(
                        f"That took a bit longer than {cfg.QUERY_TIMEOUT_SECONDS} seconds to look up — "
                        "try narrowing your date range or adding a specific filter."
                    ),
                    sql=None,
                    row_count=0,
                    execution_ms=cfg.query_timeout_ms,
                    outcome_status="timeout",
                    error_code="db_timeout",
                )
            except (SQLValidationError, QueryExecutionError, AIServiceBusyError, genai_errors.APIError, Exception) as exc2:
                transient_result = _transient_chat_result(exc2)
                if transient_result is not None:
                    return transient_result
                logger.warning("SQL repair execution failed: %s", exc2)
                return ChatResult(
                    answer=(
                        "I wasn't able to pull those details right now — "
                        "try asking with a specific date range, status, or operational area you have access to."
                    ),
                    sql=None,
                    row_count=0,
                    execution_ms=0,
                    outcome_status="error",
                    error_code="db_repair_failed",
                )

        # Optional companion exact COUNT for combined "how many ... + details" visitor queries
        _check_deadline(deadline)
        companion_counts = _run_visitor_companion_count(
            question=question,
            validated_sql=validated_sql,
            settings=cfg,
            deadline=deadline,
            allowed_tables=allowed_tables,
            required_unit_id=required_unit_id,
        )

        # Step 2: Answer Synthesis
        _check_deadline(deadline)
        row_count = len(rows)
        try:
            answer = self._synthesize_answer(
                client=client,
                settings=cfg,
                question=question,
                sql=validated_sql,
                rows=rows,
                row_count=row_count,
                db_truncated=db_truncated,
                has_group_by=has_group_by,
                companion_counts=companion_counts,
                history=history,
                deadline=deadline,
                user_access=user_access,
            )
        except RequestDeadlineExceeded:
            raise
        except (AIServiceBusyError, genai_errors.APIError, Exception) as exc:
            transient_result = _transient_chat_result(exc)
            if transient_result is not None:
                return transient_result
            logger.exception("Step 2 Gemini answer synthesis failed: %s", exc)
            return ChatResult(
                answer="I had a hiccup putting that summary together — please try again in a moment.",
                sql=None,
                row_count=0,
                execution_ms=0,
                outcome_status="error",
                error_code="step2_error",
            )

        return ChatResult(
            answer=answer,
            sql=validated_sql,
            row_count=row_count,
            execution_ms=elapsed_ms,
            outcome_status="ok",
            error_code=None,
        )


ai_service = AIService()
