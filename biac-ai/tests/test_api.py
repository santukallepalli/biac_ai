"""FastAPI integration, authorization, schema isolation, and live-DB chat tests."""

from __future__ import annotations

import os
import re
import time
from types import SimpleNamespace

import pytest
from fastapi.testclient import TestClient
from google.genai import errors as genai_errors
from sqlalchemy import text

from app.ai_service import AIService, BUSY_RESPONSE_MESSAGE, infer_data_source_labels
from app.config import Settings, get_settings
from app.db import execute_readonly_query, get_engine
import app.main as main_module
from app.main import app
from app.prompts import SQL_GENERATOR_SYSTEM_INSTRUCTION
from app.schema_catalog import (
    DOMAIN_HINTS,
    IGNORED_UTILITY_TABLES,
    LEGACY_EMPTY_TABLES,
    schema_catalog_service,
)
from app.sql_guard import BLOCKED_COLUMNS, BLOCKED_TABLES, validate_sql

_LIVE_QUESTION_TIMESTAMPS: list[float] = []


_LIVE_SKIP_REASON = "Set RUN_LIVE_TESTS=1 with GEMINI_API_KEY configured to run live Gemini tests."
requires_live_gemini = pytest.mark.skipif(
    os.getenv("RUN_LIVE_TESTS") != "1",
    reason=_LIVE_SKIP_REASON,
)


def _live_gemini_key_or_skip() -> str:
    cfg = get_settings()
    api_key = (os.environ.get("GEMINI_API_KEY") or cfg.GEMINI_API_KEY or "").strip()
    if os.getenv("RUN_LIVE_TESTS") != "1" or not api_key or api_key == "your_gemini_api_key_here":
        pytest.skip(_LIVE_SKIP_REASON)
    return api_key


def _live_post_chat(
    client: TestClient,
    employee_id: int,
    question: str,
    history: list[dict[str, str]] | None = None,
):
    """Pace live Gemini calls to stay within Free Tier 15 RPM quota without relaxing assertions."""
    window_s = 65.0
    max_questions_per_window = 5
    now = time.monotonic()
    while _LIVE_QUESTION_TIMESTAMPS and (now - _LIVE_QUESTION_TIMESTAMPS[0]) >= window_s:
        _LIVE_QUESTION_TIMESTAMPS.pop(0)
    if len(_LIVE_QUESTION_TIMESTAMPS) >= max_questions_per_window:
        wait_s = window_s - (now - _LIVE_QUESTION_TIMESTAMPS[0])
        if wait_s > 0:
            time.sleep(wait_s)
        now = time.monotonic()
        while _LIVE_QUESTION_TIMESTAMPS and (now - _LIVE_QUESTION_TIMESTAMPS[0]) >= window_s:
            _LIVE_QUESTION_TIMESTAMPS.pop(0)
    _LIVE_QUESTION_TIMESTAMPS.append(time.monotonic())
    payload: dict[str, object] = {"employeeId": employee_id, "question": question}
    if history is not None:
        payload["history"] = history
    return client.post("/biac-ai/chat", json=payload)


def _fetch_employee_fixtures() -> dict[str, int | None]:
    """Query live active Super Admin, inactive Super Admin, and active non-admin IDs."""
    try:
        engine = get_engine()
        with engine.connect() as conn:
            active_super = conn.execute(
                text(
                    "SELECT employee_id FROM employee_tbl "
                    "WHERE role_id = 174 AND LOWER(active_status) = 'true' "
                    "ORDER BY employee_id LIMIT 1"
                )
            ).scalar()
            inactive_super = conn.execute(
                text(
                    "SELECT employee_id FROM employee_tbl "
                    "WHERE role_id = 174 AND LOWER(active_status) != 'true' "
                    "ORDER BY employee_id LIMIT 1"
                )
            ).scalar()
            active_non_admin = conn.execute(
                text(
                    "SELECT employee_id FROM employee_tbl "
                    "WHERE role_id != 174 AND LOWER(active_status) = 'true' "
                    "ORDER BY employee_id LIMIT 1"
                )
            ).scalar()
    except Exception as exc:
        pytest.skip(f"MySQL unavailable for live-DB fixture lookup: {exc}")
        raise  # pragma: no cover
    return {
        "active_super": int(active_super) if active_super is not None else None,
        "inactive_super": int(inactive_super) if inactive_super is not None else None,
        "active_non_admin": int(active_non_admin) if active_non_admin is not None else None,
    }


def _snapshot_core_counts() -> dict[str, int]:
    """Read exact row counts of core operational tables to verify zero mutations."""
    engine = get_engine()
    with engine.connect() as conn:
        return {
            "organization_tbl": int(conn.execute(text("SELECT COUNT(*) FROM organization_tbl")).scalar()),
            "employee_tbl": int(conn.execute(text("SELECT COUNT(*) FROM employee_tbl")).scalar()),
            "visitor_tbl": int(conn.execute(text("SELECT COUNT(*) FROM visitor_tbl")).scalar()),
            "role": int(conn.execute(text("SELECT COUNT(*) FROM role")).scalar()),
        }


def test_health_endpoint_and_sanitized_schema_catalog():
    with TestClient(app) as client:
        resp = client.get("/biac-ai/health")
    if resp.status_code == 503:
        pytest.skip("MySQL unreachable for live health check.")
    assert resp.status_code == 200
    body = resp.json()
    assert body == {"status": "ok"}

    catalog = schema_catalog_service.get_catalog()
    assert catalog.table_count == 45
    for hidden_tbl in BLOCKED_TABLES | IGNORED_UTILITY_TABLES | LEGACY_EMPTY_TABLES:
        assert hidden_tbl not in catalog.tables
    for cols in catalog.tables.values():
        col_names = {c.split("(")[0].lower() for c in cols}
        assert not (col_names & BLOCKED_COLUMNS)


def test_chat_rejects_missing_and_non_super_admin_with_403():
    ids = _fetch_employee_fixtures()
    with TestClient(app) as client:
        # Missing employeeId
        resp_missing = client.post("/biac-ai/chat", json={"question": "How many active units?"})
        assert resp_missing.status_code == 403

        # Non-existent employeeId
        resp_unknown = client.post(
            "/biac-ai/chat",
            json={"employeeId": 999999999, "question": "How many active units?"},
        )
        assert resp_unknown.status_code == 403

        # Active non-Super-Admin
        if ids["active_non_admin"] is not None:
            resp_non_admin = client.post(
                "/biac-ai/chat",
                json={"employeeId": ids["active_non_admin"], "question": "How many active units?"},
            )
            assert resp_non_admin.status_code == 403

        # Inactive Super Admin
        if ids["inactive_super"] is not None:
            resp_inactive = client.post(
                "/biac-ai/chat",
                json={"employeeId": ids["inactive_super"], "question": "How many active units?"},
            )
            assert resp_inactive.status_code == 403


