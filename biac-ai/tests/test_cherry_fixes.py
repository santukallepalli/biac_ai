"""Offline unit tests for Cherry 4a977f3 accuracy, timeout, consistency, and ID-protection fixes."""

from __future__ import annotations

import importlib.util
import json
import re
from datetime import datetime, timezone
from types import SimpleNamespace

import pytest
from fastapi.testclient import TestClient

import app.main as main_module
from app.ai_service import (
    AIService,
    _build_visitor_companion_count_sql,
    _has_conflicting_date_scopes,
    _scrub_sensitive_row_keys,
    _should_run_visitor_companion_count,
)
from app.audit import AuditLogger
from app.config import Settings
from app.db import (
    COMMON_LOOKUP_TABLES,
    MODULE_TABLES_MAP,
    QueryExecutionError,
    QueryTimeoutError,
    UserAccessContext,
)
from app.prompts import ANSWER_SYNTHESIS_SYSTEM_INSTRUCTION, SQL_GENERATOR_SYSTEM_INSTRUCTION
from app.schema_catalog import DOMAIN_HINTS, schema_catalog_service
from app.sql_guard import build_overfetch_probe_sql, validate_sql


def _offline_settings(**overrides) -> Settings:
    defaults = dict(
        GEMINI_API_KEY="mock-key",
        GEMINI_MODEL="gemini-2.5-flash",
        GEMINI_FALLBACK_MODEL="gemini-3.5-flash",
        REQUIRE_REVIEWED_SCHEMA=False,
        EXPOSE_SQL_IN_RESPONSE=True,
        ALLOWED_ORIGINS="http://localhost:4200",
        TRUSTED_PROXIES="127.0.0.1,::1,testclient",
        RBAC_ENABLED=False,
        JWT_AUTH_ENABLED=False,
    )
    defaults.update(overrides)
    return Settings(_env_file=None, **defaults)


def _visitor_row(idx: int) -> dict[str, object]:
    return {
        "visitor_gate_transaction_id": 910000 + idx,
        "visitor_full_name": f"Visitor {idx}",
        "company_name": "Partner Co",
        "coming_from": "Visakhapatnam",
        "unit_name": "Brandix Apparel India 1",
        "visiting_purpose": "Business Meeting",
        "vech_no": "",
        "type_of_vech": "",
        "gate_status": "IN",
        "visit_date": "2026-12-17",
        "gate_checkin_and_checkout": "2026-12-17 09:15:00",
    }


def test_build_overfetch_probe_sql_variants_and_fallbacks():
    # 1. Standard SELECT with LIMIT 50 bumps only top-level LIMIT to 51
    base_sql = (
        "SELECT visitor_gate_transaction_id, date FROM visitor_gate_transaction_tbl "
        "ORDER BY visitor_gate_transaction_id DESC LIMIT 50"
    )
    probe, cap, grouped = build_overfetch_probe_sql(base_sql, 50)
    assert cap == 50
    assert grouped is False
    assert "LIMIT 51" in probe
    assert "ORDER BY visitor_gate_transaction_id DESC" in probe

    # 2. Inner subquery LIMIT stays intact; only outer LIMIT bumps
    nested_sql = (
        "SELECT vgt.visitor_gate_transaction_id, vt.visitor_full_name "
        "FROM (SELECT visitor_gate_transaction_id, visiting_schedule_id, visitor_id "
        "FROM visitor_gate_transaction_tbl ORDER BY visitor_gate_transaction_id DESC LIMIT 2000) AS vgt "
        "JOIN visiting_schedule_tbl AS vs ON vgt.visiting_schedule_id = vs.visiting_schedule_id "
        "JOIN visiting_details AS vd ON vs.visiting_details_id = vd.visiting_details_id "
        "JOIN visitor_tbl AS vt ON vd.visitor_id = vt.visitor_id "
        "ORDER BY vgt.visitor_gate_transaction_id DESC LIMIT 50"
    )
    probe_nested, cap_nested, grp_nested = build_overfetch_probe_sql(nested_sql, 50)
    assert cap_nested == 50
    assert grp_nested is False
    assert "LIMIT 2000" in probe_nested
    assert probe_nested.rstrip().endswith("LIMIT 51")

    # 3. GROUP BY detects has_group_by=True and bumps LIMIT 25 -> 26
    grp_sql = (
        "SELECT o.organization_name, COUNT(*) AS cnt "
        "FROM organization_tbl AS o GROUP BY o.organization_name LIMIT 25"
    )
    probe_grp, cap_grp, is_grp = build_overfetch_probe_sql(grp_sql, 50)
    assert cap_grp == 25
    assert is_grp is True
    assert "LIMIT 26" in probe_grp

    # 4. CTE and UNION ALL bump outer LIMIT cleanly
    cte_sql = (
        "WITH recent_v AS (SELECT visitor_id, visitor_full_name FROM visitor_tbl LIMIT 2000) "
        "SELECT visitor_id, visitor_full_name FROM recent_v LIMIT 50"
    )
    probe_cte, cap_cte, grp_cte = build_overfetch_probe_sql(cte_sql, 50)
    assert cap_cte == 50 and grp_cte is False
    assert "LIMIT 2000" in probe_cte and probe_cte.rstrip().endswith("LIMIT 51")

    union_sql = (
        "SELECT visitor_id AS id FROM visitor_tbl "
        "UNION ALL "
        "SELECT visiting_details_id AS id FROM visiting_details "
        "ORDER BY id DESC LIMIT 50"
    )
    probe_union, cap_union, grp_union = build_overfetch_probe_sql(union_sql, 50)
    assert cap_union == 50 and grp_union is False
    assert probe_union.rstrip().endswith("LIMIT 51")

    # 5. Respects max_fetch_cap < query LIMIT
    probe_capped, cap_capped, _ = build_overfetch_probe_sql(
        "SELECT visitor_id FROM visitor_tbl LIMIT 80", 50
    )
    assert cap_capped == 50
    assert probe_capped.rstrip().endswith("LIMIT 51")

    # 6. Pure single-row aggregates (with or without LIMIT) and bad shapes return unchanged SQL
    for untouched_sql in (
        "SELECT COUNT(*) AS cnt FROM visitor_tbl",
        "SELECT SUM(no_of_visitors) AS total_v FROM visiting_details LIMIT 1",
        "SELECT visitor_id FROM visitor_tbl",
        "NOT VALID SQL ???",
    ):
        p_sql, p_cap, p_grp = build_overfetch_probe_sql(untouched_sql, 50)
        assert p_sql == untouched_sql
        assert p_cap is None
        assert p_grp is False


