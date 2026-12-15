"""Export and drift-check static schema allowlist (`app/allowed_schema.json`) + human review report.

Usage:
    python scripts/export_allowed_schema.py          # Generate/update allowed_schema.json + review file
    python scripts/export_allowed_schema.py --check  # Fail non-zero on unreviewed DB drift
"""

from __future__ import annotations

import argparse
import json
import re
import sys
from pathlib import Path
from typing import Any

BASE_DIR = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(BASE_DIR))

from app.config import Settings, get_settings  # noqa: E402
from app.schema_catalog import (  # noqa: E402
    ALLOWED_SCHEMA_PATH,
    load_live_schema,
    normalize_reviewed_exclusions,
)

REVIEW_TXT_PATH = BASE_DIR / "scripts" / "allowed_schema_review.txt"

AUTH_LOOKUP_TABLES: dict[str, list[str]] = {
    "employee_tbl": [
        "employee_id",
        "unit_id",
        "role_id",
        "active_status",
        "first_name",
        "last_name",
    ]
}

TIER1_SUBSTRINGS: tuple[str, ...] = (
    "aadhar",
    "aadhaar",
    "passport",
    "password",
    "salary",
    "email",
    "phone",
    "mobile",
    "idproof",
    "prooftype",
    "licen",
    "bank",
    "address",
    "token",
    "secret",
    "pannumber",
    "codepin",
)

TIER2_TOKENS: tuple[str, ...] = (
    "pan",
    "pin",
    "otp",
    "dob",
    "visa",
)

PRIORITY_PERSONAL_TABLES: tuple[str, ...] = (
    "employee_tbl",
    "visitor_tbl",
    "visiting_details",
)

_CAMEL_BOUNDARY_RE = re.compile(r"([a-z0-9])([A-Z])")


def tokenize_identifier(name: str) -> list[str]:
    """Split snake_case and camelCase identifiers into lowercase tokens."""
    with_underscores = _CAMEL_BOUNDARY_RE.sub(r"\1_\2", name)
    return [part.lower() for part in re.split(r"[_\W]+", with_underscores) if part]


def match_pii_column(col_name: str) -> list[str]:
    """Return matching Tier 1 / Tier 2 PII review reasons for a column name."""
    col_l = col_name.lower()
    reasons: list[str] = []

    for substr in TIER1_SUBSTRINGS:
        if substr in col_l:
            reasons.append(f"Tier1:{substr}")

    tokens = set(tokenize_identifier(col_name))
    for tok in TIER2_TOKENS:
        if tok in tokens:
            reasons.append(f"Tier2:{tok}")

    return reasons


def scan_pii_columns(
    tables: dict[str, dict[str, dict[str, Any]]],
) -> list[dict[str, Any]]:
    """Run two-tier PII pattern scan across all exposed columns."""
    flagged: list[dict[str, Any]] = []
    for tbl in sorted(tables.keys()):
        for col in sorted(tables[tbl].keys()):
            reasons = match_pii_column(col)
            if reasons:
                meta = tables[tbl][col]
                flagged.append(
                    {
                        "table": tbl,
                        "column": col,
                        "column_type": str(meta.get("column_type", meta.get("data_type", ""))),
                        "reasons": reasons,
                    }
                )
    return flagged


def _sort_tables_dict(
    raw_tables: dict[str, dict[str, dict[str, Any]]],
) -> dict[str, dict[str, dict[str, Any]]]:
    """Return deterministically sorted `{table: {column: metadata}}` structure."""
    ordered: dict[str, dict[str, dict[str, Any]]] = {}
    for tbl in sorted(raw_tables.keys()):
        cols = raw_tables[tbl]
        ordered[tbl] = {
            col: {
                "data_type": str(cols[col]["data_type"]).lower(),
                "column_type": str(cols[col]["column_type"]).lower(),
                "pk": bool(cols[col]["pk"]),
            }
            for col in sorted(cols.keys())
        }
    return ordered


def apply_reviewed_exclusions(
    live_tables: dict[str, dict[str, dict[str, Any]]],
    raw_exclusions: object,
) -> dict[str, dict[str, dict[str, Any]]]:
    """Strip columns listed in `reviewed_exclusions` from live introspected tables."""
    per_table_excl, global_excl = normalize_reviewed_exclusions(raw_exclusions)
    filtered: dict[str, dict[str, dict[str, Any]]] = {}
    for tbl, cols in live_tables.items():
        tbl_l = tbl.lower()
        tbl_excl = per_table_excl.get(tbl_l, frozenset())
        kept = {
            col: meta
            for col, meta in cols.items()
            if col.lower() not in tbl_excl and col.lower() not in global_excl
        }
        if kept:
            filtered[tbl_l] = kept
    return _sort_tables_dict(filtered)


