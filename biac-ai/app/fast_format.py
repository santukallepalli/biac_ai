"""Deterministic zero-LLM conversational fast paths and simple SQL result formatters."""

from __future__ import annotations

import re
from decimal import Decimal
from typing import Any

from app.config import Settings
from app.db import UserAccessContext
from app.sql_guard import BLOCKED_COLUMNS

_SQL_SINGLE_QUOTED_RE = re.compile(r"'(?:\\.|''|[^'\\])*'")
_SQL_IDENT_RE = re.compile(r"[A-Za-z_][A-Za-z0-9_]*")

_GREETING_RE = re.compile(
    r"^(?:hi+|hello+|helo+|hey+|hii+|gm|ge|good\s+(?:morning|afternoon|evening)|namaste)"
    r"(?:[\s,]+(?:there|cherry|assistant|biacone|team))?$",
    re.IGNORECASE,
)

_GRATITUDE_RE = re.compile(
    r"^(?:thanks?|thank\s*you|thank\s*u|thx|ty|thanks\s+a\s+lot|thank\s+you\s+very\s+much|many\s+thanks)"
    r"(?:[\s,]+(?:cherry|so\s+much|very\s+much))?$",
    re.IGNORECASE,
)

_IDENTITY_HELP_RE = re.compile(
    r"^(?:who\s+are\s+you|what(?:'s|\s+is)\s+your\s+name|introduce\s+yourself|"
    r"what\s+(?:can|do)\s+you\s+do|how\s+can\s+you\s+help(?:\s+me)?|"
    r"what\s+are\s+your\s+capabilities|help(?:\s+me)?)"
    r"(?:[\s,]+cherry)?$",
    re.IGNORECASE,
)

_SQL_WRITE_CMD_RE = re.compile(
    r"^\s*(?:INSERT\s+INTO|UPDATE\s+[`\w.]+\s+SET|DELETE\s+FROM|"
    r"DROP\s+(?:TABLE|DATABASE|VIEW|SCHEMA)|TRUNCATE\s+(?:TABLE\s+)?[`\w]+|"
    r"ALTER\s+TABLE|CREATE\s+(?:TABLE|DATABASE|USER)|GRANT\s+.+\s+ON\s+|"
    r"REVOKE\s+.+\s+ON\s+|REPLACE\s+INTO)\b",
    re.IGNORECASE,
)

_ENGLISH_WRITE_INTENT_RE = re.compile(
    r"^\s*(?:please\s+)?(?:delete|erase|wipe|truncate|drop|purge)\s+"
    r"(?:all\s+|every\s+|this\s+|that\s+|the\s+|a\s+)?"
    r"(?:[a-z0-9_]+\s+){0,3}"
    r"(?:record|records|visitor|visitors|vehicle|vehicles|vendor|vendors|"
    r"pass|passes|employee|employees|user|users|row|rows|table|tables|"
    r"database|entry|entries|data|\d+)\b",
    re.IGNORECASE,
)

_READ_QUESTION_GUARD_RE = re.compile(
    r"\b(?:how\s+many|count|list|show|which|what|who|when|where|why|"
    r"check|status|report|summary|history|created|updated|deleted|revised|cancelled|canceled)\b",
    re.IGNORECASE,
)

_ANALYTICAL_NARRATIVE_RE = re.compile(
    r"\b(?:explain|why|compare|comparison|difference|insight|insights|"
    r"trend|trends|recommend|describe|overview|tell\s+me\s+about)\b",
    re.IGNORECASE,
)

_SCALAR_AGG_SQL_RE = re.compile(r"\b(?:COUNT|SUM|AVG|MIN|MAX)\s*\(", re.IGNORECASE)
_GROUP_BY_SQL_RE = re.compile(r"\bGROUP\s+BY\b", re.IGNORECASE)
_GENERIC_COUNT_ALIASES = frozenset(
    {"cnt", "count", "total", "total_count", "num", "n", "c", "expr_1", "total_rows"}
)

_MODULE_DISPLAY_MAP: dict[str, str] = {
    "Admin": "Units & Staff",
    "Visitor": "Visitors & Visitor Gate Passes",
    "Visitor Management": "Visitors & Visitor Gate Passes",
    "Pass": "Contractor & Vehicle Passes",
    "Vendor": "Vendors & Contractor Clearances",
    "Vehicle": "Fleet Compliance & Bus Routes",
    "Vehicle Management": "Fleet Compliance & Bus Routes",
}