def test_overfetch_51_rows_slices_to_50_sets_truncated_yes_and_keeps_clean_sql(
    monkeypatch, _isolate_rate_limiter_and_audit_log
):
    audit_log: AuditLogger = _isolate_rate_limiter_and_audit_log
    executed_sqls: list[tuple[str, int | None]] = []
    step2_prompts: list[str] = []

    generated_sql = (
        "SELECT visitor_gate_transaction_id, date FROM visitor_gate_transaction_tbl "
        "ORDER BY visitor_gate_transaction_id DESC LIMIT 50"
    )

    class _MockModels:
        def generate_content(self, *, model, contents, config):
            if getattr(config, "response_mime_type", None) == "application/json":
                return SimpleNamespace(
                    text=json.dumps({"can_answer": True, "sql": generated_sql, "reason": "ok"})
                )
            step2_prompts.append(contents)
            return SimpleNamespace(
                text="Here are the 10 most recent visitor entries from Dec 17, 2026."
            )

    def _mock_exec(sql: str, **kwargs):
        executed_sqls.append((sql, kwargs.get("max_rows")))
        return (["visitor_gate_transaction_id"], [_visitor_row(i) for i in range(51)], 12)

    monkeypatch.setattr(main_module, "verify_super_admin", lambda emp_id, settings=None: {"employee_id": emp_id})
    monkeypatch.setattr(main_module, "settings", _offline_settings())
    monkeypatch.setattr(main_module, "ai_service", AIService(client=SimpleNamespace(models=_MockModels())))
    monkeypatch.setattr("app.ai_service.execute_readonly_query", _mock_exec)

    with TestClient(main_module.app) as client:
        resp = client.post(
            "/biac-ai/chat",
            json={"employeeId": 11, "question": "give me yesterday visitors list", "history": []},
        )
        assert resp.status_code == 200
        body = resp.json()

    assert body["rowCount"] == 50
    assert "LIMIT 50" in body["sql"]
    assert "LIMIT 51" not in body["sql"]

    assert len(executed_sqls) == 1
    assert executed_sqls[0][0].rstrip().endswith("LIMIT 51")
    assert executed_sqls[0][1] == 51

    assert len(step2_prompts) == 1
    s2 = step2_prompts[0]
    assert "Rows Provided to You: 50" in s2
    assert "More Matching Records Exist in DB: yes" in s2
    assert "mention the exact total" not in s2
    assert "TRUNCATED SAMPLE" not in s2
    assert '"Visitor 50"' not in s2

    audit_entry = json.loads(audit_log.log_path.read_text(encoding="utf-8").splitlines()[0])
    assert audit_entry["row_count"] == 50
    assert "LIMIT 50" in audit_entry["generated_sql"]
    assert "LIMIT 51" not in audit_entry["generated_sql"]


@pytest.mark.parametrize("returned_count", [18, 50])
def test_overfetch_non_truncated_18_and_exact_50_sets_truncated_no(monkeypatch, returned_count: int):
    step2_prompts: list[str] = []
    generated_sql = "SELECT visitor_id, visitor_full_name FROM visitor_tbl ORDER BY visitor_id DESC LIMIT 50"

    class _MockModels:
        def generate_content(self, *, model, contents, config):
            if getattr(config, "response_mime_type", None) == "application/json":
                return SimpleNamespace(
                    text=json.dumps({"can_answer": True, "sql": generated_sql, "reason": "ok"})
                )
            step2_prompts.append(contents)
            return SimpleNamespace(text="Summary ready.")

    monkeypatch.setattr(
        "app.ai_service.execute_readonly_query",
        lambda sql, **kwargs: (["visitor_id"], [_visitor_row(i) for i in range(returned_count)], 5),
    )
    svc = AIService(client=SimpleNamespace(models=_MockModels()))
    res = svc.answer_question(question="yesterday visitors", settings=_offline_settings())

    assert res.row_count == returned_count
    assert len(step2_prompts) == 1
    assert f"Rows Provided to You: {returned_count}" in step2_prompts[0]
    assert "More Matching Records Exist in DB: no" in step2_prompts[0]


def test_overfetch_group_by_26_probe_rows_sets_categories_yes(
    monkeypatch, _isolate_rate_limiter_and_audit_log
):
    audit_log: AuditLogger = _isolate_rate_limiter_and_audit_log
    executed_sqls: list[tuple[str, int | None]] = []
    step2_prompts: list[str] = []

    generated_sql = (
        "SELECT o.organization_name AS unit_name, COUNT(*) AS total_count "
        "FROM organization_tbl AS o GROUP BY o.organization_name LIMIT 25"
    )

    class _MockModels:
        def generate_content(self, *, model, contents, config):
            if getattr(config, "response_mime_type", None) == "application/json":
                return SimpleNamespace(
                    text=json.dumps({"can_answer": True, "sql": generated_sql, "reason": "ok"})
                )
            step2_prompts.append(contents)
            return SimpleNamespace(text="Unit breakdown summarized.")

    def _mock_exec(sql: str, **kwargs):
        executed_sqls.append((sql, kwargs.get("max_rows")))
        return (
            ["unit_name", "total_count"],
            [{"unit_name": f"Unit {i}", "total_count": i + 1} for i in range(26)],
            6,
        )

    monkeypatch.setattr(main_module, "verify_super_admin", lambda emp_id, settings=None: {"employee_id": emp_id})
    monkeypatch.setattr(main_module, "settings", _offline_settings())
    monkeypatch.setattr(main_module, "ai_service", AIService(client=SimpleNamespace(models=_MockModels())))
    monkeypatch.setattr("app.ai_service.execute_readonly_query", _mock_exec)

    with TestClient(main_module.app) as client:
        resp = client.post(
            "/biac-ai/chat",
            json={"employeeId": 11, "question": "summarize units", "history": []},
        )
        assert resp.status_code == 200
        body = resp.json()

    assert body["rowCount"] == 25
    assert "LIMIT 25" in body["sql"]
    assert "LIMIT 26" not in body["sql"]
    assert executed_sqls[0][0].rstrip().endswith("LIMIT 26")
    assert executed_sqls[0][1] == 26
    assert "Rows Provided to You: 25" in step2_prompts[0]
    assert "More Matching Categories Exist in DB: yes" in step2_prompts[0]

    audit_entry = json.loads(audit_log.log_path.read_text(encoding="utf-8").splitlines()[0])
    assert audit_entry["row_count"] == 25
    assert "LIMIT 25" in audit_entry["generated_sql"]


