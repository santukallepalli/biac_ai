"""Capture and scrub a verified golden SQL corpus BEFORE modifying `app/sql_guard.py`.

Reads the 24 `PROMPT_POOL` questions from the Angular assistant widget (read-only)
plus operational questions from `tests/test_api.py`, runs Step 1 SQL generation and
the existing `sql_guard.validate_sql`, scrubs any literal vehicle plates / names,
supplements missing SQL shapes, and writes `tests/fixtures_valid_queries.py`.
"""

from __future__ import annotations

import pprint
import re
import sys
import time
from pathlib import Path

BASE_DIR = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(BASE_DIR))

from app.ai_service import AIService, AIServiceBusyError, AIServiceConfigError  # noqa: E402
from app.config import get_settings  # noqa: E402
from app.db import QueryExecutionError, QueryTimeoutError, execute_readonly_query  # noqa: E402
from app.schema_catalog import schema_catalog_service  # noqa: E402
from app.sql_guard import SQLValidationError, validate_sql  # noqa: E402

ANGULAR_COMPONENT_PATH = (
    BASE_DIR.parent
    / "biacone_tot_March16_26 - driving liceence"
    / "biacone"
    / "src"
    / "app"
    / "ai-assistant"
    / "ai-assistant.component.ts"
)
OUTPUT_FIXTURES_PATH = BASE_DIR / "tests" / "fixtures_valid_queries.py"

LIVE_TEST_QUESTIONS: list[str] = [
    "How many total active units are there in organization_tbl?",
    "Give me the count of active employees grouped by unit_id (top 5 units).",
    "How many visitors are in visitor_tbl grouped by status?",
    "which vehicle entered recently",
    (
        "In contract_agency_tbl, show the count of Pending vendors for Security, Safety, "
        "and Admin-HOD approval stages, and how many firms have final status Approve vs Reject."
    ),
    (
        "How many active registered vehicles in vehiclereg_tbl have valid vs expired "
        "insurance in vehicle_insurance_tbl as of 2026-01-01?"
    ),
    (
        "For vehicle inspections in year 2023 and period H1, how many vehicles fall into "
        "Red, Amber, and Green RAG categories?"
    ),
    (
        "How many active routes exist in route_master_tbl, and what is the row count "
        "grouped by shift_id in revised_routes_tbl?"
    ),
    "explain about the routes",
    "Show recent unregistered visitor vehicles",
    "How many visitors used a Driving License as ID proof?",
    "recently entered cars",
    "AP09CA6830 check this vechile status",
]

