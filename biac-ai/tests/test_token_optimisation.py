"""Offline unit and FastAPI tests for the Token & Cost Optimisation Pack and RBAC cache isolation."""

from __future__ import annotations

import json
from types import SimpleNamespace

import pytest
from fastapi.testclient import TestClient
from google.genai import errors as genai_errors
from google.genai import types

import app.main as main_module
from app.ai_service import AIService
from app.audit import AuditLogger
from app.config import Settings
from app.db import COMMON_LOOKUP_TABLES, MODULE_TABLES_MAP, UserAccessContext
from app.schema_catalog import SchemaCatalogService, prune_schema_for_question


def _opt_settings(**overrides) -> Settings:
    defaults = dict(
        GEMINI_API_KEY="mock-key",
        GEMINI_MODEL="gemini-3.5-flash-lite",
        GEMINI_FALLBACK_MODEL="gemini-2.5-flash",
        GEMINI_SYNTHESIS_MODEL="",
        REQUIRE_REVIEWED_SCHEMA=False,
        EXPOSE_SQL_IN_RESPONSE=False,
        TRUSTED_PROXIES="127.0.0.1,::1,testclient",
        RBAC_ENABLED=True,
        JWT_AUTH_ENABLED=False,
    )
    defaults.update(overrides)
    return Settings(_env_file=None, **defaults)


def _unit_ctx(
    *,
    employee_id: int,
    unit_id: int,
    role_id: int = 213,
    role_name: str = "Unit Security",
    module_ids: tuple[int, ...] = (15,),
    modules: tuple[str, ...] = ("Visitor",),
) -> UserAccessContext:
    tables: set[str] = set(COMMON_LOOKUP_TABLES)
    for mid in module_ids:
        tables.update(MODULE_TABLES_MAP[mid])
    return UserAccessContext(
        employee_id=employee_id,
        role_id=role_id,
        role_name=role_name,
        unit_id=unit_id,
        scope="unit",
        modules=modules,
        module_ids=module_ids,
        allowed_tables=frozenset(tables),
    )


def _super_ctx() -> UserAccessContext:
    catalog = SchemaCatalogService().get_catalog()
    return UserAccessContext(
        employee_id=221,
        role_id=174,
        role_name="Super Admin",
        unit_id=7,
        scope="all",
        modules=("Admin", "Visitor", "Vehicle", "Vendor", "Pass"),
        module_ids=(14, 15, 16, 31, 32),
        allowed_tables=frozenset(catalog.tables.keys()),
    )


# ---------------------------------------------------------------------------
# 1. Config Defaults
# ---------------------------------------------------------------------------


def test_token_optimisation_config_defaults(monkeypatch):
    for key in (
        "GEMINI_SYNTHESIS_MODEL",
        "GEMINI_THINKING_LEVEL_SQL",
        "GEMINI_THINKING_LEVEL_SYNTHESIS",
        "GEMINI_MAX_OUTPUT_TOKENS_SQL",
        "GEMINI_MAX_OUTPUT_TOKENS_SYNTHESIS",
        "MAX_HISTORY_TURNS_FOR_LLM",
        "MAX_SQL_ROWS_FOR_SYNTHESIS",
        "ENABLE_SCHEMA_PRUNING",
        "SCHEMA_PRUNING_THRESHOLD",
        "ENABLE_GREETING_FAST_PATH",
        "ENABLE_SIMPLE_RESULT_FAST_FORMAT",
        "RESPONSE_CACHE_TTL_SECONDS",
        "RESPONSE_CACHE_MAX_ENTRIES",
    ):
        monkeypatch.delenv(key, raising=False)

    defaults = Settings(_env_file=None)
    assert defaults.GEMINI_SYNTHESIS_MODEL == ""
    assert defaults.GEMINI_THINKING_LEVEL_SQL == "MINIMAL"
    assert defaults.GEMINI_THINKING_LEVEL_SYNTHESIS == "MINIMAL"
    assert defaults.GEMINI_MAX_OUTPUT_TOKENS_SQL == 2048
    assert defaults.GEMINI_MAX_OUTPUT_TOKENS_SYNTHESIS == 1024
    assert defaults.MAX_HISTORY_TURNS_FOR_LLM == 3
    assert defaults.MAX_SQL_ROWS_FOR_SYNTHESIS == 25
    assert defaults.ENABLE_SCHEMA_PRUNING is True
    assert defaults.SCHEMA_PRUNING_THRESHOLD == 12
    assert defaults.ENABLE_GREETING_FAST_PATH is True
    assert defaults.ENABLE_SIMPLE_RESULT_FAST_FORMAT is True
    assert defaults.RESPONSE_CACHE_TTL_SECONDS == 90
    assert defaults.RESPONSE_CACHE_MAX_ENTRIES == 256