def test_pure_count_star_not_probed_and_not_truncated(monkeypatch):
    executed_sqls: list[tuple[str, int | None]] = []
    step2_prompts: list[str] = []

    class _MockModels:
        def generate_content(self, *, model, contents, config):
            if getattr(config, "response_mime_type", None) == "application/json":
                return SimpleNamespace(
                    text=json.dumps(
                        {"can_answer": True, "sql": "SELECT COUNT(*) AS cnt FROM visitor_tbl", "reason": "ok"}
                    )
                )
            step2_prompts.append(contents)
            return SimpleNamespace(text="There are 231 matching visitor records.")

    def _mock_exec(sql: str, **kwargs):
        executed_sqls.append((sql, kwargs.get("max_rows")))
        return (["cnt"], [{"cnt": 231}], 4)

    monkeypatch.setattr("app.ai_service.execute_readonly_query", _mock_exec)
    svc = AIService(client=SimpleNamespace(models=_MockModels()))
    res = svc.answer_question(question="how many visitors", settings=_offline_settings())

    assert res.row_count == 1
    assert executed_sqls[0][0] == "SELECT COUNT(*) AS cnt FROM visitor_tbl"
    assert "LIMIT" not in executed_sqls[0][0]
    assert "Rows Provided to You: 1" in step2_prompts[0]
    assert "More Matching Records Exist in DB: no" in step2_prompts[0]


def test_db_error_repair_path_also_uses_overfetch_probe(monkeypatch):
    step2_prompts: list[str] = []
    calls = {"sql_gen": 0, "exec": 0}

    class _RepairModels:
        def generate_content(self, *, model, contents, config):
            if getattr(config, "response_mime_type", None) == "application/json":
                calls["sql_gen"] += 1
                sql = (
                    "SELECT visitor_id FROM visitor_tbl ORDER BY visitor_id DESC LIMIT 50"
                    if calls["sql_gen"] > 1
                    else "SELECT visitor_id FROM visitor_tbl LIMIT 50"
                )
                return SimpleNamespace(text=json.dumps({"can_answer": True, "sql": sql, "reason": "ok"}))
            step2_prompts.append(contents)
            return SimpleNamespace(text="Here are the 10 recent entries.")

    def _exec_repair(sql: str, **kwargs):
        calls["exec"] += 1
        if calls["exec"] == 1:
            raise QueryExecutionError("err", orig_error="mock failure")
        assert sql.rstrip().endswith("LIMIT 51")
        return (["visitor_id"], [_visitor_row(i) for i in range(51)], 5)

    monkeypatch.setattr("app.ai_service.execute_readonly_query", _exec_repair)
    svc = AIService(client=SimpleNamespace(models=_RepairModels()))
    res = svc.answer_question(question="visitor list", settings=_offline_settings())

    assert res.row_count == 50
    assert "LIMIT 50" in (res.sql or "")
    assert "LIMIT 51" not in (res.sql or "")
    assert "More Matching Records Exist in DB: yes" in step2_prompts[0]


