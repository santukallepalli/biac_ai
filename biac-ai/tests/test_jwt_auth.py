"""Offline unit and FastAPI tests for Phase 3 HS256 JWT authentication."""

from __future__ import annotations

import base64
import json
import time
from types import SimpleNamespace

import pytest
from fastapi.testclient import TestClient

import app.main as main_module
from app.ai_service import AIService
from app.audit import AuditLogger
from app.auth import (
    JWTAuthConfigError,
    JWTVerificationError,
    create_access_token,
    extract_bearer_token,
    validate_jwt_startup_config,
    verify_access_token,
)
from app.config import Settings
from app.db import COMMON_LOOKUP_TABLES, MODULE_TABLES_MAP, UserAccessContext, authenticate_employee

TEST_JWT_SECRET = "0123456789abcdef0123456789abcdef_secret_key"


def _jwt_settings(**overrides) -> Settings:
    defaults = dict(
        DB_USER="biac_ai_ro",
        AUTH_DB_USER="biac_ai_auth",
        AUTH_DB_PASSWORD="auth-test-password",
        GEMINI_API_KEY="mock-key",
        GEMINI_MODEL="gemini-3.5-flash-lite",
        GEMINI_FALLBACK_MODEL="gemini-3.6-flash",
        REQUIRE_REVIEWED_SCHEMA=False,
        EXPOSE_SQL_IN_RESPONSE=False,
        TRUSTED_PROXIES="127.0.0.1,::1,testclient",
        ALLOWED_ORIGINS="http://localhost:4200",
        RBAC_ENABLED=True,
        RBAC_ALLOWED_ROLE_IDS="",
        JWT_AUTH_ENABLED=True,
        JWT_SECRET_KEY=TEST_JWT_SECRET,
        JWT_EXPIRE_MINUTES=480,
    )
    defaults.update(overrides)
    return Settings(_env_file=None, **defaults)


def _b64url(data: dict) -> str:
    raw = json.dumps(data, separators=(",", ":"), sort_keys=True).encode("utf-8")
    return base64.urlsafe_b64encode(raw).rstrip(b"=").decode("ascii")


def test_jwt_config_defaults_and_startup_fail_fast(monkeypatch):
    for key in (
        "JWT_AUTH_ENABLED",
        "JWT_SECRET_KEY",
        "JWT_EXPIRE_MINUTES",
        "RBAC_ENABLED",
        "REQUIRE_REVIEWED_SCHEMA",
    ):
        monkeypatch.delenv(key, raising=False)

    defaults = Settings(_env_file=None)
    assert defaults.JWT_AUTH_ENABLED is True
    assert defaults.RBAC_ENABLED is True
    assert defaults.REQUIRE_REVIEWED_SCHEMA is True
    assert defaults.JWT_SECRET_KEY == ""
    assert defaults.JWT_EXPIRE_MINUTES == 480

    # Fail-closed defaults reject missing JWT_SECRET_KEY until explicitly configured or disabled
    with pytest.raises(RuntimeError, match="JWT_SECRET_KEY"):
        validate_jwt_startup_config(defaults)
    validate_jwt_startup_config(_jwt_settings(JWT_AUTH_ENABLED=False, JWT_SECRET_KEY=""))

    short_cfg = _jwt_settings(JWT_AUTH_ENABLED=True, JWT_SECRET_KEY="too-short")
    with pytest.raises(RuntimeError, match="JWT_SECRET_KEY"):
        validate_jwt_startup_config(short_cfg)

    monkeypatch.setattr(main_module, "settings", short_cfg)
    with pytest.raises(RuntimeError, match="JWT_SECRET_KEY"):
        with TestClient(main_module.app):
            pass


