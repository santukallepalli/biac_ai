"""Offline unit and FastAPI tests for Run B operational hardening controls."""

from __future__ import annotations

import json
import time
from pathlib import Path
from types import SimpleNamespace

import httpcore
import httpx
import pytest
from fastapi.testclient import TestClient
from google.genai import errors as genai_errors

import app.main as main_module
from app.ai_service import (
    AIService,
    LLM_TIMEOUT_RESPONSE_MESSAGE,
    RequestDeadlineExceeded,
)
from app.audit import AuditLogger, MAX_AUDIT_QUESTION_CHARS
from app.config import Settings
from app.db import QueryTimeoutError, execute_readonly_query
from app.rate_limit import SlidingWindowRateLimiter, resolve_client_ip


def _make_mock_request(*, peer_host: str, xff: str | None = None):
    headers = {}
    if xff is not None:
        headers["x-forwarded-for"] = xff
    return SimpleNamespace(
        client=SimpleNamespace(host=peer_host),
        headers=headers,
    )


def _offline_settings(**overrides) -> Settings:
    defaults = dict(
        GEMINI_API_KEY="mock-key",
        GEMINI_MODEL="gemini-2.5-flash",
        GEMINI_FALLBACK_MODEL="gemini-3.5-flash",
        REQUIRE_REVIEWED_SCHEMA=False,
        EXPOSE_SQL_IN_RESPONSE=False,
        RATE_LIMIT_IP_PER_MINUTE=30,
        RATE_LIMIT_USER_PER_MINUTE=20,
        TRUSTED_PROXIES="127.0.0.1,::1,testclient",
        CHAT_REQUEST_TIMEOUT_SECONDS=55,
        RBAC_ENABLED=False,
        JWT_AUTH_ENABLED=False,
    )
    defaults.update(overrides)
    return Settings(_env_file=None, **defaults)


def test_resolve_client_ip_right_to_left_and_untrusted_peer():
    trusted = {"127.0.0.1", "::1", "10.0.0.0/8"}

    # 1. Direct untrusted peer sending spoofed X-Forwarded-For -> header is ignored
    req_untrusted = _make_mock_request(
        peer_host="203.0.113.5",
        xff="1.2.3.4, 8.8.8.8",
    )
    assert resolve_client_ip(req_untrusted, trusted) == "203.0.113.5"

    # 2. Trusted proxy forwarding attacker-spoofed left-most hop + genuine right-most hop
    req_spoofed_left = _make_mock_request(
        peer_host="127.0.0.1",
        xff="9.9.9.9, 198.51.100.44",
    )
    assert resolve_client_ip(req_spoofed_left, trusted) == "198.51.100.44"

    # 3. Trusted multi-proxy chain -> walks right-to-left skipping 10.1.2.3, picks 192.0.2.10
    req_multi_hop = _make_mock_request(
        peer_host="127.0.0.1",
        xff="6.6.6.6, 192.0.2.10, 10.1.2.3",
    )
    assert resolve_client_ip(req_multi_hop, trusted) == "192.0.2.10"

    # 4. Trusted peer with no XFF falls back cleanly to peer IP
    req_no_xff = _make_mock_request(peer_host="127.0.0.1")
    assert resolve_client_ip(req_no_xff, trusted) == "127.0.0.1"


def test_sliding_window_rate_limiter_resets_after_window():
    now_holder = [100.0]
    limiter = SlidingWindowRateLimiter(window_seconds=60.0, clock=lambda: now_holder[0])

    assert limiter.check_and_record(
        client_ip="198.51.100.20", claimed_employee_id=221, ip_limit=2, user_limit=5
    ) == (True, 0)
    assert limiter.check_and_record(
        client_ip="198.51.100.20", claimed_employee_id=222, ip_limit=2, user_limit=5
    ) == (True, 0)

    # 3rd request from same IP rejected even with different employeeId
    allowed, retry_after = limiter.check_and_record(
        client_ip="198.51.100.20", claimed_employee_id=223, ip_limit=2, user_limit=5
    )
    assert allowed is False
    assert retry_after == 60

    # Advance past 60s sliding window -> allowed again
    now_holder[0] = 160.1
    assert limiter.check_and_record(
        client_ip="198.51.100.20", claimed_employee_id=223, ip_limit=2, user_limit=5
    ) == (True, 0)


