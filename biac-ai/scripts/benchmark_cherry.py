"""Standalone live CLI benchmark runner for Cherry (BIACONE AI): responses, tokens, and USD/INR cost.

Usage examples (from c:\\Users\\naray\\BIAC_Projects\\biac-ai):
  .\\venv\\Scripts\\python.exe scripts\\benchmark_cherry.py
  .\\venv\\Scripts\\python.exe scripts\\benchmark_cherry.py --compare
  .\\venv\\Scripts\\python.exe scripts\\benchmark_cherry.py --question "How many active units exist?"
  .\\venv\\Scripts\\python.exe scripts\\benchmark_cherry.py --role restricted --unit-id 1 --save-json benchmark_report.json
"""

from __future__ import annotations

import argparse
import json
import os
import sys
import time
from dataclasses import asdict, dataclass
from datetime import datetime, timezone
from pathlib import Path
from typing import Any

import httpx

BASE_DIR = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(BASE_DIR))

from app.ai_service import (  # noqa: E402
    DEFAULT_INR_PER_USD,
    AIService,
    AIServiceConfigError,
    ChatResult,
    RequestDeadlineExceeded,
    resolve_model_pricing,
)
from app.config import Settings, get_settings  # noqa: E402
from app.db import (  # noqa: E402
    COMMON_LOOKUP_TABLES,
    MODULE_TABLES_MAP,
    SUPER_ADMIN_ROLE_ID,
    UserAccessContext,
    build_super_admin_context,
    check_db_health,
    get_engine,
)
from app.schema_catalog import schema_catalog_service  # noqa: E402
from sqlalchemy import text  # noqa: E402


def _configure_console_utf8() -> str:
    """Configure UTF-8 stdout where supported and return safe INR prefix."""
    if hasattr(sys.stdout, "reconfigure"):
        try:
            sys.stdout.reconfigure(encoding="utf-8", errors="replace")
            return "₹"
        except Exception:
            pass
    enc = (getattr(sys.stdout, "encoding", None) or "").lower()
    return "₹" if "utf" in enc else "INR "


INR_PREFIX = _configure_console_utf8()

SUPER_ADMIN_SUITE: list[str] = [
    "Hi Cherry",
    "What can you do?",
    "Delete visitor 1",
    "How many active units exist in BIACONE?",
    "How many active units exist in BIACONE?",
    "How many visitors are in visitor_tbl grouped by status?",
    "Show active approved vendors count by vendor type",
    "Which unregistered visitor vehicles entered recently with visitor names and dates?",
]

RESTRICTED_SUITE: list[str] = [
    "Hi Cherry",
    "What can you do?",
    "Delete visitor 1",
    "How many visitor entries exist for my unit?",
    "How many visitor entries exist for my unit?",
    "Show visitors in my unit grouped by status",
    "Show active approved vendors",
    "Show recent visitor entries with names and dates for my unit",
]

COMPARE_SUPER_SUITE: list[str] = [
    "Hi Cherry",
    "What can you do?",
    "How many active units exist in BIACONE?",
    "How many active units exist in BIACONE?",
    "How many visitors are in visitor_tbl grouped by status?",
    "Show active approved vendors count by vendor type",
    "Which unregistered visitor vehicles entered recently with visitor names and dates?",
]

COMPARE_RESTRICTED_SUITE: list[str] = [
    "Hi Cherry",
    "What can you do?",
    "How many visitor entries exist for my unit?",
    "How many visitor entries exist for my unit?",
    "Show visitors in my unit grouped by status",
    "Show recent visitor entries with names and dates for my unit",
]


@dataclass
class BenchmarkItem:
    index: int
    question: str
    execution_path: str
    status: str
    error_code: str | None
    llm_calls_used: int
    cache_hit: bool
    schema_tables_sent: int | None
    row_count: int
    latency_ms: int
    input_tokens: int
    cached_tokens: int
    output_tokens: int
    thinking_tokens: int
    total_tokens: int
    estimated_cost_usd: float
    estimated_cost_inr: float
    answer: str
    truncated: bool = False


