"""Comprehensive security hardening regression tests (config, CORS, TLS, SQL AST guards)."""

from __future__ import annotations

import json
import logging
from pathlib import Path
from types import SimpleNamespace

import pytest
from fastapi.testclient import TestClient

import app.main as main_module
from app.ai_service import AIService
from app.config import (
    DEFAULT_SUPER_ADMIN_ROLE_ID,
    Settings,
    parse_and_validate_allowed_origins,
    parse_rbac_allowed_role_ids,
    validate_startup_config,
)
from app.db import (
    authenticate_employee,
    dispose_engine,
    get_auth_engine,
    get_engine,
)
from app.sql_guard import SQLValidationError, validate_sql


def _hardened_settings(**overrides) -> Settings:
    defaults = dict(
        DB_HOST="localhost",
        DB_PORT=3306,
        DB_USER="biac_ai_ro",
        DB_PASSWORD="ro-test-password",
        DB_NAME="biac",
        DB_SSL_REQUIRED=False,
        DB_SSL_CA="",
        AUTH_DB_USER="biac_ai_auth",
        AUTH_DB_PASSWORD="auth-test-password",
        GEMINI_API_KEY="mock-key",
        GEMINI_MODEL="gemini-3.5-flash-lite",
        GEMINI_FALLBACK_MODEL="gemini-3.6-flash",
        ALLOWED_ORIGINS="https://biacone.com,http://localhost:4200",
        REQUIRE_REVIEWED_SCHEMA=False,
        EXPOSE_SQL_IN_RESPONSE=False,
        TRUSTED_PROXIES="127.0.0.1,::1,testclient",
        RBAC_ENABLED=True,
        RBAC_ALLOWED_ROLE_IDS="174",
        JWT_AUTH_ENABLED=True,
        JWT_SECRET_KEY="0123456789abcdef0123456789abcdef_secret_key",
    )
    defaults.update(overrides)
    return Settings(_env_file=None, **defaults)


# ---------------------------------------------------------------------------
# 1. Fail-Closed Defaults & Startup Validation
# ---------------------------------------------------------------------------


def test_fail_closed_defaults_and_gitignore(monkeypatch):
    for key in (
        "JWT_AUTH_ENABLED",
        "RBAC_ENABLED",
        "REQUIRE_REVIEWED_SCHEMA",
        "RBAC_ALLOWED_ROLE_IDS",
        "GEMINI_MODEL",
        "GEMINI_FALLBACK_MODEL",
        "MAX_OFFSET",
        "DB_SSL_REQUIRED",
        "DB_SSL_CA",
    ):
        monkeypatch.delenv(key, raising=False)

    defaults = Settings(_env_file=None)
    assert defaults.JWT_AUTH_ENABLED is True
    assert defaults.RBAC_ENABLED is True
    assert defaults.REQUIRE_REVIEWED_SCHEMA is True
    assert defaults.MAX_OFFSET == 500
    assert defaults.DB_SSL_REQUIRED is False
    assert defaults.DB_SSL_CA == ""
    assert defaults.GEMINI_MODEL == "gemini-3.5-flash-lite"
    assert defaults.GEMINI_FALLBACK_MODEL == "gemini-3.6-flash"
    assert defaults.rbac_allowed_role_ids_set == frozenset({DEFAULT_SUPER_ADMIN_ROLE_ID})

    gitignore_text = (Path(__file__).resolve().parent.parent / ".gitignore").read_text(
        encoding="utf-8"
    )
    assert "*.jsonl" in gitignore_text


