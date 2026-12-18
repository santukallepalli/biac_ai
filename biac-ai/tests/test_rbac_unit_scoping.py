"""Offline unit and API tests for Phase 1 dynamic RBAC and AST unit-level data scoping."""

from __future__ import annotations

import json
from types import SimpleNamespace

import pytest
from fastapi.testclient import TestClient

import app.main as main_module
from app.ai_service import (
    AIService,
    build_step1_system_instruction,
    build_step2_system_instruction,
)
from app.audit import AuditLogger
from app.config import Settings
from app.db import (
    COMMON_LOOKUP_TABLES,
    MODULE_TABLES_MAP,
    RBACAccessError,
    SUPER_ADMIN_ROLE_ID,
    UserAccessContext,
    resolve_user_access,
)
from app.schema_catalog import SchemaCatalogService
from app.sql_guard import SQLValidationError, validate_sql


def _rbac_settings(**overrides) -> Settings:
    defaults = dict(
        GEMINI_API_KEY="mock-key",
        GEMINI_MODEL="gemini-2.5-flash",
        GEMINI_FALLBACK_MODEL="gemini-3.5-flash",
        REQUIRE_REVIEWED_SCHEMA=False,
        EXPOSE_SQL_IN_RESPONSE=False,
        ALLOWED_ORIGINS="http://localhost:4200",
        TRUSTED_PROXIES="127.0.0.1,::1,testclient",
        RBAC_ENABLED=True,
        RBAC_ALLOWED_ROLE_IDS="",
        JWT_AUTH_ENABLED=False,
        JWT_SECRET_KEY="",
    )
    defaults.update(overrides)
    return Settings(_env_file=None, **defaults)


class _FakeResult:
    def __init__(self, row: dict | None = None, rows: list[tuple] | None = None) -> None:
        self._row = row
        self._rows = rows or []

    def mappings(self) -> "_FakeResult":
        return self

    def first(self) -> dict | None:
        return self._row

    def fetchall(self) -> list[tuple]:
        return self._rows


class _FakeConnection:
    def __init__(self, user_rows: dict[int, dict], priv_rows: dict[int, list[int]]) -> None:
        self._user_rows = user_rows
        self._priv_rows = priv_rows
        self.driver_sql_calls: list[str] = []
        self.rolled_back = False

    def __enter__(self) -> "_FakeConnection":
        return self

    def __exit__(self, exc_type, exc, tb) -> None:
        return None

    def exec_driver_sql(self, sql: str) -> None:
        self.driver_sql_calls.append(sql)

    def execute(self, stmt, params: dict | None = None) -> _FakeResult:
        sql_txt = str(stmt)
        params = params or {}
        if "FROM employee_tbl" in sql_txt:
            emp_id = int(params["employee_id"])
            row = self._user_rows.get(emp_id)
            if row and str(row.get("active_status", "")).strip().lower() == "true":
                return _FakeResult(row=row)
            return _FakeResult(row=None)
        if "FROM access_privilege" in sql_txt:
            role_id = int(params["role_id"])
            mids = self._priv_rows.get(role_id, [])
            return _FakeResult(rows=[(m,) for m in mids])
        raise AssertionError(f"Unexpected SQL in FakeConnection: {sql_txt}")

    def rollback(self) -> None:
        self.rolled_back = True


class _FakeEngine:
    def __init__(self, user_rows: dict[int, dict], priv_rows: dict[int, list[int]]) -> None:
        self._user_rows = user_rows
        self._priv_rows = priv_rows

    def connect(self) -> _FakeConnection:
        return _FakeConnection(self._user_rows, self._priv_rows)


def _visitor_allowed_tables() -> set[str]:
    return set(MODULE_TABLES_MAP[15]) | set(COMMON_LOOKUP_TABLES)


def _vehicle_allowed_tables() -> set[str]:
    return set(MODULE_TABLES_MAP[16]) | set(COMMON_LOOKUP_TABLES)


# ---------------------------------------------------------------------------
# Config & RBAC Resolver Tests
# ---------------------------------------------------------------------------


