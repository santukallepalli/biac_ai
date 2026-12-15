"""Run A security hardening tests: AST guard, unknown_* vs blocked_* routing, exclusions, PII scan, sql_mode parity, and corpus."""

from __future__ import annotations

import json
import logging
import os
from pathlib import Path
from types import SimpleNamespace

import pytest
from sqlglot import exp, parse_one

from app.ai_service import AIService
from app.config import Settings, get_settings
from app.db import (
    attach_pool_sql_mode_listener,
    configure_session_sql_mode,
    execute_readonly_query,
    sanitize_sql_mode,
)
from app.schema_catalog import (
    SchemaCatalogService,
    build_sqlglot_schema_and_overlays,
)
from app.sql_guard import (
    SQLValidationError,
    clear_guard_schema_cache,
    validate_sql,
)
from scripts.export_allowed_schema import (
    check_schema_drift,
    export_schema,
    match_pii_column,
    sort_tables_for_review,
)
from tests.fixtures_valid_queries import VALID_QUERY_CORPUS


def _make_expected_with_limit(sql: str, default_limit: int = 50, max_limit: int = 100) -> exp.Expression:
    """Build normalized AST representing the expected read-only query after LIMIT enforcement."""
    expr = parse_one(sql, read="mysql")
    limit_node = expr.args.get("limit")
    if limit_node is not None and isinstance(limit_node.expression, exp.Literal):
        limit_node.set("expression", exp.Literal.number(min(int(limit_node.expression.this), max_limit)))
    elif limit_node is None:
        is_scalar_agg = (
            isinstance(expr, exp.Select)
            and not expr.args.get("group")
            and any(any(True for _ in proj.find_all(exp.AggFunc)) for proj in expr.expressions)
        )
        if not is_scalar_agg:
            expr.set("limit", exp.Limit(expression=exp.Literal.number(default_limit)))
    return expr


def test_splits_blocked_vs_unknown_error_codes(tmp_path: Path):
    # Unknown column not in BLOCKED_COLUMNS / reviewed_exclusions
    with pytest.raises(SQLValidationError) as exc_col:
        validate_sql("SELECT create_date FROM visiting_details")
    assert exc_col.value.code == "unknown_column"

    # Unknown table not in BLOCKED_TABLES / allowed_schema.json
    with pytest.raises(SQLValidationError) as exc_tbl:
        validate_sql("SELECT 1 FROM nonexistent_fake_tbl")
    assert exc_tbl.value.code == "unknown_table"

    # Blocked column in BLOCKED_COLUMNS
    with pytest.raises(SQLValidationError) as exc_blk_col:
        validate_sql("SELECT password FROM employee_tbl")
    assert exc_blk_col.value.code == "blocked_column"

    # Excluded column via reviewed_exclusions -> must map to blocked_column (no repair pass)
    temp_schema = tmp_path / "allowed_schema.json"
    base_json = json.loads((Path(__file__).resolve().parent.parent / "app" / "allowed_schema.json").read_text(encoding="utf-8"))
    base_json["reviewed_exclusions"] = {"contractor_driver_tbl": ["vehicle_no"]}
    temp_schema.write_text(json.dumps(base_json), encoding="utf-8")

    try:
        clear_guard_schema_cache()
        with pytest.raises(SQLValidationError) as exc_excl_qualified:
            validate_sql("SELECT d.vehicle_no FROM contractor_driver_tbl d", schema_path=temp_schema)
        assert exc_excl_qualified.value.code == "blocked_column"

        with pytest.raises(SQLValidationError) as exc_excl_unqualified:
            validate_sql("SELECT vehicle_no FROM contractor_driver_tbl", schema_path=temp_schema)
        assert exc_excl_unqualified.value.code == "blocked_column"
    finally:
        clear_guard_schema_cache()


