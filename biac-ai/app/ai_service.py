"""Two-step Google Gemini AI service: Text-to-SQL with repair pass and Answer Synthesis."""

from __future__ import annotations

import json
import logging
import re
import time
from dataclasses import dataclass, replace
from datetime import datetime, timedelta, timezone
from collections.abc import Callable
from typing import Any
from zoneinfo import ZoneInfo, ZoneInfoNotFoundError

from google import genai
from google.genai import errors as genai_errors
from google.genai import types
import httpcore
import httpx
from pydantic import BaseModel

from app.config import Settings, get_settings
from app.db import (
    QueryExecutionError,
    QueryTimeoutError,
    UserAccessContext,
    execute_readonly_query,
)
from app.fast_format import match_zero_llm_fast_path, try_format_simple_result
from app.prompts import (
    ANSWER_SYNTHESIS_SYSTEM_INSTRUCTION,
    SQL_GENERATOR_SYSTEM_INSTRUCTION,
)
from app.response_cache import ResponseCache, build_rbac_cache_key, is_cache_eligible
from app.schema_catalog import prune_schema_for_question, schema_catalog_service
from app.sql_guard import BLOCKED_COLUMNS, SQLValidationError, validate_sql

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


DEFAULT_INR_PER_USD = 92.5
FALLBACK_PRICING_MODEL = "gemini-3.5-flash-lite"

# Verified USD pricing per 1M tokens (`thinking_tokens` are billed at the output rate).
MODEL_PRICING_PER_1M: dict[str, dict[str, float]] = {
    "gemini-3.5-flash-lite": {
        "uncached_input": 0.30,
        "cached_input": 0.03,
        "output": 2.50,
    },
    "gemini-3.1-flash-lite": {
        "uncached_input": 0.25,
        "cached_input": 0.025,
        "output": 1.50,
    },
}


def resolve_model_pricing(model_name: str | None) -> tuple[dict[str, float], str, bool]:
    """Return `(rates_per_1m, canonical_model_key, used_fallback_rates)`."""
    raw = str(model_name or "").strip().lower()
    if raw.startswith("models/"):
        raw = raw[len("models/") :]
    if raw in MODEL_PRICING_PER_1M:
        return MODEL_PRICING_PER_1M[raw], raw, False
    for known_key in ("gemini-3.1-flash-lite", "gemini-3.5-flash-lite"):
        if raw.startswith(known_key):
            return MODEL_PRICING_PER_1M[known_key], known_key, False
    return MODEL_PRICING_PER_1M[FALLBACK_PRICING_MODEL], FALLBACK_PRICING_MODEL, True


def _safe_non_neg_int(container: Any, field_name: str) -> int:
    if container is None:
        return 0
    val = container.get(field_name) if isinstance(container, dict) else getattr(container, field_name, None)
    if val is None or isinstance(val, bool):
        return 0
    try:
        return max(0, int(val))
    except (TypeError, ValueError):
        return 0


def extract_usage_tokens(response: Any) -> dict[str, int]:
    """Safely extract token counts from `response.usage_metadata` without double-counting cached tokens."""
    meta = (
        response.get("usage_metadata")
        if isinstance(response, dict)
        else getattr(response, "usage_metadata", None)
    )
    if meta is None:
        return {
            "input_tokens": 0,
            "cached_tokens": 0,
            "uncached_input_tokens": 0,
            "output_tokens": 0,
            "thinking_tokens": 0,
            "total_tokens": 0,
        }

    input_tokens = _safe_non_neg_int(meta, "prompt_token_count")
    cached_tokens = min(input_tokens, _safe_non_neg_int(meta, "cached_content_token_count"))
    uncached_input_tokens = max(0, input_tokens - cached_tokens)
    output_tokens = _safe_non_neg_int(meta, "candidates_token_count")
    thinking_tokens = _safe_non_neg_int(meta, "thoughts_token_count")
    raw_total = _safe_non_neg_int(meta, "total_token_count")
    total_tokens = raw_total if raw_total > 0 else (input_tokens + output_tokens + thinking_tokens)
    return {
        "input_tokens": input_tokens,
        "cached_tokens": cached_tokens,
        "uncached_input_tokens": uncached_input_tokens,
        "output_tokens": output_tokens,
        "thinking_tokens": thinking_tokens,
        "total_tokens": total_tokens,
    }