def test_rbac_config_defaults_and_allowlist_parsing(monkeypatch):
    monkeypatch.delenv("RBAC_ENABLED", raising=False)
    monkeypatch.delenv("RBAC_ALLOWED_ROLE_IDS", raising=False)
    defaults = Settings(_env_file=None)
    assert defaults.RBAC_ENABLED is True
    assert defaults.RBAC_ALLOWED_ROLE_IDS == ""
    assert defaults.rbac_allowed_role_ids_set == frozenset({SUPER_ADMIN_ROLE_ID})

    custom = Settings(_env_file=None, RBAC_ENABLED=True, RBAC_ALLOWED_ROLE_IDS="213, 180, 215")
    assert custom.RBAC_ENABLED is True
    assert custom.rbac_allowed_role_ids_set == frozenset({213, 180, 215})

    for bad_raw in ("213, bad", "0", "-5", "213,,180"):
        bad_cfg = Settings(_env_file=None, RBAC_ENABLED=True, RBAC_ALLOWED_ROLE_IDS=bad_raw)
        with pytest.raises(ValueError, match="RBAC_ALLOWED_ROLE_IDS"):
            _ = bad_cfg.rbac_allowed_role_ids_set


def test_resolve_user_access_rollout_roles_and_fail_closed_checks(monkeypatch):
    fake_users = {
        221: {
            "employee_id": 221,
            "unit_id": 7,
            "role_id": SUPER_ADMIN_ROLE_ID,
            "active_status": "True",
            "first_name": "Super",
            "last_name": "Admin",
            "role_name": "Super Admin",
            "role_status": "1",
        },
        301: {
            "employee_id": 301,
            "unit_id": 1,
            "role_id": 213,
            "active_status": "True",
            "first_name": "Unit1",
            "last_name": "Sec",
            "role_name": "BAI-1 Unit Security",
            "role_status": "1",
        },
        302: {
            "employee_id": 302,
            "unit_id": 2,
            "role_id": 215,
            "active_status": "True",
            "first_name": "Unit2",
            "last_name": "Sec",
            "role_name": "BAI-2 Unit Security",
            "role_status": "1",
        },
        303: {
            "employee_id": 303,
            "unit_id": 3,
            "role_id": 5401,  # Historically named 'super admin' in DB, MUST NOT get scope="all"
            "active_status": "True",
            "first_name": "Alt",
            "last_name": "Admin",
            "role_name": "super admin",
            "role_status": "1",
        },
        304: {
            "employee_id": 304,
            "unit_id": 0,  # Invalid unit_id
            "role_id": 213,
            "active_status": "True",
            "first_name": "NoUnit",
            "last_name": "User",
            "role_name": "BAI-1 Unit Security",
            "role_status": "1",
        },
        305: {
            "employee_id": 305,
            "unit_id": 1,
            "role_id": 777,  # Only unmapped module
            "active_status": "True",
            "first_name": "Unmapped",
            "last_name": "User",
            "role_name": "Other Role",
            "role_status": "1",
        },
        306: {
            "employee_id": 306,
            "unit_id": 1,
            "role_id": 213,
            "active_status": "False",  # Inactive
            "first_name": "Old",
            "last_name": "User",
            "role_name": "BAI-1 Unit Security",
            "role_status": "1",
        },
        307: {
            "employee_id": 307,
            "unit_id": 1,
            "role_id": 888,
            "active_status": "True",
            "first_name": "DeadRole",
            "last_name": "User",
            "role_name": "Retired Role",
            "role_status": "0",
        },
    }
    fake_privs = {
        213: [15],
        215: [16, 32],
        5401: [14, 15],
        777: [99],
        888: [15],
    }
    monkeypatch.setattr("app.db.get_engine", lambda _cfg=None: _FakeEngine(fake_users, fake_privs))

    # 1. RBAC_ENABLED=False: Super Admin 174 allowed, non-174 (including 5401) denied
    off_cfg = _rbac_settings(RBAC_ENABLED=False)
    sa_ctx = resolve_user_access(221, settings=off_cfg)
    assert sa_ctx.scope == "all"
    assert sa_ctx.role_id == 174
    assert "tbl_events" in sa_ctx.allowed_tables
    assert "vehiclereg_tbl" in sa_ctx.allowed_tables

    for denied_id in (301, 303):
        with pytest.raises(RBACAccessError) as exc_info:
            resolve_user_access(denied_id, settings=off_cfg)
        assert exc_info.value.reason == "rbac_disabled_non_super_admin"

    # 2. RBAC_ENABLED=True + staged allowlist RBAC_ALLOWED_ROLE_IDS="213"
    canary_cfg = _rbac_settings(RBAC_ENABLED=True, RBAC_ALLOWED_ROLE_IDS="213")
    # Super Admin 174 still gets full scope even if not explicitly listed in allowlist
    assert resolve_user_access(221, settings=canary_cfg).scope == "all"

    u1_ctx = resolve_user_access(301, settings=canary_cfg)
    assert u1_ctx.scope == "unit"
    assert u1_ctx.unit_id == 1
    assert u1_ctx.modules == ("Visitor",)
    assert "visitor_tbl" in u1_ctx.allowed_tables
    assert "organization_tbl" in u1_ctx.allowed_tables
    assert "vehiclereg_tbl" not in u1_ctx.allowed_tables
    assert "tbl_events" not in u1_ctx.allowed_tables

    with pytest.raises(RBACAccessError) as exc_215:
        resolve_user_access(302, settings=canary_cfg)
    assert exc_215.value.reason == "role_not_allowlisted"

    with pytest.raises(RBACAccessError) as exc_5401:
        resolve_user_access(303, settings=canary_cfg)
    assert exc_5401.value.reason == "role_not_allowlisted"

    # 3. RBAC_ENABLED=True + blank allowlist fails closed to Super Admin 174 only
    blank_cfg = _rbac_settings(RBAC_ENABLED=True, RBAC_ALLOWED_ROLE_IDS="")
    assert resolve_user_access(221, settings=blank_cfg).scope == "all"
    for blocked_emp in (301, 302, 303):
        with pytest.raises(RBACAccessError) as exc_closed:
            resolve_user_access(blocked_emp, settings=blank_cfg)
        assert exc_closed.value.reason == "role_not_allowlisted"

    # 4. RBAC_ENABLED=True + explicit allowlist -> allowed active roles get strict unit scope
    ga_cfg = _rbac_settings(RBAC_ENABLED=True, RBAC_ALLOWED_ROLE_IDS="213, 215, 5401, 777, 888")
    u2_ctx = resolve_user_access(302, settings=ga_cfg)
    assert u2_ctx.scope == "unit"
    assert u2_ctx.unit_id == 2
    assert u2_ctx.modules == ("Vehicle", "Pass")
    assert "vehiclereg_tbl" in u2_ctx.allowed_tables
    assert "pass_transaction_tbl" in u2_ctx.allowed_tables
    assert "visitor_tbl" not in u2_ctx.allowed_tables

    # Role 5401 named 'super admin' MUST NEVER get scope="all"
    alt_ctx = resolve_user_access(303, settings=ga_cfg)
    assert alt_ctx.scope == "unit"
    assert alt_ctx.unit_id == 3
    assert "tbl_events" not in alt_ctx.allowed_tables
    assert "vehiclereg_tbl" not in alt_ctx.allowed_tables

    # Fail-closed edge cases
    with pytest.raises(RBACAccessError) as exc_unit:
        resolve_user_access(304, settings=ga_cfg)
    assert exc_unit.value.reason == "missing_unit_id"

    with pytest.raises(RBACAccessError) as exc_mod:
        resolve_user_access(305, settings=ga_cfg)
    assert exc_mod.value.reason == "no_mapped_modules"

    with pytest.raises(RBACAccessError) as exc_inact:
        resolve_user_access(306, settings=ga_cfg)
    assert exc_inact.value.reason == "inactive_or_missing_user"

    with pytest.raises(RBACAccessError) as exc_role:
        resolve_user_access(307, settings=ga_cfg)
    assert exc_role.value.reason == "inactive_or_missing_role"