def test_ai_service_repair_routing_and_revalidation(monkeypatch):
    """unknown_column triggers 1-shot LLM repair + guard re-validation; blocked_column refuses immediately."""
    base_cfg = get_settings()
    cfg = Settings(
        DB_HOST=base_cfg.DB_HOST,
        DB_PORT=base_cfg.DB_PORT,
        DB_USER=base_cfg.DB_USER,
        DB_PASSWORD=base_cfg.DB_PASSWORD,
        DB_NAME=base_cfg.DB_NAME,
        GEMINI_API_KEY="test-key-for-mock",
        GEMINI_MODEL="gemini-2.5-flash",
    )

    executed_sqls: list[str] = []

    def fake_exec(sql: str, *, settings=None, timeout_seconds=None, max_rows=None):
        executed_sqls.append(sql)
        return ["cnt"], [{"cnt": 18}], 5

    monkeypatch.setattr("app.ai_service.execute_readonly_query", fake_exec)

    # 1. unknown_column triggers repair AND re-validates repaired SQL before DB execution
    step1_calls: list[str] = []

    class RepairSuccessModels:
        def generate_content(self, *, model, contents, config):
            if getattr(config, "response_mime_type", None) == "application/json":
                step1_calls.append(contents)
                if "previous sql query failed" not in contents.lower():
                    return SimpleNamespace(
                        text='{"can_answer": true, "sql": "SELECT create_date FROM visiting_details", "reason": "bad col"}'
                    )
                return SimpleNamespace(
                    text='{"can_answer": true, "sql": "SELECT COUNT(*) AS cnt FROM visiting_details", "reason": "repaired"}'
                )
            return SimpleNamespace(text="Repaired safely using visiting_details count.")

    res_repaired = AIService(client=SimpleNamespace(models=RepairSuccessModels())).answer_question(
        question="Recent visits count", settings=cfg
    )
    assert len(step1_calls) == 2  # initial + 1 repair call
    assert len(executed_sqls) == 1
    assert executed_sqls[0] == "SELECT COUNT(*) AS cnt FROM visiting_details"
    assert res_repaired.sql == "SELECT COUNT(*) AS cnt FROM visiting_details"
    assert res_repaired.row_count == 1

    # 2. Repair attempt that still emits blocked column is caught by re-validation and NEVER touches DB
    executed_sqls.clear()

    class RepairStillBlockedModels:
        def generate_content(self, *, model, contents, config):
            if getattr(config, "response_mime_type", None) == "application/json":
                if "previous sql query failed" not in contents.lower():
                    return SimpleNamespace(
                        text='{"can_answer": true, "sql": "SELECT create_date FROM visiting_details", "reason": "bad col"}'
                    )
                return SimpleNamespace(
                    text='{"can_answer": true, "sql": "SELECT password FROM employee_tbl", "reason": "bad repair"}'
                )
            return SimpleNamespace(text="Should never synthesize.")

    res_blocked_repair = AIService(client=SimpleNamespace(models=RepairStillBlockedModels())).answer_question(
        question="Recent visits", settings=cfg
    )
    assert executed_sqls == []
    assert res_blocked_repair.sql is None
    assert res_blocked_repair.row_count == 0

    # 3. blocked_column skips repair completely (1 Step 1 call, 0 DB calls)
    blocked_calls = 0

    class DirectBlockedModels:
        def generate_content(self, *, model, contents, config):
            nonlocal blocked_calls
            blocked_calls += 1
            return SimpleNamespace(
                text='{"can_answer": true, "sql": "SELECT password FROM employee_tbl LIMIT 5", "reason": "secret"}'
            )

    res_refused = AIService(client=SimpleNamespace(models=DirectBlockedModels())).answer_question(
        question="Show passwords", settings=cfg
    )
    assert blocked_calls == 1
    assert executed_sqls == []
    assert res_refused.sql is None
    assert "restricted" in res_refused.answer.lower() or "sensitive" in res_refused.answer.lower()