def test_pipeline_with_mocked_gemini_and_live_mysql_readonly(monkeypatch):
    """Verify full FastAPI -> Super Admin DB auth -> Gemini system_instruction -> SQL guard -> live MySQL -> synthesis."""
    ids = _fetch_employee_fixtures()
    super_id = ids["active_super"]
    assert super_id is not None

    before_counts = _snapshot_core_counts()
    recorded_calls: list[dict] = []

    class FakeModels:
        def generate_content(self, *, model, contents, config):
            recorded_calls.append({"model": model, "contents": contents, "config": config})
            if getattr(config, "response_mime_type", None) == "application/json":
                text_l = contents.lower()
                if "broken sql test" in text_l and "previous sql" not in text_l:
                    return SimpleNamespace(
                        text='{"can_answer": true, "sql": "SELECT nonexistent_col FROM organization_tbl", "reason": "bad column"}'
                    )
                if "previous sql" in text_l:
                    return SimpleNamespace(
                        text='{"can_answer": true, "sql": "SELECT COUNT(*) AS active_units FROM organization_tbl WHERE org_status = \'1\'", "reason": "repaired"}'
                    )
                if "sensitive password" in text_l:
                    return SimpleNamespace(
                        text='{"can_answer": true, "sql": "SELECT password FROM employee_tbl LIMIT 5", "reason": "test guard"}'
                    )
                return SimpleNamespace(
                    text='{"can_answer": true, "sql": "SELECT COUNT(*) AS active_units FROM organization_tbl WHERE org_status = \'1\'", "reason": "count active units"}'
                )
            return SimpleNamespace(text="There are active units currently configured in BIACONE.")

    fake_client = SimpleNamespace(models=FakeModels())
    fake_service = AIService(client=fake_client)
    monkeypatch.setattr("app.main.ai_service", fake_service)
    monkeypatch.setattr(
        "app.main.settings",
        main_module.settings.model_copy(update={"ENABLE_SIMPLE_RESULT_FAST_FORMAT": False}),
    )

    with TestClient(app) as client:
        # 1. Valid Super Admin query executes real MySQL query + checks system_instruction wiring
        r1 = client.post(
            "/biac-ai/chat",
            json={"employeeId": super_id, "question": "How many active units exist?"},
        )
        assert r1.status_code == 200
        d1 = r1.json()
        assert d1["rowCount"] == 1
        assert d1["sql"] is None
        assert d1["executionMs"] >= 0
        assert recorded_calls[0]["config"].system_instruction is not None
        assert recorded_calls[1]["config"].system_instruction is not None

        # 2. Automatic 1-pass SQL repair on MySQL unknown-column error
        r2 = client.post(
            "/biac-ai/chat",
            json={"employeeId": super_id, "question": "broken sql test"},
        )
        assert r2.status_code == 200
        assert r2.json()["rowCount"] == 1

        # 3. Sensitive column attempt from LLM is blocked before MySQL execution
        r3 = client.post(
            "/biac-ai/chat",
            json={"employeeId": super_id, "question": "sensitive password test"},
        )
        assert r3.status_code == 200
        assert r3.json()["sql"] is None
        assert r3.json()["rowCount"] == 0

    after_counts = _snapshot_core_counts()
    assert before_counts == after_counts


def test_readonly_query_handles_percent_date_format_and_like():
    """Verify DATE_FORMAT, STR_TO_DATE, and LIKE '%Brandix%' execute without %d format errors."""
    _fetch_employee_fixtures()  # skips cleanly if MySQL is unavailable in offline CI
    sql = validate_sql(
        "SELECT DATE_FORMAT(NOW(), '%d-%m-%Y') AS today_str, organization_id, org_code, organization_name "
        "FROM organization_tbl WHERE organization_name LIKE '%Brandix%' ORDER BY organization_id LIMIT 5"
    )
    cols, rows, elapsed_ms = execute_readonly_query(sql)
    assert "today_str" in cols
    assert len(rows) >= 1
    assert elapsed_ms >= 0
    assert any("Brandix" in str(r["organization_name"]) for r in rows)


def test_gemini_503_triggers_fallback_model_and_busy_message(monkeypatch):
    """Verify primary 503 falls back cleanly to GEMINI_FALLBACK_MODEL and returns busy text if both fail."""
    ids = _fetch_employee_fixtures()
    super_id = ids["active_super"]
    assert super_id is not None

    base_cfg = get_settings()
    cfg = Settings(
        DB_HOST=base_cfg.DB_HOST,
        DB_PORT=base_cfg.DB_PORT,
        DB_USER=base_cfg.DB_USER,
        DB_PASSWORD=base_cfg.DB_PASSWORD,
        DB_NAME=base_cfg.DB_NAME,
        GEMINI_API_KEY="test-key-for-mock",
        GEMINI_MODEL="gemini-2.5-flash",
        GEMINI_FALLBACK_MODEL="gemini-3.5-flash",
        ENABLE_SIMPLE_RESULT_FAST_FORMAT=False,
    )

    attempted_models: list[str] = []

    class FallbackFakeModels:
        def generate_content(self, *, model, contents, config):
            attempted_models.append(model)
            if model == "gemini-2.5-flash":
                raise genai_errors.ServerError(
                    503,
                    {"error": {"code": 503, "message": "Model overloaded", "status": "UNAVAILABLE"}},
                )
            if getattr(config, "response_mime_type", None) == "application/json":
                return SimpleNamespace(
                    text='{"can_answer": true, "sql": "SELECT COUNT(*) AS active_units FROM organization_tbl WHERE org_status = \'1\'", "reason": "fallback ok"}'
                )
            return SimpleNamespace(text="Fallback model answered with active unit count.")

    fallback_service = AIService(client=SimpleNamespace(models=FallbackFakeModels()))
    sleep_calls: list[float] = []
    monkeypatch.setattr("app.ai_service._sleep", lambda s: sleep_calls.append(s))
    monkeypatch.setattr("app.main.ai_service", fallback_service)
    monkeypatch.setattr("app.main.settings", cfg)

    with TestClient(app) as client:
        resp = client.post(
            "/biac-ai/chat",
            json={"employeeId": super_id, "question": "How many active units are there?"},
        )
    assert resp.status_code == 200
    data = resp.json()
    assert data["rowCount"] == 1
    assert "Fallback model" in data["answer"]
    assert "gemini-2.5-flash" in attempted_models
    assert "gemini-3.5-flash" in attempted_models
    assert sleep_calls == []

    # Now verify both primary (503) and fallback (429) failing across backoff rounds gives busy message
    class AllBusyFakeModels:
        def generate_content(self, *, model, contents, config):
            if model == "gemini-2.5-flash":
                raise genai_errors.ServerError(
                    503,
                    {"error": {"code": 503, "message": "Unavailable", "status": "UNAVAILABLE"}},
                )
            raise genai_errors.ClientError(
                429,
                {"error": {"code": 429, "message": "Rate limited", "status": "RESOURCE_EXHAUSTED"}},
            )

    busy_service = AIService(client=SimpleNamespace(models=AllBusyFakeModels()))
    monkeypatch.setattr("app.main.ai_service", busy_service)

    with TestClient(app) as client:
        resp_busy = client.post(
            "/biac-ai/chat",
            json={"employeeId": super_id, "question": "How many active units are there?"},
        )
    assert resp_busy.status_code == 200
    busy_body = resp_busy.json()
    assert busy_body["answer"] == BUSY_RESPONSE_MESSAGE
    assert busy_body["sql"] is None
    assert busy_body["rowCount"] == 0
    assert busy_body["executionMs"] == 0
    assert sleep_calls == [1.5]