# ---------------------------------------------------------------------------
# Schema Catalog Filtering Tests
# ---------------------------------------------------------------------------


def test_schema_catalog_filter_by_tables_does_not_mutate_cache():
    catalog = SchemaCatalogService().get_catalog(force_refresh=True, settings=_rbac_settings())
    full_count = catalog.table_count
    assert full_count >= 40

    visitor_tables = _visitor_allowed_tables()
    filtered = catalog.filter_by_tables(visitor_tables)

    assert catalog.table_count == full_count
    assert set(filtered.tables.keys()) <= visitor_tables
    assert "visitor_tbl" in filtered.tables
    assert "vehiclereg_tbl" not in filtered.tables

    rendered = filtered.render_prompt(unit_scope_id=1)
    assert "- visitor_tbl:" in rendered
    assert "- vehiclereg_tbl:" not in rendered
    assert "MANDATORY UNIT-LEVEL RBAC SCOPE (unit_id = 1)" in rendered


# ---------------------------------------------------------------------------
# Deterministic AST Unit-Scoping Guard Tests
# ---------------------------------------------------------------------------


@pytest.mark.parametrize(
    "sql",
    [
        "SELECT vd.visitor_id FROM visiting_details vd WHERE vd.visting_company_id = 1",
        "SELECT vd.visitor_id FROM visiting_details vd WHERE 1 = vd.visting_company_id",
        "SELECT vd.visitor_id FROM visiting_details vd WHERE vd.visting_company_id = '1'",
        "SELECT vd.visitor_id FROM visiting_details vd WHERE vd.visting_company_id IN (1)",
        (
            "SELECT v.visitor_full_name FROM visitor_tbl v "
            "INNER JOIN visiting_details vd ON v.visitor_id = vd.visitor_id "
            "WHERE vd.visting_company_id = 1"
        ),
        (
            "SELECT v.visitor_full_name FROM visiting_details vd "
            "LEFT JOIN visitor_tbl v ON vd.visitor_id = v.visitor_id "
            "WHERE vd.visting_company_id = 1"
        ),
        (
            "SELECT vs.visiting_schedule_id FROM visiting_schedule_tbl vs "
            "INNER JOIN visitor_gate_transaction_tbl vgt ON vs.visiting_schedule_id = vgt.visiting_schedule_id "
            "WHERE vgt.unit_id = 1"
        ),
        (
            "SELECT av.person_name FROM additional_visitor_tbl av "
            "INNER JOIN visiting_details vd ON av.visitor_id = vd.visitor_id "
            "WHERE vd.visting_company_id = 1"
        ),
        (
            "SELECT COUNT(*) AS cnt FROM visiting_details vd "
            "WHERE vd.visting_company_id = 1 "
            "AND EXISTS (SELECT 1 FROM visitor_tbl v WHERE v.visitor_id = vd.visitor_id)"
        ),
        (
            "SELECT vd.visitor_id FROM visiting_details vd "
            "WHERE (vd.visitor_type = '1' OR vd.visitor_type = '5') AND vd.visting_company_id = 1"
        ),
        "SELECT organization_name FROM organization_tbl WHERE organization_id = 1",
        "SELECT config_val FROM config_tbl WHERE active_status = '1'",
    ],
)
def test_sql_guard_allows_valid_visitor_unit_scoped_queries(sql: str):
    out = validate_sql(
        sql,
        allowed_tables=_visitor_allowed_tables(),
        required_unit_id=1,
    )
    assert out