def test_prompts_and_schema_catalog_rules_and_no_cost_pack_modules():
    # Confirm fast_format and response_cache were not re-introduced
    assert importlib.util.find_spec("app.fast_format") is None
    assert importlib.util.find_spec("app.response_cache") is None

    # Step 1 canonical visitor-list columns, PK tail pre-slice, and correctness boundaries
    for required_col in (
        "visitor_gate_transaction_id",
        "visitor_full_name",
        "company_name",
        "coming_from",
        "visiting_purpose",
        "vech_no",
        "type_of_vech",
        "gate_status",
        "gate_checkin_and_checkout",
    ):
        assert required_col in SQL_GENERATOR_SYSTEM_INSTRUCTION

    assert "LIMIT 3000" in SQL_GENERATOR_SYSTEM_INSTRUCTION
    assert "LIMIT 3000" in DOMAIN_HINTS
    assert "LIMIT 15" in SQL_GENERATOR_SYSTEM_INSTRUCTION
    assert "LIMIT 15" in DOMAIN_HINTS
    assert "ist_visit_date" in SQL_GENERATOR_SYSTEM_INSTRUCTION
    assert "ist_visit_date" in DOMAIN_HINTS
    assert "scan_count" in SQL_GENERATOR_SYSTEM_INSTRUCTION
    assert "scan_count" in DOMAIN_HINTS
    assert "unique_visits" in SQL_GENERATOR_SYSTEM_INSTRUCTION
    assert "total_swipes" in SQL_GENERATOR_SYSTEM_INSTRUCTION
    assert "maingate_status" in SQL_GENERATOR_SYSTEM_INSTRUCTION
    assert "Correctness Boundary" in SQL_GENERATOR_SYSTEM_INSTRUCTION
    assert "COUNT(*)" in SQL_GENERATOR_SYSTEM_INSTRUCTION
    assert "total visitors details" in SQL_GENERATOR_SYSTEM_INSTRUCTION
    assert "only 10" in SQL_GENERATOR_SYSTEM_INSTRUCTION
    assert "top 30" in SQL_GENERATOR_SYSTEM_INSTRUCTION
    assert "LEFT(gate_checkin_and_checkout, 8)" in SQL_GENERATOR_SYSTEM_INSTRUCTION
    assert "NEVER add a `gate_status` filter" in SQL_GENERATOR_SYSTEM_INSTRUCTION or "do NOT add a `gate_status` filter" in SQL_GENERATOR_SYSTEM_INSTRUCTION

    # Step 2 honesty, count consistency, dual counts, consistent fields, neutral time label, and main gate wording
    assert "More Matching" in ANSWER_SYNTHESIS_SYSTEM_INSTRUCTION
    assert "Rows Provided to You" in ANSWER_SYNTHESIS_SYSTEM_INSTRUCTION
    assert "Exact Matching Unique Visits" in ANSWER_SYNTHESIS_SYSTEM_INSTRUCTION
    assert "Exact Matching Total Gate Swipes" in ANSWER_SYNTHESIS_SYSTEM_INSTRUCTION
    assert "exact number of records you actually list" in ANSWER_SYNTHESIS_SYSTEM_INSTRUCTION
    assert "the main gate" in ANSWER_SYNTHESIS_SYSTEM_INSTRUCTION
    assert "scan_count" in ANSWER_SYNTHESIS_SYSTEM_INSTRUCTION
    assert "Hello! I'm Cherry" in ANSWER_SYNTHESIS_SYSTEM_INSTRUCTION
    assert "You're currently signed in as" in ANSWER_SYNTHESIS_SYSTEM_INSTRUCTION
    assert "show all" in SQL_GENERATOR_SYSTEM_INSTRUCTION
    assert "vendors" in DOMAIN_HINTS
    assert "Companion Exact Count Scope" in ANSWER_SYNTHESIS_SYSTEM_INSTRUCTION
    assert "Date/Time" in ANSWER_SYNTHESIS_SYSTEM_INSTRUCTION
    assert "Last Swipe:" in ANSWER_SYNTHESIS_SYSTEM_INSTRUCTION
    assert "visitor gate logs" in ANSWER_SYNTHESIS_SYSTEM_INSTRUCTION
    assert "arrivals" in ANSWER_SYNTHESIS_SYSTEM_INSTRUCTION
    assert "Current IST Time" in ANSWER_SYNTHESIS_SYSTEM_INSTRUCTION
    assert "afternoon or evening shift logs during the morning" in ANSWER_SYNTHESIS_SYSTEM_INSTRUCTION

    # Verify deduplicated + IST-rollover canonical 12-column CTE query (default LIMIT 15) passes global and Unit-Scoped sql_guard
    unit1_tables = frozenset(MODULE_TABLES_MAP[15]) | frozenset(COMMON_LOOKUP_TABLES)
    super_sql = (
        "WITH tail AS (SELECT visitor_gate_transaction_id, visiting_schedule_id, gate_status, "
        "date, gate_checkin_and_checkout, "
        "CASE WHEN gate_checkin_and_checkout REGEXP '^[0-2][0-9]:[0-5][0-9]:[0-5][0-9]' "
        "AND LEFT(gate_checkin_and_checkout, 8) < '05:30:00' "
        "THEN DATE_ADD(date, INTERVAL 1 DAY) ELSE date END AS ist_visit_date "
        "FROM visitor_gate_transaction_tbl "
        "WHERE date IN (DATE_SUB('2026-12-17', INTERVAL 1 DAY), '2026-12-17') "
        "ORDER BY visitor_gate_transaction_id DESC LIMIT 3000), "
        "dedup AS (SELECT visiting_schedule_id, MAX(visitor_gate_transaction_id) AS latest_vgt_id, "
        "COUNT(*) AS scan_count, MAX(ist_visit_date) AS ist_visit_date "
        "FROM tail WHERE ist_visit_date = '2026-12-17' AND gate_status = 'IN' "
        "GROUP BY visiting_schedule_id) "
        "SELECT vgt.visitor_gate_transaction_id, dedup.scan_count, vt.visitor_full_name, "
        "vt.company_name, vt.coming_from, o.organization_name AS unit_name, vd.visiting_purpose, "
        "vd.vech_no, vd.type_of_vech, vgt.gate_status, dedup.ist_visit_date AS visit_date, "
        "vgt.gate_checkin_and_checkout "
        "FROM dedup "
        "JOIN visitor_gate_transaction_tbl AS vgt ON vgt.visitor_gate_transaction_id = dedup.latest_vgt_id "
        "JOIN visiting_schedule_tbl AS vs ON vgt.visiting_schedule_id = vs.visiting_schedule_id "
        "JOIN visiting_details AS vd ON vs.visiting_details_id = vd.visiting_details_id "
        "JOIN visitor_tbl AS vt ON vd.visitor_id = vt.visitor_id "
        "LEFT JOIN organization_tbl AS o ON vd.visting_company_id = o.organization_id "
        "ORDER BY vgt.visitor_gate_transaction_id DESC LIMIT 15"
    )
    validated_super = validate_sql(super_sql)
    assert "LIMIT 15" in validated_super
    probe_super, cap_super, grp_super = build_overfetch_probe_sql(validated_super, 50)
    assert cap_super == 15 and grp_super is False and probe_super.rstrip().endswith("LIMIT 16")

    unit1_sql = (
        "WITH tail AS (SELECT visitor_gate_transaction_id, visiting_schedule_id, gate_status, unit_id, "
        "date, gate_checkin_and_checkout, "
        "CASE WHEN gate_checkin_and_checkout REGEXP '^[0-2][0-9]:[0-5][0-9]:[0-5][0-9]' "
        "AND LEFT(gate_checkin_and_checkout, 8) < '05:30:00' "
        "THEN DATE_ADD(date, INTERVAL 1 DAY) ELSE date END AS ist_visit_date "
        "FROM visitor_gate_transaction_tbl "
        "WHERE date IN (DATE_SUB('2026-12-17', INTERVAL 1 DAY), '2026-12-17') AND unit_id = 1 "
        "ORDER BY visitor_gate_transaction_id DESC LIMIT 3000), "
        "dedup AS (SELECT visiting_schedule_id, MAX(visitor_gate_transaction_id) AS latest_vgt_id, "
        "COUNT(*) AS scan_count, MAX(ist_visit_date) AS ist_visit_date "
        "FROM tail WHERE ist_visit_date = '2026-12-17' "
        "GROUP BY visiting_schedule_id) "
        "SELECT vgt.visitor_gate_transaction_id, dedup.scan_count, vt.visitor_full_name, "
        "vt.company_name, vt.coming_from, o.organization_name AS unit_name, vd.visiting_purpose, "
        "vd.vech_no, vd.type_of_vech, vgt.gate_status, dedup.ist_visit_date AS visit_date, "
        "vgt.gate_checkin_and_checkout "
        "FROM dedup "
        "JOIN visitor_gate_transaction_tbl AS vgt ON vgt.visitor_gate_transaction_id = dedup.latest_vgt_id "
        "JOIN visiting_schedule_tbl AS vs ON vgt.visiting_schedule_id = vs.visiting_schedule_id "
        "JOIN visiting_details AS vd ON vs.visiting_details_id = vd.visiting_details_id "
        "JOIN visitor_tbl AS vt ON vd.visitor_id = vt.visitor_id "
        "LEFT JOIN organization_tbl AS o ON vd.visting_company_id = o.organization_id "
        "WHERE vgt.unit_id = 1 AND vd.visting_company_id = 1 "
        "ORDER BY vgt.visitor_gate_transaction_id DESC LIMIT 15"
    )
    assert "LIMIT 15" in validate_sql(unit1_sql, allowed_tables=unit1_tables, required_unit_id=1)