def sort_tables_for_review(table_names: list[str]) -> list[str]:
    """Order priority personal-data & vendor/contractor tables first, then alphabetical."""
    priority_idx = {name: i for i, name in enumerate(PRIORITY_PERSONAL_TABLES)}

    def _sort_key(tbl: str) -> tuple[int, int, str]:
        if tbl in priority_idx:
            return (0, priority_idx[tbl], tbl)
        if tbl.startswith(("contract_", "contractor_", "vendor_")) or tbl == "security_clearance_tbl":
            return (1, 0, tbl)
        return (2, 0, tbl)

    return sorted(table_names, key=_sort_key)


def write_review_file(
    *,
    tables: dict[str, dict[str, dict[str, Any]]],
    reviewed_exclusions: dict[str, list[str]],
    status: str,
    review_path: Path = REVIEW_TXT_PATH,
) -> None:
    """Write complete per-table human review dump with high-risk tables first."""
    ordered_tables = sort_tables_for_review(list(tables.keys()))
    lines: list[str] = [
        "BIACONE AI Assistant — Static Schema Allowlist Human Review Sheet",
        f"Current Status: {status}",
        f"Total Exposed Tables: {len(tables)}",
        f"Total Exposed Columns: {sum(len(cols) for cols in tables.values())}",
        "=" * 80,
        "Review Instructions:",
        "1. High-priority personal-data tables appear first (`employee_tbl`, `visitor_tbl`,",
        "   `visiting_details`, and vendor/contractor tables), followed by all others.",
        "2. Check BOTH [PII-FLAGGED] items and short abbreviations (e.g. `ph_no`, `org_phone_no`).",
        "3. To exclude any column, add it to `reviewed_exclusions` in `app/allowed_schema.json`",
        "   under its table name, re-run `export_allowed_schema.py`, and set `_status` to `REVIEWED`.",
        "=" * 80,
        "",
    ]

    for tbl in ordered_tables:
        cols = tables[tbl]
        lines.append(f"[{tbl}] ({len(cols)} columns)")
        for col in sorted(cols.keys()):
            meta = cols[col]
            pk_marker = " PK" if meta.get("pk") else ""
            reasons = match_pii_column(col)
            flag_str = f"  [PII-FLAGGED: {', '.join(reasons)}]" if reasons else ""
            lines.append(f"  - {col} ({meta.get('column_type', '')}{pk_marker}){flag_str}")
        lines.append("")

    if reviewed_exclusions:
        lines.append("=" * 80)
        lines.append("Configured `reviewed_exclusions`:")
        for tbl in sorted(reviewed_exclusions.keys()):
            cols_list = ", ".join(reviewed_exclusions[tbl])
            lines.append(f"  - {tbl}: {cols_list}")
        lines.append("")

    review_path.write_text("\n".join(lines), encoding="utf-8")


def export_schema(
    *,
    schema_path: Path = ALLOWED_SCHEMA_PATH,
    review_path: Path = REVIEW_TXT_PATH,
    cfg: Settings | None = None,
    live_tables: dict[str, dict[str, dict[str, Any]]] | None = None,
) -> tuple[dict[str, Any], list[dict[str, Any]]]:
    """Export `allowed_schema.json` preserving `reviewed_exclusions` and resetting `_status` on diff."""
    settings = cfg or get_settings()
    raw_live = live_tables if live_tables is not None else load_live_schema(settings)

    prev_data: dict[str, Any] = {}
    if schema_path.exists():
        prev_data = json.loads(schema_path.read_text(encoding="utf-8"))

    raw_exclusions = prev_data.get("reviewed_exclusions", {})
    if not isinstance(raw_exclusions, dict):
        raw_exclusions = {}
    normalized_exclusions: dict[str, list[str]] = {
        str(k).strip().lower(): sorted({str(c).strip().lower() for c in v if str(c).strip()})
        for k, v in sorted(raw_exclusions.items())
        if isinstance(v, list) and any(str(c).strip() for c in v)
    }

    filtered_tables = apply_reviewed_exclusions(raw_live, normalized_exclusions)

    prev_tables = prev_data.get("tables")
    prev_auth = prev_data.get("auth_lookup_tables")
    prev_status = str(prev_data.get("_status", "DRAFT")).strip() or "DRAFT"

    if (
        prev_data
        and prev_tables == filtered_tables
        and prev_auth == AUTH_LOOKUP_TABLES
    ):
        next_status = prev_status
    else:
        next_status = "DRAFT"

    payload: dict[str, Any] = {
        "_status": next_status,
        "tables": filtered_tables,
        "auth_lookup_tables": AUTH_LOOKUP_TABLES,
        "reviewed_exclusions": normalized_exclusions,
    }
    schema_path.write_text(json.dumps(payload, indent=2) + "\n", encoding="utf-8")

    flagged = scan_pii_columns(filtered_tables)
    write_review_file(
        tables=filtered_tables,
        reviewed_exclusions=normalized_exclusions,
        status=next_status,
        review_path=review_path,
    )
    return payload, flagged