def test_chat_rate_limiter_enforces_ip_cap_despite_rotating_employee_id_and_user_cap(
    monkeypatch, _isolate_rate_limiter_and_audit_log
):
    audit_log: AuditLogger = _isolate_rate_limiter_and_audit_log

    class OkModels:
        def generate_content(self, *, model, contents, config):
            return SimpleNamespace(text='{"can_answer": false, "sql": null, "reason": "Hello Admin."}')

    monkeypatch.setattr(main_module, "verify_super_admin", lambda emp_id, settings=None: {"employee_id": emp_id})
    monkeypatch.setattr(main_module, "ai_service", AIService(client=SimpleNamespace(models=OkModels())))
    monkeypatch.setattr(
        main_module,
        "settings",
        _offline_settings(RATE_LIMIT_IP_PER_MINUTE=3, RATE_LIMIT_USER_PER_MINUTE=10),
    )

    with TestClient(main_module.app) as client:
        for rotating_id in (1001, 1002, 1003):
            r = client.post(
                "/biac-ai/chat",
                json={"employeeId": rotating_id, "question": "hi"},
                headers={"X-Forwarded-For": "198.51.100.88"},
            )
            assert r.status_code == 200

        # 4th request from same IP with a fresh employeeId is blocked with 429 + Retry-After
        r_429 = client.post(
            "/biac-ai/chat",
            json={"employeeId": 1004, "question": "hi"},
            headers={"X-Forwarded-For": "198.51.100.88"},
        )
        assert r_429.status_code == 429
        assert int(r_429.headers["Retry-After"]) >= 1

        # Now test secondary per-(client_ip, employeeId) limit
        monkeypatch.setattr(
            main_module,
            "settings",
            _offline_settings(RATE_LIMIT_IP_PER_MINUTE=10, RATE_LIMIT_USER_PER_MINUTE=2),
        )
        main_module.rate_limiter.clear()
        for _ in range(2):
            r_u = client.post(
                "/biac-ai/chat",
                json={"employeeId": 221, "question": "hi"},
                headers={"X-Forwarded-For": "198.51.100.99"},
            )
            assert r_u.status_code == 200

        r_u_blocked = client.post(
            "/biac-ai/chat",
            json={"employeeId": 221, "question": "hi"},
            headers={"X-Forwarded-For": "198.51.100.99"},
        )
        assert r_u_blocked.status_code == 429

    lines = [
        json.loads(line)
        for line in audit_log.log_path.read_text(encoding="utf-8").splitlines()
        if line.strip()
    ]
    rate_limited_entries = [e for e in lines if e["status"] == "rate_limited"]
    assert len(rate_limited_entries) == 2
    assert rate_limited_entries[0]["error_code"] == "rate_limited"
    assert rate_limited_entries[0]["claimed_employee_id"] == 1004


def test_audit_logger_fields_truncation_no_row_leak_and_io_safety(
    monkeypatch, tmp_path: Path, _isolate_rate_limiter_and_audit_log
):
    audit_log: AuditLogger = _isolate_rate_limiter_and_audit_log

    class SqlAndRowsModels:
        def generate_content(self, *, model, contents, config):
            if getattr(config, "response_mime_type", None) == "application/json":
                return SimpleNamespace(
                    text='{"can_answer": true, "sql": "SELECT COUNT(*) AS cnt FROM organization_tbl", "reason": "ok"}'
                )
            return SimpleNamespace(text="There are 18 active units.")

    monkeypatch.setattr(main_module, "verify_super_admin", lambda emp_id, settings=None: {"employee_id": emp_id})
    monkeypatch.setattr(main_module, "settings", _offline_settings(EXPOSE_SQL_IN_RESPONSE=False))
    monkeypatch.setattr(main_module, "ai_service", AIService(client=SimpleNamespace(models=SqlAndRowsModels())))
    monkeypatch.setattr(
        "app.ai_service.execute_readonly_query",
        lambda sql, **kwargs: (["cnt"], [{"cnt": 18, "secret_row": "SENSITIVE_ROW_PAYLOAD_NEVER_AUDIT"}], 4),
    )

    long_question = "Count active units " + ("x" * 700)
    history_secret = "HISTORY_SHOULD_NOT_BE_IN_AUDIT"

    with TestClient(main_module.app) as client:
        resp = client.post(
            "/biac-ai/chat",
            json={
                "employeeId": 221,
                "question": long_question,
                "history": [{"role": "user", "content": history_secret}],
            },
            headers={"X-Forwarded-For": "203.0.113.77"},
        )
        assert resp.status_code == 200
        body = resp.json()
        # Default response hides generated SQL
        assert body["sql"] is None

    raw_audit = audit_log.log_path.read_text(encoding="utf-8")
    assert "SENSITIVE_ROW_PAYLOAD_NEVER_AUDIT" not in raw_audit
    assert history_secret not in raw_audit

    entry = json.loads(raw_audit.splitlines()[0])
    expected_keys = {
        "timestamp_utc",
        "request_id",
        "claimed_employee_id",
        "auth_mode",
        "client_ip",
        "question",
        "generated_sql",
        "row_count",
        "status",
        "error_code",
        "latency_ms",
    }
    assert expected_keys.issubset(entry.keys())
    assert entry["claimed_employee_id"] == 221
    assert entry["auth_mode"] == "unverified_body_id"
    assert entry["client_ip"] == "203.0.113.77"
    assert len(entry["question"]) == MAX_AUDIT_QUESTION_CHARS
    assert entry["generated_sql"] == "SELECT COUNT(*) AS cnt FROM organization_tbl"
    assert entry["row_count"] == 1
    assert entry["status"] == "ok"
    assert entry["error_code"] is None
    assert isinstance(entry["latency_ms"], int) and entry["latency_ms"] >= 0

    # Verify audit I/O failures warn cleanly to stderr without crashing /chat
    failing_logger = AuditLogger(log_path=tmp_path / "blocked.jsonl")
    monkeypatch.setattr(failing_logger, "_ensure_handler", lambda: (_ for _ in ()).throw(OSError("disk full")))
    failing_logger.log_event(request_id="req-1", claimed_employee_id=221, status="ok")


