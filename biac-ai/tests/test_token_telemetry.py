"""Offline unit tests for usage_metadata token extraction, cost calculation, audit enrichment, and CLI benchmark."""

from __future__ import annotations

import json
import logging
import os
import subprocess
import sys
from pathlib import Path
from types import SimpleNamespace

import pytest
from fastapi.testclient import TestClient
from google.genai import errors as genai_errors
from google.genai import types

import app.main as main_module
import scripts.benchmark_cherry as benchmark_mod
from app.ai_service import (
    AIService,
    estimate_cost_usd,
    extract_usage_tokens,
    resolve_model_pricing,
)
from app.audit import AuditLogger
from app.config import Settings

BASE_DIR = Path(__file__).resolve().parent.parent


def _telemetry_settings(**overrides) -> Settings:
    defaults = dict(
        GEMINI_API_KEY="mock-key",
        GEMINI_MODEL="gemini-3.5-flash-lite",
        GEMINI_FALLBACK_MODEL="gemini-2.5-flash",
        GEMINI_SYNTHESIS_MODEL="",
        REQUIRE_REVIEWED_SCHEMA=False,
        EXPOSE_SQL_IN_RESPONSE=False,
        TRUSTED_PROXIES="127.0.0.1,::1,testclient",
        RBAC_ENABLED=False,
        JWT_AUTH_ENABLED=False,
    )
    defaults.update(overrides)
    return Settings(_env_file=None, **defaults)


def test_extract_usage_tokens_handles_none_partial_and_cached_deduction():
    # 1. None / missing usage_metadata returns zero cleanly
    assert extract_usage_tokens(None) == {
        "input_tokens": 0,
        "cached_tokens": 0,
        "uncached_input_tokens": 0,
        "output_tokens": 0,
        "thinking_tokens": 0,
        "total_tokens": 0,
    }
    assert extract_usage_tokens(SimpleNamespace(text="hello"))["total_tokens"] == 0

    # 2. Partial metadata with None fields + missing total_token_count computes fallback safely
    partial_resp = SimpleNamespace(
        usage_metadata=SimpleNamespace(
            prompt_token_count=1000,
            cached_content_token_count=None,
            candidates_token_count=80,
            thoughts_token_count=None,
            total_token_count=None,
        )
    )
    extracted_partial = extract_usage_tokens(partial_resp)
    assert extracted_partial["input_tokens"] == 1000
    assert extracted_partial["cached_tokens"] == 0
    assert extracted_partial["uncached_input_tokens"] == 1000
    assert extracted_partial["output_tokens"] == 80
    assert extracted_partial["thinking_tokens"] == 0
    assert extracted_partial["total_tokens"] == 1080

    # 3. prompt_token_count=2500 & cached_content_token_count=2000 -> 500 uncached + 2000 cached
    cached_resp = SimpleNamespace(
        usage_metadata=SimpleNamespace(
            prompt_token_count=2500,
            cached_content_token_count=2000,
            candidates_token_count=100,
            thoughts_token_count=50,
            total_token_count=2650,
        )
    )
    extracted_cached = extract_usage_tokens(cached_resp)
    assert extracted_cached == {
        "input_tokens": 2500,
        "cached_tokens": 2000,
        "uncached_input_tokens": 500,
        "output_tokens": 100,
        "thinking_tokens": 50,
        "total_tokens": 2650,
    }