def _lookup_active_super_admin_id(settings: Settings) -> int | None:
    try:
        engine = get_engine(settings)
        with engine.connect() as conn:
            try:
                conn.exec_driver_sql("SET SESSION TRANSACTION READ ONLY")
                emp_id = conn.execute(
                    text(
                        "SELECT employee_id FROM employee_tbl "
                        "WHERE role_id = :rid AND LOWER(TRIM(COALESCE(active_status, ''))) = 'true' "
                        "ORDER BY employee_id LIMIT 1"
                    ),
                    {"rid": SUPER_ADMIN_ROLE_ID},
                ).scalar()
                return int(emp_id) if emp_id is not None else None
            finally:
                conn.rollback()
    except Exception:
        return None


def _build_access_context(
    *,
    role: str,
    unit_id: int,
    employee_id: int | None,
    settings: Settings,
    allowed_tables: frozenset[str],
) -> UserAccessContext:
    if role == "super_admin":
        resolved_id = employee_id or _lookup_active_super_admin_id(settings) or 1
        return build_super_admin_context(
            {
                "employee_id": resolved_id,
                "unit_id": 7,
                "role_name": "Super Admin",
                "first_name": "Benchmark",
                "last_name": "Admin",
            },
            allowed_schema_tables=allowed_tables,
        )

    restricted_tables = (MODULE_TABLES_MAP[15] | COMMON_LOOKUP_TABLES) & allowed_tables
    return UserAccessContext(
        employee_id=employee_id or 9001,
        role_id=213,
        role_name=f"BAI-{unit_id} Unit Security",
        unit_id=max(1, int(unit_id)),
        scope="unit",
        modules=("Visitor",),
        module_ids=(15,),
        allowed_tables=frozenset(restricted_tables),
        first_name="Unit",
        last_name="Benchmark",
    )


def _truncate(text_val: str, width: int) -> str:
    clean = " ".join(str(text_val or "").split())
    if len(clean) <= width:
        return clean
    return clean[: max(1, width - 3)] + "..."


def _pct_drop(baseline: float, optimised: float) -> str:
    if baseline <= 0:
        return "0.0%"
    pct = ((baseline - optimised) / baseline) * 100.0
    sign = "-" if pct >= 0 else "+"
    return f"{sign}{abs(pct):.1f}%"


def _run_service_prompt(
    *,
    idx: int,
    service: AIService,
    question: str,
    cfg: Settings,
    user_access: UserAccessContext,
    inr_rate: float,
) -> BenchmarkItem:
    t0 = time.perf_counter()
    deadline = time.monotonic() + float(cfg.CHAT_REQUEST_TIMEOUT_SECONDS)
    try:
        res: ChatResult = service.answer_question(
            question=question,
            history=[],
            settings=cfg,
            deadline=deadline,
            user_access=user_access,
        )
        elapsed_ms = int((time.perf_counter() - t0) * 1000)
        usd = float(res.estimated_cost_usd or 0.0)
        inr = round(usd * inr_rate, 6)
        return BenchmarkItem(
            index=idx,
            question=question,
            execution_path=res.execution_path or ("cache_hit" if res.cache_hit else "unknown"),
            status=res.outcome_status,
            error_code=res.error_code,
            llm_calls_used=int(res.llm_calls_used),
            cache_hit=bool(res.cache_hit),
            schema_tables_sent=res.schema_tables_sent,
            row_count=int(res.row_count),
            latency_ms=elapsed_ms,
            input_tokens=int(res.input_tokens),
            cached_tokens=int(res.cached_tokens),
            output_tokens=int(res.output_tokens),
            thinking_tokens=int(res.thinking_tokens),
            total_tokens=int(res.total_tokens),
            estimated_cost_usd=usd,
            estimated_cost_inr=inr,
            answer=res.answer,
            truncated=bool(getattr(res, "truncated", False)),
        )
    except RequestDeadlineExceeded:
        elapsed_ms = int((time.perf_counter() - t0) * 1000)
        return BenchmarkItem(
            index=idx,
            question=question,
            execution_path="error",
            status="timeout",
            error_code="request_timeout",
            llm_calls_used=0,
            cache_hit=False,
            schema_tables_sent=None,
            row_count=0,
            latency_ms=elapsed_ms,
            input_tokens=0,
            cached_tokens=0,
            output_tokens=0,
            thinking_tokens=0,
            total_tokens=0,
            estimated_cost_usd=0.0,
            estimated_cost_inr=0.0,
            answer="Request exceeded timeout deadline.",
        )
    except Exception as exc:
        elapsed_ms = int((time.perf_counter() - t0) * 1000)
        return BenchmarkItem(
            index=idx,
            question=question,
            execution_path="error",
            status="error",
            error_code="benchmark_exception",
            llm_calls_used=0,
            cache_hit=False,
            schema_tables_sent=None,
            row_count=0,
            latency_ms=elapsed_ms,
            input_tokens=0,
            cached_tokens=0,
            output_tokens=0,
            thinking_tokens=0,
            total_tokens=0,
            estimated_cost_usd=0.0,
            estimated_cost_inr=0.0,
            answer=f"Error running prompt cleanly: {type(exc).__name__}: {exc}",
        )