def test_health_endpoint_minimal_200_and_503_on_db_failure(monkeypatch):
    monkeypatch.setattr(main_module, "check_db_health", lambda _s=None: True)
    with TestClient(main_module.app) as client:
        r_ok = client.get("/biac-ai/health")
    assert r_ok.status_code == 200
    assert r_ok.json() == {"status": "ok"}

    monkeypatch.setattr(main_module, "check_db_health", lambda _s=None: False)
    with TestClient(main_module.app) as client:
        r_down = client.get("/biac-ai/health")
    assert r_down.status_code == 503

    def _boom(_s=None):
        raise RuntimeError("MySQL connection refused")

    monkeypatch.setattr(main_module, "check_db_health", _boom)
    with TestClient(main_module.app) as client:
        r_err = client.get("/biac-ai/health")
    assert r_err.status_code == 503


def test_expose_sql_in_response_flag(monkeypatch):
    class SimpleSqlModels:
        def generate_content(self, *, model, contents, config):
            if getattr(config, "response_mime_type", None) == "application/json":
                return SimpleNamespace(
                    text='{"can_answer": true, "sql": "SELECT COUNT(*) AS cnt FROM organization_tbl", "reason": "ok"}'
                )
            return SimpleNamespace(text="18 active units.")

    monkeypatch.setattr(main_module, "verify_super_admin", lambda emp_id, settings=None: {"employee_id": emp_id})
    monkeypatch.setattr(main_module, "ai_service", AIService(client=SimpleNamespace(models=SimpleSqlModels())))
    monkeypatch.setattr(
        "app.ai_service.execute_readonly_query",
        lambda sql, **kwargs: (["cnt"], [{"cnt": 18}], 2),
    )

    with TestClient(main_module.app) as client:
        monkeypatch.setattr(main_module, "settings", _offline_settings(EXPOSE_SQL_IN_RESPONSE=False))
        r_hidden = client.post("/biac-ai/chat", json={"employeeId": 221, "question": "active units"})
        assert r_hidden.status_code == 200
        assert r_hidden.json()["sql"] is None

        monkeypatch.setattr(main_module, "settings", _offline_settings(EXPOSE_SQL_IN_RESPONSE=True))
        r_shown = client.post("/biac-ai/chat", json={"employeeId": 221, "question": "active units"})
        assert r_shown.status_code == 200
        assert r_shown.json()["sql"] == "SELECT COUNT(*) AS cnt FROM organization_tbl"