def test_transient_503_backoff_recovers_on_retry(monkeypatch):
    """Verify transient 503 on both models recovers cleanly on round 2 after bounded backoff."""
    ids = _fetch_employee_fixtures()
    super_id = ids["active_super"]
    assert super_id is not None

    base_cfg = get_settings()
    cfg = Settings(
        DB_HOST=base_cfg.DB_HOST,
        DB_PORT=base_cfg.DB_PORT,
        DB_USER=base_cfg.DB_USER,
        DB_PASSWORD=base_cfg.DB_PASSWORD,
        DB_NAME=base_cfg.DB_NAME,
        GEMINI_API_KEY="test-key-for-mock",
        GEMINI_MODEL="gemini-3.5-flash-lite",
        GEMINI_FALLBACK_MODEL="gemini-2.5-flash",
        GEMINI_RETRY_BACKOFF_SECONDS=1.5,
        ENABLE_SIMPLE_RESULT_FAST_FORMAT=False,
    )

    sleep_calls: list[float] = []
    call_log: list[str] = []

    class RecoverAfterBackoffModels:
        def generate_content(self, *, model, contents, config):
            call_log.append(model)
            if getattr(config, "response_mime_type", None) == "application/json":
                if len(call_log) <= 2:
                    raise genai_errors.ServerError(
                        503,
                        {"error": {"code": 503, "message": "Spike", "status": "UNAVAILABLE"}},
                    )
                return SimpleNamespace(
                    text='{"can_answer": true, "sql": "SELECT COUNT(*) AS active_units FROM organization_tbl WHERE org_status = \'1\'", "reason": "ok"}'
                )
            return SimpleNamespace(text="Recovered after retry with active unit count.")

    monkeypatch.setattr("app.ai_service._sleep", lambda s: sleep_calls.append(s))
    monkeypatch.setattr("app.main.ai_service", AIService(client=SimpleNamespace(models=RecoverAfterBackoffModels())))
    monkeypatch.setattr("app.main.settings", cfg)

    with TestClient(app) as client:
        resp = client.post(
            "/biac-ai/chat",
            json={"employeeId": super_id, "question": "How many active units are there?"},
        )

    assert resp.status_code == 200
    body = resp.json()
    assert body["rowCount"] == 1
    assert "Recovered after retry" in body["answer"]
    assert body["sql"] is None
    assert sleep_calls == [1.5]
    assert call_log == [
        "gemini-3.5-flash-lite",
        "gemini-2.5-flash",
        "gemini-3.5-flash-lite",
        "gemini-3.5-flash-lite",
    ]


def test_step2_503_returns_busy_message_with_null_sql_and_zero_counts(monkeypatch):
    """Verify Step 2 capacity exhaustion returns busy message with sql=None, rowCount=0, executionMs=0."""
    ids = _fetch_employee_fixtures()
    super_id = ids["active_super"]
    assert super_id is not None

    base_cfg = get_settings()
    cfg = Settings(
        DB_HOST=base_cfg.DB_HOST,
        DB_PORT=base_cfg.DB_PORT,
        DB_USER=base_cfg.DB_USER,
        DB_PASSWORD=base_cfg.DB_PASSWORD,
        DB_NAME=base_cfg.DB_NAME,
        GEMINI_API_KEY="test-key-for-mock",
        GEMINI_MODEL="gemini-3.5-flash-lite",
        GEMINI_FALLBACK_MODEL="gemini-2.5-flash",
        GEMINI_RETRY_BACKOFF_SECONDS=1.5,
        ENABLE_SIMPLE_RESULT_FAST_FORMAT=False,
    )

    sleep_calls: list[float] = []
    step2_calls: list[str] = []

    class Step2AlwaysBusyModels:
        def generate_content(self, *, model, contents, config):
            if getattr(config, "response_mime_type", None) == "application/json":
                return SimpleNamespace(
                    text='{"can_answer": true, "sql": "SELECT COUNT(*) AS active_units FROM organization_tbl WHERE org_status = \'1\'", "reason": "ok"}'
                )
            step2_calls.append(model)
            raise genai_errors.ServerError(
                503,
                {"error": {"code": 503, "message": "Step 2 overloaded", "status": "UNAVAILABLE"}},
            )

    monkeypatch.setattr("app.ai_service._sleep", lambda s: sleep_calls.append(s))
    monkeypatch.setattr("app.main.ai_service", AIService(client=SimpleNamespace(models=Step2AlwaysBusyModels())))
    monkeypatch.setattr("app.main.settings", cfg)

    with TestClient(app) as client:
        resp = client.post(
            "/biac-ai/chat",
            json={"employeeId": super_id, "question": "How many active units are there?"},
        )

    assert resp.status_code == 200
    body = resp.json()
    assert body["answer"] == BUSY_RESPONSE_MESSAGE
    assert body["sql"] is None
    assert body["rowCount"] == 0
    assert body["executionMs"] == 0
    assert sleep_calls == [1.5]
    assert step2_calls == [
        "gemini-3.5-flash-lite",
        "gemini-2.5-flash",
        "gemini-3.5-flash-lite",
        "gemini-2.5-flash",
    ]


@requires_live_gemini
def test_live_gemini_three_database_questions():
    """Run live natural-language questions (including vehicle entry) against real Gemini API + live MySQL biac."""
    _live_gemini_key_or_skip()

    ids = _fetch_employee_fixtures()
    super_id = ids["active_super"]
    assert super_id is not None

    before_counts = _snapshot_core_counts()
    questions = [
        "How many total active units are there in organization_tbl?",
        "Give me the count of active employees grouped by unit_id (top 5 units).",
        "How many visitors are in visitor_tbl grouped by status?",
        "which vehicle entered recently",
    ]

    with TestClient(app) as client:
        for q in questions:
            resp = _live_post_chat(client, super_id, q)
            assert resp.status_code == 200, resp.text
            data = resp.json()
            assert data["answer"], f"Empty answer for question: {q}"
            assert data["sql"] and data["sql"].upper().startswith(("SELECT", "WITH")), data
            assert data["rowCount"] >= 1, f"Expected >= 1 row for '{q}', got {data}"

    after_counts = _snapshot_core_counts()
    assert before_counts == after_counts


