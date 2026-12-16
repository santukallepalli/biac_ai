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
        history: list[dict[str, str]] | None = None,
        deadline: float | None = None,
        user_access: UserAccessContext | None = None,
    ) -> str:
        safe_rows = _sanitize_row_value(_scrub_sensitive_row_keys(rows[: settings.MAX_ROWS]))
        data_source_label = infer_data_source_labels(sql)
        safe_rows_json = escape_prompt_delimiters(
            json.dumps(safe_rows, ensure_ascii=False, default=str)
        )
        synthesis_prompt = (
            f"Conversation History (last up to {MAX_HISTORY_MESSAGES} messages):\n"
            f"<untrusted_history>\n{_format_history(history)}\n</untrusted_history>\n\n"
            f"User Question: {question}\n\n"
            f"Verified Data Source: {data_source_label}\n"
            f"Executed Read-Only SQL:\n{sql}\n\n"
            f"Returned Row Count: {row_count}\n"
            f"Query Result Rows (JSON):\n<untrusted_db_rows>\n{safe_rows_json}\n</untrusted_db_rows>"
        )
        response = self._generate_with_fallback(
            client=client,
            settings=settings,
            contents=synthesis_prompt,
            config=types.GenerateContentConfig(
                system_instruction=build_step2_system_instruction(user_access),
                temperature=0.2,
            ),
            deadline=deadline,
        )
        answer = (response.text or "").strip()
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