def estimate_cost_usd(
    *,
    input_tokens: int = 0,
    cached_tokens: int = 0,
    output_tokens: int = 0,
    thinking_tokens: int = 0,
    model: str | None = None,
) -> float:
    """Compute USD API cost without double-counting cached input tokens; thinking uses output rate."""
    rates, _, _ = resolve_model_pricing(model)
    safe_input = max(0, int(input_tokens))
    safe_cached = min(safe_input, max(0, int(cached_tokens)))
    uncached = max(0, safe_input - safe_cached)
    out_and_thinking = max(0, int(output_tokens)) + max(0, int(thinking_tokens))
    cost_usd = (
        (uncached * rates["uncached_input"])
        + (safe_cached * rates["cached_input"])
        + (out_and_thinking * rates["output"])
    ) / 1_000_000.0
    return round(cost_usd, 9)


def _extract_finish_reason(response: Any) -> str:
    """Safely extract normalized upper-case finish_reason from `response.candidates[0]`."""
    candidates = getattr(response, "candidates", None) or []
    if not candidates:
        return ""
    raw = getattr(candidates[0], "finish_reason", None)
    if raw is None:
        return ""
    val = getattr(raw, "value", None) or getattr(raw, "name", None) or str(raw)
    return str(val).strip().upper()


def _looks_like_truncated_json(raw_text: str) -> bool:
    """Return True if output looks like incomplete/truncated JSON (`""` or unclosed `{...`)."""
    stripped = raw_text.strip()
    if not stripped:
        return True
    cleaned = _strip_json_fences(stripped)
    if not cleaned:
        return True
    return cleaned.startswith("{") and not cleaned.endswith("}")


class _TurnUsageTracker:
    """Accumulates Gemini calls, exact token counts, and model-aware USD cost across one request."""

    def __init__(self) -> None:
        self.calls: int = 0
        self.input_tokens: int = 0
        self.cached_tokens: int = 0
        self.output_tokens: int = 0
        self.thinking_tokens: int = 0
        self.total_tokens: int = 0
        self.estimated_cost_usd: float = 0.0
        self.models_used: list[str] = []
        self.finish_reason: str | None = None
        self.had_max_tokens: bool = False

    def record_call(self) -> None:
        self.calls += 1

    def record_response(self, *, model_name: str, response: Any) -> None:
        usage = extract_usage_tokens(response)
        self.input_tokens += usage["input_tokens"]
        self.cached_tokens += usage["cached_tokens"]
        self.output_tokens += usage["output_tokens"]
        self.thinking_tokens += usage["thinking_tokens"]
        self.total_tokens += usage["total_tokens"]
        if model_name and model_name not in self.models_used:
            self.models_used.append(model_name)
        fr = _extract_finish_reason(response)
        if fr:
            self.finish_reason = fr
            if "MAX_TOKENS" in fr:
                self.had_max_tokens = True
        call_cost = estimate_cost_usd(
            input_tokens=usage["input_tokens"],
            cached_tokens=usage["cached_tokens"],
            output_tokens=usage["output_tokens"],
            thinking_tokens=usage["thinking_tokens"],
            model=model_name,
        )
        self.estimated_cost_usd = round(self.estimated_cost_usd + call_cost, 9)

    def as_result_kwargs(self, *, execution_path: str) -> dict[str, Any]:
        return {
            "llm_calls_used": self.calls,
            "input_tokens": self.input_tokens,
            "cached_tokens": self.cached_tokens,
            "output_tokens": self.output_tokens,
            "thinking_tokens": self.thinking_tokens,
            "total_tokens": self.total_tokens,
            "estimated_cost_usd": self.estimated_cost_usd,
            "execution_path": execution_path,
            "truncated": self.had_max_tokens,
        }