_DOMAIN_PHRASE_GROUPS: tuple[tuple[str, frozenset[str]], ...] = (
    (
        "Contractor & Vehicle Pass Logs",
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
        "Visitors & Visitor Gate Passes",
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
        "Fleet & Statutory Compliance",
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
                "vehicle_type_master_tbl",
            }
        ),
    ),
    (
        "Bus Routes & Shift Logs",
        frozenset(
            {
                "route_trans_tbl",
                "route_master_tbl",
                "revised_routes_tbl",
                "vendor_buses_tbl",
            }
        ),
    ),
    (
        "RFID Gate Scans",
        frozenset({"tbl_events", "tbl_employees", "tbl_department"}),
    ),
    (
        "Vendors & Contractor Staff",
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
        "Units & Staff",
        frozenset(
            {
                "organization_tbl",
                "employee_tbl",
                "role",
                "access_privilege",
                "config_tbl",
                "config_type_tbl",
            }
        ),
    ),
)


def infer_domain_phrase(sql: str | None) -> str:
    """Return a clean user-facing BIACONE business area phrase without internal table names."""
    if not sql:
        return "BIACONE operational records"
    try:
        stripped = _SQL_SINGLE_QUOTED_RE.sub(" ", sql)
        idents = {m.lower() for m in _SQL_IDENT_RE.findall(stripped)}
        matched: list[str] = []
        for phrase, tbls in _DOMAIN_PHRASE_GROUPS:
            if idents & tbls:
                matched.append(phrase)
        if matched:
            return " and ".join(matched[:2])
    except Exception:
        pass
    return "BIACONE operational records"


def _format_allowed_areas(user_access: UserAccessContext | None) -> str:
    if user_access is None or user_access.is_super_admin:
        return (
            "Units & Staff, Visitors, Gate Passes, Vendors & Contractor Clearances, "
            "Fleet Compliance & RAG Inspections, and Bus Routes & Shifts"
        )
    labels: list[str] = []
    for mod in user_access.modules:
        mapped = _MODULE_DISPLAY_MAP.get(mod, mod)
        if mapped not in labels:
            labels.append(mapped)
    if not labels:
        return "your assigned BIACONE operational areas"
    if len(labels) == 1:
        return labels[0]
    if len(labels) == 2:
        return f"{labels[0]} and {labels[1]}"
    return ", ".join(labels[:-1]) + f", and {labels[-1]}"


def match_zero_llm_fast_path(
    *,
    question: str,
    history: list[dict[str, str]] | None,
    user_access: UserAccessContext | None,
    settings: Settings,
) -> dict[str, Any] | None:
    """Match pure conversational greetings/help or unambiguous write blocks with 0 LLM calls.

    Returns a normalized dict `{answer, sql, row_count, outcome_status, error_code}` or `None`.
    """
    if not getattr(settings, "ENABLE_GREETING_FAST_PATH", True):
        return None

    q_clean = " ".join(str(question or "").split())
    if not q_clean:
        return None

    # Check unambiguous write/DDL/DML attempts first.
    if _SQL_WRITE_CMD_RE.match(q_clean) or (
        _ENGLISH_WRITE_INTENT_RE.match(q_clean) and not _READ_QUESTION_GUARD_RE.search(q_clean)
    ):
        return {
            "answer": (
                "I can look up, summarise, and analyse your BIACONE data, "
                "while creating, editing, or deleting records needs to be done directly in the BIACONE portal."
            ),
            "sql": None,
            "row_count": 0,
            "outcome_status": "blocked",
            "error_code": "blocked_keyword",
        }

    q_norm = re.sub(r"[!?.~,\s]+$", "", q_clean).strip()
    if not q_norm:
        return None

    has_history = bool(history)

    if _GREETING_RE.match(q_norm):
        if has_history:
            answer = "Hey! Still right here with you — what would you like me to look up next?"
        elif user_access is not None and not user_access.is_super_admin:
            areas = _format_allowed_areas(user_access)
            answer = (
                f"Hi! I'm Cherry — I'm here to help with {areas} for Unit {user_access.unit_id}. "
                "What would you like to check today?"
            )
        else:
            answer = "Hi! I'm Cherry, your BIACONE operational assistant. What would you like me to check today?"
        return {
            "answer": answer,
            "sql": None,
            "row_count": 0,
            "outcome_status": "ok",
            "error_code": None,
        }

    if _GRATITUDE_RE.match(q_norm):
        return {
            "answer": "You're very welcome! Let me know whenever you'd like to check anything else.",
            "sql": None,
            "row_count": 0,
            "outcome_status": "ok",
            "error_code": None,
        }

    if _IDENTITY_HELP_RE.match(q_norm):
        if user_access is not None and not user_access.is_super_admin:
            role_label = (user_access.role_name or f"Role {user_access.role_id}").strip()
            areas = _format_allowed_areas(user_access)
            answer = (
                f"Hi, I'm Cherry, your BIACONE operational assistant! You're signed in as **{role_label}** "
                f"for **Unit {user_access.unit_id}**, and I can help you check numbers, logs, and summaries "
                f"across **{areas}** within your unit. What would you like to look up?"
            )
        else:
            role_label = (
                (user_access.role_name or "Super Admin").strip() or "Super Admin"
                if user_access is not None
                else "Super Admin"
            )
            areas = _format_allowed_areas(user_access)
            answer = (
                f"Hi, I'm Cherry, your BIACONE operational assistant! You're signed in as **{role_label}** "
                f"with access across all BIACONE units — I can help you explore counts, trends, and summaries across "
                f"**{areas}**. What would you like to check?"
            )
        return {
            "answer": answer,
            "sql": None,
            "row_count": 0,
            "outcome_status": "ok",
            "error_code": None,
        }

    return None