def test_sql_guard_allows_valid_vehicle_left_join_and_route_trans():
    left_join_sql = (
        "SELECT vr.vehicle_reg_no, vi.insurance_valid_upto "
        "FROM vehiclereg_tbl vr "
        "LEFT JOIN vehicle_insurance_tbl vi ON vr.vehiclereg_id = vi.vehiclereg_id AND vi.unit_id = 3 "
        "WHERE vr.unit_id = 3"
    )
    assert validate_sql(left_join_sql, allowed_tables=_vehicle_allowed_tables(), required_unit_id=3)

    route_sql = (
        "SELECT rt.route_trans_id "
        "FROM route_trans_tbl rt "
        "INNER JOIN route_master_tbl rm ON rt.route_id = rm.route_id "
        "WHERE rm.unid_id = 3"
    )
    assert validate_sql(route_sql, allowed_tables=_vehicle_allowed_tables(), required_unit_id=3)

    lookup_sql = (
        "SELECT vr.vehicle_reg_no, vtm.vehicle_type "
        "FROM vehiclereg_tbl vr "
        "LEFT JOIN vehicle_type_master_tbl vtm ON vr.vehicle_type = vtm.vehicle_type_id "
        "WHERE vr.unit_id = 3"
    )
    assert validate_sql(lookup_sql, allowed_tables=_vehicle_allowed_tables(), required_unit_id=3)