def _run_http_prompt(
    *,
    idx: int,
    url: str,
    employee_id: int,
    question: str,
    timeout_s: float,
) -> BenchmarkItem:
    endpoint = f"{url.rstrip('/')}/biac-ai/chat"
    headers = {"Content-Type": "application/json"}
    bearer = os.getenv("BIAC_AI_BEARER_TOKEN", "").strip()
    if bearer:
        headers["Authorization"] = f"Bearer {bearer}"

    t0 = time.perf_counter()
    try:
        resp = httpx.post(
            endpoint,
            json={"employeeId": employee_id, "question": question, "history": []},
            headers=headers,
            timeout=timeout_s,
        )
        elapsed_ms = int((time.perf_counter() - t0) * 1000)
        if resp.status_code == 429:
            return BenchmarkItem(
                index=idx,
                question=question,
                execution_path="error",
                status="rate_limited",
                error_code="http_429",
                llm_calls_used=0,
                cache_hit=False,
                schema_tables_sent=None,
                row_count=0,
                latency_ms=elapsed_ms,
                input_tokens=0,
                cached_tokens=0,
                output_tokens=0,
                thinking_tokens=0,
                total_tokens=0,
                estimated_cost_usd=0.0,
                estimated_cost_inr=0.0,
                answer="Rate limit reached (HTTP 429).",
            )
        resp.raise_for_status()
        body = resp.json()
        return BenchmarkItem(
            index=idx,
            question=question,
            execution_path="http_endpoint",
            status="ok",
            error_code=None,
            llm_calls_used=0,
            cache_hit=False,
            schema_tables_sent=None,
            row_count=int(body.get("rowCount", 0) or 0),
            latency_ms=elapsed_ms,
            input_tokens=0,
            cached_tokens=0,
            output_tokens=0,
            thinking_tokens=0,
            total_tokens=0,
            estimated_cost_usd=0.0,
            estimated_cost_inr=0.0,
            answer=str(body.get("answer", "")),
        )
    except Exception as exc:
        elapsed_ms = int((time.perf_counter() - t0) * 1000)
        return BenchmarkItem(
            index=idx,
            question=question,
            execution_path="error",
            status="error",
            error_code="http_error",
            llm_calls_used=0,
            cache_hit=False,
            schema_tables_sent=None,
            row_count=0,
            latency_ms=elapsed_ms,
            input_tokens=0,
            cached_tokens=0,
            output_tokens=0,
            thinking_tokens=0,
            total_tokens=0,
            estimated_cost_usd=0.0,
            estimated_cost_inr=0.0,
            answer=f"HTTP error calling {endpoint}: {exc}",
        )