# ---------------------------------------------------------------------------
# 2. RBAC-First + Keyword Schema Pruning & Safe Fallback
# ---------------------------------------------------------------------------


def test_schema_pruning_rbac_first_reduction_and_fallbacks():
    catalog = SchemaCatalogService().get_catalog(force_refresh=True)
    assert catalog.table_count == 45
    full_prompt = catalog.render_prompt()

    # 1. Super Admin asking about visitors gets a small pruned subset (< 45 tables) + domain hints
    pruned_vis, was_pruned_vis, vis_sections = prune_schema_for_question(
        catalog,
        "How many visitors entered today?",
    )
    assert was_pruned_vis is True
    assert 5 <= pruned_vis.table_count <= 10
    assert pruned_vis.table_count < catalog.table_count
    assert "visitor_tbl" in pruned_vis.tables
    assert "visiting_details" in pruned_vis.tables
    assert "vehiclereg_tbl" not in pruned_vis.tables
    pruned_vis_prompt = pruned_vis.render_prompt(domain_sections=vis_sections)
    assert len(pruned_vis_prompt) < len(full_prompt) * 0.45

    # 2. Super Admin asking about morning shift buses gets compact bus-route slice (~6 tables)
    pruned_bus, was_pruned_bus, bus_sections = prune_schema_for_question(
        catalog,
        "Brandix Unit-3 morning shift buses in January 2025",
    )
    assert was_pruned_bus is True
    assert pruned_bus.table_count <= 8
    assert "route_trans_tbl" in pruned_bus.tables
    assert "route_master_tbl" in pruned_bus.tables
    assert "visitor_tbl" not in pruned_bus.tables
    assert len(pruned_bus.render_prompt(domain_sections=bus_sections)) < len(full_prompt) * 0.45

    # 3. Vehicle plate question preserves cross-domain vehicle tables while still < 45
    pruned_plate, was_pruned_plate, _ = prune_schema_for_question(
        catalog,
        "ap09ca6830 check this vehicle status",
    )
    assert was_pruned_plate is True
    assert pruned_plate.table_count < 25
    assert {"vehiclereg_tbl", "visiting_details", "pass_transaction_tbl"}.issubset(
        pruned_plate.tables.keys()
    )

    # 4. Restricted single-module user NEVER receives tables outside RBAC allowed_tables
    visitor_ctx = _unit_ctx(employee_id=301, unit_id=1)
    pruned_restricted, was_pruned_rest, _ = prune_schema_for_question(
        catalog,
        "Show me expired fleet insurance and morning buses",
        allowed_tables=visitor_ctx.allowed_tables,
    )
    assert was_pruned_rest is False  # Visitor + lookup <= threshold (12)
    assert set(pruned_restricted.tables.keys()) <= visitor_ctx.allowed_tables
    assert "vehiclereg_tbl" not in pruned_restricted.tables
    assert "vehicle_insurance_tbl" not in pruned_restricted.tables

    # 5. Ambiguous / unknown / cross-module question safely falls back to full permitted schema
    fallback_ambig, was_pruned_ambig, sections_ambig = prune_schema_for_question(
        catalog,
        "Show me xyzzy operational anomalies",
    )
    assert was_pruned_ambig is False
    assert sections_ambig is None
    assert fallback_ambig.table_count == 45

    fallback_broad, was_pruned_broad, _ = prune_schema_for_question(
        catalog,
        "Give me an executive summary across BIACONE all modules",
    )
    assert was_pruned_broad is False
    assert fallback_broad.table_count == 45