def test_estimate_cost_usd_billing_rules_and_fallback_pricing():
    # prompt=2500, cached=2000 -> 500 uncached ($0.30/1M) + 2000 cached ($0.03/1M)
    # output=100 + thinking=50 -> 150 at output rate ($2.50/1M)
    # 0.00015 + 0.00006 + 0.000375 = 0.000585
    cost_35 = estimate_cost_usd(
        input_tokens=2500,
        cached_tokens=2000,
        output_tokens=100,
        thinking_tokens=50,
        model="gemini-3.5-flash-lite",
    )
    assert cost_35 == pytest.approx(0.000585)

    # Thinking tokens alone billed at output rate ($1.50/1M on 3.1-flash-lite)
    cost_thinking_only_31 = estimate_cost_usd(
        input_tokens=0,
        cached_tokens=0,
        output_tokens=0,
        thinking_tokens=1_000_000,
        model="gemini-3.1-flash-lite",
    )
    assert cost_thinking_only_31 == pytest.approx(1.50)

    # gemini-3.1-flash-lite full formula: 500*0.25 + 2000*0.025 + 150*1.50 = 125 + 50 + 225 = 400 / 1M = 0.0004
    cost_31 = estimate_cost_usd(
        input_tokens=2500,
        cached_tokens=2000,
        output_tokens=100,
        thinking_tokens=50,
        model="gemini-3.1-flash-lite",
    )
    assert cost_31 == pytest.approx(0.0004)

    # Unknown model falls back cleanly to gemini-3.5-flash-lite rates and flags fallback
    rates, canonical, used_fallback = resolve_model_pricing("gemini-custom-test-model")
    assert canonical == "gemini-3.5-flash-lite"
    assert used_fallback is True
    assert rates["output"] == 2.50


def test_step1_and_step2_accumulate_tokens_into_audit_log_without_changing_http_contract(
    monkeypatch, _isolate_rate_limiter_and_audit_log
):
    audit_log: AuditLogger = _isolate_rate_limiter_and_audit_log

    class UsageFakeModels:
        def generate_content(self, *, model, contents, config):
            if getattr(config, "response_mime_type", None) == "application/json":
                return SimpleNamespace(
                    text='{"can_answer": true, "sql": "SELECT organization_id, organization_name, org_code, org_status FROM organization_tbl LIMIT 20", "reason": "ok"}',
                    usage_metadata=SimpleNamespace(
                        prompt_token_count=2500,
                        cached_content_token_count=2000,
                        candidates_token_count=100,
                        thoughts_token_count=50,
                        total_token_count=2650,
                    ),
                )
            return SimpleNamespace(
                text="BIACONE currently has multiple active operational units configured.",
                usage_metadata=SimpleNamespace(
                    prompt_token_count=1200,
                    cached_content_token_count=800,
                    candidates_token_count=120,
                    thoughts_token_count=20,
                    total_token_count=1340,
                ),
            )

    rows = [
        {"organization_id": i, "organization_name": f"Unit {i}", "org_code": f"U{i}", "org_status": "1"}
        for i in range(1, 13)
    ]
    monkeypatch.setattr(main_module, "check_db_health", lambda _s=None: True)
    monkeypatch.setattr(main_module, "check_global_sql_mode", lambda _s=None: "")
    monkeypatch.setattr(main_module, "verify_super_admin", lambda emp_id, settings=None: {"employee_id": emp_id})
    monkeypatch.setattr(
        main_module,
        "settings",
        _telemetry_settings(
            GEMINI_MODEL="gemini-3.5-flash-lite",
            GEMINI_SYNTHESIS_MODEL="gemini-3.1-flash-lite",
            EXPOSE_SQL_IN_RESPONSE=False,
        ),
    )
    monkeypatch.setattr(main_module, "ai_service", AIService(client=SimpleNamespace(models=UsageFakeModels())))
    monkeypatch.setattr(
        "app.ai_service.execute_readonly_query",
        lambda sql, **kwargs: (["organization_id", "organization_name", "org_code", "org_status"], rows, 6),
    )

    with TestClient(main_module.app) as client:
        resp = client.post(
            "/biac-ai/chat",
            json={"employeeId": 221, "question": "Show detailed list of all active units"},
        )

    assert resp.status_code == 200
    body = resp.json()
    # Public HTTP JSON contract remains strictly backward-compatible (no token/cost leakage)
    assert set(body.keys()) == {"answer", "sql", "rowCount", "executionMs"}
    assert body["sql"] is None
    assert body["rowCount"] == 12

    entry = json.loads(audit_log.log_path.read_text(encoding="utf-8").splitlines()[0])
    assert entry["status"] == "ok"
    assert entry["execution_path"] == "step1_and_step2"
    assert entry["llm_calls_used"] == 2
    assert entry["cache_hit"] is False
    assert entry["input_tokens"] == 3700
    assert entry["cached_tokens"] == 2800
    assert entry["output_tokens"] == 220
    assert entry["thinking_tokens"] == 70
    assert entry["total_tokens"] == 3990
    # Step 1 (3.5-flash-lite): 0.000585; Step 2 (3.1-flash-lite): 400*0.25/1e6 + 800*0.025/1e6 + 140*1.50/1e6 = 0.00033
    assert entry["estimated_cost_usd"] == pytest.approx(0.000915)