SUPPLEMENTAL_QUERIES: list[dict[str, str]] = [
    {
        "source": "supplemental_rag_multi_join",
        "question": "Vehicle 2023 H1 RAG scores across 5 inspection tables",
        "sql": (
            "WITH vehicle_scores AS ("
            "SELECT vr.vehiclereg_id, vr.vehicle_reg_no, o.organization_name, "
            "(SUM(vi.obtained) / SUM(vim.max_marks)) * 100 AS rag_pct "
            "FROM vehicle_inspection_tbl vi "
            "JOIN vehiclereg_tbl vr ON vi.vehiclereg_id = vr.vehiclereg_id "
            "JOIN vehicle_inspection_master_tbl vim ON vi.inspection_master_id = vim.inspection_master_id "
            "JOIN vehicle_parameters_tbl vp ON vim.parameter_parent_id = vp.parameter_parent_id "
            "JOIN vehicle_inspection_parameter_tbl vip ON vim.inspection_parameter_id = vip.inspection_parameter_id "
            "JOIN organization_tbl o ON vr.unit_id = o.organization_id "
            "WHERE vi.not_applicable = 0 AND vi.year = '2023' AND vi.period = 'H1' "
            "GROUP BY vr.vehiclereg_id, vr.vehicle_reg_no, o.organization_name"
            ") "
            "SELECT CASE "
            "WHEN rag_pct <= 40 THEN 'Red' "
            "WHEN rag_pct <= 80 THEN 'Amber' "
            "ELSE 'Green' END AS rag_band, COUNT(*) AS vehicle_count "
            "FROM vehicle_scores GROUP BY rag_band LIMIT 25"
        ),
    },
    {
        "source": "supplemental_union_all_plate",
        "question": "Cross-domain UNION ALL plate lookup with synthetic plate placeholder",
        "sql": (
            "SELECT 'Registered Fleet' AS source_type, vr.vehicle_reg_no AS plate_no, "
            "o.organization_name AS unit_name, vo.driver_name AS associated_person, "
            "vr.effective_date AS event_date "
            "FROM vehiclereg_tbl vr "
            "LEFT JOIN organization_tbl o ON vr.unit_id = o.organization_id "
            "LEFT JOIN vehicle_others_tbl vo ON vr.vehiclereg_id = vo.registration_id "
            "WHERE UPPER(REPLACE(vr.vehicle_reg_no, ' ', '')) = 'AP00XX0000' "
            "UNION ALL "
            "SELECT 'Visitor Gate Pass' AS source_type, vd.vech_no AS plate_no, "
            "o.organization_name AS unit_name, vt.visitor_full_name AS associated_person, "
            "COALESCE(vs.start_date, vt.create_date) AS event_date "
            "FROM visiting_details vd "
            "JOIN visitor_tbl vt ON vd.visitor_id = vt.visitor_id "
            "LEFT JOIN visiting_schedule_tbl vs ON vd.visiting_details_id = vs.visiting_details_id "
            "LEFT JOIN organization_tbl o ON vd.visting_company_id = o.organization_id "
            "WHERE UPPER(REPLACE(vd.vech_no, ' ', '')) = 'AP00XX0000' "
            "ORDER BY event_date DESC LIMIT 50"
        ),
    },
    {
        "source": "supplemental_str_to_date_bus_shift",
        "question": "STR_TO_DATE morning shift bus entries by unit",
        "sql": (
            "SELECT o.organization_name, COUNT(*) AS entry_count "
            "FROM route_trans_tbl rt "
            "JOIN route_master_tbl rm ON rt.route_id = rm.route_id "
            "JOIN organization_tbl o ON rm.unid_id = o.organization_id "
            "WHERE rt.id_reader = 1 "
            "AND STR_TO_DATE(rt.trans_datetime, '%d-%m-%Y %H:%i:%s') >= '2025-01-01 00:00:00' "
            "AND STR_TO_DATE(rt.trans_datetime, '%d-%m-%Y %H:%i:%s') < '2025-02-01 00:00:00' "
            "AND TIME(STR_TO_DATE(rt.trans_datetime, '%d-%m-%Y %H:%i:%s')) BETWEEN '05:00:00' AND '11:00:00' "
            "GROUP BY o.organization_name LIMIT 25"
        ),
    },
    {
        "source": "supplemental_cte_count_star",
        "question": "CTE + COUNT(*) scalar query without trailing LIMIT",
        "sql": (
            "WITH active_vendors AS ("
            "SELECT contractor_id FROM contract_agency_tbl WHERE status = 'Approve'"
            ") "
            "SELECT COUNT(*) AS approved_vendor_count FROM active_vendors"
        ),
    },
    {
        "source": "supplemental_group_concat",
        "question": "GROUP_CONCAT with SEPARATOR",
        "sql": (
            "SELECT vtm.vendor_type, GROUP_CONCAT(DISTINCT ca.firmname ORDER BY ca.firmname SEPARATOR ', ') AS agencies "
            "FROM contract_agency_tbl ca "
            "JOIN vendor_type_master_tbl vtm ON ca.vendor_typemaster_id = vtm.vendor_typemaster_id "
            "WHERE ca.status = 'Approve' "
            "GROUP BY vtm.vendor_type LIMIT 10"
        ),
    },
    {
        "source": "supplemental_cast_as_char",
        "question": "CAST AS CHAR vehicle type join",
        "sql": (
            "SELECT COALESCE(vtm.vehicle_type, vr.vehicle_type) AS resolved_type, COUNT(*) AS total_vehicles "
            "FROM vehiclereg_tbl vr "
            "LEFT JOIN vehicle_type_master_tbl vtm "
            "ON (CAST(vtm.vehicle_type_id AS CHAR) = vr.vehicle_type OR LOWER(vtm.vehicle_type) = LOWER(vr.vehicle_type)) "
            "WHERE vr.is_active = 1 "
            "GROUP BY resolved_type LIMIT 25"
        ),
    },
    {
        "source": "supplemental_regexp_insurance",
        "question": "REGEXP date guard on vehicle insurance",
        "sql": (
            "SELECT vr.vehicle_reg_no, vi.insurance_valid_upto "
            "FROM vehicle_insurance_tbl vi "
            "JOIN vehiclereg_tbl vr ON vi.vehiclereg_id = vr.vehiclereg_id "
            "WHERE vi.insurance_valid_upto REGEXP '^[0-9]{4}-[0-9]{2}-[0-9]{2}$' "
            "AND vi.insurance_valid_upto < '2026-01-01' "
            "ORDER BY vi.vehicle_insurance_id DESC LIMIT 20"
        ),
    },
    {
        "source": "supplemental_limit_comma_offset",
        "question": "Comma-style LIMIT offset, count",
        "sql": (
            "SELECT organization_id, org_code, organization_name "
            "FROM organization_tbl WHERE org_status = '1' "
            "ORDER BY organization_id LIMIT 2, 10"
        ),
    },
    {
        "source": "supplemental_subquery_preslice",
        "question": "Pre-sliced visitor_gate_transaction_tbl derived table join",
        "sql": (
            "SELECT vgt.visitor_gate_transaction_id, vgt.date, vgt.gate_status, vd.vech_no, vt.visitor_full_name "
            "FROM ("
            "SELECT visitor_gate_transaction_id, visiting_schedule_id, date, gate_status "
            "FROM visitor_gate_transaction_tbl "
            "WHERE gate_status = 'IN' "
            "ORDER BY visitor_gate_transaction_id DESC LIMIT 200"
            ") vgt "
            "JOIN visiting_schedule_tbl vs ON vgt.visiting_schedule_id = vs.visiting_schedule_id "
            "JOIN visiting_details vd ON vs.visiting_details_id = vd.visiting_details_id "
            "JOIN visitor_tbl vt ON vd.visitor_id = vt.visitor_id "
            "WHERE vd.vech_no IS NOT NULL AND vd.vech_no != '' AND vd.vech_no != 'None' "
            "ORDER BY vgt.visitor_gate_transaction_id DESC LIMIT 10"
        ),
    },
]