def _summarize_items(items: list[BenchmarkItem]) -> dict[str, Any]:
    return {
        "prompts": len(items),
        "llm_calls": sum(i.llm_calls_used for i in items),
        "cache_hits": sum(1 for i in items if i.cache_hit),
        "fast_paths": sum(1 for i in items if i.execution_path == "fast_path"),
        "input_tokens": sum(i.input_tokens for i in items),
        "cached_tokens": sum(i.cached_tokens for i in items),
        "output_tokens": sum(i.output_tokens for i in items),
        "thinking_tokens": sum(i.thinking_tokens for i in items),
        "out_plus_think_tokens": sum(i.output_tokens + i.thinking_tokens for i in items),
        "total_tokens": sum(i.total_tokens for i in items),
        "latency_ms": sum(i.latency_ms for i in items),
        "cost_usd": round(sum(i.estimated_cost_usd for i in items), 9),
        "cost_inr": round(sum(i.estimated_cost_inr for i in items), 6),
    }


def _print_suite_table(title: str, items: list[BenchmarkItem]) -> None:
    print(f"\n=== {title} ===")
    header = (
        f"{'#':>2}  {'Path':<14}  {'Calls':>5}  {'Tbls':>4}  {'Rows':>4}  "
        f"{'Input(Cached)':>15}  {'Out(Think)':>11}  {'Time':>7}  {'Cost (USD)':>11}  "
        f"{'Cost (' + INR_PREFIX.strip() + ')':>10}  Prompt"
    )
    print(header)
    print("-" * len(header))
    for item in items:
        tbls_s = str(item.schema_tables_sent) if item.schema_tables_sent is not None else "-"
        in_cached = f"{item.input_tokens}({item.cached_tokens})"
        out_think = f"{item.output_tokens}({item.thinking_tokens})"
        time_s = f"{item.latency_ms}ms"
        usd_s = f"${item.estimated_cost_usd:.6f}"
        inr_s = f"{INR_PREFIX}{item.estimated_cost_inr:.4f}"
        trunc_tag = " [MAX_TOKENS]" if item.truncated else ""
        print(
            f"{item.index:>2}  {item.execution_path:<14}  {item.llm_calls_used:>5}  "
            f"{tbls_s:>4}  {item.row_count:>4}  {in_cached:>15}  {out_think:>11}  "
            f"{time_s:>7}  {usd_s:>11}  {inr_s:>10}  {_truncate(item.question, 40)}{trunc_tag}"
        )
    totals = _summarize_items(items)
    print("-" * len(header))
    tot_in_cached = f"{totals['input_tokens']}({totals['cached_tokens']})"
    tot_out_think = f"{totals['output_tokens']}({totals['thinking_tokens']})"
    tot_usd_s = f"${totals['cost_usd']:.6f}"
    tot_inr_s = f"{INR_PREFIX}{totals['cost_inr']:.4f}"
    print(
        f"{'TOTAL':<18}  {totals['llm_calls']:>5}  {'-':>4}  {'-':>4}  "
        f"{tot_in_cached:>15}  {tot_out_think:>11}  "
        f"{totals['latency_ms']}ms  {tot_usd_s:>11}  {tot_inr_s:>10}"
    )

    print("\n--- Cherry Replies ---")
    for item in items:
        flags = []
        if item.error_code:
            flags.append(f"{item.status}/{item.error_code}")
        if item.truncated:
            flags.append("MAX_TOKENS")
        status_note = f" [{' | '.join(flags)}]" if flags else ""
        print(f"[{item.index}] Q: {item.question}{status_note}")
        print(f"    Cherry ({item.execution_path}): {_truncate(item.answer, 260)}")