def test_pruning_step1_prefix_order_and_repair_fallback_to_full_schema(monkeypatch):
    seen_step1_prompts: list[str] = []

    class RepairFallbackModels:
        def generate_content(self, *, model, contents, config):
            if getattr(config, "response_mime_type", None) == "application/json":
                seen_step1_prompts.append(contents)
                if len(seen_step1_prompts) == 1:
                    return SimpleNamespace(
                        text='{"can_answer": true, "sql": "SELECT bogus_col FROM visitor_tbl LIMIT 5", "reason": "bad col"}'
                    )
                return SimpleNamespace(
                    text='{"can_answer": true, "sql": "SELECT COUNT(*) AS cnt FROM visitor_tbl", "reason": "fixed"}'
                )
            return SimpleNamespace(text="Synthesis fallback.")

    monkeypatch.setattr(
        "app.ai_service.execute_readonly_query",
        lambda sql, **kwargs: (["cnt"], [{"cnt": 99}], 3),
    )

    svc = AIService(client=SimpleNamespace(models=RepairFallbackModels()))
    res = svc.answer_question(
        question="How many visitors checked in today?",
        settings=_opt_settings(RBAC_ENABLED=True),
        user_access=_super_ctx(),
    )
    assert res.outcome_status == "ok"
    assert len(seen_step1_prompts) == 2

    # First prompt was pruned & placed schema BEFORE dynamic Current Date/Time (prefix cache friendly)
    initial_prompt, repair_prompt = seen_step1_prompts
    assert initial_prompt.index("Sanitized MySQL Schema") < initial_prompt.index("Current Date/Time (IST):")
    assert "- vehiclereg_tbl:" not in initial_prompt
    # Repair prompt falls back cleanly to full RBAC-permitted schema
    assert "- vehiclereg_tbl:" in repair_prompt


# ---------------------------------------------------------------------------
# 3. Zero-LLM Greeting / Identity / Help / Write Fast Path
# ---------------------------------------------------------------------------


def test_zero_llm_fast_path_greetings_identity_continuity_and_write_guard(monkeypatch):
    gemini_calls = 0

    class SpyModels:
        def generate_content(self, *, model, contents, config):
            nonlocal gemini_calls
            gemini_calls += 1
            if getattr(config, "response_mime_type", None) == "application/json":
                return SimpleNamespace(
                    text='{"can_answer": true, "sql": "SELECT COUNT(*) AS cnt FROM visiting_details WHERE visting_company_id = 2", "reason": "ok"}'
                )
            return SimpleNamespace(text="Synthesized answer.")

    monkeypatch.setattr(
        "app.ai_service.execute_readonly_query",
        lambda sql, **kwargs: (["cnt"], [{"cnt": 7}], 2),
    )

    svc = AIService(client=SimpleNamespace(models=SpyModels()))
    cfg = _opt_settings(RBAC_ENABLED=True)
    unit2_visitor = _unit_ctx(
        employee_id=302,
        unit_id=2,
        role_id=215,
        role_name="BAI-2 Unit Security",
        module_ids=(15,),
        modules=("Visitor",),
    )

    # Fresh greetings, thanks, and identity/help cost 0 Gemini calls and never leak unpermitted modules/jargon
    for prompt_txt in ("Hi Cherry", "hello!", "good morning", "thanks", "Thank you!", "Who are you?", "What can you do?", "help"):
        res = svc.answer_question(question=prompt_txt, settings=cfg, user_access=unit2_visitor)
        assert res.outcome_status == "ok"
        assert res.sql is None
        assert res.llm_calls_used == 0
        ans_l = res.answer.lower()
        assert "read-only ai" not in ans_l
        assert "sql guard" not in ans_l
        assert "super admin" not in ans_l
        assert "fleet" not in ans_l
        assert "vendor" not in ans_l
        if prompt_txt in ("Who are you?", "What can you do?", "help"):
            assert "cherry" in ans_l
            assert "unit 2" in ans_l
            assert "visitor" in ans_l

    assert gemini_calls == 0

    # Mid-conversation greeting stays continuous without re-introducing "I'm Cherry"
    mid_res = svc.answer_question(
        question="hi",
        history=[{"role": "user", "content": "Visitors today?"}, {"role": "assistant", "content": "7 visitors."}],
        settings=cfg,
        user_access=unit2_visitor,
    )
    assert mid_res.outcome_status == "ok"
    assert mid_res.llm_calls_used == 0
    assert "i'm cherry" not in mid_res.answer.lower()
    assert gemini_calls == 0

    # Deterministic write command blocked with 0 LLM calls
    write_res = svc.answer_question(
        question="Delete visitor 1",
        settings=cfg,
        user_access=unit2_visitor,
    )
    assert write_res.outcome_status == "blocked"
    assert write_res.error_code == "blocked_keyword"
    assert write_res.sql is None
    assert write_res.llm_calls_used == 0
    assert "portal" in write_res.answer.lower()
    assert gemini_calls == 0

    # Read question containing "created"/"updated"/"Hi Cherry, how many..." MUST still hit SQL pipeline (no false block/hijack)
    for read_q in (
        "Hi Cherry, how many visitors entered today?",
        "Show visitors created today",
        "Count visitors whose status was updated today",
    ):
        r_read = svc.answer_question(question=read_q, history=[{"role": "user", "content": "ctx"}], settings=cfg, user_access=unit2_visitor)
        assert r_read.outcome_status == "ok"
        assert r_read.llm_calls_used == 1
    assert gemini_calls == 3