def test_fast_path_step1_only_cache_hit_blocked_and_step2_error_audit_telemetry(
    monkeypatch, _isolate_rate_limiter_and_audit_log
):
    audit_log: AuditLogger = _isolate_rate_limiter_and_audit_log
    mode = {"fail_step2": False}

    class MixedUsageModels:
        def generate_content(self, *, model, contents, config):
            if getattr(config, "response_mime_type", None) == "application/json":
                if "complex failure" in contents.lower():
                    return SimpleNamespace(
                        text='{"can_answer": true, "sql": "SELECT organization_id, organization_name, org_code, org_status FROM organization_tbl LIMIT 20", "reason": "ok"}',
                        usage_metadata=SimpleNamespace(
                            prompt_token_count=900,
                            cached_content_token_count=0,
                            candidates_token_count=60,
                            thoughts_token_count=10,
                            total_token_count=970,
                        ),
                    )
                return SimpleNamespace(
                    text='{"can_answer": true, "sql": "SELECT COUNT(*) AS cnt FROM organization_tbl", "reason": "ok"}',
                    usage_metadata=SimpleNamespace(
                        prompt_token_count=1000,
                        cached_content_token_count=500,
                        candidates_token_count=40,
                        thoughts_token_count=10,
                        total_token_count=1050,
                    ),
                )
            if mode["fail_step2"]:
                raise genai_errors.ServerError(
                    503,
                    {"error": {"code": 503, "message": "Overloaded", "status": "UNAVAILABLE"}},
                )
            return SimpleNamespace(text="Summary.")

    def _fake_db(sql: str, **kwargs):
        if "COUNT(*)" in sql:
            return ["cnt"], [{"cnt": 18}], 2
        rows = [
            {"organization_id": i, "organization_name": f"Unit {i}", "org_code": f"U{i}", "org_status": "1"}
            for i in range(1, 13)
        ]
        return ["organization_id", "organization_name", "org_code", "org_status"], rows, 5

    monkeypatch.setattr(main_module, "check_db_health", lambda _s=None: True)
    monkeypatch.setattr(main_module, "check_global_sql_mode", lambda _s=None: "")
    monkeypatch.setattr(main_module, "verify_super_admin", lambda emp_id, settings=None: {"employee_id": emp_id})
    monkeypatch.setattr(main_module, "settings", _telemetry_settings(GEMINI_RETRY_BACKOFF_SECONDS=0.0))
    monkeypatch.setattr(main_module, "ai_service", AIService(client=SimpleNamespace(models=MixedUsageModels())))
    monkeypatch.setattr("app.ai_service.execute_readonly_query", _fake_db)

    with TestClient(main_module.app) as client:
        # 1. Greeting fast_path -> 0 tokens, 0.0 cost
        r1 = client.post("/biac-ai/chat", json={"employeeId": 221, "question": "Hi Cherry"})
        assert r1.status_code == 200

        # 2. Deterministic write block -> blocked, 0 tokens, 0.0 cost
        r2 = client.post("/biac-ai/chat", json={"employeeId": 221, "question": "Delete visitor 1"})
        assert r2.status_code == 200

        # 3. Scalar count -> step1_only, logs Step 1 tokens cleanly
        r3 = client.post("/biac-ai/chat", json={"employeeId": 221, "question": "How many active units?"})
        assert r3.status_code == 200

        # 4. Repeat scalar count -> cache_hit, logs 0 tokens and 0.0 cost
        r4 = client.post("/biac-ai/chat", json={"employeeId": 221, "question": "How many active units?"})
        assert r4.status_code == 200
        assert r4.json()["answer"] == r3.json()["answer"]

        # 5. Step 2 503 failure -> logs execution_path="error" and retains Step 1 spent tokens
        mode["fail_step2"] = True
        r5 = client.post("/biac-ai/chat", json={"employeeId": 221, "question": "Show complex failure units report"})
        assert r5.status_code == 200

    entries = [json.loads(ln) for ln in audit_log.log_path.read_text(encoding="utf-8").splitlines() if ln.strip()]
    assert len(entries) == 5

    # Entry 0: fast_path
    assert entries[0]["execution_path"] == "fast_path"
    assert entries[0]["llm_calls_used"] == 0
    assert entries[0]["total_tokens"] == 0
    assert entries[0]["estimated_cost_usd"] == 0.0

    # Entry 1: blocked
    assert entries[1]["execution_path"] == "blocked"
    assert entries[1]["llm_calls_used"] == 0
    assert entries[1]["total_tokens"] == 0
    assert entries[1]["estimated_cost_usd"] == 0.0

    # Entry 2: step1_only
    assert entries[2]["execution_path"] == "step1_only"
    assert entries[2]["llm_calls_used"] == 1
    assert entries[2]["input_tokens"] == 1000
    assert entries[2]["cached_tokens"] == 500
    assert entries[2]["output_tokens"] == 40
    assert entries[2]["thinking_tokens"] == 10
    assert entries[2]["total_tokens"] == 1050
    assert entries[2]["estimated_cost_usd"] > 0.0

    # Entry 3: cache_hit MUST record 0 tokens and 0.0 cost
    assert entries[3]["execution_path"] == "cache_hit"
    assert entries[3]["cache_hit"] is True
    assert entries[3]["llm_calls_used"] == 0
    assert entries[3]["input_tokens"] == 0
    assert entries[3]["cached_tokens"] == 0
    assert entries[3]["output_tokens"] == 0
    assert entries[3]["thinking_tokens"] == 0
    assert entries[3]["total_tokens"] == 0
    assert entries[3]["estimated_cost_usd"] == 0.0

    # Entry 4: error after Step 1 succeeded preserves Step 1 tokens cleanly
    assert entries[4]["execution_path"] == "error"
    assert entries[4]["input_tokens"] == 900
    assert entries[4]["total_tokens"] == 970
    assert entries[4]["estimated_cost_usd"] > 0.0