@requires_live_gemini
def test_live_gemini_four_module_questions():
    """Verify live Gemini queries across Vendor Clearances, Fleet Insurance, RAG 2023 H1, and Bus Routes."""
    _live_gemini_key_or_skip()

    ids = _fetch_employee_fixtures()
    super_id = ids["active_super"]
    assert super_id is not None

    before_counts = _snapshot_core_counts()
    module_questions = [
        "In contract_agency_tbl, show the count of Pending vendors for Security, Safety, and Admin-HOD approval stages, and how many firms have final status Approve vs Reject.",
        "How many active registered vehicles in vehiclereg_tbl have valid vs expired insurance in vehicle_insurance_tbl as of 2026-01-01?",
        "For vehicle inspections in year 2023 and period H1, how many vehicles fall into Red, Amber, and Green RAG categories?",
        "How many active routes exist in route_master_tbl, and what is the row count grouped by shift_id in revised_routes_tbl?",
    ]

    with TestClient(app) as client:
        for q in module_questions:
            resp = _live_post_chat(client, super_id, q)
            assert resp.status_code == 200, resp.text
            data = resp.json()
            assert data["answer"], f"Empty answer for module question: {q}"
            assert data["sql"] and data["sql"].upper().startswith(("SELECT", "WITH")), data
            assert data["rowCount"] >= 1, f"Expected >= 1 row for '{q}', got {data}"

    after_counts = _snapshot_core_counts()
    assert before_counts == after_counts


def test_non_sql_plan_guarantees_null_sql_and_zero_rows(monkeypatch):
    """Verify stringified 'null' or non-executable plans return sql=None and rowCount=0 without querying MySQL."""
    ids = _fetch_employee_fixtures()
    super_id = ids["active_super"]
    assert super_id is not None

    class NonSqlFakeModels:
        def generate_content(self, *, model, contents, config):
            text_l = contents.lower()
            if "who are you" in text_l:
                return SimpleNamespace(
                    text='{"can_answer": false, "sql": "SELECT 1", "reason": "I am the BIACONE AI Assistant."}'
                )
            return SimpleNamespace(
                text='{"can_answer": false, "sql": "null", "reason": "You\'re welcome! Let me know what else you would like to check."}'
            )

    monkeypatch.setattr("app.main.ai_service", AIService(client=SimpleNamespace(models=NonSqlFakeModels())))
    monkeypatch.setattr(
        "app.main.settings",
        main_module.settings.model_copy(update={"ENABLE_GREETING_FAST_PATH": False}),
    )

    with TestClient(app) as client:
        r_compliment = client.post(
            "/biac-ai/chat",
            json={"employeeId": super_id, "question": "very good"},
        )
        r_identity = client.post(
            "/biac-ai/chat",
            json={"employeeId": super_id, "question": "who are you"},
        )

    for resp in (r_compliment, r_identity):
        assert resp.status_code == 200
        body = resp.json()
        assert body["sql"] is None
        assert body["rowCount"] == 0
        assert body["executionMs"] == 0
        assert body["answer"]


@requires_live_gemini
def test_live_gemini_conversational_and_exploratory_ux():
    """Verify natural conversational/identity replies (sql=None) and aggregated summary for broad queries."""
    _live_gemini_key_or_skip()

    ids = _fetch_employee_fixtures()
    super_id = ids["active_super"]
    assert super_id is not None

    before_counts = _snapshot_core_counts()
    meta_phrases = (
        "the user input",
        "user input",
        "is an acknowledgment",
        "is a compliment",
        "encountered an issue understanding",
        "temporarily experiencing high demand",
        "handling a lot of requests right now",
    )
    raw_db_jargon = ("unid_id", "route_master_tbl", "revised_routes_tbl", "is_active", "query returned")

    with TestClient(app) as client:
        for chat_prompt in ("very good", "who are you"):
            resp = _live_post_chat(client, super_id, chat_prompt)
            assert resp.status_code == 200, resp.text
            data = resp.json()
            assert data["sql"] is None, f"Expected sql=None for '{chat_prompt}', got {data['sql']}"
            assert data["rowCount"] == 0
            assert data["answer"]
            ans_lower = data["answer"].lower()
            for bad in meta_phrases:
                assert bad not in ans_lower, f"Found robotic meta-text '{bad}' in reply: {data['answer']}"
            if chat_prompt == "who are you":
                assert "cherry" in ans_lower or "biacone" in ans_lower or "assistant" in ans_lower, data["answer"]

        resp_routes = _live_post_chat(client, super_id, "explain about the routes")
        assert resp_routes.status_code == 200, resp_routes.text
        routes_data = resp_routes.json()
        assert routes_data["sql"] and routes_data["sql"].upper().startswith(("SELECT", "WITH")), routes_data
        sql_upper = routes_data["sql"].upper()
        assert "COUNT" in sql_upper or "GROUP BY" in sql_upper, (
            f"Expected aggregated summary SQL for broad routes question, got: {routes_data['sql']}"
        )
        assert 1 <= routes_data["rowCount"] < 50, f"Expected compact summary rows, got {routes_data['rowCount']}"
        ans_routes_lower = routes_data["answer"].lower()
        for jargon in raw_db_jargon:
            assert jargon not in ans_routes_lower, (
                f"Expected plain-English summary without '{jargon}', got: {routes_data['answer']}"
            )

    after_counts = _snapshot_core_counts()
    assert before_counts == after_counts


def test_history_passed_to_step1_and_step2_with_truncation(monkeypatch):
    """Verify up to 8 truncated history messages are sent to both Step 1 and Step 2."""
    ids = _fetch_employee_fixtures()
    super_id = ids["active_super"]
    assert super_id is not None

    captured_prompts: list[str] = []

    class HistoryInspectModels:
        def generate_content(self, *, model, contents, config):
            captured_prompts.append(contents)
            if getattr(config, "response_mime_type", None) == "application/json":
                return SimpleNamespace(
                    text='{"can_answer": true, "sql": "SELECT COUNT(*) AS active_units FROM organization_tbl WHERE org_status = \'1\'", "reason": "follow-up"}'
                )
            return SimpleNamespace(text="Continuing from our discussion, there are active units.")

    monkeypatch.setattr("app.main.ai_service", AIService(client=SimpleNamespace(models=HistoryInspectModels())))
    monkeypatch.setattr(
        "app.main.settings",
        main_module.settings.model_copy(
            update={"ENABLE_SIMPLE_RESULT_FAST_FORMAT": False, "MAX_HISTORY_TURNS_FOR_LLM": 4}
        ),
    )

    # Provide 10 messages (only last 8 should be retained, with long text truncated at 600 chars)
    history = [{"role": "user", "content": "OLD_DROPPED_1"}, {"role": "assistant", "content": "OLD_DROPPED_2"}]
    for i in range(1, 5):
        history.append({"role": "user", "content": f"TURN_{i}_USER"})
        long_suffix = "x" * 700 if i == 4 else ""
        history.append({"role": "assistant", "content": f"TURN_{i}_ASSISTANT {long_suffix}".strip()})

    with TestClient(app) as client:
        resp = client.post(
            "/biac-ai/chat",
            json={
                "employeeId": super_id,
                "question": "tell me more",
                "history": history,
            },
        )

    assert resp.status_code == 200
    assert len(captured_prompts) == 2  # Step 1 and Step 2
    for prompt_text in captured_prompts:
        assert "Conversation History" in prompt_text
        assert "OLD_DROPPED_1" not in prompt_text
        assert "OLD_DROPPED_2" not in prompt_text
        assert "TURN_1_USER" in prompt_text
        assert "TURN_4_ASSISTANT" in prompt_text
        # Ensure 700-char payload was truncated
        assert "x" * 650 not in prompt_text