@pytest.mark.parametrize(
    ("bad_sql", "expected_code"),
    [
        ("SELECT 1 /*!50000 UNION SELECT password FROM employee_tbl */", "blocked_comment"),
        ("SELECT /*+ MAX_EXECUTION_TIME(999999) */ organization_name FROM organization_tbl", "blocked_comment"),
        ("SELECT organization_name FROM other_db.organization_tbl", "blocked_schema"),
        ("SELECT table_name FROM mysql.user", "blocked_schema"),
        ("SELECT VERSION()", "blocked_function"),
        ("SELECT USER()", "blocked_function"),
        ("SELECT CURRENT_USER()", "blocked_function"),
        ("SELECT UPDATEXML(1, CONCAT(0x7e, VERSION()), 1)", "blocked_function"),
        ("SELECT EXTRACTVALUE(1, 'x')", "blocked_function"),
        ("SELECT @@version", "blocked_keyword"),
        ("SELECT @x := 1", "blocked_keyword"),
        ("SELECT @my_var", "blocked_keyword"),
        ("SELECT * FROM organization_tbl", "select_star"),
        ("SELECT o.* FROM organization_tbl o", "select_star"),
        ("SELECT a.organization_id FROM organization_tbl a CROSS JOIN organization_tbl b", "unconditioned_join"),
        ("SELECT a.organization_id FROM organization_tbl a CROSS JOIN organization_tbl b WHERE a.org_status = '1'", "unconditioned_join"),
        ("SELECT a.organization_id FROM organization_tbl a, organization_tbl b", "unconditioned_join"),
        (
            "SELECT a.employee_id FROM employee_tbl a "
            "JOIN employee_tbl b ON a.unit_id = b.unit_id "
            "JOIN employee_tbl c ON b.unit_id = c.unit_id",
            "too_many_self_joins",
        ),
        (
            "SELECT e1.organization_id FROM organization_tbl e1 "
            + " ".join(f"JOIN role r{i} ON e1.organization_id = r{i}.role_id" for i in range(1, 11)),
            "too_many_joins",
        ),
    ],
)
def test_blocks_adversarial_probes(bad_sql: str, expected_code: str):
    with pytest.raises(SQLValidationError) as exc_info:
        validate_sql(bad_sql)
    assert exc_info.value.code == expected_code


def test_allows_single_self_join_and_multi_branch_union_per_select_scope():
    single_self_join = (
        "SELECT a.employee_id, b.employee_id AS peer_id "
        "FROM employee_tbl a JOIN employee_tbl b ON a.unit_id = b.unit_id LIMIT 5"
    )
    assert "JOIN employee_tbl" in validate_sql(single_self_join)

    # 3 UNION ALL branches each referencing organization_tbl once -> allowed (per-SELECT count is 1 <= 2)
    union_three = (
        "SELECT organization_id FROM organization_tbl "
        "UNION ALL SELECT organization_id FROM organization_tbl "
        "UNION ALL SELECT organization_id FROM organization_tbl LIMIT 10"
    )
    assert "UNION ALL" in validate_sql(union_three)


def test_deny_overlay_beats_tampered_allowed_schema_json(tmp_path: Path):
    tampered = tmp_path / "allowed_schema.json"
    base_json = json.loads((Path(__file__).resolve().parent.parent / "app" / "allowed_schema.json").read_text(encoding="utf-8"))
    base_json["tables"]["employee_tbl"]["password"] = {
        "data_type": "varchar",
        "column_type": "varchar(255)",
        "pk": False,
    }
    tampered.write_text(json.dumps(base_json), encoding="utf-8")

    try:
        clear_guard_schema_cache()
        schema_map, _, _ = build_sqlglot_schema_and_overlays(tampered)
        assert "password" not in schema_map["employee_tbl"]

        catalog = SchemaCatalogService(schema_path=tampered).get_catalog(force_refresh=True)
        assert "password" not in {c.split("(")[0].lower() for c in catalog.tables["employee_tbl"]}

        with pytest.raises(SQLValidationError) as exc_info:
            validate_sql("SELECT password FROM employee_tbl LIMIT 5", schema_path=tampered)
        assert exc_info.value.code == "blocked_column"
    finally:
        clear_guard_schema_cache()