def test_benchmark_cli_help_missing_key_and_mocked_compare(monkeypatch, tmp_path: Path, capsys):
    # 1. `--help` executes cleanly with exit code 0
    help_proc = subprocess.run(
        [sys.executable, str(BASE_DIR / "scripts" / "benchmark_cherry.py"), "--help"],
        capture_output=True,
        text=True,
        cwd=str(BASE_DIR),
    )
    assert help_proc.returncode == 0
    assert "--compare" in help_proc.stdout
    assert "--question" in help_proc.stdout

    # 2. Missing GEMINI_API_KEY fails cleanly without a raw Python traceback
    env_no_key = {**os.environ, "GEMINI_API_KEY": ""}
    no_key_proc = subprocess.run(
        [sys.executable, str(BASE_DIR / "scripts" / "benchmark_cherry.py")],
        capture_output=True,
        text=True,
        env=env_no_key,
        cwd=str(BASE_DIR),
    )
    assert no_key_proc.returncode == 1
    assert "Traceback" not in no_key_proc.stderr
    assert "GEMINI_API_KEY" in no_key_proc.stderr

    # 3. Mocked `--compare --save-json` runs cleanly end-to-end and writes sanitized JSON report
    class MockBenchmarkModels:
        def generate_content(self, *, model, contents, config):
            if getattr(config, "response_mime_type", None) == "application/json":
                q_part = contents.split("User Question:")[-1].lower()
                if "hi cherry" in q_part or "what can you do" in q_part:
                    return SimpleNamespace(
                        text='{"can_answer": false, "sql": null, "reason": "Hi! I am Cherry."}',
                        usage_metadata=SimpleNamespace(
                            prompt_token_count=3000,
                            cached_content_token_count=0,
                            candidates_token_count=20,
                            thoughts_token_count=0,
                            total_token_count=3020,
                        ),
                    )
                if "unregistered" in q_part:
                    return SimpleNamespace(
                        text='{"can_answer": true, "sql": "SELECT vd.visiting_details_id, vd.vech_no, vt.visitor_full_name, vd.type_of_vech FROM visiting_details vd JOIN visitor_tbl vt ON vd.visitor_id = vt.visitor_id LIMIT 15", "reason": "ok"}',
                        usage_metadata=SimpleNamespace(
                            prompt_token_count=2000,
                            cached_content_token_count=1000,
                            candidates_token_count=80,
                            thoughts_token_count=20,
                            total_token_count=2100,
                        ),
                    )
                return SimpleNamespace(
                    text='{"can_answer": true, "sql": "SELECT COUNT(*) AS cnt FROM organization_tbl", "reason": "ok"}',
                    usage_metadata=SimpleNamespace(
                        prompt_token_count=1500,
                        cached_content_token_count=500,
                        candidates_token_count=50,
                        thoughts_token_count=10,
                        total_token_count=1560,
                    ),
                )
            return SimpleNamespace(
                text="Synthesized summary.",
                usage_metadata=SimpleNamespace(
                    prompt_token_count=900,
                    cached_content_token_count=0,
                    candidates_token_count=60,
                    thoughts_token_count=10,
                    total_token_count=970,
                ),
            )

    def _fake_db(sql: str, **kwargs):
        if "COUNT(*)" in sql:
            return ["cnt"], [{"cnt": 18}], 2
        rows = [
            {"visiting_details_id": i, "vech_no": f"AP09CA{1000 + i}", "visitor_full_name": f"Visitor {i}", "type_of_vech": "car"}
            for i in range(1, 13)
        ]
        return ["visiting_details_id", "vech_no", "visitor_full_name", "type_of_vech"], rows, 4

    monkeypatch.setattr(benchmark_mod, "get_settings", lambda: _telemetry_settings(GEMINI_API_KEY="SUPER_SECRET_DO_NOT_LEAK"))
    monkeypatch.setattr(benchmark_mod, "check_db_health", lambda _cfg=None: True)
    monkeypatch.setattr(benchmark_mod, "_lookup_active_super_admin_id", lambda _cfg=None: 221)
    monkeypatch.setattr(benchmark_mod, "AIService", lambda: AIService(client=SimpleNamespace(models=MockBenchmarkModels())))
    monkeypatch.setattr("app.ai_service.execute_readonly_query", _fake_db)

    out_json = tmp_path / "bench.json"
    exit_code = benchmark_mod.main(["--compare", "--delay", "0", "--save-json", str(out_json)])
    assert exit_code == 0
    stdout_txt = capsys.readouterr().out
    assert "Baseline vs. Optimised Comparison" in stdout_txt
    assert "SUPER_SECRET_DO_NOT_LEAK" not in stdout_txt

    saved = json.loads(out_json.read_text(encoding="utf-8"))
    assert saved["mode"] == "compare"
    assert saved["comparison"]["optimised"]["llm_calls"] < saved["comparison"]["baseline"]["llm_calls"]
    assert saved["comparison"]["optimised"]["total_tokens"] < saved["comparison"]["baseline"]["total_tokens"]
    assert "SUPER_SECRET_DO_NOT_LEAK" not in out_json.read_text(encoding="utf-8")