# ---------------------------------------------------------------------------
# 4. Skip Step 2 on Simple Results + Row Caps + Config Caps
# ---------------------------------------------------------------------------


def test_skip_step2_on_empty_scalar_and_compact_but_run_step2_on_complex_with_row_cap(monkeypatch):
    step2_prompts: list[str] = []

    class MultiScenarioModels:
        def generate_content(self, *, model, contents, config):
            if getattr(config, "response_mime_type", None) == "application/json":
                q_part = contents.split("User Question:")[-1].lower()
                if "group" in q_part:
                    return SimpleNamespace(
                        text='{"can_answer": true, "sql": "SELECT v.status, COUNT(*) AS cnt FROM visiting_details vd INNER JOIN visitor_tbl v ON vd.visitor_id = v.visitor_id WHERE vd.visting_company_id = 1 GROUP BY v.status LIMIT 10", "reason": "grouped"}'
                    )
                if "list detailed" in q_part:
                    return SimpleNamespace(
                        text='{"can_answer": true, "sql": "SELECT vd.visiting_details_id, vd.vech_no, vd.type_of_vech, vs.start_date FROM visiting_details vd JOIN visiting_schedule_tbl vs ON vd.visiting_details_id = vs.visiting_details_id WHERE vd.visting_company_id = 1 LIMIT 50", "reason": "list"}'
                    )
                return SimpleNamespace(
                    text='{"can_answer": true, "sql": "SELECT COUNT(*) AS cnt FROM visiting_details WHERE visting_company_id = 1", "reason": "count"}'
                )
            step2_prompts.append(contents)
            return SimpleNamespace(text="Detailed narrative summary across top 25 of 40 entries.")

    db_mode = {"mode": "zero"}

    def _fake_db(sql: str, **_kwargs):
        m = db_mode["mode"]
        if m == "zero":
            return ["cnt"], [], 3
        if m == "scalar":
            return ["cnt"], [{"cnt": 1245}], 4
        if m == "compact":
            return (
                ["status", "cnt"],
                [{"status": "IN", "cnt": 12}, {"status": "OUT", "cnt": 30}, {"status": "REGISTERED", "cnt": 5}],
                4,
            )
        rows = [
            {
                "visiting_details_id": i,
                "vech_no": f"AP09CA{1000 + i}",
                "type_of_vech": "car",
                "start_date": "2025-02-01",
            }
            for i in range(1, 41)
        ]
        return ["visiting_details_id", "vech_no", "type_of_vech", "start_date"], rows, 8

    monkeypatch.setattr("app.ai_service.execute_readonly_query", _fake_db)

    svc = AIService(client=SimpleNamespace(models=MultiScenarioModels()))
    unit1_ctx = _unit_ctx(employee_id=301, unit_id=1)
    cfg = _opt_settings(MAX_SQL_ROWS_FOR_SYNTHESIS=25, MAX_ROWS=50)

    # A. 0 rows -> skips Step 2 (1 LLM call total), unit-scoped natural phrasing, no raw table names
    db_mode["mode"] = "zero"
    res_zero = svc.answer_question(question="Any VIP visitors today?", settings=cfg, user_access=unit1_ctx)
    assert res_zero.llm_calls_used == 1
    assert len(step2_prompts) == 0
    assert "unit 1" in res_zero.answer.lower()
    assert "visiting_details" not in res_zero.answer.lower()

    # B. Single scalar COUNT(*) -> skips Step 2 (1 LLM call total), formatted number without raw "cnt"
    db_mode["mode"] = "scalar"
    res_scalar = svc.answer_question(question="How many visitors checked in today?", settings=cfg, user_access=unit1_ctx)
    assert res_scalar.llm_calls_used == 1
    assert len(step2_prompts) == 0
    assert "1,245" in res_scalar.answer
    assert "cnt" not in res_scalar.answer.lower()

    # C. Compact GROUP BY summary (3 rows, 2 cols) -> skips Step 2 (1 LLM call total)
    db_mode["mode"] = "compact"
    res_compact = svc.answer_question(question="Show visitor count group by status", settings=cfg, user_access=unit1_ctx)
    assert res_compact.llm_calls_used == 1
    assert len(step2_prompts) == 0
    assert "- **IN**: **12**" in res_compact.answer
    assert "- **OUT**: **30**" in res_compact.answer

    # D. Complex multi-column 40-row list -> invokes Step 2 (2 LLM calls total) & caps Step 2 JSON at 25 rows
    db_mode["mode"] = "complex"
    res_complex = svc.answer_question(question="List detailed vehicle visits this month", settings=cfg, user_access=unit1_ctx)
    assert res_complex.llm_calls_used == 2
    assert res_complex.row_count == 40
    assert len(step2_prompts) == 1
    assert "Returned Row Count: 40" in step2_prompts[0]
    assert "Rows Shown Below: 25 of 40" in step2_prompts[0]
    assert "AP09CA1025" in step2_prompts[0]
    assert "AP09CA1026" not in step2_prompts[0]