@pytest.mark.parametrize(
    "sql,expected_code",
    [
        ("SELECT vehiclereg_id FROM vehiclereg_tbl WHERE unit_id = 1", "rbac_table_forbidden"),
        ("SELECT t_card FROM tbl_events LIMIT 5", "unit_scope_unsupported"),
        ("SELECT vehicle_no FROM vehicle_tbl LIMIT 5", "unit_scope_unsupported"),
        ("SELECT visitor_id FROM visiting_details WHERE visting_company_id = 999", "unit_scope_violation"),
        (
            "SELECT visitor_id FROM visiting_details WHERE visting_company_id = 1 OR visting_company_id = 999",
            "unit_scope_violation",
        ),
        (
            "SELECT visitor_id FROM visiting_details WHERE visting_company_id = 1 OR 1 = 1",
            "unit_scope_violation",
        ),
        ("SELECT visitor_id FROM visiting_details WHERE visting_company_id != 999", "unit_scope_violation"),
        ("SELECT visitor_id FROM visiting_details WHERE visting_company_id IN (1, 999)", "unit_scope_violation"),
        ("SELECT visitor_id FROM visiting_details WHERE NOT (visting_company_id = 2)", "unit_scope_violation"),
        ("SELECT visitor_id FROM visitor_tbl", "unit_scope_required"),
        ("SELECT organization_name FROM organization_tbl", "unit_scope_required"),
        (
            "SELECT visitor_id FROM visiting_details WHERE visting_company_id = 1 "
            "AND visitor_id IN (SELECT visitor_id FROM visitor_tbl)",
            "unit_scope_required",
        ),
        (
            "SELECT visitor_id FROM visiting_details WHERE visting_company_id = 1 "
            "UNION ALL SELECT visitor_id FROM visiting_details",
            "unit_scope_required",
        ),
        (
            "WITH all_vd AS (SELECT visitor_id FROM visiting_details) SELECT visitor_id FROM all_vd",
            "unit_scope_required",
        ),
        (
            "SELECT v.visitor_full_name FROM visitor_tbl v "
            "LEFT JOIN visiting_details vd ON v.visitor_id = vd.visitor_id AND vd.visting_company_id = 1",
            "unit_scope_required",
        ),
        (
            "SELECT v.visitor_full_name FROM visitor_tbl v "
            "LEFT JOIN visiting_details vd ON v.visitor_id = vd.visitor_id "
            "WHERE vd.visting_company_id = 1",
            "unit_scope_required",
        ),
        (
            "SELECT v.visitor_full_name FROM visiting_details vd "
            "RIGHT JOIN visitor_tbl v ON vd.visitor_id = v.visitor_id "
            "WHERE vd.visting_company_id = 1",
            "unit_scope_required",
        ),
        (
            "SELECT vd.visitor_id, (SELECT v.visitor_full_name FROM visitor_tbl v LIMIT 1) AS leaked "
            "FROM visiting_details vd WHERE vd.visting_company_id = 1",
            "unit_scope_required",
        ),
    ],
)
def test_sql_guard_blocks_rbac_and_unit_scope_bypasses(sql: str, expected_code: str):
    with pytest.raises(SQLValidationError) as exc_info:
        validate_sql(
            sql,
            allowed_tables=_visitor_allowed_tables(),
            required_unit_id=1,
        )
    assert exc_info.value.code == expected_code


# ---------------------------------------------------------------------------
# FastAPI /access, /chat, Repair, and Audit Integration Tests
# ---------------------------------------------------------------------------


def test_get_access_endpoint_returns_expected_metadata(monkeypatch):
    monkeypatch.setattr(main_module, "check_db_health", lambda _s=None: True)
    monkeypatch.setattr(main_module, "check_global_sql_mode", lambda _s=None: "")
    monkeypatch.setattr(main_module, "settings", _rbac_settings(RBAC_ENABLED=True))

    def _fake_resolve(emp_id: int, settings=None, allowed_schema_tables=None) -> UserAccessContext:
        if emp_id == 221:
            return UserAccessContext(
                employee_id=221,
                role_id=174,
                role_name="Super Admin",
                unit_id=7,
                scope="all",
                modules=("Admin", "Visitor", "Vehicle", "Vendor", "Pass"),
                module_ids=(14, 15, 16, 31, 32),
                allowed_tables=frozenset({"visitor_tbl", "vehiclereg_tbl", "tbl_events"}),
            )
        if emp_id == 301:
            return UserAccessContext(
                employee_id=301,
                role_id=213,
                role_name="BAI-1 Unit Security",
                unit_id=1,
                scope="unit",
                modules=("Visitor", "Pass"),
                module_ids=(15, 32),
                allowed_tables=frozenset(_visitor_allowed_tables()),
            )
        raise RBACAccessError(
            "role_not_allowlisted",
            "Role not enabled yet.",
            role_id=215,
            role_name="BAI-2 Unit Security",
            unit_id=2,
        )

    monkeypatch.setattr(main_module, "resolve_user_access", _fake_resolve)

    with TestClient(main_module.app) as client:
        r_missing = client.get("/biac-ai/access")
        assert r_missing.status_code == 200
        assert r_missing.json() == {
            "allowed": False,
            "roleId": None,
            "roleName": None,
            "unitId": None,
            "scope": None,
            "modules": [],
            "reason": "missing_employee_id",
        }

        r_super = client.get("/biac-ai/access", params={"employeeId": 221})
        assert r_super.status_code == 200
        assert r_super.json()["allowed"] is True
        assert r_super.json()["scope"] == "all"
        assert r_super.json()["roleId"] == 174

        r_unit = client.get("/biac-ai/access", params={"employeeId": 301})
        assert r_unit.status_code == 200
        assert r_unit.json() == {
            "allowed": True,
            "roleId": 213,
            "roleName": "BAI-1 Unit Security",
            "unitId": 1,
            "scope": "unit",
            "modules": ["Visitor", "Pass"],
            "reason": None,
        }

        r_denied = client.get("/biac-ai/access", params={"employeeId": 302})
        assert r_denied.status_code == 200
        assert r_denied.json() == {
            "allowed": False,
            "roleId": 215,
            "roleName": "BAI-2 Unit Security",
            "unitId": 2,
            "scope": None,
            "modules": [],
            "reason": "role_not_allowlisted",
        }