def _print_comparison_table(
    baseline_items: list[BenchmarkItem],
    optimised_items: list[BenchmarkItem],
) -> dict[str, Any]:
    base = _summarize_items(baseline_items)
    opt = _summarize_items(optimised_items)
    print("\n=== Baseline vs. Optimised Comparison ===")
    fmt = "{:<26}  {:>14}  {:>14}  {:>12}"
    print(fmt.format("Metric", "Baseline", "Optimised", "Change"))
    print("-" * 72)
    rows = [
        ("Gemini Calls", str(base["llm_calls"]), str(opt["llm_calls"]), _pct_drop(base["llm_calls"], opt["llm_calls"])),
        ("Input Tokens", str(base["input_tokens"]), str(opt["input_tokens"]), _pct_drop(base["input_tokens"], opt["input_tokens"])),
        ("Cached Input Tokens", str(base["cached_tokens"]), str(opt["cached_tokens"]), "-"),
        ("Output + Thinking Tokens", str(base["out_plus_think_tokens"]), str(opt["out_plus_think_tokens"]), _pct_drop(base["out_plus_think_tokens"], opt["out_plus_think_tokens"])),
        ("Total Tokens", str(base["total_tokens"]), str(opt["total_tokens"]), _pct_drop(base["total_tokens"], opt["total_tokens"])),
        ("Total Latency (ms)", str(base["latency_ms"]), str(opt["latency_ms"]), _pct_drop(base["latency_ms"], opt["latency_ms"])),
        ("Est. Cost (USD)", f"${base['cost_usd']:.6f}", f"${opt['cost_usd']:.6f}", _pct_drop(base["cost_usd"], opt["cost_usd"])),
        (f"Est. Cost ({INR_PREFIX.strip()})", f"{INR_PREFIX}{base['cost_inr']:.4f}", f"{INR_PREFIX}{opt['cost_inr']:.4f}", _pct_drop(base["cost_inr"], opt["cost_inr"])),
    ]
    for metric, b_val, o_val, chg in rows:
        print(fmt.format(metric, b_val, o_val, chg))
    return {"baseline": base, "optimised": opt}


def _check_live_prereqs(cfg: Settings) -> tuple[bool, str | None]:
    api_key = (os.getenv("GEMINI_API_KEY") or cfg.GEMINI_API_KEY or "").strip()
    if not api_key or api_key == "your_gemini_api_key_here":
        return False, "Missing GEMINI_API_KEY. Set GEMINI_API_KEY in .env or environment before running live benchmarks."
    try:
        if not check_db_health(cfg):
            return False, f"MySQL health check returned False for {cfg.DB_HOST}:{cfg.DB_PORT}/{cfg.DB_NAME}."
    except Exception as exc:
        return False, f"Cannot connect to MySQL ({cfg.DB_HOST}:{cfg.DB_PORT}/{cfg.DB_NAME}): {exc}"
    return True, None


def _run_suite(
    *,
    prompts: list[str],
    cfg: Settings,
    user_access: UserAccessContext,
    inr_rate: float,
    delay_seconds: float,
    url: str | None,
) -> list[BenchmarkItem]:
    svc = AIService() if url is None else None
    items: list[BenchmarkItem] = []
    for idx, q in enumerate(prompts, start=1):
        if url is not None:
            item = _run_http_prompt(
                idx=idx,
                url=url,
                employee_id=user_access.employee_id,
                question=q,
                timeout_s=float(cfg.CHAT_REQUEST_TIMEOUT_SECONDS) + 5.0,
            )
        else:
            assert svc is not None
            item = _run_service_prompt(
                idx=idx,
                service=svc,
                question=q,
                cfg=cfg,
                user_access=user_access,
                inr_rate=inr_rate,
            )
        items.append(item)
        if idx < len(prompts) and delay_seconds > 0 and (item.llm_calls_used > 0 or url is not None):
            time.sleep(delay_seconds)
    return items