def test_step1_max_tokens_json_truncation_triggers_single_minimal_retry_and_logs_both_calls(
    monkeypatch, caplog, _isolate_rate_limiter_and_audit_log
):
    audit_log: AuditLogger = _isolate_rate_limiter_and_audit_log
    step1_configs: list[object] = []

    class TruncateThenRecoverModels:
        def generate_content(self, *, model, contents, config):
            step1_configs.append(config)
            if len(step1_configs) == 1:
                return SimpleNamespace(
                    text='{"can_answer": true, "sql": "SELECT COUNT(*) FROM',
                    candidates=[SimpleNamespace(finish_reason=types.FinishReason.MAX_TOKENS)],
                    usage_metadata=SimpleNamespace(
                        prompt_token_count=3200,
                        cached_content_token_count=0,
                        candidates_token_count=62,
                        thoughts_token_count=450,
                        total_token_count=3712,
                    ),
                )
            return SimpleNamespace(
                text='{"can_answer": true, "sql": "SELECT COUNT(*) AS cnt FROM organization_tbl", "reason": "ok"}',
                candidates=[SimpleNamespace(finish_reason=types.FinishReason.STOP)],
                usage_metadata=SimpleNamespace(
                    prompt_token_count=3200,
                    cached_content_token_count=2800,
                    candidates_token_count=45,
                    thoughts_token_count=10,
                    total_token_count=3255,
                ),
            )

    monkeypatch.setattr(main_module, "check_db_health", lambda _s=None: True)
    monkeypatch.setattr(main_module, "check_global_sql_mode", lambda _s=None: "")
    monkeypatch.setattr(main_module, "verify_super_admin", lambda emp_id, settings=None: {"employee_id": emp_id})
    monkeypatch.setattr(
        main_module,
        "settings",
        _telemetry_settings(GEMINI_THINKING_LEVEL_SQL="LOW", GEMINI_MAX_OUTPUT_TOKENS_SQL=512),
    )
    monkeypatch.setattr(main_module, "ai_service", AIService(client=SimpleNamespace(models=TruncateThenRecoverModels())))
    monkeypatch.setattr(
        "app.ai_service.execute_readonly_query",
        lambda sql, **kwargs: (["cnt"], [{"cnt": 18}], 3),
    )

    with caplog.at_level(logging.WARNING), TestClient(main_module.app) as client:
        resp = client.post("/biac-ai/chat", json={"employeeId": 221, "question": "How many active units exist?"})

    assert resp.status_code == 200
    assert "18" in resp.json()["answer"]

    # Exactly 1 retry occurred: attempt 0 used LOW / 512, retry used MINIMAL / 4096
    assert len(step1_configs) == 2
    assert step1_configs[0].max_output_tokens == 512
    assert step1_configs[0].thinking_config.thinking_level == types.ThinkingLevel.LOW
    assert step1_configs[1].max_output_tokens == 4096
    assert step1_configs[1].thinking_config.thinking_level == types.ThinkingLevel.MINIMAL

    # Warning logged finish_reason, thoughts_token_count, and candidates_token_count
    assert "MAX_TOKENS" in caplog.text
    assert "thoughts_token_count=450" in caplog.text
    assert "candidates_token_count=62" in caplog.text

    # Audit log accumulated tokens across BOTH Step 1 calls
    entry = json.loads(audit_log.log_path.read_text(encoding="utf-8").splitlines()[0])
    assert entry["status"] == "ok"
    assert entry["llm_calls_used"] == 2
    assert entry["input_tokens"] == 6400
    assert entry["cached_tokens"] == 2800
    assert entry["output_tokens"] == 107
    assert entry["thinking_tokens"] == 460
    assert entry["total_tokens"] == 6967