def test_sensitive_id_number_columns_blocked_excluded_and_scrubbed():
    catalog = schema_catalog_service.get_catalog(force_refresh=True)
    cols_by_table = {
        tbl: {c.split("(")[0].lower() for c in cols}
        for tbl, cols in catalog.tables.items()
    }

    # Benign document type categories stay visible (no numeric ID digits)
    assert "idproof_type" in cols_by_table["visitor_tbl"]
    assert "id_prooftype" in cols_by_table["contractor_driver_tbl"]

    sensitive_id_cols = (
        "aadhar_number",
        "aadhar_no",
        "aadhaar_number",
        "aadhaar_no",
        "driver_aadhar_number",
        "opting_driver_aadhar_no",
        "idproof_number",
        "idproof_no",
        "id_proofno",
        "id_proof_no",
        "id_proof_number",
        "identity_no",
        "identity_number",
        "driving_license_no",
        "driving_licence_no",
        "passport_number",
        "visa_number",
        "pannumber",
        "pan_number",
    )
    for tbl in ("visitor_tbl", "contractor_driver_tbl", "vehicle_others_tbl"):
        assert not (cols_by_table[tbl] & set(sensitive_id_cols))

    for col in sensitive_id_cols:
        with pytest.raises(Exception) as exc_info:
            validate_sql(f"SELECT {col} FROM visitor_tbl LIMIT 5")
        assert getattr(exc_info.value, "code", None) == "blocked_column"

    scrubbed = _scrub_sensitive_row_keys(
        [
            {
                "visitor_full_name": "M.govinda994874",
                "idproof_type": "Aadhar Card",
                "aadhar_number": "123456789012",
                "aadhaar_no": "123456789012",
                "driving_license_no": "AP09DL12345",
                "idproof_number": "999988887777",
            }
        ]
    )
    assert scrubbed == [
        {
            "visitor_full_name": "M.govinda994874",
            "idproof_type": "Aadhar Card",
        }
    ]


def test_companion_count_ast_derivation_filters_and_safety():
    dedup_list_sql = (
        "SELECT vgt.visitor_gate_transaction_id, dedup.scan_count, vt.visitor_full_name "
        "FROM (SELECT tail.visiting_schedule_id, MAX(tail.visitor_gate_transaction_id) AS latest_vgt_id, "
        "COUNT(*) AS scan_count, MAX(tail.ist_visit_date) AS ist_visit_date "
        "FROM (SELECT visitor_gate_transaction_id, visiting_schedule_id, gate_status, "
        "CASE WHEN gate_checkin_and_checkout REGEXP '^[0-2][0-9]:[0-5][0-9]:[0-5][0-9]' "
        "AND LEFT(gate_checkin_and_checkout, 8) < '05:30:00' "
        "THEN DATE_ADD(date, INTERVAL 1 DAY) ELSE date END AS ist_visit_date "
        "FROM visitor_gate_transaction_tbl "
        "WHERE date IN (DATE_SUB('2026-12-17', INTERVAL 1 DAY), '2026-12-17') "
        "ORDER BY visitor_gate_transaction_id DESC LIMIT 3000) AS tail "
        "WHERE tail.ist_visit_date = DATE_SUB('2026-12-18', INTERVAL 1 DAY) AND tail.gate_status = 'IN' "
        "GROUP BY tail.visiting_schedule_id) AS dedup "
        "JOIN visitor_gate_transaction_tbl AS vgt ON vgt.visitor_gate_transaction_id = dedup.latest_vgt_id "
        "JOIN visiting_schedule_tbl AS vs ON vgt.visiting_schedule_id = vs.visiting_schedule_id "
        "JOIN visiting_details AS vd ON vs.visiting_details_id = vd.visiting_details_id "
        "JOIN visitor_tbl AS vt ON vd.visitor_id = vt.visitor_id "
        "ORDER BY vgt.visitor_gate_transaction_id DESC LIMIT 50"
    )
    assert _should_run_visitor_companion_count(
        "yesterday how many entered the mmain gate i want those details", dedup_list_sql
    )
    # Single-intent queries do NOT trigger companion COUNT
    assert not _should_run_visitor_companion_count("give me yesterday visitors list", dedup_list_sql)
    assert not _should_run_visitor_companion_count(
        "how many visitors yesterday",
        "SELECT COUNT(DISTINCT visiting_schedule_id) AS unique_visits FROM visitor_gate_transaction_tbl",
    )

    comp_super = _build_visitor_companion_count_sql(dedup_list_sql)
    assert comp_super is not None
    assert "COUNT(DISTINCT visiting_schedule_id) AS unique_visits" in comp_super
    assert "COUNT(*) AS total_swipes" in comp_super
    assert "DATE_ADD(date, INTERVAL 1 DAY)" in comp_super
    assert "'2026-12-17'" in comp_super
    assert "gate_status = 'IN'" in comp_super
    assert "LIMIT" not in comp_super
    assert "unique_visits" in validate_sql(comp_super)

    # Extra external table filter (e.g. unit name) safely bails out instead of returning global count
    filtered_unit_sql = dedup_list_sql.replace(
        "ORDER BY vgt.visitor_gate_transaction_id DESC",
        "WHERE vd.visting_company_id = 2 ORDER BY vgt.visitor_gate_transaction_id DESC",
    )
    assert _build_visitor_companion_count_sql(filtered_unit_sql, required_unit_id=None) is None