def test_chat_unit_scoped_pipeline_blocks_and_repairs_and_audits(
    monkeypatch, _isolate_rate_limiter_and_audit_log
):
    audit_log: AuditLogger = _isolate_rate_limiter_and_audit_log
    db_calls: list[str] = []
    prompt_seen: list[str] = []

    class _UnitChatModels:
        def __init__(self) -> None:
            self.mode = "ok"
            self.step1_calls = 0

        def generate_content(self, *, model, contents, config):
            if getattr(config, "response_mime_type", None) == "application/json":
                self.step1_calls += 1
                prompt_seen.append(contents)
                if self.mode == "ok":
                    return SimpleNamespace(
                        text='{"can_answer": true, "sql": "SELECT COUNT(*) AS cnt FROM visiting_details WHERE visting_company_id = 1", "reason": "count visitors"}'
                    )
                if self.mode == "forbidden_table":
                    return SimpleNamespace(
                        text='{"can_answer": true, "sql": "SELECT COUNT(*) AS cnt FROM vehiclereg_tbl WHERE unit_id = 1", "reason": "vehicles"}'
                    )
                if self.mode == "cross_unit":
                    return SimpleNamespace(
                        text='{"can_answer": true, "sql": "SELECT COUNT(*) AS cnt FROM visiting_details WHERE visting_company_id = 999", "reason": "other unit"}'
                    )
                if self.mode == "repair_missing_scope":
                    if self.step1_calls == 1:
                        return SimpleNamespace(
                            text='{"can_answer": true, "sql": "SELECT COUNT(*) AS cnt FROM visiting_details", "reason": "forgot unit"}'
                        )
                    return SimpleNamespace(
                        text='{"can_answer": true, "sql": "SELECT COUNT(*) AS cnt FROM visiting_details WHERE visting_company_id = 1", "reason": "added unit filter"}'
                    )
            return SimpleNamespace(text="There are 12 visitor records in Unit 1.")

    models = _UnitChatModels()
    monkeypatch.setattr(main_module, "check_db_health", lambda _s=None: True)
    monkeypatch.setattr(main_module, "check_global_sql_mode", lambda _s=None: "")
    monkeypatch.setattr(
        main_module,
        "settings",
        _rbac_settings(RBAC_ENABLED=True, EXPOSE_SQL_IN_RESPONSE=True, RBAC_ALLOWED_ROLE_IDS="213"),
    )
    monkeypatch.setattr(main_module, "ai_service", AIService(client=SimpleNamespace(models=models)))

    def _fake_resolve(emp_id: int, settings=None, allowed_schema_tables=None) -> UserAccessContext:
        if emp_id == 301:
            return UserAccessContext(
                employee_id=301,
                role_id=213,
                role_name="BAI-1 Unit Security",
                unit_id=1,
                scope="unit",
                modules=("Visitor",),
                module_ids=(15,),
                allowed_tables=frozenset(_visitor_allowed_tables()),
            )
        raise RBACAccessError(
            "missing_unit_id",
            "Your account is missing a valid unit assignment.",
            role_id=213,
            role_name="BAI-1 Unit Security",
            unit_id=None,
        )

    monkeypatch.setattr(main_module, "resolve_user_access", _fake_resolve)

    def _fake_exec(sql: str, **kwargs):
        db_calls.append(sql)
        return (["cnt"], [{"cnt": 12}], 5)

    monkeypatch.setattr("app.ai_service.execute_readonly_query", _fake_exec)

    with TestClient(main_module.app) as client:
        # 1. Valid unit-scoped query: prompt must NOT expose vehiclereg_tbl
        r_ok = client.post(
            "/biac-ai/chat",
            json={"employeeId": 301, "question": "How many visitor entries today?"},
        )
        assert r_ok.status_code == 200
        assert r_ok.json()["rowCount"] == 1
        assert "- visitor_tbl:" in prompt_seen[0]
        assert "- vehiclereg_tbl:" not in prompt_seen[0]
        assert "MANDATORY UNIT-LEVEL RBAC SCOPE (unit_id = 1)" in prompt_seen[0]
        assert len(db_calls) == 1

        # 2. Forbidden module table: immediate block, zero DB execution
        models.mode = "forbidden_table"
        r_forbid = client.post(
            "/biac-ai/chat",
            json={"employeeId": 301, "question": "Show fleet vehicles"},
        )
        assert r_forbid.status_code == 200
        assert r_forbid.json()["sql"] is None
        assert len(db_calls) == 1

        # 3. Cross-unit query (unit 999): immediate block without repair pass, zero DB execution
        models.mode = "cross_unit"
        calls_before = models.step1_calls
        r_cross = client.post(
            "/biac-ai/chat",
            json={"employeeId": 301, "question": "Visitors in unit 999"},
        )
        assert r_cross.status_code == 200
        assert r_cross.json()["sql"] is None
        assert models.step1_calls == calls_before + 1
        assert len(db_calls) == 1

        # 4. Missing unit filter gets 1 automatic repair pass and succeeds
        models.mode = "repair_missing_scope"
        models.step1_calls = 0
        r_repair = client.post(
            "/biac-ai/chat",
            json={"employeeId": 301, "question": "Total visitor records"},
        )
        assert r_repair.status_code == 200
        assert models.step1_calls == 2
        assert "visting_company_id = 1" in r_repair.json()["sql"]
        assert len(db_calls) == 2

        # 5. Missing unit_id in DB -> HTTP 403
        r_403 = client.post(
            "/biac-ai/chat",
            json={"employeeId": 304, "question": "Total visitor records"},
        )
        assert r_403.status_code == 403

    entries = [
        json.loads(line)
        for line in audit_log.log_path.read_text(encoding="utf-8").splitlines()
    ]
    assert len(entries) == 5
    assert entries[0]["role_id"] == 213
    assert entries[0]["unit_id"] == 1
    assert entries[0]["scope"] == "unit"
    assert entries[0]["rbac_blocked"] is False

    assert entries[1]["status"] == "blocked"
    assert entries[1]["error_code"] == "rbac_table_forbidden"
    assert entries[1]["rbac_blocked"] is True

    assert entries[2]["status"] == "blocked"
    assert entries[2]["error_code"] == "unit_scope_violation"
    assert entries[2]["rbac_blocked"] is True

    assert entries[3]["status"] == "ok"
    assert entries[3]["rbac_blocked"] is False

    assert entries[4]["status"] == "blocked"
    assert entries[4]["error_code"] == "missing_unit_id"
    assert entries[4]["rbac_blocked"] is True