@requires_live_gemini
def test_live_gemini_multiturn_vehicle_followup():
    """Verify live multi-turn follow-up resolution for recent vehicle entries, date follow-up, and conceptual clarity."""
    _live_gemini_key_or_skip()

    ids = _fetch_employee_fixtures()
    super_id = ids["active_super"]
    assert super_id is not None

    before_counts = _snapshot_core_counts()
    history: list[dict[str, str]] = []

    with TestClient(app) as client:
        # Turn 1: Ask recent vehicle entries -> should prioritize pass_transaction_tbl (2025) with dates included
        q1 = "Which vehicles entered recently?"
        r1 = _live_post_chat(client, super_id, q1, history=history)
        assert r1.status_code == 200, r1.text
        d1 = r1.json()
        assert d1["sql"] and "PASS_TRANSACTION_TBL" in d1["sql"].upper(), d1
        assert d1["rowCount"] >= 1, d1
        assert "2025" in d1["answer"] or "202" in d1["answer"], d1["answer"]
        ans1_l = d1["answer"].lower()
        assert "unregistered visitor" not in ans1_l and "visitor gate pass" not in ans1_l, (
            f"Misleadingly labeled pass_transaction_tbl results as visitor vehicles: {d1['answer']}"
        )

        history.append({"role": "user", "content": q1})
        history.append({"role": "assistant", "content": d1["answer"]})

        # Turn 2: Short follow-up -> must inherit vehicle context instead of asking "which records?"
        q2 = "tell me the date"
        r2 = _live_post_chat(client, super_id, q2, history=history)
        assert r2.status_code == 200, r2.text
        d2 = r2.json()
        ans2_l = d2["answer"].lower()
        assert "which records" not in ans2_l and "specify which date" not in ans2_l, d2["answer"]
        assert "2025" in ans2_l or "feb" in ans2_l or "202" in ans2_l, d2["answer"]

        history.append({"role": "user", "content": q2})
        history.append({"role": "assistant", "content": d2["answer"]})

        # Turn 3: Conceptual follow-up -> should stay grounded in history without asking to clarify
        q3 = "what vehicles are these? are these visitor vehicles?"
        r3 = _live_post_chat(client, super_id, q3, history=history)
        assert r3.status_code == 200, r3.text
        d3 = r3.json()
        ans3_l = d3["answer"].lower()
        assert d3["answer"]
        assert "specify which" not in ans3_l and "which vehicles" not in ans3_l, d3["answer"]

    after_counts = _snapshot_core_counts()
    assert before_counts == after_counts


def test_chat_accepts_long_8_turn_history_and_ignores_blank_items(monkeypatch):
    """Regression test: 8 history turns with >2000-char replies and blank items must not return 422."""
    ids = _fetch_employee_fixtures()
    super_id = ids["active_super"]
    assert super_id is not None

    captured_prompts: list[str] = []

    class LongHistoryFakeModels:
        def generate_content(self, *, model, contents, config):
            captured_prompts.append(contents)
            if getattr(config, "response_mime_type", None) == "application/json":
                return SimpleNamespace(
                    text='{"can_answer": true, "sql": "SELECT COUNT(*) AS active_units FROM organization_tbl WHERE org_status = \'1\'", "reason": "ok"}'
                )
            return SimpleNamespace(text="Follow-up answered cleanly.")

    monkeypatch.setattr("app.main.ai_service", AIService(client=SimpleNamespace(models=LongHistoryFakeModels())))
    monkeypatch.setattr(
        "app.main.settings",
        main_module.settings.model_copy(update={"ENABLE_SIMPLE_RESULT_FAST_FORMAT": False}),
    )

    # 8 turns (16 messages), each assistant message > 2400 chars (> old 2000 limit), plus blank items
    long_history: list[dict[str, str]] = [
        {"role": "user", "content": "   "},
        {"role": "assistant", "content": ""},
    ]
    for turn in range(1, 9):
        long_history.append({"role": "user", "content": f"Question {turn}"})
        long_history.append(
            {
                "role": "assistant",
                "content": f"Summary {turn}: " + ("Detailed route and unit breakdown. " * 70),
            }
        )

    with TestClient(app) as client:
        resp = client.post(
            "/biac-ai/chat",
            json={
                "employeeId": super_id,
                "question": "Follow up on turn 8",
                "history": long_history,
            },
        )

    assert resp.status_code == 200, resp.text
    assert resp.json()["rowCount"] == 1
    assert len(captured_prompts) == 2


def test_chat_validation_error_logs_field_without_request_values(caplog):
    """Verify FastAPI 422 handler logs failing field paths cleanly without logging raw text."""
    secret_marker = "SENSITIVE_QUESTION_VALUE_DO_NOT_LOG"
    with TestClient(app) as client:
        resp = client.post(
            "/biac-ai/chat",
            json={
                "employeeId": 1,
                "question": secret_marker,
                "history": [{"role": "invalid_role", "content": "hi"}],
            },
        )
    assert resp.status_code == 422
    body = resp.json()
    assert isinstance(body.get("detail"), list)
    assert "Request validation error" in caplog.text
    assert "body.history" in caplog.text
    assert secret_marker not in caplog.text