def test_jwt_create_verify_and_reject_tampered_alg_none_and_expired(monkeypatch):
    cfg = _jwt_settings(JWT_EXPIRE_MINUTES=60)
    token, expires_in = create_access_token(301, cfg)
    assert expires_in == 3600
    assert verify_access_token(token, cfg) == 301

    assert extract_bearer_token(f"Bearer {token}") == token
    assert extract_bearer_token(f"bearer   {token}") == token
    assert extract_bearer_token("Basic abc") is None
    assert extract_bearer_token(None) is None

    # Tamper payload claim from emp_id 301 -> 11
    h_b64, _p_b64, s_b64 = token.split(".")
    spoof_p = _b64url({"sub": "11", "emp_id": 11, "iat": int(time.time()), "exp": int(time.time()) + 3600})
    tampered = f"{h_b64}.{spoof_p}.{s_b64}"
    with pytest.raises(JWTVerificationError) as exc_sig:
        verify_access_token(tampered, cfg)
    assert exc_sig.value.reason == "invalid_signature"

    # Wrong signing secret
    other_cfg = _jwt_settings(JWT_SECRET_KEY="ffffffffffffffffffffffffffffffff_other_key")
    with pytest.raises(JWTVerificationError) as exc_wrong_key:
        verify_access_token(token, other_cfg)
    assert exc_wrong_key.value.reason == "invalid_signature"

    # Disallow alg: none even with matching/empty signature
    alg_none_token = f"{_b64url({'alg': 'none', 'typ': 'JWT'})}.{spoof_p}.fake"
    with pytest.raises(JWTVerificationError) as exc_alg:
        verify_access_token(alg_none_token, cfg)
    assert exc_alg.value.reason == "invalid_algorithm"

    # Expired token rejected cleanly
    now = int(time.time())
    monkeypatch.setattr("app.auth.time.time", lambda: now - 4000)
    expired_token, _ = create_access_token(301, cfg)
    monkeypatch.undo()
    with pytest.raises(JWTVerificationError) as exc_exp:
        verify_access_token(expired_token, cfg)
    assert exc_exp.value.reason == "token_expired"

    # Malformed token
    with pytest.raises(JWTVerificationError) as exc_mal:
        verify_access_token("not.a.valid.jwt.token", cfg)
    assert exc_mal.value.reason == "malformed_token"


def test_authenticate_employee_readonly_sql_and_org_status(monkeypatch):
    captured_queries: list[tuple[str, dict]] = []
    driver_sql: list[str] = []

    class _FakeRes:
        def __init__(self, row: dict | None) -> None:
            self._row = row

        def mappings(self):
            return self

        def first(self):
            return self._row

    class _FakeConn:
        def __enter__(self):
            return self

        def __exit__(self, *_args):
            return None

        def exec_driver_sql(self, sql: str):
            driver_sql.append(sql)

        def execute(self, stmt, params=None):
            captured_queries.append((str(stmt), dict(params or {})))
            if params == {"username": "sec_unit1", "password": "correct-password"}:
                return _FakeRes({"employee_id": 234})
            return _FakeRes(None)

        def rollback(self):
            return None

    monkeypatch.setattr("app.db.get_auth_engine", lambda _s=None: SimpleNamespace(connect=lambda: _FakeConn()))

    assert authenticate_employee("sec_unit1", "correct-password", _jwt_settings()) == 234
    assert authenticate_employee("sec_unit1", "wrong-password", _jwt_settings()) is None
    assert authenticate_employee("sec_unit1", "' OR '1'='1", _jwt_settings()) is None
    assert authenticate_employee("", "correct-password", _jwt_settings()) is None

    assert driver_sql and all(s == "SET SESSION TRANSACTION READ ONLY" for s in driver_sql)
    assert "CAST(e.password AS BINARY) = CAST(:password AS BINARY)" in captured_queries[0][0]
    assert "og.org_status = 1" in captured_queries[0][0]
    assert "LOWER(TRIM(COALESCE(e.active_status, ''))) = 'true'" in captured_queries[0][0]