def _transient_chat_result(
    exc: BaseException,
    usage_tracker: _TurnUsageTracker | None = None,
) -> ChatResult | None:
    """Map ReadTimeout / capacity errors to user-friendly ChatResult payloads, or return None."""
    usage_kwargs = (
        usage_tracker.as_result_kwargs(execution_path="error")
        if usage_tracker is not None
        else {"execution_path": "error"}
    )
    if isinstance(exc, AIServiceTimeoutError) or _is_read_timeout_error(exc):
        return ChatResult(
            answer=LLM_TIMEOUT_RESPONSE_MESSAGE,
            sql=None,
            row_count=0,
            execution_ms=0,
            outcome_status="error",
            error_code="llm_timeout",
            **usage_kwargs,
        )
    if isinstance(exc, AIServiceBusyError) or _is_transient_capacity_error(exc):
        return ChatResult(
            answer=BUSY_RESPONSE_MESSAGE,
            sql=None,
            row_count=0,
            execution_ms=0,
            outcome_status="error",
            error_code="gemini_busy",
            **usage_kwargs,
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
    llm_calls_used: int = 0
    cache_hit: bool = False
    schema_tables_sent: int | None = None
    input_tokens: int = 0
    cached_tokens: int = 0
    output_tokens: int = 0
    thinking_tokens: int = 0
    total_tokens: int = 0
    estimated_cost_usd: float = 0.0
    execution_path: str | None = None
    truncated: bool = False


_VALID_THINKING_LEVELS: frozenset[str] = frozenset({"MINIMAL", "LOW", "MEDIUM", "HIGH"})


def _build_thinking_config(level_name: str | None) -> Any | None:
    """Construct `types.ThinkingConfig(thinking_level=...)` safely across SDK/model variants."""
    if not level_name or not isinstance(level_name, str):
        return None
    normalized = level_name.strip().upper()
    if not normalized or normalized in {"OFF", "NONE", "DISABLED"}:
        return None
    if normalized not in _VALID_THINKING_LEVELS:
        return None
    if not hasattr(types, "ThinkingConfig") or not hasattr(types, "ThinkingLevel"):
        return None
    enum_val = getattr(types.ThinkingLevel, normalized, None)
    if enum_val is None:
        return None
    try:
        return types.ThinkingConfig(thinking_level=enum_val)
    except Exception:
        return None


def _is_unsupported_thinking_error(exc: Exception) -> bool:
    """Return True if Gemini returned 400 INVALID_ARGUMENT rejecting `thinking_level`."""
    code = getattr(exc, "code", None)
    if code is None:
        code = getattr(exc, "status_code", None)
    is_400 = False
    try:
        is_400 = code is not None and int(code) == 400
    except (TypeError, ValueError):
        pass
    status_val = str(getattr(exc, "status", "") or "").upper()
    if "INVALID_ARGUMENT" in status_val:
        is_400 = True
    if not is_400:
        return False
    msg = str(exc).lower()
    return "thinking" in msg and ("not supported" in msg or "invalid" in msg or "unknown" in msg or "budget" in msg or "level" in msg)


def _history_msg_cap(settings: Settings | None) -> int:
    """Convert `MAX_HISTORY_TURNS_FOR_LLM` pairs into max messages sent to LLM."""
    if settings is None:
        return 6
    turns = getattr(settings, "MAX_HISTORY_TURNS_FOR_LLM", 3)
    try:
        turns_int = max(0, int(turns))
    except (TypeError, ValueError):
        turns_int = 3
    return turns_int * 2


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


def _format_history(
    history: list[dict[str, str]] | None,
    *,
    max_items: int = MAX_HISTORY_MESSAGES,
) -> str:
    if max_items <= 0:
        return "None"
    clean_items = sanitize_history(
        history,
        max_items=max_items,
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


class AIService:
    """Orchestrates Step 1 Text-to-SQL, SQL guard validation, execution, and Step 2 synthesis."""

    def __init__(
        self,
        client: Any | None = None,
        cache_clock: Callable[[], float] | None = None,
    ) -> None:
        self._injected_client = client
        self._client: Any | None = None
        self._response_cache = ResponseCache(clock=cache_clock or (lambda: time.monotonic()))
        self._models_without_thinking_level: set[str] = set()

    def clear_cache(self) -> None:
        """Clear all entries in the in-memory RBAC-scoped response cache."""
        self._response_cache.clear()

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
        primary_model_override: str | None = None,
        usage_tracker: _TurnUsageTracker | None = None,
    ) -> Any:
        """Invoke primary -> fallback Gemini model with deadline-bounded backoff retry on 503/429."""
        primary_model = (primary_model_override or settings.GEMINI_MODEL).strip()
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
                updates: dict[str, Any] = {
                    "http_options": types.HttpOptions(timeout=max(10_000, int(per_call_s * 1000)))
                }
                if (
                    model_name in self._models_without_thinking_level
                    and getattr(config, "thinking_config", None) is not None
                ):
                    updates["thinking_config"] = None
                call_config = config.model_copy(update=updates)

                try:
                    if usage_tracker is not None:
                        usage_tracker.record_call()
                    response = client.models.generate_content(
                        model=model_name,
                        contents=contents,
                        config=call_config,
                    )
                    if usage_tracker is not None:
                        usage_tracker.record_response(model_name=model_name, response=response)
                    return response
                except RequestDeadlineExceeded:
                    raise
                except Exception as exc:
                    if (
                        _is_unsupported_thinking_error(exc)
                        and getattr(call_config, "thinking_config", None) is not None
                    ):
                        self._models_without_thinking_level.add(model_name)
                        logger.warning(
                            "Model '%s' rejected thinking_level; retrying once without thinking_config.",
                            model_name,
                        )
                        try:
                            if usage_tracker is not None:
                                usage_tracker.record_call()
                            stripped_config = call_config.model_copy(update={"thinking_config": None})
                            response = client.models.generate_content(
                                model=model_name,
                                contents=contents,
                                config=stripped_config,
                            )
                            if usage_tracker is not None:
                                usage_tracker.record_response(model_name=model_name, response=response)
                            return response
                        except RequestDeadlineExceeded:
                            raise
                        except Exception as fallback_no_think_exc:
                            exc = fallback_no_think_exc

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
        usage_tracker: _TurnUsageTracker | None = None,
    ) -> SQLGenerationPlan:
        initial_max_tokens = int(getattr(settings, "GEMINI_MAX_OUTPUT_TOKENS_SQL", 2048))
        retry_max_tokens = min(8192, max(4096, initial_max_tokens * 2))
        attempts = (
            (
                getattr(settings, "GEMINI_THINKING_LEVEL_SQL", "MINIMAL"),
                initial_max_tokens,
            ),
            ("MINIMAL", retry_max_tokens),
        )
        sys_instruction = build_step1_system_instruction(user_access)

        for attempt_idx, (think_level, max_tokens) in enumerate(attempts):
            if attempt_idx > 0:
                _check_deadline(deadline)
            config_kwargs: dict[str, Any] = {
                "system_instruction": sys_instruction,
                "response_mime_type": "application/json",
                "response_schema": SQLGenerationPlan,
                "temperature": 0.0,
                "max_output_tokens": max_tokens,
            }
            thinking_cfg = _build_thinking_config(think_level)
            if thinking_cfg is not None:
                config_kwargs["thinking_config"] = thinking_cfg

            response = self._generate_with_fallback(
                client=client,
                settings=settings,
                contents=user_prompt,
                config=types.GenerateContentConfig(**config_kwargs),
                deadline=deadline,
                usage_tracker=usage_tracker,
            )
            raw_text = (response.text or "").strip()
            try:
                if not raw_text:
                    raise ValueError("Empty Text-to-SQL response from Gemini.")
                return _parse_sql_plan(raw_text)
            except Exception:
                finish_reason = _extract_finish_reason(response)
                usage = extract_usage_tokens(response)
                is_truncated = ("MAX_TOKENS" in finish_reason) or _looks_like_truncated_json(raw_text)
                if attempt_idx == 0 and is_truncated:
                    logger.warning(
                        "Step 1 JSON truncated/incomplete (finish_reason=%s, thoughts_token_count=%d, candidates_token_count=%d); "
                        "retrying once with thinking_level=MINIMAL and max_output_tokens=%d.",
                        finish_reason or "UNKNOWN",
                        usage["thinking_tokens"],
                        usage["output_tokens"],
                        retry_max_tokens,
                    )
                    continue
                raise

    def _synthesize_answer(
        self,
        *,
        client: Any,
        settings: Settings,
        question: str,
        sql: str,
        rows: list[dict[str, Any]],
        row_count: int,
        history: list[dict[str, str]] | None = None,
        deadline: float | None = None,
        user_access: UserAccessContext | None = None,
        usage_tracker: _TurnUsageTracker | None = None,
    ) -> str:
        synth_row_cap = min(
            int(getattr(settings, "MAX_ROWS", 50)),
            int(getattr(settings, "MAX_SQL_ROWS_FOR_SYNTHESIS", 25)),
        )
        safe_rows = _sanitize_row_value(_scrub_sensitive_row_keys(rows[:synth_row_cap]))
        history_cap = _history_msg_cap(settings)
        data_source_label = infer_data_source_labels(sql)
        safe_rows_json = escape_prompt_delimiters(
            json.dumps(safe_rows, ensure_ascii=False, default=str)
        )
        truncation_note = ""
        if row_count > len(safe_rows):
            truncation_note = (
                f"Rows Shown Below: {len(safe_rows)} of {row_count} returned records "
                f"(mention the exact total {row_count} in your summary).\n"
            )
        synthesis_prompt = (
            f"Conversation History (last up to {history_cap} messages):\n"
            f"<untrusted_history>\n{_format_history(history, max_items=history_cap)}\n</untrusted_history>\n\n"
            f"User Question: {question}\n\n"
            f"Verified Data Source: {data_source_label}\n"
            f"Executed Read-Only SQL:\n{sql}\n\n"
            f"Returned Row Count: {row_count}\n"
            f"{truncation_note}"
            f"Query Result Rows (JSON):\n<untrusted_db_rows>\n{safe_rows_json}\n</untrusted_db_rows>"
        )

        config_kwargs: dict[str, Any] = {
            "system_instruction": build_step2_system_instruction(user_access),
            "temperature": 0.2,
            "max_output_tokens": int(getattr(settings, "GEMINI_MAX_OUTPUT_TOKENS_SYNTHESIS", 1024)),
        }
        thinking_cfg = _build_thinking_config(
            getattr(settings, "GEMINI_THINKING_LEVEL_SYNTHESIS", "MINIMAL")
        )
        if thinking_cfg is not None:
            config_kwargs["thinking_config"] = thinking_cfg

        synth_model_override = (
            str(getattr(settings, "GEMINI_SYNTHESIS_MODEL", "") or "").strip() or None
        )
        response = self._generate_with_fallback(
            client=client,
            settings=settings,
            contents=synthesis_prompt,
            config=types.GenerateContentConfig(**config_kwargs),
            deadline=deadline,
            primary_model_override=synth_model_override,
            usage_tracker=usage_tracker,
        )
        answer = (response.text or "").strip()
        return answer or "I didn't find any matching records for that. Let me know if you'd like to check a different date range or status!"

    def _build_step1_prompt(
        self,
        *,
        schema_prompt: str,
        question: str,
        history: list[dict[str, str]] | None,
        max_history_messages: int = MAX_HISTORY_MESSAGES,
    ) -> str:
        """Build Step 1 prompt with static schema prefix first for automatic prefix-cache alignment."""
        now_ist = datetime.now(IST_TZ).strftime("%Y-%m-%d %H:%M:%S %Z")
        return (
            f"{schema_prompt}\n\n"
            f"Current Date/Time (IST): {now_ist}\n\n"
            f"Conversation History (last up to {max_history_messages} messages):\n"
            f"<untrusted_history>\n{_format_history(history, max_items=max_history_messages)}\n</untrusted_history>\n\n"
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
        """Run optimised Text-to-SQL -> SQL guard -> read-only MySQL -> synthesis pipeline."""
        _check_deadline(deadline)
        cfg = settings or get_settings()
        client = self._get_client(cfg)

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
                    llm_calls_used=0,
                    execution_path="blocked",
                )
            allowed_tables = set(user_access.allowed_tables)
            required_unit_id = int(user_access.unit_id)

        raw_clean_history = sanitize_history(history)
        history_cap = _history_msg_cap(cfg)

        # Zero-LLM Fast Path (greetings, gratitude, identity/help, obvious write blocks)
        fast_path_hit = match_zero_llm_fast_path(
            question=question,
            history=raw_clean_history,
            user_access=user_access,
            settings=cfg,
        )
        if fast_path_hit is not None:
            path_label = "blocked" if fast_path_hit["outcome_status"] == "blocked" else "fast_path"
            return ChatResult(
                answer=fast_path_hit["answer"],
                sql=fast_path_hit["sql"],
                row_count=fast_path_hit["row_count"],
                execution_ms=0,
                outcome_status=fast_path_hit["outcome_status"],
                error_code=fast_path_hit["error_code"],
                llm_calls_used=0,
                cache_hit=False,
                input_tokens=0,
                cached_tokens=0,
                output_tokens=0,
                thinking_tokens=0,
                total_tokens=0,
                estimated_cost_usd=0.0,
                execution_path=path_label,
            )

        # Bounded, RBAC-scoped TTL Response Cache (standalone queries only)
        cache_ttl = int(getattr(cfg, "RESPONSE_CACHE_TTL_SECONDS", 90))
        cache_cap = int(getattr(cfg, "RESPONSE_CACHE_MAX_ENTRIES", 256))
        cache_key: str | None = None
        if is_cache_eligible(
            history=raw_clean_history,
            ttl_seconds=cache_ttl,
            max_entries=cache_cap,
        ):
            try:
                ist_date = datetime.now(IST_TZ).strftime("%Y-%m-%d")
                cache_key = build_rbac_cache_key(
                    question=question,
                    user_access=user_access,
                    ist_date=ist_date,
                )
                cached = self._response_cache.get(cache_key, ttl_seconds=cache_ttl)
                if cached is not None:
                    return replace(
                        cached,
                        execution_ms=0,
                        llm_calls_used=0,
                        cache_hit=True,
                        input_tokens=0,
                        cached_tokens=0,
                        output_tokens=0,
                        thinking_tokens=0,
                        total_tokens=0,
                        estimated_cost_usd=0.0,
                        execution_path="cache_hit",
                    )
            except Exception:
                cache_key = None

        catalog = schema_catalog_service.get_catalog(settings=cfg)
        effective_catalog, used_pruned_schema, domain_sections = prune_schema_for_question(
            catalog,
            question,
            history=raw_clean_history,
            allowed_tables=allowed_tables,
            enabled=bool(getattr(cfg, "ENABLE_SCHEMA_PRUNING", True)),
            threshold=int(getattr(cfg, "SCHEMA_PRUNING_THRESHOLD", 12)),
        )
        schema_prompt = effective_catalog.render_prompt(
            unit_scope_id=required_unit_id,
            domain_sections=domain_sections,
        )
        base_prompt = self._build_step1_prompt(
            schema_prompt=schema_prompt,
            question=question,
            history=history,
            max_history_messages=history_cap,
        )

        def _repair_base_prompt() -> str:
            if not used_pruned_schema:
                return base_prompt
            full_rbac = catalog.filter_by_tables(allowed_tables)
            full_schema = full_rbac.render_prompt(unit_scope_id=required_unit_id)
            return self._build_step1_prompt(
                schema_prompt=full_schema,
                question=question,
                history=history,
                max_history_messages=history_cap,
            )

        usage_tracker = _TurnUsageTracker()

        def _maybe_store_cache(res: ChatResult) -> ChatResult:
            if (
                cache_key is not None
                and res.outcome_status == "ok"
                and res.error_code is None
            ):
                try:
                    self._response_cache.set(
                        cache_key,
                        res,
                        ttl_seconds=cache_ttl,
                        max_entries=cache_cap,
                    )
                except Exception:
                    pass
            return res

        # Step 1: Text-to-SQL generation
        try:
            plan = self._generate_sql_plan(
                client=client,
                settings=cfg,
                user_prompt=base_prompt,
                deadline=deadline,
                user_access=user_access,
                usage_tracker=usage_tracker,
            )
        except RequestDeadlineExceeded:
            raise
        except (AIServiceBusyError, genai_errors.APIError, Exception) as exc:
            transient_result = _transient_chat_result(exc, usage_tracker=usage_tracker)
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
                schema_tables_sent=effective_catalog.table_count,
                **usage_tracker.as_result_kwargs(execution_path="error"),
            )

        candidate_sql = _clean_optional_sql(plan.sql)
        if not plan.can_answer or candidate_sql is None:
            reason = (plan.reason or "").strip()
            return _maybe_store_cache(
                ChatResult(
                    answer=reason
                    or "Hi, I'm Cherry — your BIACONE operational assistant! What would you like me to look up for you today?",
                    sql=None,
                    row_count=0,
                    execution_ms=0,
                    outcome_status="ok",
                    error_code=None,
                    schema_tables_sent=effective_catalog.table_count,
                    **usage_tracker.as_result_kwargs(execution_path="step1_only"),
                )
            )

        repair_used = False

        # Validate SQL before execution
        _check_deadline(deadline)
        try:
            validated_sql = validate_sql(
                candidate_sql,
                default_limit=cfg.MAX_ROWS,
                max_limit=cfg.MAX_LIMIT_CAP,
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
                    schema_tables_sent=effective_catalog.table_count,
                    **usage_tracker.as_result_kwargs(execution_path="blocked"),
                )

            # One repair attempt for structural validation errors (falls back to full RBAC schema if pruned)
            _check_deadline(deadline)
            repair_used = True
            repair_prompt = self._build_repair_prompt(
                base_prompt=_repair_base_prompt(),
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
                    usage_tracker=usage_tracker,
                )
            except RequestDeadlineExceeded:
                raise
            except (AIServiceBusyError, genai_errors.APIError, Exception) as repair_exc:
                transient_result = _transient_chat_result(repair_exc, usage_tracker=usage_tracker)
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
                    schema_tables_sent=effective_catalog.table_count,
                    **usage_tracker.as_result_kwargs(execution_path="blocked"),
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
                    schema_tables_sent=effective_catalog.table_count,
                    **usage_tracker.as_result_kwargs(execution_path="error"),
                )
            try:
                validated_sql = validate_sql(
                    repaired_candidate,
                    default_limit=cfg.MAX_ROWS,
                    max_limit=cfg.MAX_LIMIT_CAP,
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
                    schema_tables_sent=effective_catalog.table_count,
                    **usage_tracker.as_result_kwargs(execution_path="blocked"),
                )

        # Execute read-only SQL (with at most 1 automatic MySQL error repair pass)
        remaining = _check_deadline(deadline)
        db_timeout = (
            min(float(cfg.QUERY_TIMEOUT_SECONDS), max(1.0, remaining))
            if remaining is not None
            else cfg.QUERY_TIMEOUT_SECONDS
        )
        try:
            _, rows, elapsed_ms = execute_readonly_query(
                validated_sql,
                timeout_seconds=db_timeout,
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
                schema_tables_sent=effective_catalog.table_count,
                **usage_tracker.as_result_kwargs(execution_path="error"),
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
                    schema_tables_sent=effective_catalog.table_count,
                    **usage_tracker.as_result_kwargs(execution_path="error"),
                )

            _check_deadline(deadline)
            repair_prompt = self._build_repair_prompt(
                base_prompt=_repair_base_prompt(),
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
                    usage_tracker=usage_tracker,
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
                        schema_tables_sent=effective_catalog.table_count,
                        **usage_tracker.as_result_kwargs(execution_path="error"),
                    )
                repaired_sql = validate_sql(
                    repaired_candidate,
                    default_limit=cfg.MAX_ROWS,
                    max_limit=cfg.MAX_LIMIT_CAP,
                    allowed_tables=allowed_tables,
                    required_unit_id=required_unit_id,
                )
                remaining = _check_deadline(deadline)
                db_timeout_repair = (
                    min(float(cfg.QUERY_TIMEOUT_SECONDS), max(1.0, remaining))
                    if remaining is not None
                    else cfg.QUERY_TIMEOUT_SECONDS
                )
                _, rows, elapsed_ms = execute_readonly_query(
                    repaired_sql,
                    timeout_seconds=db_timeout_repair,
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
                    schema_tables_sent=effective_catalog.table_count,
                    **usage_tracker.as_result_kwargs(execution_path="error"),
                )
            except (SQLValidationError, QueryExecutionError, AIServiceBusyError, genai_errors.APIError, Exception) as exc2:
                transient_result = _transient_chat_result(exc2, usage_tracker=usage_tracker)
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
                    schema_tables_sent=effective_catalog.table_count,
                    **usage_tracker.as_result_kwargs(execution_path="error"),
                )

        # Deterministic Step 2 bypass for empty / single-scalar / compact simple results
        _check_deadline(deadline)
        row_count = len(rows)
        fast_answer = try_format_simple_result(
            question=question,
            sql=validated_sql,
            rows=rows,
            user_access=user_access,
            settings=cfg,
        )
        if fast_answer is not None:
            return _maybe_store_cache(
                ChatResult(
                    answer=fast_answer,
                    sql=validated_sql,
                    row_count=row_count,
                    execution_ms=elapsed_ms,
                    outcome_status="ok",
                    error_code=None,
                    cache_hit=False,
                    schema_tables_sent=effective_catalog.table_count,
                    **usage_tracker.as_result_kwargs(execution_path="step1_only"),
                )
            )

        # Step 2: Answer Synthesis
        try:
            answer = self._synthesize_answer(
                client=client,
                settings=cfg,
                question=question,
                sql=validated_sql,
                rows=rows,
                row_count=row_count,
                history=history,
                deadline=deadline,
                user_access=user_access,
                usage_tracker=usage_tracker,
            )
        except RequestDeadlineExceeded:
            raise
        except (AIServiceBusyError, genai_errors.APIError, Exception) as exc:
            transient_result = _transient_chat_result(exc, usage_tracker=usage_tracker)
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
                schema_tables_sent=effective_catalog.table_count,
                **usage_tracker.as_result_kwargs(execution_path="error"),
            )

        return _maybe_store_cache(
            ChatResult(
                answer=answer,
                sql=validated_sql,
                row_count=row_count,
                execution_ms=elapsed_ms,
                outcome_status="ok",
                error_code=None,
                cache_hit=False,
                schema_tables_sent=effective_catalog.table_count,
                **usage_tracker.as_result_kwargs(execution_path="step1_and_step2"),
            )
        )


ai_service = AIService()