# ---------------------------------------------------------------------------
# 5. History Trimming, Thinking Level Fallback, Output Caps & Synthesis Model
# ---------------------------------------------------------------------------


def test_history_caps_thinking_fallback_and_synthesis_model_override(monkeypatch):
    calls: list[dict] = []

    class CapAndFallbackModels:
        def generate_content(self, *, model, contents, config):
            calls.append({"model": model, "contents": contents, "config": config})
            if model == "gemini-synth-lite" and getattr(config, "thinking_config", None) is not None:
                raise genai_errors.ClientError(
                    400,
                    {"error": {"code": 400, "message": "thinking_level is not supported for this model", "status": "INVALID_ARGUMENT"}},
                )
            if getattr(config, "response_mime_type", None) == "application/json":
                return SimpleNamespace(
                    text='{"can_answer": true, "sql": "SELECT organization_id, organization_name FROM organization_tbl LIMIT 20", "reason": "ok"}'
                )
            return SimpleNamespace(text="Summary from dedicated synthesis model.")

    monkeypatch.setattr(
        "app.ai_service.execute_readonly_query",
        lambda sql, **kwargs: (
            ["organization_id", "organization_name"],
            [{"organization_id": i, "organization_name": f"Unit {i}"} for i in range(1, 15)],
            4,
        ),
    )

    history = []
    for turn in range(1, 6):
        history.append({"role": "user", "content": f"TURN_{turn}_USER"})
        history.append({"role": "assistant", "content": f"TURN_{turn}_ASSISTANT"})

    cfg = _opt_settings(
        GEMINI_MODEL="gemini-3.5-flash-lite",
        GEMINI_SYNTHESIS_MODEL="gemini-synth-lite",
        GEMINI_THINKING_LEVEL_SQL="LOW",
        GEMINI_THINKING_LEVEL_SYNTHESIS="MINIMAL",
        GEMINI_MAX_OUTPUT_TOKENS_SQL=512,
        GEMINI_MAX_OUTPUT_TOKENS_SYNTHESIS=450,
        MAX_HISTORY_TURNS_FOR_LLM=3,
        ENABLE_SIMPLE_RESULT_FAST_FORMAT=False,
    )

    svc = AIService(client=SimpleNamespace(models=CapAndFallbackModels()))
    res = svc.answer_question(question="Compare all units", history=history, settings=cfg, user_access=_super_ctx())
    assert res.outcome_status == "ok"
    assert res.answer == "Summary from dedicated synthesis model."

    # Call 0 = Step 1 on primary SQL model with LOW thinking & 512 output cap
    step1_call = calls[0]
    assert step1_call["model"] == "gemini-3.5-flash-lite"
    assert step1_call["config"].max_output_tokens == 512
    assert step1_call["config"].thinking_config.thinking_level == types.ThinkingLevel.LOW
    assert "TURN_1_USER" not in step1_call["contents"]
    assert "TURN_2_USER" not in step1_call["contents"]
    assert "TURN_3_USER" in step1_call["contents"]
    assert "TURN_5_ASSISTANT" in step1_call["contents"]

    # Call 1 = Step 2 attempted on GEMINI_SYNTHESIS_MODEL with MINIMAL thinking -> 400 -> Call 2 retried without thinking_config
    assert calls[1]["model"] == "gemini-synth-lite"
    assert calls[1]["config"].max_output_tokens == 450
    assert calls[1]["config"].thinking_config.thinking_level == types.ThinkingLevel.MINIMAL
    assert calls[2]["model"] == "gemini-synth-lite"
    assert calls[2]["config"].thinking_config is None