def test_token_endpoint_and_strict_jwt_enforcement_on_access_and_chat(
    monkeypatch, _isolate_rate_limiter_and_audit_log
):
    audit_log: AuditLogger = _isolate_rate_limiter_and_audit_log
    cfg = _jwt_settings(JWT_AUTH_ENABLED=True, RBAC_ENABLED=True, EXPOSE_SQL_IN_RESPONSE=True)

    class _HappyUnitModels:
        def generate_content(self, *, model, contents, config):
            if getattr(config, "response_mime_type", None) == "application/json":
                return SimpleNamespace(
                    text='{"can_answer": true, "sql": "SELECT COUNT(*) AS cnt FROM visiting_details WHERE visting_company_id = 1", "reason": "count visitors"}'
                )
            return SimpleNamespace(text="There are 5 Unit 1 visitors.")

    monkeypatch.setattr(main_module, "check_db_health", lambda _s=None: True)
    monkeypatch.setattr(main_module, "check_global_sql_mode", lambda _s=None: "")
    monkeypatch.setattr(main_module, "settings", cfg)
    monkeypatch.setattr(main_module, "ai_service", AIService(client=SimpleNamespace(models=_HappyUnitModels())))
    def _fake_auth(user_name: str, password: str, settings=None):
        if user_name == "unit1sec" and password == "super-secret-pw":
            return 234
        return None

    monkeypatch.setattr(main_module, "authenticate_employee", _fake_auth)
    monkeypatch.setattr(
        "app.ai_service.execute_readonly_query",
        lambda sql, **kwargs: (["cnt"], [{"cnt": 5}], 4),
    )

    resolved_ids: list[int] = []

    def _fake_resolve(emp_id: int, settings=None, allowed_schema_tables=None) -> UserAccessContext:
        resolved_ids.append(emp_id)
        if emp_id == 234:
            return UserAccessContext(
                employee_id=234,
                role_id=213,
                role_name="BAI-1 Unit Security",
                unit_id=1,
                scope="unit",
                modules=("Visitor",),
                module_ids=(15,),
                allowed_tables=frozenset(MODULE_TABLES_MAP[15]) | frozenset(COMMON_LOOKUP_TABLES),
            )
        # If employeeId 11 (spoofed Super Admin) were ever passed through, it would return scope="all"!
        return UserAccessContext(
            employee_id=11,
            role_id=174,
            role_name="Super Admin",
            unit_id=1,
            scope="all",
            modules=("Admin", "Visitor"),
            module_ids=(14, 15),
            allowed_tables=frozenset({"visitor_tbl", "visiting_details", "vehiclereg_tbl"}),
        )

    monkeypatch.setattr(main_module, "resolve_user_access", _fake_resolve)

    with TestClient(main_module.app) as client:
        # 1. Bad credentials -> 401
        r_bad_login = client.post(
            "/biac-ai/auth/token",
            json={"userName": "unit1sec", "password": "wrong-password"},
        )
        assert r_bad_login.status_code == 401
        assert r_bad_login.json()["detail"] == "Invalid credentials"

        # 2. Valid credentials -> HS256 JWT issued
        r_login = client.post(
            "/biac-ai/auth/token",
            json={"userName": "unit1sec", "password": "super-secret-pw"},
        )
        assert r_login.status_code == 200
        token_body = r_login.json()
        assert token_body["tokenType"] == "bearer"
        assert token_body["expiresIn"] == 480 * 60
        jwt_token = token_body["accessToken"]

        # 3. Missing Authorization header rejected with 401 even if employeeId is passed
        assert client.get("/biac-ai/access", params={"employeeId": 11}).status_code == 401
        assert client.post(
            "/biac-ai/chat",
            json={"employeeId": 11, "question": "How many visitors?"},
        ).status_code == 401

        # 4. Tampered & expired tokens rejected with 401
        h, p, s = jwt_token.split(".")
        assert client.get(
            "/biac-ai/access",
            headers={"Authorization": f"Bearer {h}.{p}.tamperedSig"},
        ).status_code == 401
        assert client.post(
            "/biac-ai/chat",
            json={"employeeId": 11, "question": "How many visitors?"},
            headers={"Authorization": f"Bearer {h}.{p}.tamperedSig"},
        ).status_code == 401

        # 5. Valid JWT overrides spoofed Super Admin employeeId=11 in BOTH /access and /chat
        r_acc = client.get(
            "/biac-ai/access",
            params={"employeeId": 11},
            headers={"Authorization": f"Bearer {jwt_token}"},
        )
        assert r_acc.status_code == 200
        assert r_acc.json()["scope"] == "unit"
        assert r_acc.json()["roleId"] == 213

        r_chat = client.post(
            "/biac-ai/chat",
            json={"employeeId": 11, "question": "How many visitors today?"},
            headers={"Authorization": f"Bearer {jwt_token}"},
        )
        assert r_chat.status_code == 200
        assert r_chat.json()["rowCount"] == 1
        assert resolved_ids == [234, 234]

        # 6. CORS preflight explicitly permits Authorization header
        r_cors = client.options(
            "/biac-ai/chat",
            headers={
                "Origin": "http://localhost:4200",
                "Access-Control-Request-Method": "POST",
                "Access-Control-Request-Headers": "Authorization, Content-Type",
            },
        )
        assert r_cors.status_code == 200
        allow_hdrs = r_cors.headers.get("access-control-allow-headers", "").lower()
        assert "authorization" in allow_hdrs

    raw_audit = audit_log.log_path.read_text(encoding="utf-8")
    # Never log password, username, or raw JWT string
    assert "super-secret-pw" not in raw_audit
    assert "wrong-password" not in raw_audit
    assert jwt_token not in raw_audit

    entries = [json.loads(line) for line in raw_audit.splitlines()]
    ok_chat = [e for e in entries if e["question"] == "How many visitors today?"][0]
    assert ok_chat["auth_mode"] == "verified_jwt"
    assert ok_chat["claimed_employee_id"] == 234