def test_system_prompt_injects_dynamic_role_and_omits_super_admin_for_unit_users(monkeypatch):
    unit_ctx = UserAccessContext(
        employee_id=234,
        role_id=213,
        role_name="BAI-1 Unit Security",
        unit_id=1,
        scope="unit",
        modules=("Visitor", "Vehicle", "Vendor", "Pass"),
        module_ids=(15, 16, 31, 32),
        allowed_tables=frozenset(_visitor_allowed_tables()),
    )
    super_ctx = UserAccessContext(
        employee_id=11,
        role_id=174,
        role_name="Super Admin",
        unit_id=1,
        scope="all",
        modules=("Admin", "Visitor", "Vehicle", "Vendor", "Pass"),
        module_ids=(14, 15, 16, 31, 32),
        allowed_tables=frozenset({"visitor_tbl", "vehiclereg_tbl", "tbl_events"}),
    )

    assert unit_ctx.is_super_admin is False
    assert super_ctx.is_super_admin is True

    sys1_unit = build_step1_system_instruction(unit_ctx)
    sys2_unit = build_step2_system_instruction(unit_ctx)

    for block in (sys1_unit, sys2_unit):
        assert "BAI-1 Unit Security" in block
        assert "Unit-Scoped (Unit 1 only)" in block
        assert "Visitor, Vehicle, Vendor, Pass" in block
        assert "Super Admin" not in block
        assert "super admin" not in block.lower()
        assert "174" not in block

    sys1_super = build_step1_system_instruction(super_ctx)
    assert "Super Admin" in sys1_super
    assert "All Units" in sys1_super
    assert "174" in sys1_super

    # Verify runtime answer_question passes role-scoped system_instruction and schema without Super Admin/174
    seen_configs: list[tuple[str, str]] = []

    class _RoleSpyModels:
        def generate_content(self, *, model, contents, config):
            seen_configs.append((config.system_instruction, contents))
            return SimpleNamespace(
                text='{"can_answer": false, "sql": null, "reason": "You are logged in as BAI-1 Unit Security scoped to Unit 1."}'
            )

    monkeypatch.setattr("app.ai_service.schema_catalog_service", SchemaCatalogService())
    svc = AIService(client=SimpleNamespace(models=_RoleSpyModels()))
    res = svc.answer_question(
        question="do you know my role",
        settings=_rbac_settings(),
        user_access=unit_ctx,
    )
    assert "BAI-1 Unit Security" in res.answer
    assert len(seen_configs) == 1
    sys_sent, user_sent = seen_configs[0]
    assert "BAI-1 Unit Security" in sys_sent
    assert "Super Admin" not in sys_sent
    assert "174" not in sys_sent
    assert "Super Admin" not in user_sent
    assert "174" not in user_sent