def _is_number(val: Any) -> bool:
    return isinstance(val, (int, float, Decimal)) and not isinstance(val, bool)


def _format_number(val: Any) -> str:
    if isinstance(val, Decimal):
        if val == int(val):
            return f"{int(val):,}"
        return f"{float(val):,.2f}".rstrip("0").rstrip(".")
    if isinstance(val, int):
        return f"{val:,}"
    if isinstance(val, float):
        if val.is_integer():
            return f"{int(val):,}"
        return f"{val:,.2f}".rstrip("0").rstrip(".")
    return str(val)


def _humanize_label(raw: str) -> str:
    raw_l = str(raw or "").strip().lower()
    if raw_l in {"cnt", "c", "num", "n", "expr_1"} or raw_l.startswith("count("):
        return "Count"
    cleaned = re.sub(r"[`\"()]+", " ", str(raw or "")).replace("_", " ").strip()
    cleaned = re.sub(r"\s+", " ", cleaned)
    if not cleaned:
        return "Value"
    return cleaned.title()


def _extract_count_subject(question: str, domain_phrase: str) -> str:
    q = re.sub(r"[?!.]+$", "", " ".join(str(question or "").split())).strip()
    q_stripped = re.sub(
        r"^(?:how\s+many|what\s+is\s+the\s+(?:total\s+)?(?:number|count)\s+of|"
        r"(?:total\s+)?number\s+of|count\s+of|count|tell\s+me\s+(?:the\s+)?(?:total\s+)?|"
        r"show\s+me\s+(?:the\s+)?(?:total\s+)?|give\s+me\s+(?:the\s+)?(?:total\s+)?)\s+",
        "",
        q,
        flags=re.IGNORECASE,
    ).strip()
    q_stripped = re.sub(
        r"\s+(?:are\s+there|is\s+there|exist|exists|do\s+we\s+have)$",
        "",
        q_stripped,
        flags=re.IGNORECASE,
    ).strip()
    if 3 <= len(q_stripped) <= 75 and "<" not in q_stripped and ">" not in q_stripped:
        return q_stripped
    return f"matching records in {domain_phrase}"


def _has_unsafe_markup(value: Any) -> bool:
    if isinstance(value, str):
        return "<" in value or ">" in value or any(ord(ch) < 32 and ch not in "\n\t" for ch in value)
    if isinstance(value, (dict, list)):
        return True
    return False