def test_startup_validation_warns_on_blank_and_rejects_partial_auth_db_user(
    monkeypatch, caplog
):
    monkeypatch.setattr(main_module, "check_db_health", lambda _s=None: True)
    monkeypatch.setattr(main_module, "check_global_sql_mode", lambda _s=None: "")

    # 1. Both blank with JWT_AUTH_ENABLED=True -> allowed with non-secret startup warning
    blank_cfg = _hardened_settings(AUTH_DB_USER="", AUTH_DB_PASSWORD="", JWT_AUTH_ENABLED=True)
    with caplog.at_level(logging.WARNING, logger="app.config"):
        validate_startup_config(blank_cfg)
    assert "AUTH_DB_USER is not set; login verification is falling back to DB_USER." in caplog.text

    monkeypatch.setattr(main_module, "settings", blank_cfg)
    with TestClient(main_module.app) as client:
        assert client.get("/biac-ai/health").status_code == 200

    # 2. Both set (even if same as DB_USER) -> allowed without fallback warning
    caplog.clear()
    both_cfg = _hardened_settings(AUTH_DB_USER="biac_ai_auth", AUTH_DB_PASSWORD="pw")
    with caplog.at_level(logging.WARNING, logger="app.config"):
        validate_startup_config(both_cfg)
    assert "falling back to DB_USER" not in caplog.text

    # 3. Partial auth config (only one set) -> refused with ValueError
    for bad_overrides in (
        {"AUTH_DB_USER": "biac_ai_auth", "AUTH_DB_PASSWORD": ""},
        {"AUTH_DB_USER": "", "AUTH_DB_PASSWORD": "pw"},
    ):
        cfg = _hardened_settings(**bad_overrides)
        with pytest.raises(ValueError, match="AUTH_DB_"):
            validate_startup_config(cfg)

        monkeypatch.setattr(main_module, "settings", cfg)
        with pytest.raises(ValueError, match="AUTH_DB_"):
            with TestClient(main_module.app):
                pass


def test_cors_origin_validation_and_allow_credentials_false(monkeypatch):
    from fastapi import FastAPI

    # 1. Exact standalone '*' succeeds and passes startup validation
    assert parse_and_validate_allowed_origins("*") == ["*"]
    assert parse_and_validate_allowed_origins("  *  ") == ["*"]
    wildcard_cfg = _hardened_settings(ALLOWED_ORIGINS="*")
    assert wildcard_cfg.allowed_origins_list == ["*"]
    validate_startup_config(wildcard_cfg)

    # 2. Mixed wildcard lists, blanks, non-localhost plain HTTP, and invalid URLs fail closed
    for bad_origin in (
        "",
        "   ",
        ",",
        "https://biacone.com,*",
        "*,https://biacone.com",
        "*,*",
        "https://biacone.com, ",
        "https://*.biacone.com",
        "http://189.72.190.53:8085",
        "http://biacone.com",
        "ftp://biacone.com",
        "https://biacone.com/path",
    ):
        with pytest.raises(ValueError):
            parse_and_validate_allowed_origins(bad_origin)
        cfg = _hardened_settings(ALLOWED_ORIGINS=bad_origin)
        with pytest.raises(ValueError):
            validate_startup_config(cfg)

    valid_list = parse_and_validate_allowed_origins(
        "https://biacone.com, http://localhost:4200, http://127.0.0.1:4200"
    )
    assert valid_list == [
        "https://biacone.com",
        "http://localhost:4200",
        "http://127.0.0.1:4200",
    ]
    validate_startup_config(
        _hardened_settings(ALLOWED_ORIGINS="https://biacone.com,http://localhost:4200")
    )

    # 3. Credentials + wildcard guard rejects allow_credentials=True alongside '*'
    bad_app = FastAPI()
    with pytest.raises(ValueError, match="allow_credentials"):
        main_module.configure_cors_middleware(bad_app, ["*"], allow_credentials=True)

    # 4. Main FastAPI app boots cleanly with ALLOWED_ORIGINS=* and never enables allow_credentials
    monkeypatch.setattr(main_module, "check_db_health", lambda _s=None: True)
    monkeypatch.setattr(main_module, "check_global_sql_mode", lambda _s=None: "")
    monkeypatch.setattr(main_module, "settings", wildcard_cfg)
    with TestClient(main_module.app) as client:
        r_health = client.get("/biac-ai/health", headers={"Origin": "http://localhost:4200"})
        assert r_health.status_code == 200

    # 5. Deterministic preflight check with ALLOWED_ORIGINS=* & allow_credentials=False
    wildcard_app = FastAPI()
    main_module.configure_cors_middleware(wildcard_app, ["*"], allow_credentials=False)
    wildcard_app.include_router(main_module.router)
    with TestClient(wildcard_app) as wclient:
        pre = wclient.options(
            "/biac-ai/chat",
            headers={
                "Origin": "http://localhost:4200",
                "Access-Control-Request-Method": "POST",
                "Access-Control-Request-Headers": "authorization,content-type,x-skip-loader",
            },
        )
    assert pre.status_code == 200
    assert pre.headers.get("access-control-allow-origin") == "*"
    assert pre.headers.get("access-control-allow-credentials", "").lower() != "true"
    allow_hdrs = pre.headers.get("access-control-allow-headers", "").lower()
    assert "authorization" in allow_hdrs
    assert "x-skip-loader" in allow_hdrs