# ---------------------------------------------------------------------------
# 6. Strictly RBAC-Isolated Bounded TTL Response Cache
# ---------------------------------------------------------------------------


def test_rbac_isolated_ttl_cache_prevents_cross_unit_and_cross_role_leaks(
    monkeypatch, _isolate_rate_limiter_and_audit_log
):
    audit_log: AuditLogger = _isolate_rate_limiter_and_audit_log
    now_clock = [1000.0]
    gemini_calls = 0
    db_calls = 0

    class CacheSpyModels:
        def generate_content(self, *, model, contents, config):
            nonlocal gemini_calls
            gemini_calls += 1
            sys_txt = (getattr(config, "system_instruction", None) or "").lower()
            if "unit 2 only" in sys_txt:
                return SimpleNamespace(
                    text='{"can_answer": true, "sql": "SELECT COUNT(*) AS cnt FROM visiting_details WHERE visting_company_id = 2", "reason": "u2"}'
                )
            if "unit 1 only" in sys_txt:
                return SimpleNamespace(
                    text='{"can_answer": true, "sql": "SELECT COUNT(*) AS cnt FROM visiting_details WHERE visting_company_id = 1", "reason": "u1"}'
                )
            return SimpleNamespace(
                text='{"can_answer": true, "sql": "SELECT COUNT(*) AS cnt FROM visiting_details", "reason": "all"}'
            )

    def _spy_db(sql: str, **kwargs):
        nonlocal db_calls
        db_calls += 1
        if "visting_company_id = 2" in sql:
            return ["cnt"], [{"cnt": 222}], 2
        if "visting_company_id = 1" in sql:
            return ["cnt"], [{"cnt": 111}], 2
        return ["cnt"], [{"cnt": 999}], 2

    monkeypatch.setattr("app.ai_service.execute_readonly_query", _spy_db)

    svc = AIService(
        client=SimpleNamespace(models=CacheSpyModels()),
        cache_clock=lambda: now_clock[0],
    )
    cfg = _opt_settings(
        RBAC_ENABLED=True,
        RESPONSE_CACHE_TTL_SECONDS=90,
        RESPONSE_CACHE_MAX_ENTRIES=256,
    )

    u1_visitor = _unit_ctx(employee_id=301, unit_id=1, role_id=213, module_ids=(15,), modules=("Visitor",))
    u2_visitor = _unit_ctx(employee_id=302, unit_id=2, role_id=215, module_ids=(15,), modules=("Visitor",))
    u1_visitor_plus_veh = _unit_ctx(
        employee_id=303,
        unit_id=1,
        role_id=216,
        module_ids=(15, 16),
        modules=("Visitor", "Vehicle"),
    )
    sa_ctx = _super_ctx()

    # 1. Unit 1 standalone query -> miss (1 LLM call, 1 DB call)
    r1 = svc.answer_question(question="How many visitors today?", settings=cfg, user_access=u1_visitor)
    assert "111" in r1.answer
    assert r1.cache_hit is False
    assert r1.llm_calls_used == 1
    assert (gemini_calls, db_calls) == (1, 1)

    # 2. Same user & unit within 90s TTL -> HIT (0 LLM calls, 0 DB calls)
    now_clock[0] = 1045.0
    r1_hit = svc.answer_question(question="  how many visitors   today? ", settings=cfg, user_access=u1_visitor)
    assert "111" in r1_hit.answer
    assert r1_hit.cache_hit is True
    assert r1_hit.llm_calls_used == 0
    assert (gemini_calls, db_calls) == (1, 1)

    # 3. Unit 2 asking the EXACT same question -> MUST MISS (zero cross-unit leakage)
    r2 = svc.answer_question(question="How many visitors today?", settings=cfg, user_access=u2_visitor)
    assert "222" in r2.answer
    assert r2.cache_hit is False
    assert (gemini_calls, db_calls) == (2, 2)

    # 4. Unit 1 with different role/module grants -> MUST MISS (zero cross-role leakage)
    r3 = svc.answer_question(question="How many visitors today?", settings=cfg, user_access=u1_visitor_plus_veh)
    assert r3.cache_hit is False
    assert (gemini_calls, db_calls) == (3, 3)

    # 5. Super Admin asking the same question -> MUST MISS
    r4 = svc.answer_question(question="How many visitors today?", settings=cfg, user_access=sa_ctx)
    assert "999" in r4.answer
    assert r4.cache_hit is False
    assert (gemini_calls, db_calls) == (4, 4)

    # 6. Follow-up question with non-empty history ALWAYS bypasses cache
    r_followup = svc.answer_question(
        question="show more details about them",
        history=[{"role": "user", "content": "Visitors today?"}, {"role": "assistant", "content": "111 visitors."}],
        settings=cfg,
        user_access=u1_visitor,
    )
    assert r_followup.cache_hit is False
    assert (gemini_calls, db_calls) == (5, 5)
    # Asking "show more details about them" standalone must NOT have been poisoned by follow-up history (though here with empty history it runs fresh)
    r_followup2 = svc.answer_question(
        question="show more details about them",
        history=[{"role": "user", "content": "Different topic"}, {"role": "assistant", "content": "Done."}],
        settings=cfg,
        user_access=u1_visitor,
    )
    assert r_followup2.cache_hit is False
    assert (gemini_calls, db_calls) == (6, 6)

    # 7. Expired TTL (>= 90s) triggers fresh execution
    now_clock[0] = 1091.0
    r1_expired = svc.answer_question(question="How many visitors today?", settings=cfg, user_access=u1_visitor)
    assert r1_expired.cache_hit is False
    assert (gemini_calls, db_calls) == (7, 7)

    # 8. FastAPI /biac-ai/chat logs cache_hit & llm_calls_used in audit.jsonl
    monkeypatch.setattr(main_module, "check_db_health", lambda _s=None: True)
    monkeypatch.setattr(main_module, "check_global_sql_mode", lambda _s=None: "")
    monkeypatch.setattr(main_module, "settings", cfg)
    monkeypatch.setattr(main_module, "ai_service", svc)
    monkeypatch.setattr(main_module, "resolve_user_access", lambda emp_id, **kwargs: u1_visitor)

    with TestClient(main_module.app) as client:
        resp_miss = client.post("/biac-ai/chat", json={"employeeId": 301, "question": "Fresh cached question?"})
        resp_hit = client.post("/biac-ai/chat", json={"employeeId": 301, "question": "Fresh cached question?"})
    assert resp_miss.status_code == 200
    assert resp_hit.status_code == 200
    assert resp_miss.json()["answer"] == resp_hit.json()["answer"]

    entries = [json.loads(ln) for ln in audit_log.log_path.read_text(encoding="utf-8").splitlines() if ln.strip()]
    assert entries[-2]["cache_hit"] is False
    assert entries[-2]["llm_calls_used"] == 1
    assert entries[-1]["cache_hit"] is True
    assert entries[-1]["llm_calls_used"] == 0