def test_combined_how_many_and_details_runs_companion_count_and_respects_rbac(monkeypatch):
    executed_calls: list[tuple[str, float | None, int | None]] = []
    step2_prompts: list[str] = []
    llm_calls = {"sql": 0, "synth": 0}

    unit1_tables = frozenset(MODULE_TABLES_MAP[15]) | frozenset(COMMON_LOOKUP_TABLES)
    unit1_ctx = UserAccessContext(
        employee_id=301,
        role_id=213,
        role_name="BAI-1 Unit Security",
        unit_id=1,
        scope="unit",
        modules=("Visitor",),
        module_ids=(15,),
        allowed_tables=unit1_tables,
    )
    dedup_unit1_sql = (
        "SELECT vgt.visitor_gate_transaction_id, dedup.scan_count, vt.visitor_full_name, "
        "vt.company_name, vt.coming_from, o.organization_name AS unit_name, vd.visiting_purpose, "
        "vd.vech_no, vd.type_of_vech, vgt.gate_status, dedup.ist_visit_date AS visit_date, "
        "vgt.gate_checkin_and_checkout "
        "FROM (SELECT tail.visiting_schedule_id, MAX(tail.visitor_gate_transaction_id) AS latest_vgt_id, "
        "COUNT(*) AS scan_count, MAX(tail.ist_visit_date) AS ist_visit_date "
        "FROM (SELECT visitor_gate_transaction_id, visiting_schedule_id, gate_status, unit_id, "
        "CASE WHEN gate_checkin_and_checkout REGEXP '^[0-2][0-9]:[0-5][0-9]:[0-5][0-9]' "
        "AND LEFT(gate_checkin_and_checkout, 8) < '05:30:00' "
        "THEN DATE_ADD(date, INTERVAL 1 DAY) ELSE date END AS ist_visit_date "
        "FROM visitor_gate_transaction_tbl "
        "WHERE date IN (DATE_SUB('2026-12-17', INTERVAL 1 DAY), '2026-12-17') AND unit_id = 1 "
        "ORDER BY visitor_gate_transaction_id DESC LIMIT 3000) AS tail "
        "WHERE tail.ist_visit_date = '2026-12-17' AND tail.gate_status = 'IN' "
        "GROUP BY tail.visiting_schedule_id) AS dedup "
        "JOIN visitor_gate_transaction_tbl AS vgt ON vgt.visitor_gate_transaction_id = dedup.latest_vgt_id "
        "JOIN visiting_schedule_tbl AS vs ON vgt.visiting_schedule_id = vs.visiting_schedule_id "
        "JOIN visiting_details AS vd ON vs.visiting_details_id = vd.visiting_details_id "
        "JOIN visitor_tbl AS vt ON vd.visitor_id = vt.visitor_id "
        "LEFT JOIN organization_tbl AS o ON vd.visting_company_id = o.organization_id "
        "WHERE vgt.unit_id = 1 AND vd.visting_company_id = 1 "
        "ORDER BY vgt.visitor_gate_transaction_id DESC LIMIT 50"
    )

    class _MockModels:
        def generate_content(self, *, model, contents, config):
            if getattr(config, "response_mime_type", None) == "application/json":
                llm_calls["sql"] += 1
                return SimpleNamespace(
                    text=json.dumps({"can_answer": True, "sql": dedup_unit1_sql, "reason": "ok"})
                )
            llm_calls["synth"] += 1
            step2_prompts.append(contents)
            return SimpleNamespace(
                text="Yesterday, 74 unique visitors entered the main gate (118 total swipes)."
            )

    def _mock_exec(sql: str, **kwargs):
        executed_calls.append((sql, kwargs.get("timeout_seconds"), kwargs.get("max_rows")))
        if "COUNT(DISTINCT visiting_schedule_id)" in sql:
            return (["unique_visits", "total_swipes"], [{"unique_visits": 74, "total_swipes": 118}], 18)
        return (["visitor_gate_transaction_id"], [_visitor_row(i) for i in range(51)], 22)

    monkeypatch.setattr("app.ai_service.execute_readonly_query", _mock_exec)
    svc = AIService(client=SimpleNamespace(models=_MockModels()))
    res = svc.answer_question(
        question="yesterday how many entered the mmain gate i want those details",
        settings=_offline_settings(RBAC_ENABLED=True),
        user_access=unit1_ctx,
    )

    assert res.outcome_status == "ok"
    assert res.row_count == 50
    assert "LIMIT 50" in (res.sql or "")
    assert "LIMIT 51" not in (res.sql or "")
    # Zero extra Gemini calls
    assert llm_calls == {"sql": 1, "synth": 1}
    # Companion query ran after primary list with <= 3s timeout and RBAC unit_id = 1
    assert len(executed_calls) == 2
    comp_sql, comp_timeout, comp_max_rows = executed_calls[1]
    assert "unit_id = 1" in comp_sql
    assert comp_timeout is not None and comp_timeout <= 3.0
    assert comp_max_rows == 1
    # Step 2 receives exact dual counts alongside explicit filter scope and truncation metadata
    assert "Companion Exact Count Scope: ist_visit_date=2026-12-17, gate_status=IN, unit_id=1" in step2_prompts[0]
    assert "Exact Matching Unique Visits: 74" in step2_prompts[0]
    assert "Exact Matching Total Gate Swipes: 118" in step2_prompts[0]
    assert "Rows Provided to You: 50" in step2_prompts[0]
    assert "More Matching Records Exist in DB: yes" in step2_prompts[0]


def test_companion_count_timeout_is_nonfatal(monkeypatch):
    step2_prompts: list[str] = []
    super_sql = (
        "SELECT vgt.visitor_gate_transaction_id, vt.visitor_full_name "
        "FROM (SELECT visitor_gate_transaction_id, visiting_schedule_id, gate_status, "
        "CASE WHEN gate_checkin_and_checkout REGEXP '^[0-2][0-9]:[0-5][0-9]:[0-5][0-9]' "
        "AND LEFT(gate_checkin_and_checkout, 8) < '05:30:00' "
        "THEN DATE_ADD(date, INTERVAL 1 DAY) ELSE date END AS ist_visit_date "
        "FROM visitor_gate_transaction_tbl "
        "WHERE date IN (DATE_SUB('2026-12-17', INTERVAL 1 DAY), '2026-12-17') "
        "ORDER BY visitor_gate_transaction_id DESC LIMIT 3000) AS vgt "
        "JOIN visiting_schedule_tbl AS vs ON vgt.visiting_schedule_id = vs.visiting_schedule_id "
        "JOIN visiting_details AS vd ON vs.visiting_details_id = vd.visiting_details_id "
        "JOIN visitor_tbl AS vt ON vd.visitor_id = vt.visitor_id "
        "WHERE vgt.ist_visit_date = '2026-12-17' AND vgt.gate_status = 'IN' "
        "ORDER BY vgt.visitor_gate_transaction_id DESC LIMIT 50"
    )

    class _MockModels:
        def generate_content(self, *, model, contents, config):
            if getattr(config, "response_mime_type", None) == "application/json":
                return SimpleNamespace(
                    text=json.dumps({"can_answer": True, "sql": super_sql, "reason": "ok"})
                )
            step2_prompts.append(contents)
            return SimpleNamespace(text="Here is a recent sample of 12 visitor entries.")

    def _mock_exec(sql: str, **kwargs):
        if "COUNT(DISTINCT visiting_schedule_id)" in sql:
            raise QueryTimeoutError("companion 3s timeout")
        return (["visitor_gate_transaction_id"], [_visitor_row(i) for i in range(12)], 10)

    monkeypatch.setattr("app.ai_service.execute_readonly_query", _mock_exec)
    svc = AIService(client=SimpleNamespace(models=_MockModels()))
    res = svc.answer_question(
        question="how many visitors entered yesterday show details",
        settings=_offline_settings(),
    )

    assert res.outcome_status == "ok"
    assert res.row_count == 12
    assert "Exact Matching Unique Visits" not in step2_prompts[0]
    assert "More Matching Records Exist in DB: no" in step2_prompts[0]