def test_jwt_rollout_disabled_allows_token_issue_and_graceful_fallback(monkeypatch):
    cfg = _jwt_settings(JWT_AUTH_ENABLED=False, RBAC_ENABLED=False)
    monkeypatch.setattr(main_module, "check_db_health", lambda _s=None: True)
    monkeypatch.setattr(main_module, "check_global_sql_mode", lambda _s=None: "")
    monkeypatch.setattr(main_module, "settings", cfg)
    monkeypatch.setattr(
        main_module,
        "resolve_user_access",
        lambda emp_id, settings=None, allowed_schema_tables=None: UserAccessContext(
            employee_id=emp_id,
            role_id=174,
            role_name="Super Admin",
            unit_id=1,
            scope="all",
            modules=("Admin", "Visitor"),
            module_ids=(14, 15),
            allowed_tables=frozenset({"visitor_tbl", "organization_tbl"}),
        ),
    )
    monkeypatch.setattr(
        main_module,
        "authenticate_employee",
        lambda u, p, settings=None: 11 if (u == "sa" and p == "pass123") else None,
    )

    with TestClient(main_module.app) as client:
        # /auth/token still works when JWT_AUTH_ENABLED=False if JWT_SECRET_KEY is configured
        r_tok = client.post("/biac-ai/auth/token", json={"userName": "sa", "password": "pass123"})
        assert r_tok.status_code == 200
        assert r_tok.json()["tokenType"] == "bearer"

        # Without Bearer header, /access keeps unverified fallback when JWT_AUTH_ENABLED=False
        r_acc = client.get("/biac-ai/access", params={"employeeId": 11})
        assert r_acc.status_code == 200
        assert r_acc.json()["allowed"] is True
        assert r_acc.json()["scope"] == "all"

        # Valid Bearer header overrides spoofed employeeId even when JWT_AUTH_ENABLED=False
        tok = r_tok.json()["accessToken"]
        r_acc_jwt = client.get(
            "/biac-ai/access",
            params={"employeeId": 9999},
            headers={"Authorization": f"Bearer {tok}"},
        )
        assert r_acc_jwt.status_code == 200
        assert r_acc_jwt.json()["allowed"] is True
        assert r_acc_jwt.json()["scope"] == "all"