def test_mixed_case_and_backtick_identifiers_enforced_without_bypass():
    # Valid mixed-case backticked & bare queries against lowercase static schema
    ok_unaliased = validate_sql(
        "SELECT `Organization_Id`, `ORG_CODE` FROM `Organization_Tbl` WHERE `Org_Status` = '1' LIMIT 5"
    )
    assert "LIMIT 5" in ok_unaliased

    ok_aliased = validate_sql(
        "SELECT e.`FIRST_NAME`, e.`Unit_Id` FROM `EMPLOYEE_TBL` e LIMIT 5"
    )
    assert "LIMIT 5" in ok_aliased

    # Invalid column on aliased backticked uppercase table MUST NOT bypass validation
    with pytest.raises(SQLValidationError) as exc_bad:
        validate_sql("SELECT e.`Nonexistent_Col`, e.`FIRST_NAME` FROM `EMPLOYEE_TBL` e")
    assert exc_bad.value.code == "unknown_column"

    # Sensitive column inside backticks + uppercase MUST still be blocked_column
    with pytest.raises(SQLValidationError) as exc_blk:
        validate_sql("SELECT e.`Password` FROM `EMPLOYEE_TBL` e")
    assert exc_blk.value.code == "blocked_column"


def test_reviewed_exclusions_export_drift_and_draft_reset_lifecycle(tmp_path: Path):
    schema_file = tmp_path / "allowed_schema.json"
    review_file = tmp_path / "allowed_schema_review.txt"

    live_sample = {
        "employee_tbl": {
            "employee_id": {"data_type": "bigint", "column_type": "bigint", "pk": True},
            "first_name": {"data_type": "varchar", "column_type": "varchar(255)", "pk": False},
            "personal_note": {"data_type": "varchar", "column_type": "varchar(255)", "pk": False},
        },
        "organization_tbl": {
            "organization_id": {"data_type": "bigint", "column_type": "bigint", "pk": True},
            "status_enum": {"data_type": "enum", "column_type": "enum('A','B')", "pk": False},
        },
    }

    # Initial export writes _status=DRAFT
    payload, _ = export_schema(
        schema_path=schema_file, review_path=review_file, live_tables=live_sample
    )
    assert payload["_status"] == "DRAFT"
    assert "personal_note" in payload["tables"]["employee_tbl"]

    # Reviewer marks REVIEWED and adds `personal_note` to reviewed_exclusions
    payload["_status"] = "REVIEWED"
    payload["reviewed_exclusions"] = {"employee_tbl": ["personal_note"]}
    schema_file.write_text(json.dumps(payload, indent=2), encoding="utf-8")

    # Re-export excludes `personal_note` from tables and resets _status to DRAFT because tables changed
    payload2, _ = export_schema(
        schema_path=schema_file, review_path=review_file, live_tables=live_sample
    )
    assert "personal_note" not in payload2["tables"]["employee_tbl"]
    assert payload2["reviewed_exclusions"] == {"employee_tbl": ["personal_note"]}
    assert payload2["_status"] == "DRAFT"

    # --check honors reviewed_exclusions -> 0 drift even though live_sample has personal_note
    assert check_schema_drift(schema_path=schema_file, live_tables=live_sample) == []

    # Reviewer marks REVIEWED and re-runs export without schema changes -> _status stays REVIEWED
    payload2["_status"] = "REVIEWED"
    schema_file.write_text(json.dumps(payload2, indent=2), encoding="utf-8")
    payload3, _ = export_schema(
        schema_path=schema_file, review_path=review_file, live_tables=live_sample
    )
    assert payload3["_status"] == "REVIEWED"
    assert payload3["reviewed_exclusions"] == {"employee_tbl": ["personal_note"]}

    # Unreviewed new column in DB is caught as drift
    live_with_new = {
        **live_sample,
        "organization_tbl": {
            **live_sample["organization_tbl"],
            "new_unreviewed_col": {"data_type": "varchar", "column_type": "varchar(50)", "pk": False},
        },
    }
    diffs = check_schema_drift(schema_path=schema_file, live_tables=live_with_new)
    assert any("new_unreviewed_col" in d for d in diffs)

    # enum(...) type cleaned to VARCHAR in sqlglot schema never raises
    sqlglot_sch, _, _ = build_sqlglot_schema_and_overlays(schema_file)
    assert sqlglot_sch["organization_tbl"]["status_enum"] == "VARCHAR"