def check_schema_drift(
    *,
    schema_path: Path = ALLOWED_SCHEMA_PATH,
    cfg: Settings | None = None,
    live_tables: dict[str, dict[str, dict[str, Any]]] | None = None,
) -> list[str]:
    """Compare live schema (minus `reviewed_exclusions`) against `allowed_schema.json`."""
    if not schema_path.exists():
        return [f"Missing static schema file: {schema_path}"]

    stored = json.loads(schema_path.read_text(encoding="utf-8"))
    stored_tables = stored.get("tables", {})
    raw_exclusions = stored.get("reviewed_exclusions", {})

    settings = cfg or get_settings()
    raw_live = live_tables if live_tables is not None else load_live_schema(settings)
    expected_tables = apply_reviewed_exclusions(raw_live, raw_exclusions)

    diffs: list[str] = []
    live_names = set(expected_tables.keys())
    stored_names = {str(k).lower() for k in stored_tables.keys()}

    for added_tbl in sorted(live_names - stored_names):
        diffs.append(f"+ TABLE added in DB (not in allowed_schema.json): {added_tbl}")
    for removed_tbl in sorted(stored_names - live_names):
        diffs.append(f"- TABLE removed/hidden in DB (still in allowed_schema.json): {removed_tbl}")

    for tbl in sorted(live_names & stored_names):
        live_cols = expected_tables[tbl]
        stored_cols = stored_tables.get(tbl, {})
        live_col_names = set(live_cols.keys())
        stored_col_names = {str(k).lower() for k in stored_cols.keys()}

        for added_col in sorted(live_col_names - stored_col_names):
            diffs.append(f"+ COLUMN unreviewed in DB: {tbl}.{added_col} ({live_cols[added_col]['column_type']})")
        for removed_col in sorted(stored_col_names - live_col_names):
            diffs.append(f"- COLUMN missing from DB: {tbl}.{removed_col}")
        for col in sorted(live_col_names & stored_col_names):
            if live_cols[col] != stored_cols[col]:
                diffs.append(
                    f"~ COLUMN metadata changed: {tbl}.{col} "
                    f"(stored={stored_cols[col]}, live={live_cols[col]})"
                )

    return diffs


def print_pii_report(flagged: list[dict[str, Any]]) -> None:
    """Print structured Two-Tier PII scan report to stdout."""
    print("\n=== Two-Tier PII Review Report ===")
    print(f"Flagged columns across allowed_schema.json: {len(flagged)}")
    if not flagged:
        print("  (none)")
        return
    for item in flagged:
        reasons = ", ".join(item["reasons"])
        print(f"  - {item['table']}.{item['column']} ({item['column_type']}) [{reasons}]")


def main() -> int:
    parser = argparse.ArgumentParser(description="Export or drift-check app/allowed_schema.json")
    parser.add_argument(
        "--check",
        action="store_true",
        help="Verify live DB matches app/allowed_schema.json (ignoring reviewed_exclusions).",
    )
    args = parser.parse_args()

    if args.check:
        diffs = check_schema_drift()
        if diffs:
            print("Schema drift detected between live MySQL and app/allowed_schema.json:")
            for line in diffs:
                print(f"  {line}")
            return 1
        print("Schema check PASSED: app/allowed_schema.json is in sync with live MySQL (honoring reviewed_exclusions).")
        return 0

    payload, flagged = export_schema()
    total_cols = sum(len(cols) for cols in payload["tables"].values())
    print(
        f"Exported {ALLOWED_SCHEMA_PATH} (_status={payload['_status']}, "
        f"tables={len(payload['tables'])}, columns={total_cols})"
    )
    print(f"Wrote full human review sheet to {REVIEW_TXT_PATH}")
    print_pii_report(flagged)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