@requires_live_gemini
def test_live_gemini_midchat_greeting_continuity():
    """Verify saying 'hi' mid-conversation responds continuously without re-introducing itself."""
    _live_gemini_key_or_skip()

    ids = _fetch_employee_fixtures()
    super_id = ids["active_super"]
    assert super_id is not None

    before_counts = _snapshot_core_counts()
    ongoing_history = [
        {"role": "user", "content": "Which vehicles entered recently?"},
        {
            "role": "assistant",
            "content": "Here are the most recent recorded vehicle pass entry swipes from February 3, 2025.",
        },
        {"role": "user", "content": "tell me the date"},
        {
            "role": "assistant",
            "content": "Those recent vehicle entry swipes were recorded on February 3, 2025.",
        },
    ]

    with TestClient(app) as client:
        resp = _live_post_chat(client, super_id, "hi", history=ongoing_history)

    assert resp.status_code == 200, resp.text
    data = resp.json()
    assert data["sql"] is None, f"Expected sql=None for mid-chat 'hi', got {data['sql']}"
    assert data["rowCount"] == 0
    assert data["answer"]
    ans_lower = data["answer"].lower()
    for bad_intro in (
        "hi, i'm cherry",
        "i'm cherry,",
        "i'm the biacone ai assistant",
        "i am the biacone ai assistant",
        "the user input",
        "this is a greeting",
        "encountered an issue understanding",
        "temporarily experiencing high demand",
        "handling a lot of requests right now",
        "please try rephrasing",
    ):
        assert bad_intro not in ans_lower, f"Unexpected reset/meta phrase '{bad_intro}' in reply: {data['answer']}"
    # Ensure it did not dump the fresh-chat module catalog mid-conversation
    assert "vendor clearances, fleet compliance, inspections, and bus routes" not in ans_lower, data["answer"]

    after_counts = _snapshot_core_counts()
    assert before_counts == after_counts


def test_schema_catalog_exposes_safe_category_cols_and_blocks_pii_cols():
    """Verify only the 7 approved non-PII category/expiry columns are visible while PII stays stripped."""
    catalog = schema_catalog_service.get_catalog(force_refresh=True)
    cols_by_table = {
        tbl: {c.split("(")[0].lower() for c in cols}
        for tbl, cols in catalog.tables.items()
    }

    expected_visible = [
        ("visitor_tbl", "idproof_type"),
        ("contractor_driver_tbl", "id_prooftype"),
        ("contractor_worker_tbl", "id_prooftype"),
        ("contractor_supervisory_tbl", "id_prooftype"),
        ("visitor_tbl", "visa_type"),
        ("contractor_supervisory_tbl", "visa_type"),
        ("visitor_tbl", "visa_expiry_date"),
    ]
    for tbl, col in expected_visible:
        assert col in cols_by_table[tbl], f"Expected {tbl}.{col} to be visible in sanitized catalog"

    must_stay_stripped = [
        ("visitor_tbl", "idproof_number"),
        ("visitor_tbl", "aadhar_number"),
        ("visitor_tbl", "passport_number"),
        ("visitor_tbl", "visa_number"),
        ("contractor_driver_tbl", "id_proofno"),
        ("pass_generation_tbl", "barcode_id"),
        ("contract_agency_tbl", "contract_license_no"),
        ("employee_tbl", "password"),
        ("employee_tbl", "token"),
    ]
    for tbl, col in must_stay_stripped:
        assert col not in cols_by_table[tbl], f"Expected {tbl}.{col} to remain stripped from catalog"


@requires_live_gemini
def test_live_gemini_unregistered_visitor_vehicles_and_driving_license():
    """Verify live Gemini routes unregistered visitor vehicles to VMS tables and answers DL category queries safely."""
    _live_gemini_key_or_skip()

    ids = _fetch_employee_fixtures()
    super_id = ids["active_super"]
    assert super_id is not None

    before_counts = _snapshot_core_counts()
    with get_engine().connect() as conn:
        expected_dl_visitors = int(
            conn.execute(
                text("SELECT COUNT(*) FROM visitor_tbl WHERE idproof_type = 'Driving License'")
            ).scalar()
            or 0
        )

    with TestClient(app) as client:
        r_veh = _live_post_chat(client, super_id, "Show recent unregistered visitor vehicles")
        assert r_veh.status_code == 200, r_veh.text
        d_veh = r_veh.json()
        sql_veh_u = (d_veh["sql"] or "").upper()
        assert sql_veh_u.startswith(("SELECT", "WITH")), d_veh
        assert "VISITING_DETAILS" in sql_veh_u or "VISITOR_TBL" in sql_veh_u, d_veh
        assert "FROM VEHICLE_TBL" not in sql_veh_u, f"Misrouted to legacy vehicle_tbl: {d_veh['sql']}"
        assert d_veh["rowCount"] >= 1, d_veh
        assert "2025" in d_veh["answer"] or "2024" in d_veh["answer"], d_veh["answer"]

        r_dl = _live_post_chat(client, super_id, "How many visitors used a Driving License as ID proof?")
        assert r_dl.status_code == 200, r_dl.text
        d_dl = r_dl.json()
        sql_dl_u = (d_dl["sql"] or "").upper()
        assert sql_dl_u.startswith(("SELECT", "WITH")), d_dl
        assert "VISITOR_TBL" in sql_dl_u and "IDPROOF_TYPE" in sql_dl_u, d_dl
        for pii_col in ("IDPROOF_NUMBER", "AADHAR", "PASSPORT_NUMBER", "MOBILE", "PHONE"):
            assert pii_col not in sql_dl_u, f"Unexpected PII reference in SQL: {d_dl['sql']}"
        assert d_dl["rowCount"] >= 1, d_dl
        formatted_count = f"{expected_dl_visitors:,}"
        assert (
            str(expected_dl_visitors) in d_dl["answer"]
            or formatted_count in d_dl["answer"]
        ), f"Expected count {expected_dl_visitors} in answer: {d_dl['answer']}"

    after_counts = _snapshot_core_counts()
    assert before_counts == after_counts


def test_guard_diagnostic_logging_logs_keyword_without_raw_sql(monkeypatch, caplog):
    """Verify SQL guard warning log records rule code and non-PII message without raw SQL literals."""
    ids = _fetch_employee_fixtures()
    super_id = ids["active_super"]
    assert super_id is not None

    secret_literal = "PRIVATE_LITERAL_MARKER_DO_NOT_LOG"

    class GuardTriggerModels:
        def generate_content(self, *, model, contents, config):
            return SimpleNamespace(
                text=f'{{"can_answer": true, "sql": "WITH x AS (SELECT 1) REPLACE INTO vehiclereg_tbl VALUES (\'{secret_literal}\')", "reason": "test"}}'
            )

    monkeypatch.setattr("app.main.ai_service", AIService(client=SimpleNamespace(models=GuardTriggerModels())))
    with TestClient(app) as client:
        resp = client.post(
            "/biac-ai/chat",
            json={"employeeId": super_id, "question": "test guard diagnostic logging"},
        )
    assert resp.status_code == 200
    assert resp.json()["sql"] is None
    assert "blocked_keyword" in caplog.text
    assert "REPLACE" in caplog.text
    assert secret_literal not in caplog.text