def test_rbac_allowlist_validation_strict_and_fail_closed():
    assert parse_rbac_allowed_role_ids("") == frozenset({174})
    assert parse_rbac_allowed_role_ids("   ") == frozenset({174})
    assert parse_rbac_allowed_role_ids("174, 213") == frozenset({174, 213})

    for bad_val in ("abc", "213, bad", "0", "-5", "174, -1", "213,,180", ","):
        with pytest.raises(ValueError, match="RBAC_ALLOWED_ROLE_IDS"):
            parse_rbac_allowed_role_ids(bad_val)
        with pytest.raises(ValueError, match="RBAC_ALLOWED_ROLE_IDS"):
            validate_startup_config(_hardened_settings(RBAC_ALLOWED_ROLE_IDS=bad_val))


# ---------------------------------------------------------------------------
# 2. MySQL TLS Enforcement & Dedicated Auth Engine Isolation
# ---------------------------------------------------------------------------


def test_mysql_tls_validation_and_verified_connect_args(tmp_path: Path, monkeypatch):
    # Blank or nonexistent or empty CA file must fail closed
    for bad_ca in ("", str(tmp_path / "missing-ca.pem"), str(tmp_path)):
        with pytest.raises(ValueError, match="DB_SSL_CA"):
            validate_startup_config(_hardened_settings(DB_SSL_REQUIRED=True, DB_SSL_CA=bad_ca))

    empty_ca = tmp_path / "empty.pem"
    empty_ca.write_bytes(b"")
    with pytest.raises(ValueError, match="DB_SSL_CA"):
        validate_startup_config(
            _hardened_settings(DB_SSL_REQUIRED=True, DB_SSL_CA=str(empty_ca))
        )

    valid_ca = tmp_path / "ca.pem"
    valid_ca.write_text("-----BEGIN CERTIFICATE-----\nMIIFAKECERT\n-----END CERTIFICATE-----\n", encoding="utf-8")
    cfg = _hardened_settings(DB_SSL_REQUIRED=True, DB_SSL_CA=str(valid_ca))
    validate_startup_config(cfg)

    recorded_engines: list[tuple[str, dict]] = []

    def _fake_create_engine(url: str, **kwargs):
        recorded_engines.append((url, kwargs.get("connect_args", {})))
        return SimpleNamespace(dispose=lambda: None, dialect=SimpleNamespace(name="mysql"))

    monkeypatch.setattr("app.db.create_engine", _fake_create_engine)
    monkeypatch.setattr("app.db.attach_pool_sql_mode_listener", lambda _eng: None)
    dispose_engine()
    try:
        get_engine(cfg)
        get_auth_engine(cfg)
    finally:
        dispose_engine()

    assert len(recorded_engines) == 2
    for url, cargs in recorded_engines:
        assert cargs["ssl_ca"] == str(valid_ca)
        assert cargs["ssl_verify_cert"] is True
        assert cargs["ssl_verify_identity"] is True
    assert "biac_ai_ro:" in recorded_engines[0][0]
    assert "biac_ai_auth:" in recorded_engines[1][0]