def test_authenticate_employee_uses_dedicated_auth_user_when_configured(monkeypatch):
    captured_users: list[str] = []

    class _FakeRes:
        def mappings(self):
            return self

        def first(self):
            return {"employee_id": 501}

    class _FakeConn:
        def __enter__(self):
            return self

        def __exit__(self, *_args):
            return None

        def exec_driver_sql(self, _sql: str):
            return None

        def execute(self, _stmt, _params=None):
            return _FakeRes()

        def rollback(self):
            return None

    def _spy_get_engine(cfg=None):
        captured_users.append(f"main:{(cfg.DB_USER or '').strip()}")
        return SimpleNamespace(connect=lambda: _FakeConn(), dispose=lambda: None)

    def _spy_create_engine(url: str, **_kwargs):
        captured_users.append(f"dedicated:{url.split('://', 1)[1].split(':', 1)[0]}")
        return SimpleNamespace(connect=lambda: _FakeConn(), dispose=lambda: None)

    from app.db import dispose_engine

    monkeypatch.setattr("app.db.get_engine", _spy_get_engine)
    monkeypatch.setattr("app.db.create_engine", _spy_create_engine)
    monkeypatch.setattr("app.db.attach_pool_sql_mode_listener", lambda _eng: None)
    dispose_engine()
    try:
        cfg_with_auth = _jwt_settings(
            DB_USER="biac_ai_ro", AUTH_DB_USER="biac_ai_auth", AUTH_DB_PASSWORD="auth-pw"
        )
        assert authenticate_employee("sec_user", "secret123", cfg_with_auth) == 501

        cfg_without_auth = _jwt_settings(
            DB_USER="biac_ai_ro", AUTH_DB_USER="", AUTH_DB_PASSWORD=""
        )
        assert authenticate_employee("sec_user", "secret123", cfg_without_auth) == 501

        for bad_partial in (
            _jwt_settings(DB_USER="biac_ai_ro", AUTH_DB_USER="biac_ai_auth", AUTH_DB_PASSWORD=""),
            _jwt_settings(DB_USER="biac_ai_ro", AUTH_DB_USER="", AUTH_DB_PASSWORD="pw"),
        ):
            with pytest.raises(ValueError, match="AUTH_DB_"):
                authenticate_employee("sec_user", "secret123", bad_partial)

        assert captured_users == ["dedicated:biac_ai_auth", "main:biac_ai_ro"]
    finally:
        dispose_engine()


def test_auth_token_per_username_rate_limit_blocks_across_rotated_ips(monkeypatch):
    cfg = _jwt_settings(
        RATE_LIMIT_IP_PER_MINUTE=100,
        AUTH_RATE_LIMIT_USER_PER_MINUTE=3,
    )
    monkeypatch.setattr(main_module, "check_db_health", lambda _s=None: True)
    monkeypatch.setattr(main_module, "check_global_sql_mode", lambda _s=None: "")
    monkeypatch.setattr(main_module, "settings", cfg)
    monkeypatch.setattr(main_module, "authenticate_employee", lambda u, p, settings=None: None)

    with TestClient(main_module.app) as client:
        for i in range(3):
            r = client.post(
                "/biac-ai/auth/token",
                json={"userName": "TargetUser", "password": f"guess-{i}"},
                headers={"X-Forwarded-For": f"198.51.100.{i + 10}"},
            )
            assert r.status_code == 401

        # 4th attempt from a fresh rotated IP (with case variation) hits per-username limit -> 429
        r_blocked = client.post(
            "/biac-ai/auth/token",
            json={"userName": " targetuser ", "password": "guess-4"},
            headers={"X-Forwarded-For": "203.0.113.55"},
        )
        assert r_blocked.status_code == 429
        assert int(r_blocked.headers["Retry-After"]) >= 1

        # Unrelated username from a different IP is unaffected
        r_other = client.post(
            "/biac-ai/auth/token",
            json={"userName": "other_user", "password": "guess"},
            headers={"X-Forwarded-For": "203.0.113.56"},
        )
        assert r_other.status_code == 401