def test_admin_module_unit_role_empty_allowlist_scopes_employee_tbl(monkeypatch):
    fake_users = {
        410: {
            "employee_id": 410,
            "unit_id": 2,
            "role_id": 220,
            "active_status": "True",
            "first_name": "Unit2",
            "last_name": "Admin",
            "role_name": "BAI-2 Unit Admin",
            "role_status": "1",
        }
    }
    fake_privs = {220: [14]}
    monkeypatch.setattr("app.db.get_engine", lambda _cfg=None: _FakeEngine(fake_users, fake_privs))
    monkeypatch.setattr(main_module, "check_db_health", lambda _s=None: True)
    monkeypatch.setattr(main_module, "check_global_sql_mode", lambda _s=None: "")

    cfg = _rbac_settings(RBAC_ENABLED=True, RBAC_ALLOWED_ROLE_IDS="220", EXPOSE_SQL_IN_RESPONSE=True)
    ctx = resolve_user_access(410, settings=cfg)
    assert ctx.scope == "unit"
    assert ctx.unit_id == 2
    assert ctx.modules == ("Admin",)
    assert "employee_tbl" in ctx.allowed_tables
    assert "role" in ctx.allowed_tables
    assert "config_tbl" in ctx.allowed_tables
    assert "visitor_tbl" not in ctx.allowed_tables

    # Same-unit employee_tbl + global role lookup succeeds; cross-unit employee_tbl is blocked
    db_calls: list[str] = []

    class _AdminModels:
        def __init__(self) -> None:
            self.sql = (
                "SELECT e.employee_id, e.first_name, r.role_name "
                "FROM employee_tbl e INNER JOIN role r ON e.role_id = r.role_id "
                "WHERE e.unit_id = 2"
            )

        def generate_content(self, *, model, contents, config):
            if getattr(config, "response_mime_type", None) == "application/json":
                return SimpleNamespace(
                    text=json.dumps({"can_answer": True, "sql": self.sql, "reason": "ok"})
                )
            return SimpleNamespace(text="Unit 2 staff summary.")

    models = _AdminModels()
    monkeypatch.setattr(main_module, "settings", cfg)
    monkeypatch.setattr(main_module, "ai_service", AIService(client=SimpleNamespace(models=models)))
    monkeypatch.setattr(
        "app.ai_service.execute_readonly_query",
        lambda sql, **kwargs: (db_calls.append(sql) or ["employee_id", "first_name", "role_name"], [{"employee_id": 410, "first_name": "Unit2", "role_name": "BAI-2 Unit Admin"}], 3),
    )

    with TestClient(main_module.app) as client:
        ok_resp = client.post("/biac-ai/chat", json={"employeeId": 410, "question": "Show my staff roles"})
        assert ok_resp.status_code == 200
        assert ok_resp.json()["rowCount"] == 1
        assert len(db_calls) == 1

        models.sql = "SELECT e.employee_id FROM employee_tbl e WHERE e.unit_id = 1"
        cross_resp = client.post("/biac-ai/chat", json={"employeeId": 410, "question": "Show Unit 1 staff"})
        assert cross_resp.status_code == 200
        assert cross_resp.json()["sql"] is None
        assert len(db_calls) == 1

        models.sql = "SELECT e.employee_id FROM employee_tbl e"
        unscoped_resp = client.post("/biac-ai/chat", json={"employeeId": 410, "question": "Show all staff"})
        assert unscoped_resp.status_code == 200
        assert unscoped_resp.json()["sql"] is None
        assert len(db_calls) == 1