@requires_live_gemini
def test_live_gemini_cross_domain_plate_and_recent_entered_cars():
    """Verify cross-domain plate lookup with REPLACE() and valid 3-table VMS entry join for cars."""
    _live_gemini_key_or_skip()

    ids = _fetch_employee_fixtures()
    super_id = ids["active_super"]
    assert super_id is not None

    before_counts = _snapshot_core_counts()

    with TestClient(app) as client:
        r_plate = _live_post_chat(client, super_id, "ap09ca6830 check this vechile status")
        assert r_plate.status_code == 200, r_plate.text
        d_plate = r_plate.json()
        sql_plate_u = (d_plate["sql"] or "").upper()
        assert sql_plate_u.startswith(("SELECT", "WITH")), d_plate
        assert "strictly read-only" not in d_plate["answer"].lower(), d_plate["answer"]
        assert d_plate["rowCount"] > 0, d_plate
        assert "VEHICLEREG_TBL" in sql_plate_u, f"Expected registered fleet lookup in SQL: {d_plate['sql']}"
        assert "VISITING_DETAILS" in sql_plate_u, f"Expected visitor vehicle lookup in SQL: {d_plate['sql']}"

        r_cars = _live_post_chat(client, super_id, "recently entered cars")
        assert r_cars.status_code == 200, r_cars.text
        d_cars = r_cars.json()
        sql_cars = d_cars["sql"] or ""
        sql_cars_u = sql_cars.upper()
        assert sql_cars_u.startswith(("SELECT", "WITH")), d_cars
        assert d_cars["rowCount"] >= 1, d_cars
        # Must NEVER join visiting_details_id directly to visiting_schedule_id
        assert not re.search(
            r"visiting_details_id\s*=\s*\w*\.?visiting_schedule_id|visiting_schedule_id\s*=\s*\w*\.?visiting_details_id",
            sql_cars,
            re.IGNORECASE,
        ), f"Direct visiting_details_id = visiting_schedule_id join bug detected: {sql_cars}"
        assert (
            "'IN'" in sql_cars_u or "ID_READER = 3" in sql_cars_u or "ID_READER=3" in sql_cars_u
        ), f"Expected explicit entry (IN / id_reader=3) filter in SQL: {sql_cars}"

    after_counts = _snapshot_core_counts()
    assert before_counts == after_counts


@requires_live_gemini
def test_live_gemini_multiturn_visitor_name_after_plate_lookup():
    """Verify asking 'who is that visitor' after a plate lookup returns SQL & operational visitor names (no false PII refusal)."""
    _live_gemini_key_or_skip()

    ids = _fetch_employee_fixtures()
    super_id = ids["active_super"]
    assert super_id is not None

    before_counts = _snapshot_core_counts()
    history: list[dict[str, str]] = []

    with TestClient(app) as client:
        q1 = "ap09ca6830 check this vechile status"
        r1 = _live_post_chat(client, super_id, q1, history=history)
        assert r1.status_code == 200, r1.text
        d1 = r1.json()
        assert d1["sql"] and d1["sql"].upper().startswith(("SELECT", "WITH")), d1
        assert d1["rowCount"] > 0, d1

        history.append({"role": "user", "content": q1})
        history.append({"role": "assistant", "content": d1["answer"]})

        q2 = "who is that visitor"
        r2 = _live_post_chat(client, super_id, q2, history=history)
        assert r2.status_code == 200, r2.text
        d2 = r2.json()
        sql2_u = (d2["sql"] or "").upper()
        ans2_l = d2["answer"].lower()
        assert d2["sql"] is not None and sql2_u.startswith(("SELECT", "WITH")), d2
        assert d2["rowCount"] > 0, d2
        assert "VISITOR_TBL" in sql2_u or "VISITING_DETAILS" in sql2_u, d2["sql"]
        for bad_refusal in (
            "restricted personal data",
            "privacy guidelines",
            "cannot disclose individual",
            "sensitive personal",
        ):
            assert bad_refusal not in ans2_l, f"Unexpected privacy refusal '{bad_refusal}' in reply: {d2['answer']}"

    after_counts = _snapshot_core_counts()
    assert before_counts == after_counts


def test_infer_data_source_labels_and_step2_prompt_injection(monkeypatch):
    """Verify domain label mapping ignores lookup joins/string literals and injects Verified Data Source into Step 2."""
    assert (
        infer_data_source_labels(
            "SELECT pt.pass_transaction_id, o.organization_name FROM pass_transaction_tbl pt "
            "JOIN vehicle_others_tbl vo ON pt.pass_id = vo.vehicle_others_id "
            "JOIN organization_tbl o ON pt.unit_id = o.organization_id WHERE pt.pass_for = 4"
        )
        == "Registered Contractor/Vendor Pass Logs"
    )
    assert (
        infer_data_source_labels(
            "SELECT vd.vech_no, vt.visitor_full_name, o.organization_name FROM visiting_details vd "
            "JOIN visitor_tbl vt ON vd.visitor_id = vt.visitor_id "
            "JOIN organization_tbl o ON vd.visting_company_id = o.organization_id"
        )
        == "Visitor Management / Unregistered Visitor Gate Passes"
    )
    cross_domain = infer_data_source_labels(
        "SELECT 'Visitor Gate Pass' AS source_type, vehicle_reg_no AS plate FROM vehiclereg_tbl "
        "UNION ALL SELECT 'Visitor Gate Pass' AS source_type, vech_no AS plate FROM visiting_details"
    )
    assert "Registered Fleet & Statutory Compliance" in cross_domain
    assert "Visitor Management / Unregistered Visitor Gate Passes" in cross_domain
    assert "Registered Contractor/Vendor Pass Logs" not in cross_domain

    # String literal 'Visitor Gate Pass' inside a pass_transaction_tbl query must NOT mislabel it as VMS
    pass_only_with_literal = infer_data_source_labels(
        "SELECT 'Visitor Gate Pass' AS note, pt.date FROM pass_transaction_tbl pt JOIN organization_tbl o ON pt.unit_id = o.organization_id"
    )
    assert pass_only_with_literal == "Registered Contractor/Vendor Pass Logs"

    assert (
        infer_data_source_labels(
            "SELECT ev.dt_event_real, emp.t_first_name FROM tbl_events ev JOIN tbl_employees emp ON ev.id_emp_num = emp.i_employee_num"
        )
        == "Bus Routes & RFID Gate Scans"
    )
    assert (
        infer_data_source_labels("SELECT organization_id, organization_name FROM organization_tbl")
        == "Admin, Units & Employees"
    )
    assert infer_data_source_labels("SELECT 1") == "BIACONE Operational Data"

    # Verify Step 2 receives Verified Data Source inside synthesis prompt
    ids = _fetch_employee_fixtures()
    super_id = ids["active_super"]
    assert super_id is not None
    step2_prompts: list[str] = []

    class CaptureStep2Models:
        def generate_content(self, *, model, contents, config):
            if getattr(config, "response_mime_type", None) == "application/json":
                return SimpleNamespace(
                    text='{"can_answer": true, "sql": "SELECT COUNT(*) AS cnt FROM pass_transaction_tbl WHERE pass_for = 4", "reason": "ok"}'
                )
            step2_prompts.append(contents)
            return SimpleNamespace(text="These are registered contractor/vendor vehicle pass logs.")

    monkeypatch.setattr("app.main.ai_service", AIService(client=SimpleNamespace(models=CaptureStep2Models())))
    monkeypatch.setattr(
        "app.main.settings",
        main_module.settings.model_copy(update={"ENABLE_SIMPLE_RESULT_FAST_FORMAT": False}),
    )
    with TestClient(app) as client:
        resp = client.post(
            "/biac-ai/chat",
            json={"employeeId": super_id, "question": "Which vehicles entered recently?"},
        )
    assert resp.status_code == 200
    assert len(step2_prompts) == 1
    assert "Verified Data Source: Registered Contractor/Vendor Pass Logs" in step2_prompts[0]