def test_get_auth_engine_falls_back_to_get_engine_when_blank_and_rejects_partial(
    monkeypatch,
):
    # 1. Partial config fails closed in both get_auth_engine and authenticate_employee
    for bad_cfg in (
        _hardened_settings(JWT_AUTH_ENABLED=False, AUTH_DB_USER="", AUTH_DB_PASSWORD="pw"),
        _hardened_settings(JWT_AUTH_ENABLED=False, AUTH_DB_USER="biac_ai_auth", AUTH_DB_PASSWORD=""),
    ):
        with pytest.raises(ValueError, match="AUTH_DB_"):
            get_auth_engine(bad_cfg)
        with pytest.raises(ValueError, match="AUTH_DB_"):
            authenticate_employee("admin", "secret", bad_cfg)

    # 2. Blank AUTH_DB_USER + AUTH_DB_PASSWORD reuses primary get_engine() pool; both set creates dedicated engine
    created_urls: list[str] = []

    def _fake_create_engine(url: str, **_kwargs):
        created_urls.append(url)
        return SimpleNamespace(dispose=lambda: None, dialect=SimpleNamespace(name="mysql"))

    monkeypatch.setattr("app.db.create_engine", _fake_create_engine)
    monkeypatch.setattr("app.db.attach_pool_sql_mode_listener", lambda _eng: None)
    dispose_engine()
    try:
        blank_cfg = _hardened_settings(AUTH_DB_USER="", AUTH_DB_PASSWORD="")
        primary_eng = get_engine(blank_cfg)
        fallback_auth_eng = get_auth_engine(blank_cfg)
        assert fallback_auth_eng is primary_eng
        assert len(created_urls) == 1

        dedicated_cfg = _hardened_settings(AUTH_DB_USER="biac_ai_auth", AUTH_DB_PASSWORD="auth-pw")
        dedicated_auth_eng = get_auth_engine(dedicated_cfg)
        assert dedicated_auth_eng is not primary_eng
        assert len(created_urls) == 2
        assert "biac_ai_ro:" in created_urls[0]
        assert "biac_ai_auth:" in created_urls[1]
    finally:
        dispose_engine()

    captured_sqls: list[str] = []

    class _FakeRes:
        def mappings(self):
            return self

        def first(self):
            return {"employee_id": 7}

    class _FakeConn:
        def __enter__(self):
            return self

        def __exit__(self, *_args):
            return None

        def exec_driver_sql(self, _sql: str):
            return None

        def execute(self, stmt, _params=None):
            captured_sqls.append(str(stmt))
            return _FakeRes()

        def rollback(self):
            return None

    monkeypatch.setattr("app.db.get_auth_engine", lambda _cfg=None: SimpleNamespace(connect=lambda: _FakeConn()))
    assert authenticate_employee("admin", "CaseSensitivePass!", _hardened_settings()) == 7
    assert captured_sqls and "CAST(e.password AS BINARY) = CAST(:password AS BINARY)" in captured_sqls[0]


# ---------------------------------------------------------------------------
# 3. SQL Guard Hardening: non_ascii_identifier, offset_exceeded, cartesian_join
# ---------------------------------------------------------------------------


@pytest.mark.parametrize(
    "bad_sql",
    [
        "SELECT ＵＳＥＲ()",
        "SELECT ＳＬＥＥＰ(5)",
        "SELECT ｖｉｓｉｔｏｒ_id FROM visitor_tbl",
        "SELECT `ｖｉｓｉｔｏｒ_id` FROM visitor_tbl",
        "SELECT visitor_id AS `రాము` FROM visitor_tbl",
        "SELECT a.visitor_id FROM visitor_tbl `ａ`",
    ],
)
def test_sql_guard_blocks_non_ascii_identifiers_and_functions(bad_sql: str):
    with pytest.raises(SQLValidationError) as exc_info:
        validate_sql(bad_sql)
    assert exc_info.value.code == "non_ascii_identifier"


def test_sql_guard_preserves_utf8_string_literals_and_blocks_non_ascii_without_repair(monkeypatch):
    literal_eq = "SELECT visitor_id FROM visitor_tbl WHERE visitor_full_name = 'రాము' LIMIT 10"
    validated = validate_sql(literal_eq)
    assert "'రాము'" in validated

    literal_like = "SELECT visitor_id FROM visitor_tbl WHERE visitor_full_name LIKE '%రాము%' LIMIT 10"
    assert "'%రాము%'" in validate_sql(literal_like)

    calls = 0
    db_called = False

    class _FullwidthModels:
        def generate_content(self, *, model, contents, config):
            nonlocal calls
            calls += 1
            return SimpleNamespace(
                text='{"can_answer": true, "sql": "SELECT ＵＳＥＲ()", "reason": "probe"}'
            )

    monkeypatch.setattr(
        "app.ai_service.execute_readonly_query",
        lambda *_a, **_kw: (_ for _ in ()).throw(AssertionError("DB must not execute")),
    )
    res = AIService(client=SimpleNamespace(models=_FullwidthModels())).answer_question(
        question="test",
        settings=_hardened_settings(RBAC_ENABLED=False, JWT_AUTH_ENABLED=False),
    )
    assert res.outcome_status == "blocked"
    assert res.error_code == "non_ascii_identifier"
    assert res.sql is None
    assert calls == 1  # Non-repairable: zero LLM retry calls