def test_overfetch_limit_15_probes_16_and_companion_skips_extra_filters(monkeypatch):
    # 1. Verify default LIMIT 15 probes 16 and caps back to 15 with truncation flagged
    cte_15_sql = (
        "WITH tail AS (SELECT visitor_gate_transaction_id, visiting_schedule_id, gate_status, "
        "date, gate_checkin_and_checkout, "
        "CASE WHEN gate_checkin_and_checkout REGEXP '^[0-2][0-9]:[0-5][0-9]:[0-5][0-9]' "
        "AND LEFT(gate_checkin_and_checkout, 8) < '05:30:00' "
        "THEN DATE_ADD(date, INTERVAL 1 DAY) ELSE date END AS ist_visit_date "
        "FROM visitor_gate_transaction_tbl "
        "WHERE date IN (DATE_SUB('2026-12-18', INTERVAL 1 DAY), '2026-12-18') "
        "ORDER BY visitor_gate_transaction_id DESC LIMIT 3000), "
        "dedup AS (SELECT visiting_schedule_id, MAX(visitor_gate_transaction_id) AS latest_vgt_id, "
        "COUNT(*) AS scan_count, MAX(ist_visit_date) AS ist_visit_date "
        "FROM tail WHERE ist_visit_date = '2026-12-18' "
        "GROUP BY visiting_schedule_id) "
        "SELECT vgt.visitor_gate_transaction_id, dedup.scan_count, vt.visitor_full_name, "
        "vt.company_name, vt.coming_from, o.organization_name AS unit_name, vd.visiting_purpose, "
        "vd.vech_no, vd.type_of_vech, vgt.gate_status, dedup.ist_visit_date AS visit_date, "
        "vgt.gate_checkin_and_checkout "
        "FROM dedup "
        "JOIN visitor_gate_transaction_tbl AS vgt ON vgt.visitor_gate_transaction_id = dedup.latest_vgt_id "
        "JOIN visiting_schedule_tbl AS vs ON vgt.visiting_schedule_id = vs.visiting_schedule_id "
        "JOIN visiting_details AS vd ON vs.visiting_details_id = vd.visiting_details_id "
        "JOIN visitor_tbl AS vt ON vd.visitor_id = vt.visitor_id "
        "LEFT JOIN organization_tbl AS o ON vd.visting_company_id = o.organization_id "
        "ORDER BY vgt.visitor_gate_transaction_id DESC LIMIT 15"
    )
    validated_15 = validate_sql(cte_15_sql)
    probe_16, cap_15, grp_15 = build_overfetch_probe_sql(validated_15, 50)
    assert cap_15 == 15
    assert grp_15 is False
    assert probe_16.rstrip().endswith("LIMIT 16")
    assert "LIMIT 15" not in probe_16.rsplit("LIMIT", 1)[1]

    # 2. Companion count MUST skip (return None) when time-window, company/purpose, HAVING, or partial UTC date filters exist
    time_between_sql = cte_15_sql.replace(
        "WHERE ist_visit_date = '2026-12-18'",
        "WHERE ist_visit_date = '2026-12-18' AND LEFT(gate_checkin_and_checkout, 8) BETWEEN '00:00:00' AND '05:59:59'",
    )
    assert _build_visitor_companion_count_sql(time_between_sql) is None

    time_cutoff_sql = cte_15_sql.replace(
        "WHERE ist_visit_date = '2026-12-18'",
        "WHERE ist_visit_date = '2026-12-18' AND LEFT(gate_checkin_and_checkout, 8) < '06:00:00'",
    )
    assert _build_visitor_companion_count_sql(time_cutoff_sql) is None

    company_filter_sql = cte_15_sql.replace(
        "ORDER BY vgt.visitor_gate_transaction_id DESC",
        "WHERE vt.company_name = 'Miso' ORDER BY vgt.visitor_gate_transaction_id DESC",
    )
    assert _build_visitor_companion_count_sql(company_filter_sql) is None

    purpose_filter_sql = cte_15_sql.replace(
        "ORDER BY vgt.visitor_gate_transaction_id DESC",
        "WHERE vd.visiting_purpose LIKE '%Delivery%' ORDER BY vgt.visitor_gate_transaction_id DESC",
    )
    assert _build_visitor_companion_count_sql(purpose_filter_sql) is None

    having_filter_sql = cte_15_sql.replace(
        "GROUP BY visiting_schedule_id)",
        "GROUP BY visiting_schedule_id HAVING COUNT(*) > 1)",
    )
    assert _build_visitor_companion_count_sql(having_filter_sql) is None

    partial_date_in_sql = cte_15_sql.replace(
        "WHERE date IN (DATE_SUB('2026-12-18', INTERVAL 1 DAY), '2026-12-18')",
        "WHERE date IN ('2026-12-17')",
    )
    assert _build_visitor_companion_count_sql(partial_date_in_sql) is None

    # 3. End-to-end combined time-window query runs ONLY the primary 16-row probe (zero whole-day companion count)
    executed_sqls: list[str] = []
    step2_prompts: list[str] = []

    class _TimeWindowModels:
        def generate_content(self, *, model, contents, config):
            if getattr(config, "response_mime_type", None) == "application/json":
                return SimpleNamespace(
                    text=json.dumps({"can_answer": True, "sql": time_between_sql, "reason": "ok"})
                )
            step2_prompts.append(contents)
            return SimpleNamespace(text="Here are the 15 early-morning entries.")

    def _mock_exec(sql: str, **kwargs):
        executed_sqls.append(sql)
        return (["visitor_gate_transaction_id"], [_visitor_row(i) for i in range(16)], 8)

    monkeypatch.setattr("app.ai_service.execute_readonly_query", _mock_exec)
    svc = AIService(client=SimpleNamespace(models=_TimeWindowModels()))
    res = svc.answer_question(
        question="how many entered between 12 am and 6 am today show details",
        settings=_offline_settings(),
    )
    assert res.outcome_status == "ok"
    assert res.row_count == 15
    assert "LIMIT 15" in (res.sql or "")
    assert "LIMIT 16" not in (res.sql or "")
    assert len(executed_sqls) == 1
    assert executed_sqls[0].rstrip().endswith("LIMIT 16")
    assert "Rows Provided to You: 15" in step2_prompts[0]
    assert "More Matching Records Exist in DB: yes" in step2_prompts[0]
    assert "Exact Matching Unique Visits" not in step2_prompts[0]