_PLATE_LITERAL_RE = re.compile(
    r"'([%]?[A-Za-z]{2}[\s-]*\d{1,2}[\s-]*[A-Za-z]{1,3}[\s-]*\d{1,4}[%]?)'"
)
_PLATE_RAW_RE = re.compile(r"\b[A-Za-z]{2}[\s-]?\d{1,2}[\s-]?[A-Za-z]{1,3}[\s-]?\d{1,4}\b")
_PROMPT_POOL_RE = re.compile(r"prompt:\s*'([^']+)'")


def load_prompt_pool_questions() -> list[str]:
    """Read the 24 `PROMPT_POOL` strings strictly read-only from the Angular component."""
    if not ANGULAR_COMPONENT_PATH.exists():
        raise FileNotFoundError(f"Angular component not found at {ANGULAR_COMPONENT_PATH}")
    text = ANGULAR_COMPONENT_PATH.read_text(encoding="utf-8")
    questions = _PROMPT_POOL_RE.findall(text)
    if len(questions) != 24:
        raise ValueError(f"Expected 24 PROMPT_POOL prompts, extracted {len(questions)}")
    return questions


def scrub_sql_literals(sql: str) -> str:
    """Replace any concrete vehicle plate literals with synthetic placeholder AP00XX0000."""
    def _replace_plate(match: re.Match[str]) -> str:
        inner = match.group(1)
        prefix = "%" if inner.startswith("%") else ""
        suffix = "%" if inner.endswith("%") else ""
        return f"'{prefix}AP00XX0000{suffix}'"

    scrubbed = _PLATE_LITERAL_RE.sub(_replace_plate, sql)
    # Collapse whitespace cleanly
    return " ".join(scrubbed.split())


def scrub_question_text(question: str) -> str:
    """Replace any concrete plate tokens in question text with synthetic AP00XX0000."""
    return " ".join(_PLATE_RAW_RE.sub("AP00XX0000", question).split())