@pytest.mark.parametrize(
    "ok_sql",
    [
        "SELECT visitor_id FROM visitor_tbl LIMIT 10 OFFSET 0",
        "SELECT visitor_id FROM visitor_tbl LIMIT 10 OFFSET 500",
        "SELECT visitor_id FROM visitor_tbl LIMIT 500, 10",
    ],
)
def test_sql_guard_allows_offsets_within_cap(ok_sql: str):
    assert validate_sql(ok_sql)


@pytest.mark.parametrize(
    "bad_sql",
    [
        "SELECT visitor_id FROM visitor_tbl LIMIT 10 OFFSET 501",
        "SELECT visitor_id FROM visitor_tbl LIMIT 501, 10",
        "SELECT visitor_id FROM (SELECT visitor_id FROM visitor_tbl LIMIT 10 OFFSET 501) sub",
        "SELECT visitor_id FROM visitor_tbl LIMIT 10 OFFSET -1",
        "SELECT visitor_id FROM visitor_tbl LIMIT 10 OFFSET 1.5",
        "SELECT visitor_id FROM visitor_tbl LIMIT 10 OFFSET '10'",
    ],
)
def test_sql_guard_blocks_excessive_or_invalid_offsets(bad_sql: str):
    with pytest.raises(SQLValidationError) as exc_info:
        validate_sql(bad_sql)
    assert exc_info.value.code == "offset_exceeded"


def test_sql_guard_respects_custom_max_offset_and_is_retryable_in_ai_service(monkeypatch):
    with pytest.raises(SQLValidationError) as exc_info:
        validate_sql("SELECT visitor_id FROM visitor_tbl LIMIT 10 OFFSET 51", max_offset=50)
    assert exc_info.value.code == "offset_exceeded"

    step1_calls = 0

    class _OffsetRepairModels:
        def generate_content(self, *, model, contents, config):
            nonlocal step1_calls
            if getattr(config, "response_mime_type", None) == "application/json":
                step1_calls += 1
                if step1_calls == 1:
                    return SimpleNamespace(
                        text='{"can_answer": true, "sql": "SELECT visitor_id FROM visitor_tbl LIMIT 10 OFFSET 999", "reason": "page"}'
                    )
                return SimpleNamespace(
                    text='{"can_answer": true, "sql": "SELECT visitor_id FROM visitor_tbl LIMIT 10", "reason": "fixed offset"}'
                )
            return SimpleNamespace(text="Here are the first 10 visitors.")

    monkeypatch.setattr(
        "app.ai_service.execute_readonly_query",
        lambda sql, **kwargs: (["visitor_id"], [{"visitor_id": 1}], 2),
    )
    res = AIService(client=SimpleNamespace(models=_OffsetRepairModels())).answer_question(
        question="Show visitors",
        settings=_hardened_settings(RBAC_ENABLED=False, JWT_AUTH_ENABLED=False),
    )
    assert step1_calls == 2
    assert res.outcome_status == "ok"
    assert res.row_count == 1


@pytest.mark.parametrize(
    "cartesian_sql",
    [
        "SELECT o.organization_id FROM organization_tbl o CROSS JOIN organization_tbl o2",
        "SELECT o.organization_id FROM organization_tbl o CROSS JOIN organization_tbl o2 ON o.organization_id = o2.organization_id",
        "SELECT vd.visiting_details_id FROM visiting_details vd NATURAL JOIN visitor_tbl v",
        "SELECT vd.visiting_details_id FROM visiting_details vd, visitor_tbl v",
        "SELECT vd.visiting_details_id FROM visiting_details vd, visitor_tbl v WHERE vd.visting_company_id = 1",
        "SELECT vd.visiting_details_id FROM visiting_details vd, visitor_tbl v WHERE vd.visitor_id = v.visitor_id OR 1 = 1",
        "SELECT vd.visiting_details_id FROM visiting_details vd JOIN visitor_tbl v ON 1 = 1",
        "SELECT vd.visiting_details_id FROM visiting_details vd JOIN visitor_tbl v ON TRUE",
        "SELECT vd.visiting_details_id FROM visiting_details vd JOIN visitor_tbl v ON vd.visitor_id = v.visitor_id OR 1 = 1",
        "SELECT vd.visiting_details_id FROM visiting_details vd JOIN visitor_tbl v ON vd.visitor_id = vd.visitor_id",
        "SELECT vd.visiting_details_id FROM visiting_details vd JOIN visitor_tbl v ON v.visitor_id = v.visitor_id",
        "SELECT vd.visiting_details_id FROM visiting_details vd JOIN visitor_tbl v ON (vd.visitor_id = v.visitor_id OR 1 = 1) AND vd.visting_company_id = 1",
        (
            "SELECT vd.visiting_details_id FROM visiting_details vd "
            "JOIN visitor_tbl v ON vd.visitor_id = v.visitor_id "
            "JOIN organization_tbl o ON vd.visitor_id = v.visitor_id"
        ),
        (
            "SELECT vd.visiting_details_id FROM visiting_details vd, visitor_tbl v, organization_tbl o "
            "WHERE vd.visitor_id = v.visitor_id"
        ),
    ],
)
def test_sql_guard_blocks_cartesian_joins(cartesian_sql: str):
    with pytest.raises(SQLValidationError) as exc_info:
        validate_sql(cartesian_sql)
    assert exc_info.value.code == "cartesian_join"