def test_response_cache_lru_eviction_ttl_zero_disable_and_error_non_caching(monkeypatch):
    gemini_calls = 0

    class ErrorThenOkModels:
        def __init__(self) -> None:
            self.fail_sql = True

        def generate_content(self, *, model, contents, config):
            nonlocal gemini_calls
            gemini_calls += 1
            if self.fail_sql:
                return SimpleNamespace(
                    text='{"can_answer": true, "sql": "SELECT password FROM employee_tbl LIMIT 5", "reason": "blocked"}'
                )
            return SimpleNamespace(
                text='{"can_answer": true, "sql": "SELECT COUNT(*) AS cnt FROM organization_tbl", "reason": "ok"}'
            )

    monkeypatch.setattr(
        "app.ai_service.execute_readonly_query",
        lambda sql, **kwargs: (["cnt"], [{"cnt": 18}], 2),
    )

    models = ErrorThenOkModels()
    svc = AIService(client=SimpleNamespace(models=models))
    sa = _super_ctx()

    # 1. Blocked/error response MUST NOT be cached
    res_blk = svc.answer_question(
        question="Show sensitive data",
        settings=_opt_settings(RESPONSE_CACHE_TTL_SECONDS=90),
        user_access=sa,
    )
    assert res_blk.outcome_status == "blocked"
    models.fail_sql = False
    res_ok = svc.answer_question(
        question="Show sensitive data",
        settings=_opt_settings(RESPONSE_CACHE_TTL_SECONDS=90),
        user_access=sa,
    )
    assert res_ok.outcome_status == "ok"
    assert res_ok.cache_hit is False
    assert gemini_calls == 2

    # 2. RESPONSE_CACHE_TTL_SECONDS=0 disables caching cleanly
    gemini_calls = 0
    svc_disabled = AIService(client=SimpleNamespace(models=models))
    no_cache_cfg = _opt_settings(RESPONSE_CACHE_TTL_SECONDS=0)
    svc_disabled.answer_question(question="Count active units", settings=no_cache_cfg, user_access=sa)
    svc_disabled.answer_question(question="Count active units", settings=no_cache_cfg, user_access=sa)
    assert gemini_calls == 2

    # 3. Bounded LRU capacity evicts oldest entry when RESPONSE_CACHE_MAX_ENTRIES=2
    gemini_calls = 0
    svc_lru = AIService(client=SimpleNamespace(models=models))
    lru_cfg = _opt_settings(RESPONSE_CACHE_TTL_SECONDS=90, RESPONSE_CACHE_MAX_ENTRIES=2)
    assert svc_lru.answer_question(question="Q1 units", settings=lru_cfg, user_access=sa).cache_hit is False
    assert svc_lru.answer_question(question="Q2 units", settings=lru_cfg, user_access=sa).cache_hit is False
    assert svc_lru.answer_question(question="Q1 units", settings=lru_cfg, user_access=sa).cache_hit is True  # Q1 touched
    assert svc_lru.answer_question(question="Q3 units", settings=lru_cfg, user_access=sa).cache_hit is False  # Evicts Q2
    assert svc_lru.answer_question(question="Q1 units", settings=lru_cfg, user_access=sa).cache_hit is True
    assert svc_lru.answer_question(question="Q2 units", settings=lru_cfg, user_access=sa).cache_hit is False
    assert gemini_calls == 4