def test_synthesize_answer_injects_current_ist_time_independent_of_host_tz(monkeypatch):
    import app.ai_service as ai_mod

    captured_prompts: list[str] = []

    class _FixedDatetime:
        @classmethod
        def now(cls, tz=None):
            # Fixed UTC instant 2026-12-18 04:39:00 UTC -> 2026-12-18 10:09 IST regardless of host local TZ
            fixed_utc = datetime(2026, 12, 18, 4, 39, 0, tzinfo=timezone.utc)
            return fixed_utc.astimezone(tz) if tz is not None else fixed_utc

    class _MockModels:
        def generate_content(self, *, model, contents, config):
            captured_prompts.append(contents)
            return SimpleNamespace(text="Gate activity summary ready.")

    monkeypatch.setattr(ai_mod, "datetime", _FixedDatetime)
    svc = AIService(client=SimpleNamespace(models=_MockModels()))
    out = svc._synthesize_answer(
        client=svc._get_client(_offline_settings()),
        settings=_offline_settings(),
        question="today visitors list",
        sql="SELECT visitor_full_name, gate_status FROM visitor_tbl LIMIT 15",
        rows=[{"visitor_full_name": "Mahesh", "gate_status": "OUT"}],
        row_count=1,
    )

    assert out == "Gate activity summary ready."
    assert len(captured_prompts) == 1
    assert "Current IST Time: 2026-12-18 10:09 IST" in captured_prompts[0]
    assert re.search(
        r"^Current IST Time: \d{4}-\d{2}-\d{2} \d{2}:\d{2} IST$",
        captured_prompts[0],
        re.MULTILINE,
    )


def test_companion_count_skips_conflicting_multidate_prompts():
    dedup_list_sql = (
        "WITH tail AS (SELECT visitor_gate_transaction_id, visiting_schedule_id, gate_status, "
        "date, gate_checkin_and_checkout, "
        "CASE WHEN gate_checkin_and_checkout REGEXP '^[0-2][0-9]:[0-5][0-9]:[0-5][0-9]' "
        "AND LEFT(gate_checkin_and_checkout, 8) < '05:30:00' "
        "THEN DATE_ADD(date, INTERVAL 1 DAY) ELSE date END AS ist_visit_date "
        "FROM visitor_gate_transaction_tbl "
        "WHERE date IN (DATE_SUB('2026-12-18', INTERVAL 1 DAY), '2026-12-18') "
        "ORDER BY visitor_gate_transaction_id DESC LIMIT 3000), "
        "dedup AS (SELECT visiting_schedule_id, MAX(visitor_gate_transaction_id) AS latest_vgt_id, "
        "COUNT(*) AS scan_count, ist_visit_date FROM tail WHERE ist_visit_date = '2026-12-18' "
        "GROUP BY visiting_schedule_id, ist_visit_date) "
        "SELECT vgt.visitor_gate_transaction_id, vt.visitor_full_name "
        "FROM dedup "
        "JOIN visitor_gate_transaction_tbl AS vgt ON vgt.visitor_gate_transaction_id = dedup.latest_vgt_id "
        "ORDER BY vgt.visitor_gate_transaction_id DESC LIMIT 15"
    )

    assert not _should_run_visitor_companion_count(
        "today visitors list & yesterday how many entered the main gate i want those details",
        dedup_list_sql,
    )
    assert not _should_run_visitor_companion_count(
        "compare 2026-12-17 and 2026-12-18 visitors count and details",
        dedup_list_sql,
    )
    # Normal single-date prompts must NOT false-positive on multi-date conflict detection
    assert not _has_conflicting_date_scopes("yesterday how many entered the main gate i want those details")
    assert not _has_conflicting_date_scopes("who entered between 12 am and 6 am today")
    assert _should_run_visitor_companion_count(
        "yesterday how many entered the main gate i want those details",
        dedup_list_sql,
    )
    assert _should_run_visitor_companion_count(
        "how many visitors entered today show details",
        dedup_list_sql,
    )


def test_step2_max_output_tokens_headroom_and_max_tokens_recovery_and_fallback():
    from google.genai import types as genai_types

    # 1. Successful concise recovery when initial Step 2 draft hits MAX_TOKENS
    calls_1: list[dict[str, object]] = []

    class _RecoveryModels:
        def generate_content(self, *, model, contents, config):
            calls_1.append({"contents": contents, "max_output_tokens": config.max_output_tokens})
            if len(calls_1) == 1:
                return SimpleNamespace(
                    text=(
                        "Here are the 15 approved vendors:\n"
                        "* **Vendor A** — Civil Works\n\n"
                        "Would you like to narrow down these approved vendors by a specific unit or vendor type (such as security,"
                    ),
                    candidates=[SimpleNamespace(finish_reason=genai_types.FinishReason.MAX_TOKENS)],
                )
            return SimpleNamespace(
                text=(
                    "Here are 15 approved vendors:\n"
                    "* **Vendor A** — Civil Works\n\n"
                    "Would you like to filter these vendors by unit or vendor type?"
                ),
                candidates=[SimpleNamespace(finish_reason=genai_types.FinishReason.STOP)],
            )

    svc = AIService(client=SimpleNamespace(models=_RecoveryModels()))
    out_recovered = svc._synthesize_answer(
        client=svc._get_client(_offline_settings()),
        settings=_offline_settings(),
        question="show all active approved vendors",
        sql="SELECT contractor_id, firmname FROM contract_agency_tbl WHERE status = 'Approve' LIMIT 15",
        rows=[{"contractor_id": 1, "firmname": "Vendor A"}],
        row_count=1,
    )
    assert len(calls_1) == 2
    assert calls_1[0]["max_output_tokens"] == 3072
    assert "(such as security," not in out_recovered
    assert out_recovered.endswith("unit or vendor type?")

    # 2. Tight deadline budget (< 5s remaining) skips extra LLM call and trims cut-off fragment cleanly
    calls_2: list[int] = []

    class _ExhaustedBudgetModels:
        def generate_content(self, *, model, contents, config):
            calls_2.append(1)
            return SimpleNamespace(
                text=(
                    "Here are 15 approved vendors:\n"
                    "* **Vendor A** — Civil Works\n"
                    "* **Vendor B** — Transport\n\n"
                    "Would you like to narrow down these approved vendors by a specific unit or vendor type (such as security,"
                ),
                candidates=[SimpleNamespace(finish_reason="MAX_TOKENS")],
            )

    import time as time_mod

    svc_trim = AIService(client=SimpleNamespace(models=_ExhaustedBudgetModels()))
    out_trimmed = svc_trim._synthesize_answer(
        client=svc_trim._get_client(_offline_settings()),
        settings=_offline_settings(),
        question="show all active approved vendors",
        sql="SELECT contractor_id, firmname FROM contract_agency_tbl WHERE status = 'Approve' LIMIT 15",
        rows=[{"contractor_id": 1, "firmname": "Vendor A"}],
        row_count=1,
        deadline=time_mod.monotonic() + 2.0,
    )
    assert len(calls_2) == 1
    assert "(such as security," not in out_trimmed
    assert "* **Vendor B** — Transport" in out_trimmed
    assert out_trimmed.rstrip().endswith("Transport")