def test_two_tier_pii_scanner_precision_and_review_ordering():
    # Tier 1 catches distinctive substrings; Tier 2 catches token boundaries without false positives
    for col in (
        "pannumber",
        "emailid",
        "driver_phoneno",
        "idproof_type",
        "id_prooftype",
        "t_codepin",
        "aadhar_no",
        "pan_no",
        "pin_code",
        "emp_otp",
        "dob",
        "visa_type",
    ):
        assert match_pii_column(col), f"Expected PII review flag on '{col}'"

    assert match_pii_column("company") == []
    assert match_pii_column("company_name") == []
    assert match_pii_column("organization_name") == []

    ordered = sort_tables_for_review(
        ["tbl_events", "visiting_details", "contractor_worker_tbl", "visitor_tbl", "employee_tbl", "access_privilege"]
    )
    assert ordered[:4] == ["employee_tbl", "visitor_tbl", "visiting_details", "contractor_worker_tbl"]


def test_require_reviewed_schema_startup_gate(tmp_path: Path, caplog):
    schema_file = tmp_path / "allowed_schema.json"
    schema_file.write_text(
        json.dumps(
            {
                "_status": "DRAFT",
                "tables": {
                    "organization_tbl": {
                        "organization_id": {"data_type": "bigint", "column_type": "bigint", "pk": True}
                    }
                },
                "reviewed_exclusions": {},
            }
        ),
        encoding="utf-8",
    )

    with caplog.at_level(logging.WARNING):
        cat = SchemaCatalogService(schema_path=schema_file).get_catalog(
            force_refresh=True,
            settings=Settings(REQUIRE_REVIEWED_SCHEMA=False),
        )
    assert cat.status == "DRAFT"
    assert "not 'REVIEWED'" in caplog.text

    with pytest.raises(RuntimeError, match="REQUIRE_REVIEWED_SCHEMA"):
        SchemaCatalogService(schema_path=schema_file).get_catalog(
            force_refresh=True,
            settings=Settings(REQUIRE_REVIEWED_SCHEMA=True),
        )

    # Marking REVIEWED allows REQUIRE_REVIEWED_SCHEMA=True cleanly
    reviewed_data = json.loads(schema_file.read_text(encoding="utf-8"))
    reviewed_data["_status"] = "REVIEWED"
    schema_file.write_text(json.dumps(reviewed_data), encoding="utf-8")
    cat_ok = SchemaCatalogService(schema_path=schema_file).get_catalog(
        force_refresh=True,
        settings=Settings(REQUIRE_REVIEWED_SCHEMA=True),
    )
    assert cat_ok.status == "REVIEWED"