def build_arg_parser() -> argparse.ArgumentParser:
    parser = argparse.ArgumentParser(
        description="Benchmark Cherry (BIACONE AI) live responses, exact Gemini token counts, and USD/INR cost."
    )
    parser.add_argument(
        "--mode",
        choices=["live"],
        default="live",
        help="Benchmark mode (default: live).",
    )
    parser.add_argument(
        "--compare",
        action="store_true",
        help="Run comparison suite with optimisations OFF (Baseline) vs. ON (Optimised).",
    )
    parser.add_argument(
        "--question",
        type=str,
        default=None,
        help="Run one ad-hoc question and display Cherry's full reply plus token/cost breakdown.",
    )
    parser.add_argument(
        "--role",
        choices=["super_admin", "restricted"],
        default="super_admin",
        help="Access profile for service-layer benchmark (default: super_admin).",
    )
    parser.add_argument(
        "--unit-id",
        type=int,
        default=1,
        help="Unit ID used when --role restricted is selected (default: 1).",
    )
    parser.add_argument(
        "--employee-id",
        type=int,
        default=None,
        help="Optional explicit employeeId for access context or --url payload.",
    )
    parser.add_argument(
        "--url",
        type=str,
        default=None,
        help="Optional FastAPI base URL (e.g. http://127.0.0.1:8001). Server token breakdown remains in logs/audit.jsonl.",
    )
    parser.add_argument(
        "--inr-rate",
        type=float,
        default=DEFAULT_INR_PER_USD,
        help=f"USD to INR exchange rate (default: {DEFAULT_INR_PER_USD}).",
    )
    parser.add_argument(
        "--delay",
        type=float,
        default=1.5,
        help="Polite delay in seconds between live Gemini calls to protect Free Tier RPM (default: 1.5).",
    )
    parser.add_argument(
        "--save-json",
        type=Path,
        default=None,
        help="Optional output path to save full benchmark JSON report.",
    )
    return parser