def test_cooperative_deadline_aborts_immediately_and_returns_504(
    monkeypatch, _isolate_rate_limiter_and_audit_log
):
    audit_log: AuditLogger = _isolate_rate_limiter_and_audit_log
    gemini_called = 0
    db_called = 0

    class NeverCalledModels:
        def generate_content(self, *, model, contents, config):
            nonlocal gemini_called
            gemini_called += 1
            return SimpleNamespace(text="{}")

    def _never_db(*_args, **_kwargs):
        nonlocal db_called
        db_called += 1
        return [], [], 0

    monkeypatch.setattr("app.ai_service.execute_readonly_query", _never_db)

    svc = AIService(client=SimpleNamespace(models=NeverCalledModels()))
    expired_deadline = time.monotonic() - 0.5
    with pytest.raises(RequestDeadlineExceeded):
        svc.answer_question(
            question="How many active units?",
            settings=_offline_settings(),
            deadline=expired_deadline,
        )
    assert gemini_called == 0
    assert db_called == 0

    # Verify db.execute_readonly_query honors expired deadline without touching DB engine
    with pytest.raises(QueryTimeoutError):
        execute_readonly_query("SELECT 1", deadline=time.monotonic() - 0.1)

    # Verify retry backoff caps sleep to remaining deadline and raises RequestDeadlineExceeded when expired
    sleep_calls: list[float] = []
    fake_now = [1000.0]
    monkeypatch.setattr("app.ai_service.time.monotonic", lambda: fake_now[0])

    def _advancing_sleep(seconds: float) -> None:
        sleep_calls.append(seconds)
        fake_now[0] += seconds

    monkeypatch.setattr("app.ai_service._sleep", _advancing_sleep)

    class Always503Models:
        def generate_content(self, *, model, contents, config):
            raise genai_errors.ServerError(
                503,
                {"error": {"code": 503, "message": "Overloaded", "status": "UNAVAILABLE"}},
            )

    short_deadline = fake_now[0] + 0.15
    with pytest.raises(RequestDeadlineExceeded):
        AIService(client=SimpleNamespace(models=Always503Models())).answer_question(
            question="How many units?",
            settings=_offline_settings(GEMINI_RETRY_BACKOFF_SECONDS=5.0),
            deadline=short_deadline,
        )
    assert sleep_calls == [pytest.approx(0.15)]

    # End-to-end /chat HTTP 504 + status="timeout" audit log entry
    def _raise_timeout(**_kwargs):
        raise RequestDeadlineExceeded("Deadline exhausted in Step 2.")

    monkeypatch.setattr(main_module, "verify_super_admin", lambda emp_id, settings=None: {"employee_id": emp_id})
    monkeypatch.setattr(main_module, "settings", _offline_settings())
    monkeypatch.setattr(main_module.ai_service, "answer_question", _raise_timeout)

    with TestClient(main_module.app) as client:
        r_504 = client.post("/biac-ai/chat", json={"employeeId": 221, "question": "How many units?"})
    assert r_504.status_code == 504

    audit_entries = [
        json.loads(line)
        for line in audit_log.log_path.read_text(encoding="utf-8").splitlines()
        if line.strip()
    ]
    assert audit_entries[-1]["status"] == "timeout"
    assert audit_entries[-1]["error_code"] == "request_timeout"


def test_gemini_models_configured_distinct_and_non_empty():
    code_defaults = Settings(_env_file=None)
    assert code_defaults.GEMINI_MODEL.strip() != ""
    assert code_defaults.GEMINI_FALLBACK_MODEL.strip() != ""
    assert code_defaults.GEMINI_MODEL.strip() != code_defaults.GEMINI_FALLBACK_MODEL.strip()

    defaults = Settings()
    assert defaults.GEMINI_MODEL.strip() != ""
    assert defaults.GEMINI_FALLBACK_MODEL.strip() != ""
    assert defaults.GEMINI_MODEL.strip() != defaults.GEMINI_FALLBACK_MODEL.strip()

    env_example = Path(__file__).resolve().parent.parent / ".env.example"
    env_text = env_example.read_text(encoding="utf-8")
    model_val = ""
    fallback_val = ""
    for line in env_text.splitlines():
        if line.startswith("GEMINI_MODEL="):
            model_val = line.split("=", 1)[1].strip()
        elif line.startswith("GEMINI_FALLBACK_MODEL="):
            fallback_val = line.split("=", 1)[1].strip()
    assert model_val and fallback_val and model_val != fallback_val
    assert code_defaults.GEMINI_CALL_TIMEOUT_SECONDS == 20.0
    assert "GEMINI_CALL_TIMEOUT_SECONDS=20" in env_text