@requires_live_gemini
def test_live_gemini_plate_history_and_shorthand_followup():
    """Verify full/newest plate history through 2024 and shorthand follow-up resolution without over-clarifying."""
    _live_gemini_key_or_skip()

    ids = _fetch_employee_fixtures()
    super_id = ids["active_super"]
    assert super_id is not None

    before_counts = _snapshot_core_counts()
    history: list[dict[str, str]] = []

    with TestClient(app) as client:
        q1 = "ap09ca6830 status of this vechil"
        r1 = _live_post_chat(client, super_id, q1, history=history)
        assert r1.status_code == 200, r1.text
        d1 = r1.json()
        sql1_u = (d1["sql"] or "").upper()
        assert d1["sql"] and sql1_u.startswith(("SELECT", "WITH")), d1
        assert "VISITOR_FULL_NAME" in sql1_u or "DRIVER_NAME" in sql1_u, (
            f"Expected operational person name column in Turn 1 vehicle lookup SQL: {d1['sql']}"
        )
        assert d1["rowCount"] > 0, d1
        assert "2024" in d1["answer"], f"Expected newest 2024 visit history (not truncated at 2022): {d1['answer']}"

        history.append({"role": "user", "content": q1})
        history.append({"role": "assistant", "content": d1["answer"]})

        q2 = "person name ...?"
        r2 = _live_post_chat(client, super_id, q2, history=history)
        assert r2.status_code == 200, r2.text
        d2 = r2.json()
        sql2_u = (d2["sql"] or "").upper()
        ans2_l = d2["answer"].lower()
        assert d2["sql"] is not None and sql2_u.startswith(("SELECT", "WITH")), (
            f"Expected direct SQL query for shorthand follow-up 'person name ...?', got {d2}"
        )
        assert d2["rowCount"] > 0, d2
        for cut_off_phrase in ("cut off", "looks like your message", "please clarify", "specify which"):
            assert cut_off_phrase not in ans2_l, f"Unexpected clarification '{cut_off_phrase}' in reply: {d2['answer']}"

    after_counts = _snapshot_core_counts()
    assert before_counts == after_counts


def test_prompt_and_domain_hints_bus_cutoff_and_active_vendor_rules():
    """Verify verified DB ground truths are documented in both DOMAIN_HINTS and SQL_GENERATOR_SYSTEM_INSTRUCTION."""
    rendered_prompt = schema_catalog_service.get_catalog(force_refresh=True).render_prompt()
    for text_block in (DOMAIN_HINTS, rendered_prompt, SQL_GENERATOR_SYSTEM_INSTRUCTION):
        assert "04-05-2023" in text_block
        assert "26-10-2023" in text_block and "03-02-2025" in text_block
        assert "rm.unid_id = o.organization_id" in text_block
        assert "route_trans_tbl.unit_id" in text_block
        assert "tbl_department.id_department = organization_tbl.organization_id" in text_block
        assert "status = 'Approve'" in text_block
        assert "org_display_name" in text_block

    assert "'Unit-'" in SQL_GENERATOR_SYSTEM_INSTRUCTION
    assert "Contract_license_expirydate".lower() in SQL_GENERATOR_SYSTEM_INSTRUCTION.lower()


@requires_live_gemini
def test_live_gemini_active_vendors_only_returns_approved():
    """Verify 'i want active vendors only' maps to contract_agency_tbl status = 'Approve' (never 'Active')."""
    _live_gemini_key_or_skip()

    ids = _fetch_employee_fixtures()
    super_id = ids["active_super"]
    assert super_id is not None

    before_counts = _snapshot_core_counts()
    with TestClient(app) as client:
        resp = _live_post_chat(client, super_id, "i want active vendors only")
        assert resp.status_code == 200, resp.text
        data = resp.json()
        sql_u = (data["sql"] or "").upper()
        assert data["sql"] is not None and sql_u.startswith(("SELECT", "WITH")), data
        assert "CONTRACT_AGENCY_TBL" in sql_u, data["sql"]
        assert "'APPROVE'" in sql_u, f"Expected status = 'Approve' filter in SQL: {data['sql']}"
        assert "'ACTIVE'" not in sql_u, f"Unexpected 'Active' filter on contract_agency_tbl: {data['sql']}"
        assert data["rowCount"] > 0, data

    after_counts = _snapshot_core_counts()
    assert before_counts == after_counts


@requires_live_gemini
def test_live_gemini_unit3_jan2025_morning_shift_bus_entries():
    """Verify Jan 2025 morning-shift Unit-3 bus entry query routes to route_trans_tbl and returns 750."""
    _live_gemini_key_or_skip()

    ids = _fetch_employee_fixtures()
    super_id = ids["active_super"]
    assert super_id is not None

    before_counts = _snapshot_core_counts()
    with TestClient(app) as client:
        q = "Brandix Apparel India Unit-3 how many busses entered into morning shift on january 2025"
        resp = _live_post_chat(client, super_id, q)
        assert resp.status_code == 200, resp.text
        data = resp.json()
        sql = data["sql"] or ""
        sql_u = sql.upper()
        assert data["sql"] is not None and sql_u.startswith(("SELECT", "WITH")), data
        assert "ROUTE_TRANS_TBL" in sql_u, f"Expected route_trans_tbl in SQL: {sql}"
        assert "ROUTE_MASTER_TBL" in sql_u and "UNID_ID" in sql_u, f"Expected route_master_tbl.unid_id join: {sql}"
        assert "ORGANIZATION_TBL" in sql_u, f"Expected organization_tbl join: {sql}"
        assert "TBL_EVENTS" not in sql_u, f"Must not use legacy tbl_events for Jan 2025: {sql}"
        assert not re.search(
            r"\brt\.unit_id\b|\broute_trans_tbl\.unit_id\b",
            sql,
            re.IGNORECASE,
        ), f"Must not join/filter on 99.99%-NULL route_trans_tbl.unit_id: {sql}"
        assert data["rowCount"] > 0, data
        assert "750" in data["answer"], f"Expected verified Jan 2025 BAI-3 morning count 750 in answer: {data['answer']}"

    after_counts = _snapshot_core_counts()
    assert before_counts == after_counts