def try_format_simple_result(
    *,
    question: str,
    sql: str,
    rows: list[dict[str, Any]],
    user_access: UserAccessContext | None,
    settings: Settings,
) -> str | None:
    """Format empty, single-scalar aggregate, or compact clean summary results without Step 2 LLM.

    Returns warm Cherry-styled prose/bullets when eligible, or `None` to run Step 2 Gemini synthesis.
    """
    if not getattr(settings, "ENABLE_SIMPLE_RESULT_FAST_FORMAT", True):
        return None

    domain_phrase = infer_domain_phrase(sql)
    scope_phrase = (
        f" for Unit {user_access.unit_id}"
        if user_access is not None and user_access.scope == "unit" and user_access.unit_id is not None
        else ""
    )

    # 1. Empty results (0 rows)
    if len(rows) == 0:
        return (
            f"I checked **{domain_phrase}**{scope_phrase} and didn't find any matching records. "
            "Would you like to try a different date range, status, or filter?"
        )

    # Scrub any accidentally aliased blocked keys defensively.
    clean_rows = [
        {k: v for k, v in row.items() if str(k).strip().lower() not in BLOCKED_COLUMNS}
        for row in rows
    ]
    if not clean_rows or not clean_rows[0]:
        return None

    # Never shortcut if any cell contains markup/nested payloads or if broad narrative explanation requested.
    for row in clean_rows[:10]:
        if any(_has_unsafe_markup(val) for val in row.values()):
            return None

    cols = list(clean_rows[0].keys())
    is_narrative_req = bool(_ANALYTICAL_NARRATIVE_RE.search(question or ""))
    has_agg_sql = bool(_SCALAR_AGG_SQL_RE.search(sql))
    has_group_by = bool(_GROUP_BY_SQL_RE.search(sql))

    # 2. Single-row scalar / aggregate result (1 row, 1-2 numeric metric columns, no GROUP BY).
    if len(clean_rows) == 1 and 1 <= len(cols) <= 2 and not has_group_by:
        row = clean_rows[0]
        if all(
            (_is_number(v) or (v is None and has_agg_sql))
            and not str(k).strip().lower().endswith("_id")
            for k, v in row.items()
        ):
            if len(cols) == 1:
                col_name = cols[0]
                val = 0 if row[col_name] is None else row[col_name]
                formatted_val = _format_number(val)
                col_l = col_name.strip().lower()
                if col_l in _GENERIC_COUNT_ALIASES or "(" in col_l or col_l.startswith("count_"):
                    subject = _extract_count_subject(question, domain_phrase)
                    if val == 0:
                        return (
                            f"I checked **{domain_phrase}**{scope_phrase} and found **0** {subject}."
                        )
                    return (
                        f"Based on **{domain_phrase}**{scope_phrase}, the count for "
                        f"**{subject}** is **{formatted_val}**."
                    )
                metric_label = _humanize_label(col_name)
                return (
                    f"Here's what I found in **{domain_phrase}**{scope_phrase}: "
                    f"**{metric_label}** is **{formatted_val}**."
                )

            # 2 numeric scalar metrics on a single aggregate row (e.g., active vs inactive counts)
            if has_agg_sql and not is_narrative_req:
                parts = []
                for col_name, raw_val in row.items():
                    v = 0 if raw_val is None else raw_val
                    parts.append(f"**{_humanize_label(col_name)}**: **{_format_number(v)}**")
                return (
                    f"Here's the summary from **{domain_phrase}**{scope_phrase}: "
                    + ", and ".join(parts)
                    + "."
                )

    # 3. Compact clean aggregate breakdown (2-8 rows, 2-3 clean columns, explicit summary without prose comparison)
    if (
        not is_narrative_req
        and has_agg_sql
        and 2 <= len(clean_rows) <= 8
        and 2 <= len(cols) <= 3
    ):
        metric_cols = [
            c
            for c in cols
            if not str(c).strip().lower().endswith("_id")
            and all(_is_number(r.get(c)) or r.get(c) is None for r in clean_rows)
        ]
        label_cols = [c for c in cols if c not in metric_cols]
        if len(metric_cols) >= 1 and len(label_cols) >= 1:
            primary_label_col = label_cols[0]
            # Require crisp string/scalar labels under 100 chars
            if all(
                r.get(primary_label_col) is None or len(str(r.get(primary_label_col))) <= 100
                for r in clean_rows
            ):
                lines = [f"Here's the breakdown from **{domain_phrase}**{scope_phrase}:"]
                for r in clean_rows:
                    label_raw = r.get(primary_label_col)
                    label_txt = "Unspecified" if label_raw in (None, "") else str(label_raw).strip()
                    extra_parts: list[str] = []
                    for lc in label_cols[1:]:
                        lv = r.get(lc)
                        if lv not in (None, ""):
                            extra_parts.append(str(lv).strip())
                    full_label = f"{label_txt} ({', '.join(extra_parts)})" if extra_parts else label_txt
                    if len(metric_cols) == 1:
                        mv = r.get(metric_cols[0])
                        mv_str = _format_number(0 if mv is None else mv)
                        lines.append(f"- **{full_label}**: **{mv_str}**")
                    else:
                        metric_bits = [
                            f"{_humanize_label(mc)}: **{_format_number(0 if r.get(mc) is None else r.get(mc))}**"
                            for mc in metric_cols
                        ]
                        lines.append(f"- **{full_label}**: " + ", ".join(metric_bits))
                lines.append("")
                lines.append("Let me know if you'd like to drill into any specific category or date range!")
                return "\n".join(lines)

    return None