def test_read_timeout_on_primary_falls_back_to_fallback_model(monkeypatch):
    for timeout_exc in (
        httpx.ReadTimeout("Primary httpx read timeout"),
        httpcore.ReadTimeout("Primary httpcore read timeout"),
    ):
        models_called: list[str] = []

        class TimeoutOnPrimaryModels:
            def generate_content(self, *, model, contents, config):
                models_called.append(model)
                if model == "gemini-2.5-flash":
                    raise timeout_exc
                if getattr(config, "response_mime_type", None) == "application/json":
                    return SimpleNamespace(
                        text='{"can_answer": true, "sql": "SELECT COUNT(*) AS cnt FROM organization_tbl", "reason": "count units"}'
                    )
                return SimpleNamespace(text="There are 18 active units.")

        monkeypatch.setattr(
            "app.ai_service.execute_readonly_query",
            lambda sql, **kwargs: (["cnt"], [{"cnt": 18}], 3),
        )

        svc = AIService(client=SimpleNamespace(models=TimeoutOnPrimaryModels()))
        result = svc.answer_question(
            question="How many active units exist?",
            settings=_offline_settings(
                GEMINI_CALL_TIMEOUT_SECONDS=20.0,
                ENABLE_SIMPLE_RESULT_FAST_FORMAT=False,
            ),
            deadline=time.monotonic() + 55.0,
        )
        assert result.outcome_status == "ok"
        assert result.error_code is None
        assert "18 active units" in result.answer
        assert models_called[0] == "gemini-2.5-flash"
        assert "gemini-3.5-flash" in models_called


def test_step1_read_timeout_returns_timeout_message_instead_of_rephrase(monkeypatch):
    monkeypatch.setattr("app.ai_service._sleep", lambda _s: None)

    class AlwaysReadTimeoutModels:
        def generate_content(self, *, model, contents, config):
            raise httpx.ReadTimeout("Upstream read timed out")

    svc = AIService(client=SimpleNamespace(models=AlwaysReadTimeoutModels()))
    res_fallback_exhausted = svc.answer_question(
        question="Show recent visitor entries",
        settings=_offline_settings(GEMINI_CALL_TIMEOUT_SECONDS=20.0),
        deadline=time.monotonic() + 55.0,
    )
    assert res_fallback_exhausted.outcome_status == "error"
    assert res_fallback_exhausted.error_code == "llm_timeout"
    assert res_fallback_exhausted.sql is None
    assert res_fallback_exhausted.answer == LLM_TIMEOUT_RESPONSE_MESSAGE
    assert "rephrasing" not in res_fallback_exhausted.answer.lower()

    # Also verify Step 1 direct catch block distinguishes httpcore.ReadTimeout from phrasing errors
    svc_direct = AIService(client=SimpleNamespace(models=AlwaysReadTimeoutModels()))
    monkeypatch.setattr(
        svc_direct,
        "_generate_sql_plan",
        lambda **_kwargs: (_ for _ in ()).throw(httpcore.ReadTimeout("Direct step 1 read timeout")),
    )
    res_direct = svc_direct.answer_question(
        question="Show recent visitor entries",
        settings=_offline_settings(GEMINI_CALL_TIMEOUT_SECONDS=20.0),
        deadline=time.monotonic() + 55.0,
    )
    assert res_direct.outcome_status == "error"
    assert res_direct.error_code == "llm_timeout"
    assert res_direct.sql is None
    assert res_direct.answer == LLM_TIMEOUT_RESPONSE_MESSAGE
    assert "rephrasing" not in res_direct.answer.lower()


def test_http_options_timeout_enforces_10s_minimum_when_remaining_is_7s(monkeypatch):
    observed_timeouts: list[int] = []
    monkeypatch.setattr("app.ai_service.time.monotonic", lambda: 1000.0)

    class CaptureTimeoutModels:
        def generate_content(self, *, model, contents, config):
            observed_timeouts.append(config.http_options.timeout)
            return SimpleNamespace(
                text='{"can_answer": false, "sql": null, "reason": "Hello Admin."}'
            )

    svc = AIService(client=SimpleNamespace(models=CaptureTimeoutModels()))

    # When remaining is 7.0s (> 0), HttpOptions timeout must clamp to 10000ms (10s minimum)
    no_fast_cfg = _offline_settings(
        GEMINI_CALL_TIMEOUT_SECONDS=20.0,
        ENABLE_GREETING_FAST_PATH=False,
        RESPONSE_CACHE_TTL_SECONDS=0,
    )
    res_7s = svc.answer_question(
        question="hi",
        settings=no_fast_cfg,
        deadline=1007.0,
    )
    assert res_7s.outcome_status == "ok"
    assert observed_timeouts == [10_000]

    # When remaining is 15.0s (< 20.0s configured), timeout uses 15000ms
    observed_timeouts.clear()
    res_15s = svc.answer_question(
        question="hi",
        settings=no_fast_cfg,
        deadline=1015.0,
    )
    assert res_15s.outcome_status == "ok"
    assert observed_timeouts == [15_000]

    # When remaining <= 0, RequestDeadlineExceeded raises immediately without calling Gemini
    observed_timeouts.clear()
    with pytest.raises(RequestDeadlineExceeded):
        svc.answer_question(
            question="hi",
            settings=no_fast_cfg,
            deadline=1000.0,
        )
    assert observed_timeouts == []