@pytest.mark.parametrize(
    "valid_join_sql",
    [
        "SELECT vd.visiting_details_id, v.visitor_full_name FROM visiting_details vd INNER JOIN visitor_tbl v ON vd.visitor_id = v.visitor_id LIMIT 10",
        "SELECT vd.visiting_details_id, v.visitor_full_name FROM visiting_details vd LEFT JOIN visitor_tbl v ON (vd.visitor_id = v.visitor_id AND v.status = '1') LIMIT 10",
        "SELECT vd.visiting_details_id, v.visitor_full_name FROM visiting_details vd JOIN visitor_tbl v USING (visitor_id) LIMIT 10",
        "SELECT vd.visiting_details_id, v.visitor_full_name FROM visiting_details vd, visitor_tbl v WHERE vd.visitor_id = v.visitor_id LIMIT 10",
        (
            "SELECT vr.vehicle_reg_no, vd.vech_no FROM vehiclereg_tbl vr "
            "JOIN visiting_details vd ON UPPER(REPLACE(vr.vehicle_reg_no, ' ', '')) = UPPER(REPLACE(vd.vech_no, ' ', '')) LIMIT 10"
        ),
        (
            "SELECT vr.vehicle_reg_no, vtm.vehicle_type FROM vehiclereg_tbl vr "
            "LEFT JOIN vehicle_type_master_tbl vtm ON "
            "(CAST(vtm.vehicle_type_id AS CHAR) = vr.vehicle_type OR LOWER(vtm.vehicle_type) = LOWER(vr.vehicle_type)) "
            "LIMIT 10"
        ),
    ],
)
def test_sql_guard_allows_valid_conditioned_joins(valid_join_sql: str):
    assert validate_sql(valid_join_sql)


def test_cartesian_join_is_retryable_in_ai_service(monkeypatch):
    step1_calls = 0

    class _CartesianRepairModels:
        def generate_content(self, *, model, contents, config):
            nonlocal step1_calls
            if getattr(config, "response_mime_type", None) == "application/json":
                step1_calls += 1
                if step1_calls == 1:
                    return SimpleNamespace(
                        text='{"can_answer": true, "sql": "SELECT vd.visiting_details_id FROM visiting_details vd JOIN visitor_tbl v ON 1=1", "reason": "bad join"}'
                    )
                return SimpleNamespace(
                    text='{"can_answer": true, "sql": "SELECT vd.visiting_details_id FROM visiting_details vd JOIN visitor_tbl v ON vd.visitor_id = v.visitor_id LIMIT 10", "reason": "proper join"}'
                )
            return SimpleNamespace(text="Found 1 matching visit.")

    monkeypatch.setattr(
        "app.ai_service.execute_readonly_query",
        lambda sql, **kwargs: (["visiting_details_id"], [{"visiting_details_id": 42}], 3),
    )
    res = AIService(client=SimpleNamespace(models=_CartesianRepairModels())).answer_question(
        question="Show visits",
        settings=_hardened_settings(RBAC_ENABLED=False, JWT_AUTH_ENABLED=False),
    )
    assert step1_calls == 2
    assert res.outcome_status == "ok"
    assert res.row_count == 1
