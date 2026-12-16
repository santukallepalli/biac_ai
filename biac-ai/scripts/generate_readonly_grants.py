"""Generate least-privilege MySQL read-only grants strictly from `app/allowed_schema.json`.

Usage:
    python scripts/generate_readonly_grants.py [--allow-draft] [--host localhost] [--max-connections 10]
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

from app.config import get_settings  # noqa: E402
from app.schema_catalog import ALLOWED_SCHEMA_PATH, normalize_reviewed_exclusions  # noqa: E402
from app.sql_guard import BLOCKED_COLUMNS, BLOCKED_TABLES  # noqa: E402

DEFAULT_OUTPUT_PATH = BASE_DIR / "scripts" / "biac_ai_ro_grants.sql"

_SAFE_SQL_IDENT_RE = re.compile(r"^[A-Za-z0-9_]+$")
_SAFE_MYSQL_USER_RE = re.compile(r"^[A-Za-z0-9_.-]+$")
_SAFE_MYSQL_HOST_RE = re.compile(r"^[A-Za-z0-9_.:%/-]+$")


def _validate_identifier(value: str, pattern: re.Pattern[str], label: str) -> str:
    cleaned = str(value or "").strip()
    if not cleaned or not pattern.match(cleaned):
        raise ValueError(f"Unsafe or invalid MySQL {label}: {value!r}")
    return cleaned


def generate_readonly_grants_sql(
    *,
    schema_path: Path = ALLOWED_SCHEMA_PATH,
    user: str = "biac_ai_ro",
    auth_user: str = "biac_ai_auth",
    host: str = "localhost",
    db_name: str | None = None,
    max_connections: int = 10,
    allow_draft: bool = False,
) -> tuple[str, int, dict[str, list[str]]]:
    """Build deterministic MySQL column-level GRANT SELECT DDL from `allowed_schema.json`.

    Never executes SQL against MySQL or embeds real credentials.
    """
    if not schema_path.exists():
        raise FileNotFoundError(f"Static schema file not found: {schema_path}")

    raw_data: Any = json.loads(schema_path.read_text(encoding="utf-8"))
    if not isinstance(raw_data, dict) or not isinstance(raw_data.get("tables"), dict):
        raise ValueError(f"Invalid allowed_schema.json structure at {schema_path}")

    status_val = str(raw_data.get("_status", "DRAFT")).strip().upper() or "DRAFT"
    if status_val != "REVIEWED" and not allow_draft:
        raise ValueError(
            f"Refusing to generate grants: allowed_schema.json has `_status='{status_val}'` "
            "(must be 'REVIEWED', or pass `--allow-draft` to preview)."
        )

    safe_user = _validate_identifier(user, _SAFE_MYSQL_USER_RE, "user")
    safe_auth_user = _validate_identifier(auth_user, _SAFE_MYSQL_USER_RE, "auth_user")
    if safe_auth_user == safe_user:
        raise ValueError("`auth_user` must be distinct from the read-only AI `user`.")
    safe_host = _validate_identifier(host, _SAFE_MYSQL_HOST_RE, "host")
    resolved_db = db_name if db_name is not None else get_settings().DB_NAME
    safe_db = _validate_identifier(resolved_db, _SAFE_SQL_IDENT_RE, "database")

    if int(max_connections) < 1:
        raise ValueError(f"`--max-connections` must be >= 1 (got {max_connections})")
    safe_max_conn = int(max_connections)

    per_table_excl, global_excl = normalize_reviewed_exclusions(
        raw_data.get("reviewed_exclusions", {})
    )

    auth_lookup_tables = raw_data.get("auth_lookup_tables", {})
    if not isinstance(auth_lookup_tables, dict):
        auth_lookup_tables = {}

    table_grants: dict[str, list[str]] = {}
    all_candidate_tables = set(raw_data["tables"].keys()) | set(auth_lookup_tables.keys())

    for raw_tbl in sorted(str(t).strip().lower() for t in all_candidate_tables):
        if not raw_tbl or raw_tbl in BLOCKED_TABLES:
            continue
        safe_tbl = _validate_identifier(raw_tbl, _SAFE_SQL_IDENT_RE, "table")

        tbl_excl = per_table_excl.get(safe_tbl, frozenset())
        col_set: set[str] = set()

        raw_cols = raw_data["tables"].get(raw_tbl, {})
        if isinstance(raw_cols, dict):
            for col_name in raw_cols.keys():
                col_l = str(col_name).strip().lower()
                if col_l:
                    col_set.add(col_l)

        auth_cols = auth_lookup_tables.get(raw_tbl, [])
        if isinstance(auth_cols, list):
            for col_name in auth_cols:
                col_l = str(col_name).strip().lower()
                if col_l:
                    col_set.add(col_l)

        approved_cols: list[str] = []
        for col_l in sorted(col_set):
            if col_l in BLOCKED_COLUMNS or col_l in tbl_excl or col_l in global_excl:
                continue
            approved_cols.append(_validate_identifier(col_l, _SAFE_SQL_IDENT_RE, "column"))

        if approved_cols:
            table_grants[safe_tbl] = approved_cols

    if not table_grants:
        raise ValueError("No approved tables/columns remain after applying deny overlays.")

    lines: list[str] = []
    if status_val != "REVIEWED":
        lines.extend(
            [
                "-- =============================================================================",
                "-- WARNING: GENERATED FROM DRAFT SCHEMA -- RE-RUN AFTER HUMAN SIGN-OFF",
                "-- Review scripts/allowed_schema_review.txt, set `_status` to \"REVIEWED\" in",
                "-- app/allowed_schema.json, and re-run without --allow-draft before production.",
                "-- =============================================================================",
                "",
            ]
        )

    lines.extend(
        [
            "-- BIACONE Read-Only AI Admin Assistant — Least-Privilege MySQL Grants",
            f"-- Schema Status : {status_val}",
            f"-- Target Account: '{safe_user}'@'{safe_host}' on `{safe_db}`",
            f"-- Approved Tables: {len(table_grants)}",
            "--",
            "-- IMPORTANT CONNECTION HOST NOTE:",
            "-- * On Linux/macOS, 'localhost' uses the MySQL Unix socket, whereas connections",
            "--   to 127.0.0.1 or a remote app server use TCP ('127.0.0.1' or '<APP_SERVER_IP>').",
            "-- * Pass `--host 127.0.0.1` or `--host <APP_SERVER_IP>` when biac-ai connects via TCP.",
            "-- * Replace '<CHANGE_ME_STRONG_PASSWORD>' before executing in MySQL.",
            "",
            (
                f"CREATE USER IF NOT EXISTS '{safe_user}'@'{safe_host}' "
                f"IDENTIFIED BY '<CHANGE_ME_STRONG_PASSWORD>' "
                f"WITH MAX_USER_CONNECTIONS {safe_max_conn};"
            ),
            f"ALTER USER '{safe_user}'@'{safe_host}' WITH MAX_USER_CONNECTIONS {safe_max_conn};",
            f"REVOKE ALL PRIVILEGES, GRANT OPTION FROM '{safe_user}'@'{safe_host}';",
            "",
        ]
    )

    for tbl_name in sorted(table_grants.keys()):
        cols_sql = ", ".join(f"`{c}`" for c in table_grants[tbl_name])
        lines.append(
            f"GRANT SELECT ({cols_sql}) ON `{safe_db}`.`{tbl_name}` TO '{safe_user}'@'{safe_host}';"
        )

    lines.extend(
        [
            "",
            "-- -----------------------------------------------------------------------------",
            "-- Dedicated Least-Privilege Auth Credential Verification User",
            f"-- Target Account: '{safe_auth_user}'@'{safe_host}' on `{safe_db}`",
            "-- Strictly limited to columns read by `authenticate_employee()` (`/biac-ai/auth/token`).",
            "-- Set AUTH_DB_USER and AUTH_DB_PASSWORD in `.env`; leave blank to reuse DB_USER.",
            "-- Replace '<CHANGE_ME_STRONG_AUTH_PASSWORD>' before executing in MySQL.",
            "-- -----------------------------------------------------------------------------",
            (
                f"CREATE USER IF NOT EXISTS '{safe_auth_user}'@'{safe_host}' "
                f"IDENTIFIED BY '<CHANGE_ME_STRONG_AUTH_PASSWORD>' "
                f"WITH MAX_USER_CONNECTIONS {safe_max_conn};"
            ),
            f"ALTER USER '{safe_auth_user}'@'{safe_host}' WITH MAX_USER_CONNECTIONS {safe_max_conn};",
            f"REVOKE ALL PRIVILEGES, GRANT OPTION FROM '{safe_auth_user}'@'{safe_host}';",
            (
                f"GRANT SELECT (`active_status`, `employee_id`, `password`, `unit_id`, `user_name`) "
                f"ON `{safe_db}`.`employee_tbl` TO '{safe_auth_user}'@'{safe_host}';"
            ),
            (
                f"GRANT SELECT (`org_status`, `organization_id`) "
                f"ON `{safe_db}`.`organization_tbl` TO '{safe_auth_user}'@'{safe_host}';"
            ),
            "",
            "FLUSH PRIVILEGES;",
            "",
        ]
    )
    return "\n".join(lines), len(table_grants), table_grants


def main() -> int:
    parser = argparse.ArgumentParser(
        description="Generate least-privilege MySQL read-only GRANT SQL from app/allowed_schema.json."
    )
    parser.add_argument(
        "--schema",
        type=Path,
        default=ALLOWED_SCHEMA_PATH,
        help="Path to allowed_schema.json",
    )
    parser.add_argument(
        "--output",
        type=Path,
        default=DEFAULT_OUTPUT_PATH,
        help="Output SQL file path (default: scripts/biac_ai_ro_grants.sql)",
    )
    parser.add_argument("--user", default="biac_ai_ro", help="MySQL read-only AI username")
    parser.add_argument(
        "--auth-user",
        default="biac_ai_auth",
        help="MySQL dedicated credential-check username",
    )
    parser.add_argument("--host", default="localhost", help="MySQL account host")
    parser.add_argument("--db", default=None, help="Target MySQL database name")
    parser.add_argument(
        "--max-connections",
        type=int,
        default=10,
        help="WITH MAX_USER_CONNECTIONS limit (default: 10)",
    )
    parser.add_argument(
        "--allow-draft",
        action="store_true",
        help="Allow preview generation when _status is DRAFT",
    )
    args = parser.parse_args()

    try:
        sql_text, table_count, _ = generate_readonly_grants_sql(
            schema_path=args.schema,
            user=args.user,
            auth_user=args.auth_user,
            host=args.host,
            db_name=args.db,
            max_connections=args.max_connections,
            allow_draft=args.allow_draft,
        )
    except Exception as exc:
        print(f"ERROR: {exc}", file=sys.stderr)
        return 1

    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(sql_text, encoding="utf-8")
    print(
        f"Generated {args.output} for '{args.user}'@'{args.host}' "
        f"covering {table_count} tables (MAX_USER_CONNECTIONS {args.max_connections})."
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