def main(argv: list[str] | None = None) -> int:
    parser = build_arg_parser()
    args = parser.parse_args(argv)
    cfg = get_settings()

    if args.url is None:
        ok, err_msg = _check_live_prereqs(cfg)
        if not ok:
            print(f"[benchmark error] {err_msg}", file=sys.stderr)
            return 1

    try:
        catalog = schema_catalog_service.get_catalog(settings=cfg)
        allowed_tables = frozenset(catalog.tables.keys())
    except Exception as exc:
        print(f"[benchmark error] Failed to load schema catalog: {exc}", file=sys.stderr)
        return 1

    user_access = _build_access_context(
        role=args.role,
        unit_id=args.unit_id,
        employee_id=args.employee_id,
        settings=cfg,
        allowed_tables=allowed_tables,
    )

    _, pricing_key, used_fallback = resolve_model_pricing(cfg.GEMINI_MODEL)
    synth_model = (cfg.GEMINI_SYNTHESIS_MODEL or "").strip()
    print(
        f"BIACONE AI (Cherry) Benchmark | Role: {user_access.role_name} (scope={user_access.scope}, unit={user_access.unit_id})"
    )
    print(
        f"Primary Model: {cfg.GEMINI_MODEL} | Synthesis Override: {synth_model or 'none'} | INR Rate: {args.inr_rate}"
    )
    if used_fallback:
        print(
            f"[pricing note] Model '{cfg.GEMINI_MODEL}' is not directly in MODEL_PRICING_PER_1M; estimating with '{pricing_key}' rates."
        )
    if args.url is not None:
        print(
            f"[http note] Targeting {args.url.rstrip('/')}/biac-ai/chat. Server token counts stay in audit.jsonl (not exposed over HTTP)."
        )

    report: dict[str, Any] = {
        "timestamp_utc": datetime.now(timezone.utc).isoformat(),
        "role": args.role,
        "scope": user_access.scope,
        "unit_id": user_access.unit_id,
        "primary_model": cfg.GEMINI_MODEL,
        "synthesis_model": synth_model or cfg.GEMINI_MODEL,
        "inr_rate": args.inr_rate,
    }

    try:
        if args.question:
            items = _run_suite(
                prompts=[args.question],
                cfg=cfg,
                user_access=user_access,
                inr_rate=args.inr_rate,
                delay_seconds=0.0,
                url=args.url,
            )
            item = items[0]
            print(f"\nQuestion: {item.question}")
            print(
                f"Path: {item.execution_path} | Status: {item.status} | Calls: {item.llm_calls_used} | "
                f"Tables: {item.schema_tables_sent} | Rows: {item.row_count} | Time: {item.latency_ms}ms"
            )
            print(
                f"Tokens: input={item.input_tokens} (cached={item.cached_tokens}), "
                f"output={item.output_tokens}, thinking={item.thinking_tokens}, total={item.total_tokens}"
            )
            print(f"Estimated Cost: ${item.estimated_cost_usd:.6f} ({INR_PREFIX}{item.estimated_cost_inr:.4f})")
            print(f"\nCherry:\n{item.answer}\n")
            report["mode"] = "single_question"
            report["items"] = [asdict(item)]

        elif args.compare:
            if args.url is not None:
                print(
                    "[benchmark error] --compare requires in-process service mode (omit --url) so optimisation flags can be toggled cleanly.",
                    file=sys.stderr,
                )
                return 1
            prompts = COMPARE_SUPER_SUITE if args.role == "super_admin" else COMPARE_RESTRICTED_SUITE
            baseline_cfg = cfg.model_copy(
                update={
                    "ENABLE_SCHEMA_PRUNING": False,
                    "ENABLE_GREETING_FAST_PATH": False,
                    "ENABLE_SIMPLE_RESULT_FAST_FORMAT": False,
                    "RESPONSE_CACHE_TTL_SECONDS": 0,
                    "MAX_SQL_ROWS_FOR_SYNTHESIS": cfg.MAX_ROWS,
                }
            )
            optimised_cfg = cfg.model_copy(
                update={
                    "ENABLE_SCHEMA_PRUNING": True,
                    "ENABLE_GREETING_FAST_PATH": True,
                    "ENABLE_SIMPLE_RESULT_FAST_FORMAT": True,
                    "RESPONSE_CACHE_TTL_SECONDS": max(1, int(cfg.RESPONSE_CACHE_TTL_SECONDS or 90)),
                }
            )
            baseline_items = _run_suite(
                prompts=prompts,
                cfg=baseline_cfg,
                user_access=user_access,
                inr_rate=args.inr_rate,
                delay_seconds=args.delay,
                url=None,
            )
            optimised_items = _run_suite(
                prompts=prompts,
                cfg=optimised_cfg,
                user_access=user_access,
                inr_rate=args.inr_rate,
                delay_seconds=args.delay,
                url=None,
            )
            _print_suite_table("Baseline (Optimisations OFF)", baseline_items)
            _print_suite_table("Optimised (Optimisation Pack ON)", optimised_items)
            summary_cmp = _print_comparison_table(baseline_items, optimised_items)
            report["mode"] = "compare"
            report["baseline_items"] = [asdict(i) for i in baseline_items]
            report["optimised_items"] = [asdict(i) for i in optimised_items]
            report["comparison"] = summary_cmp

        else:
            prompts = SUPER_ADMIN_SUITE if args.role == "super_admin" else RESTRICTED_SUITE
            items = _run_suite(
                prompts=prompts,
                cfg=cfg,
                user_access=user_access,
                inr_rate=args.inr_rate,
                delay_seconds=args.delay,
                url=args.url,
            )
            _print_suite_table("Cherry Live Benchmark Suite", items)
            report["mode"] = args.mode
            report["items"] = [asdict(i) for i in items]
            report["summary"] = _summarize_items(items)

    except AIServiceConfigError as exc:
        print(f"[benchmark error] {exc}", file=sys.stderr)
        return 1

    if args.save_json is not None:
        out_path: Path = args.save_json
        out_path.parent.mkdir(parents=True, exist_ok=True)
        out_path.write_text(json.dumps(report, indent=2, ensure_ascii=False), encoding="utf-8")
        print(f"\nSaved benchmark report to {out_path}")

    return 0


if __name__ == "__main__":
    raise SystemExit(main())