def test_sanitize_sql_mode_and_pool_connect_hook(monkeypatch, caplog):
    cleaned = sanitize_sql_mode("STRICT_TRANS_TABLES,ANSI_QUOTES,NO_BACKSLASH_ESCAPES,ONLY_FULL_GROUP_BY")
    assert cleaned == "STRICT_TRANS_TABLES,ONLY_FULL_GROUP_BY"
    assert sanitize_sql_mode("ONLY_FULL_GROUP_BY,NO_ZERO_DATE") == "ONLY_FULL_GROUP_BY,NO_ZERO_DATE"

    # Simulate DBAPI connection returning ANSI_QUOTES + NO_BACKSLASH_ESCAPES
    executed: list[tuple[str, object]] = []

    class FakeCursor:
        def __init__(self):
            self.last_stmt = ""

        def execute(self, stmt: str, params=None):
            self.last_stmt = stmt
            executed.append((stmt, params))

        def fetchone(self):
            if "PRAGMA read_uncommitted" in self.last_stmt:
                return (0,)
            return ("STRICT_TRANS_TABLES,ANSI_QUOTES,NO_BACKSLASH_ESCAPES",)

        def fetchall(self):
            return []

        def close(self):
            pass

    class FakeDbapiConn:
        def cursor(self):
            return FakeCursor()

        def create_function(self, *_args, **_kwargs):
            pass

        def rollback(self):
            pass

        def commit(self):
            pass

        def close(self):
            pass

    configure_session_sql_mode(FakeDbapiConn())
    assert executed == [
        ("SELECT @@SESSION.sql_mode", None),
        ("SET SESSION sql_mode = %s", ("STRICT_TRANS_TABLES",)),
    ]

    # Verify attach_pool_sql_mode_listener fires on SQLAlchemy pool connect events
    from sqlalchemy import create_engine

    executed.clear()
    engine = create_engine("sqlite://", creator=lambda: FakeDbapiConn())
    attach_pool_sql_mode_listener(engine)
    conn = engine.connect()
    conn.close()
    engine.dispose()
    assert ("SET SESSION sql_mode = %s", ("STRICT_TRANS_TABLES",)) in executed

    # Verify global @@GLOBAL.sql_mode check logs warning when unsafe mode is present
    from app.db import check_global_sql_mode

    class FakeScalarResult:
        def scalar(self):
            return "STRICT_TRANS_TABLES,ANSI_QUOTES"

    class FakeGlobalConn:
        def exec_driver_sql(self, _sql: str):
            pass

        def execute(self, _stmt):
            return FakeScalarResult()

        def rollback(self):
            pass

        def __enter__(self):
            return self

        def __exit__(self, *_args):
            pass

    monkeypatch.setattr("app.db.get_engine", lambda _s=None: SimpleNamespace(connect=lambda: FakeGlobalConn()))
    with caplog.at_level(logging.WARNING):
        mode_val = check_global_sql_mode()
    assert "ANSI_QUOTES" in (mode_val or "")
    assert "ANSI_QUOTES" in caplog.text


def test_golden_corpus_ast_roundtrip_and_idempotence():
    assert len(VALID_QUERY_CORPUS) >= 40
    for idx, entry in enumerate(VALID_QUERY_CORPUS):
        raw_sql = entry["sql"]
        regenerated = validate_sql(raw_sql)
        expected_ast = _make_expected_with_limit(raw_sql)
        actual_ast = parse_one(regenerated, read="mysql")
        assert actual_ast == expected_ast, f"Corpus AST mismatch [{idx}] ({entry['source']}): {regenerated}"
        assert validate_sql(regenerated) == regenerated, f"Idempotence failed [{idx}]: {regenerated}"


@pytest.mark.skipif(
    os.getenv("RUN_LIVE_TESTS") != "1",
    reason="Set RUN_LIVE_TESTS=1 to run golden corpus execution against local MySQL.",
)
def test_live_mysql_golden_corpus_acceptance_and_session_sql_mode():
    # Confirm live pooled connection strips ANSI_QUOTES & NO_BACKSLASH_ESCAPES
    _, mode_rows, _ = execute_readonly_query("SELECT @@SESSION.sql_mode AS mode_str")
    assert len(mode_rows) == 1
    active_modes = {
        m.strip().upper()
        for m in str(mode_rows[0]["mode_str"] or "").split(",")
        if m.strip()
    }
    assert "ANSI_QUOTES" not in active_modes
    assert "NO_BACKSLASH_ESCAPES" not in active_modes

    for idx, entry in enumerate(VALID_QUERY_CORPUS):
        regenerated = validate_sql(entry["sql"])
        cols, _rows, elapsed_ms = execute_readonly_query(regenerated)
        assert cols, f"Empty column list on corpus[{idx}]: {regenerated}"
        assert elapsed_ms >= 0