def main() -> int:
    settings = get_settings()
    api_key = (settings.GEMINI_API_KEY or "").strip()
    if not api_key or api_key == "your_gemini_api_key_here":
        print("ERROR: GEMINI_API_KEY is not configured; cannot capture live corpus.", file=sys.stderr)
        return 1

    prompt_questions = load_prompt_pool_questions()
    all_questions = prompt_questions + [q for q in LIVE_TEST_QUESTIONS if q not in prompt_questions]

    service = AIService()
    client = service._get_client(settings)
    catalog = schema_catalog_service.get_catalog(force_refresh=True, settings=settings)
    schema_prompt = catalog.render_prompt()

    live_entries: list[dict[str, str]] = []
    seen_norm_sql: set[str] = set()
    failures: list[str] = []

    print(f"Capturing golden SQL corpus from {len(all_questions)} operational questions...")
    for idx, question in enumerate(all_questions, start=1):
        prompt = service._build_step1_prompt(
            schema_prompt=schema_prompt,
            question=question,
            history=None,
        )
        plan = None
        for attempt in range(3):
            try:
                plan = service._generate_sql_plan(
                    client=client,
                    settings=settings,
                    user_prompt=prompt,
                )
                break
            except AIServiceBusyError:
                wait_s = 15 if attempt == 0 else 30
                print(f"  [{idx}/{len(all_questions)}] Capacity limit hit; sleeping {wait_s}s...")
                time.sleep(wait_s)
            except Exception as exc:
                failures.append(f"Q{idx} ({question}): Step 1 failed: {exc}")
                break

        if plan is None or not plan.can_answer or not plan.sql:
            failures.append(f"Q{idx} ({question}): No SQL produced")
            continue

        try:
            validated_sql = validate_sql(
                plan.sql,
                default_limit=settings.MAX_ROWS,
                max_limit=settings.MAX_LIMIT_CAP,
            )
            # Confirm current DB executes it cleanly (with one repair pass if needed)
            try:
                execute_readonly_query(validated_sql, settings=settings)
            except QueryExecutionError as db_exc:
                repair_prompt = service._build_repair_prompt(
                    base_prompt=prompt,
                    failed_sql=validated_sql,
                    error_msg=db_exc.orig_error or db_exc.message,
                )
                repair_plan = service._generate_sql_plan(
                    client=client,
                    settings=settings,
                    user_prompt=repair_prompt,
                )
                if not repair_plan.can_answer or not repair_plan.sql:
                    raise db_exc
                validated_sql = validate_sql(
                    repair_plan.sql,
                    default_limit=settings.MAX_ROWS,
                    max_limit=settings.MAX_LIMIT_CAP,
                )
                execute_readonly_query(validated_sql, settings=settings)
        except (SQLValidationError, QueryTimeoutError, QueryExecutionError) as exc:
            failures.append(f"Q{idx} ({question}): validation/execution error: {exc}")
            continue

        scrubbed_sql = scrub_sql_literals(validated_sql)
        norm_key = scrubbed_sql.lower()
        if norm_key not in seen_norm_sql:
            seen_norm_sql.add(norm_key)
            live_entries.append(
                {
                    "source": "live_captured",
                    "question": scrub_question_text(question),
                    "sql": scrubbed_sql,
                }
            )
        print(f"  [{idx}/{len(all_questions)}] OK ({len(live_entries)} unique captured)")
        # Mild pacing to respect free-tier Gemini RPM
        if idx < len(all_questions):
            time.sleep(1.5)

    supplemental_entries: list[dict[str, str]] = []
    for item in SUPPLEMENTAL_QUERIES:
        validated_supp = validate_sql(
            item["sql"],
            default_limit=settings.MAX_ROWS,
            max_limit=settings.MAX_LIMIT_CAP,
        )
        scrubbed_supp = scrub_sql_literals(validated_supp)
        norm_key = scrubbed_supp.lower()
        if norm_key not in seen_norm_sql:
            seen_norm_sql.add(norm_key)
            supplemental_entries.append(
                {
                    "source": item["source"],
                    "question": item["question"],
                    "sql": scrubbed_supp,
                }
            )

    all_entries = live_entries + supplemental_entries
    content = (
        '"""Golden valid BIACONE SQL query corpus captured before Run A `sql_guard` rewrite.\n\n'
        f"Live-captured queries: {len(live_entries)}\n"
        f"Supplemental query shapes: {len(supplemental_entries)}\n"
        f"Total deduplicated queries: {len(all_entries)}\n"
        'All concrete plates/identifiers have been scrubbed to synthetic placeholders."""\n\n'
        f"LIVE_CAPTURED_COUNT = {len(live_entries)}\n"
        f"SUPPLEMENTAL_COUNT = {len(supplemental_entries)}\n\n"
        f"VALID_QUERY_CORPUS: list[dict[str, str]] = {pprint.pformat(all_entries, width=100, sort_dicts=False)}\n"
    )
    OUTPUT_FIXTURES_PATH.write_text(content, encoding="utf-8")

    print(
        f"\nWrote {OUTPUT_FIXTURES_PATH}: "
        f"live_captured={len(live_entries)}, supplemental={len(supplemental_entries)}, total={len(all_entries)}"
    )
    if failures:
        print(f"Warnings/skipped ({len(failures)}):")
        for msg in failures:
            print(f"  - {msg}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
