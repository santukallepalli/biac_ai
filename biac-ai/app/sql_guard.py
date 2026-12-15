"""Strict read-only `sqlglot` AST SQL validator and safety sanitizer for BIACONE AI queries."""

from __future__ import annotations

import hashlib
import logging
import re
from pathlib import Path
from typing import Any

import sqlglot
from sqlglot import exp
from sqlglot.errors import OptimizeError, ParseError, SqlglotError
from sqlglot.optimizer.qualify import qualify
from sqlglot.optimizer.scope import Scope, traverse_scope

from app.config import get_settings

# Prevent sqlglot from logging raw unparseable SQL (and user/literal contents) on fallback commands.
logging.getLogger("sqlglot").setLevel(logging.ERROR)

BLOCKED_TABLES: frozenset[str] = frozenset(
    {
        "users",
        "employee_tbl_addresses",
        "address_tbl",
        "contact_tbl",
        "hibernate_sequence",
        "vehicle_insureancecsv",
        "vehicleroadtaxcsv",
    }
)

BLOCKED_SCHEMAS: frozenset[str] = frozenset(
    {
        "information_schema",
        "performance_schema",
        "mysql",
        "sys",
    }
)

BLOCKED_COLUMNS: frozenset[str] = frozenset(
    {
        "password",
        "token",
        "user_name",
        "aadhar_number",
        "aadhar_no",
        "driver_aadhar_number",
        "opting_driver_aadhar_no",
        "passport_number",
        "passport_no",
        "visa_number",
        "visa_no",
        "identity_type",
        "identity_no",
        "idproof_number",
        "id_proofno",
        "driver_identity_no",
        "opting_driver_identity_no",
        "pannumber",
        "pan_number",
        "otp",
        "t_codepin",
        "tcode_pin",
        "t_codepinduress",
        "tcodepin_duress",
        "t_identification",
        "email",
        "emailid",
        "t_email",
        "t_email_address",
        "mobile",
        "phone",
        "alternate_phone",
        "company_phone",
        "contact_no",
        "driver_mobile",
        "driver_phoneno",
        "driver_phone_no",
        "opting_driver_phone_no",
        "mobile_no",
        "t_mobile",
        "t_home_tel",
        "thome_tel",
        "office_number",
        "fax",
        "dob",
        "date_of_birth",
        "visitor_address",
        "addr_line_1",
        "addr_line_2",
        "address_line_1",
        "address_line_2",
        "postal_code",
        "zipcode",
        "present_address",
        "permanent_address",
        "t_address",
        "profile_picture",
        "passport_file",
        "visa_file",
        "cform",
        "inter_view_doc",
        "upload",
        "img_picture",
        "t_photo_file",
        "photo",
        "copy_of_certificate",
        "copy_of_validcontract",
        "pf_and_esi_paying",
        "any_other_security_clearance",
        "document_upload",
        "barcode_id",
        "barcode_url",
        "contract_license_no",
    }
)

BLOCKED_KEYWORDS: frozenset[str] = frozenset(
    {
        "INSERT",
        "UPDATE",
        "DELETE",
        "DROP",
        "ALTER",
        "TRUNCATE",
        "CREATE",
        "REPLACE",
        "MERGE",
        "GRANT",
        "REVOKE",
        "CALL",
        "EXEC",
        "EXECUTE",
        "LOAD",
        "OUTFILE",
        "DUMPFILE",
        "INTO",
        "SET",
        "SHOW",
        "LOCK",
        "UNLOCK",
        "KILL",
        "FLUSH",
        "PREPARE",
        "DEALLOCATE",
        "HANDLER",
        "RENAME",
        "USE",
        "EXPLAIN",
        "DESCRIBE",
        "ANALYZE",
        "OPTIMIZE",
        "REPAIR",
        "DO",
    }
)

BLOCKED_FUNCTIONS: frozenset[str] = frozenset(
    {
        "VERSION",
        "CURRENT_VERSION",
        "USER",
        "CURRENT_USER",
        "SESSION_USER",
        "SYSTEM_USER",
        "DATABASE",
        "CURRENT_SCHEMA",
        "SCHEMA",
        "CONNECTION_ID",
        "UPDATEXML",
        "EXTRACTVALUE",
        "BENCHMARK",
        "SLEEP",
        "LOAD_FILE",
        "GET_LOCK",
        "RELEASE_LOCK",
        "IS_FREE_LOCK",
        "IS_USED_LOCK",
        "NAME_CONST",
        "UUID",
        "UUID_SHORT",
        "INET_ATON",
        "FOUND_ROWS",
        "ROW_COUNT",
    }
)

MAX_JOINS_PER_SELECT = 9
MAX_SELF_JOINS_PER_SELECT = 2

_DISALLOWED_AST_NODES: tuple[type[exp.Expression], ...] = (
    exp.Insert,
    exp.Update,
    exp.Delete,
    exp.Drop,
    exp.Alter,
    exp.Create,
    exp.TruncateTable,
    exp.Command,
    exp.Into,
    exp.Lock,
    exp.Set,
    exp.Show,
    exp.Describe,
    exp.Merge,
    exp.Kill,
)

_BLOCKED_FUNC_AST_NAMES: dict[type[exp.Expression], str] = {
    exp.CurrentVersion: "VERSION",
    exp.CurrentSchema: "DATABASE",
    exp.CurrentUser: "CURRENT_USER",
    exp.SessionUser: "SESSION_USER",
    exp.Uuid: "UUID",
}

_SINGLE_OR_DOUBLE_QUOTED_RE = re.compile(
    r"'(?:\\.|''|[^'\\])*'|\"(?:\\.|\"\"|[^\"\\])*\"|`(?:``|[^`])*`"
)
_BARE_WORD_RE = re.compile(r"\b[A-Za-z_][A-Za-z0-9_]*\b")
_DISALLOWED_COMMAND_KEYWORD_RE = re.compile(
    r"\b(INSERT|UPDATE|DELETE|DROP|ALTER|TRUNCATE|CREATE|REPLACE|MERGE|GRANT|REVOKE|"
    r"CALL|EXEC|EXECUTE|SHOW|SET|DESCRIBE|EXPLAIN|LOCK|UNLOCK|INTO|OUTFILE|DUMPFILE)\b",
    re.IGNORECASE,
)

_SCHEMA_CACHE: dict[
    Path, tuple[tuple[int, int, str], dict[str, dict[str, str]], dict[str, frozenset[str]], frozenset[str]]
] = {}


class SQLValidationError(ValueError):
    """Raised when generated or supplied SQL violates read-only or allowlist rules."""

    def __init__(self, message: str, code: str = "invalid_sql") -> None:
        super().__init__(message)
        self.message = message
        self.code = code


def clear_guard_schema_cache() -> None:
    """Clear the cached static schema overlay inside sql_guard (useful in tests)."""
    _SCHEMA_CACHE.clear()


def _preparse_scan_and_clean(sql: str) -> str:
    """Reject comments/hints (`/*!`, `/*+`), unterminated quotes/comments, and stacked statements."""
    if not sql or not isinstance(sql, str):
        raise SQLValidationError("SQL query is empty.", code="empty_sql")
    if "\x00" in sql:
        raise SQLValidationError("Invalid null byte in SQL query.", code="invalid_sql")

    out: list[str] = []
    n = len(sql)
    i = 0
    quote: str | None = None
    seen_semicolon = False

    while i < n:
        ch = sql[i]

        if quote is not None:
            if seen_semicolon:
                raise SQLValidationError(
                    "Multiple SQL statements are not allowed.",
                    code="multiple_statements",
                )
            out.append(ch)
            if ch == "\\" and quote != "`" and i + 1 < n:
                out.append(sql[i + 1])
                i += 2
                continue
            if ch == quote:
                if i + 1 < n and sql[i + 1] == quote:
                    out.append(sql[i + 1])
                    i += 2
                    continue
                quote = None
            i += 1
            continue

        if ch in ("'", '"', "`"):
            if seen_semicolon:
                raise SQLValidationError(
                    "Multiple SQL statements are not allowed.",
                    code="multiple_statements",
                )
            quote = ch
            out.append(ch)
            i += 1
            continue

        # Block MySQL executable conditional comments and optimizer hints pre-parse.
        if sql.startswith("/*!", i):
            raise SQLValidationError(
                "MySQL executable comments are not permitted.",
                code="blocked_comment",
            )
        if sql.startswith("/*+", i):
            raise SQLValidationError(
                "MySQL optimizer hints are not permitted.",
                code="blocked_comment",
            )

        if sql.startswith("/*", i):
            end = sql.find("*/", i + 2)
            if end == -1:
                raise SQLValidationError(
                    "Unterminated block comment in SQL query.",
                    code="invalid_sql",
                )
            out.append(" ")
            i = end + 2
            continue

        if ch == "#" or sql.startswith("--", i):
            newline = sql.find("\n", i)
            out.append(" ")
            if newline == -1:
                break
            i = newline + 1
            continue

        if ch == ";":
            if seen_semicolon:
                raise SQLValidationError(
                    "Multiple SQL statements are not allowed.",
                    code="multiple_statements",
                )
            seen_semicolon = True
            i += 1
            continue

        if not ch.isspace() and seen_semicolon:
            raise SQLValidationError(
                "Multiple SQL statements are not allowed.",
                code="multiple_statements",
            )

        out.append(ch)
        i += 1

    if quote is not None:
        raise SQLValidationError(
            "Unterminated string or identifier quote in SQL query.",
            code="invalid_sql",
        )

    cleaned = "".join(out).strip()
    if not cleaned:
        raise SQLValidationError("SQL query is empty.", code="empty_sql")
    return cleaned


def strip_sql_comments(sql: str) -> str:
    """Backward-compatible wrapper validating comments/quotes before AST parse."""
    return _preparse_scan_and_clean(sql)


def _detect_blocked_keyword_hint(sql: str) -> str | None:
    """Return first blocked DML/DDL/admin keyword found outside quoted literals, if any."""
    unquoted = _SINGLE_OR_DOUBLE_QUOTED_RE.sub(" ", sql)
    match = _DISALLOWED_COMMAND_KEYWORD_RE.search(unquoted)
    return match.group(1).upper() if match else None


def _get_schema_context(
    schema_path: Path | None = None,
) -> tuple[dict[str, dict[str, str]], dict[str, frozenset[str]], frozenset[str]]:
    """Load cached plain-type schema map and exclusion overlays without circular imports."""
    from app.schema_catalog import ALLOWED_SCHEMA_PATH, build_sqlglot_schema_and_overlays

    target = (schema_path or ALLOWED_SCHEMA_PATH).resolve()
    stat = target.stat()
    raw_digest = hashlib.sha256(target.read_bytes()).hexdigest()
    fingerprint = (stat.st_size, stat.st_mtime_ns, raw_digest)

    cached = _SCHEMA_CACHE.get(target)
    if cached is not None and cached[0] == fingerprint:
        return cached[1], cached[2], cached[3]

    sqlglot_schema, per_table_excl, global_excl = build_sqlglot_schema_and_overlays(target)
    _SCHEMA_CACHE[target] = (fingerprint, sqlglot_schema, per_table_excl, global_excl)
    return sqlglot_schema, per_table_excl, global_excl


def _check_forbidden_nodes_and_variables(expr: exp.Expression) -> None:
    """Reject non-SELECT/UNION roots, DML/DDL nodes, locking clauses, and SQL variables."""
    if not isinstance(expr, (exp.Select, exp.Union)):
        kw = _detect_blocked_keyword_hint(expr.sql(dialect="mysql"))
        if kw:
            raise SQLValidationError(
                f"Operation or keyword `{kw}` is not allowed in read-only mode.",
                code="blocked_keyword",
            )
        raise SQLValidationError(
            "Only read-only SELECT queries are permitted.",
            code="not_select",
        )

    for node in expr.walk():
        if isinstance(node, _DISALLOWED_AST_NODES):
            kw = _detect_blocked_keyword_hint(node.sql(dialect="mysql")) or type(node).__name__.upper()
            raise SQLValidationError(
                f"Operation or keyword `{kw}` is not allowed in read-only mode.",
                code="blocked_keyword",
            )
        if isinstance(node, exp.SessionParameter):
            raise SQLValidationError(
                "System variables (`@@...`) are not permitted in read-only mode.",
                code="blocked_keyword",
            )
        if isinstance(node, exp.Parameter):
            raise SQLValidationError(
                "User variables (`@...`) are not permitted in read-only mode.",
                code="blocked_keyword",
            )
        if isinstance(node, exp.PropertyEQ):
            raise SQLValidationError(
                "Variable assignments (`:=`) are not permitted in read-only mode.",
                code="blocked_keyword",
            )


def _check_stars(expr: exp.Expression) -> None:
    """Reject every `SELECT *`, `(*)`, and `table.*` except direct `COUNT(*)`."""
    for star in expr.find_all(exp.Star):
        if isinstance(star.parent, exp.Count):
            continue
        raise SQLValidationError(
            "Wildcard `SELECT *` and `.*` projections are blocked. Select explicit non-sensitive columns only.",
            code="select_star",
        )


def _check_blocked_functions(expr: exp.Expression) -> None:
    """Block metadata/info-leak, time-delay, file-read, and lock functions."""
    for node in expr.find_all(exp.Expression):
        if type(node) in _BLOCKED_FUNC_AST_NAMES:
            fn_name = _BLOCKED_FUNC_AST_NAMES[type(node)]
            raise SQLValidationError(
                f"Function `{fn_name}()` is not permitted.",
                code="blocked_function",
            )
        if isinstance(node, exp.Func):
            if isinstance(node, exp.Anonymous):
                fn_name = (node.name or "").strip().upper()
            else:
                fn_name = (node.sql_name() or "").strip().upper()
            if fn_name in BLOCKED_FUNCTIONS:
                raise SQLValidationError(
                    f"Function `{fn_name}()` is not permitted.",
                    code="blocked_function",
                )


def _validate_qualifier_db_and_catalog(
    db_name_raw: str,
    catalog_raw: str,
    active_db: str,
) -> None:
    """Block cross-database qualifiers and system schemas."""
    catalog_l = catalog_raw.strip().lower()
    db_l = db_name_raw.strip().lower()
    if catalog_l:
        raise SQLValidationError(
            f"Access to external catalog `{catalog_l}` is not allowed.",
            code="blocked_schema",
        )
    if db_l in BLOCKED_SCHEMAS:
        raise SQLValidationError(
            f"Access to system schema `{db_l}` is not allowed.",
            code="blocked_schema",
        )
    if db_l and db_l != active_db:
        raise SQLValidationError(
            f"Access to external database schema `{db_l}` is not allowed.",
            code="blocked_schema",
        )


def _collect_visible_table_map(scope: Scope) -> tuple[dict[str, str], set[str]]:
    """Collect alias -> physical_table mapping visible inside `scope` and ancestor scopes."""
    alias_to_table: dict[str, str] = {}
    visible_tables: set[str] = set()
    curr: Scope | None = scope
    while curr is not None:
        for key, (_, src) in curr.selected_sources.items():
            if isinstance(src, exp.Table):
                tbl_l = src.name.strip().lower()
                alias_to_table.setdefault(key.strip().lower(), tbl_l)
                alias_to_table.setdefault(tbl_l, tbl_l)
                visible_tables.add(tbl_l)
        curr = curr.parent
    return alias_to_table, visible_tables


def _check_scopes_tables_overlays_and_joins(
    expr: exp.Expression,
    *,
    sqlglot_schema: dict[str, dict[str, str]],
    per_table_exclusions: dict[str, frozenset[str]],
    global_exclusions: frozenset[str],
    active_db: str,
) -> None:
    """Enforce DB/table allowlists, deny overlays, and per-SELECT join/self-join caps."""
    scopes = traverse_scope(expr)
    for scope in scopes:
        physical_counts: dict[str, int] = {}

        for _src_key, (node, src) in scope.selected_sources.items():
            if isinstance(node, exp.Table):
                _validate_qualifier_db_and_catalog(node.db, node.catalog, active_db)

            if isinstance(src, exp.Table):
                _validate_qualifier_db_and_catalog(src.db, src.catalog, active_db)
                tbl_l = src.name.strip().lower()
                if tbl_l in BLOCKED_TABLES:
                    raise SQLValidationError(
                        f"Access to restricted table `{tbl_l}` is not permitted.",
                        code="blocked_table",
                    )
                if tbl_l not in sqlglot_schema:
                    raise SQLValidationError(
                        f"Unknown or unlisted table `{tbl_l}` is not in the allowed schema.",
                        code="unknown_table",
                    )
                physical_counts[tbl_l] = physical_counts.get(tbl_l, 0) + 1

        # Also inspect any orphaned Table nodes inside scope (e.g. CTE shadowing blocked table names? No, CTEs map to Scope).
        # Inspect columns visible in this scope against BLOCKED_COLUMNS and reviewed_exclusions BEFORE qualify().
        alias_to_table, visible_tables = _collect_visible_table_map(scope)
        for col_node in scope.columns:
            col_db = (col_node.db or "").strip().lower()
            if col_db:
                _validate_qualifier_db_and_catalog(col_db, col_node.catalog or "", active_db)

            col_l = col_node.name.strip().lower()
            if col_l in BLOCKED_COLUMNS:
                raise SQLValidationError(
                    f"Access to sensitive column `{col_l}` is not permitted.",
                    code="blocked_column",
                )
            if col_l in global_exclusions:
                raise SQLValidationError(
                    f"Access to excluded column `{col_l}` is not permitted.",
                    code="blocked_column",
                )

            col_tbl = (col_node.table or "").strip().lower()
            if col_tbl:
                resolved_tbl = alias_to_table.get(col_tbl, col_tbl)
                if col_l in per_table_exclusions.get(resolved_tbl, frozenset()):
                    raise SQLValidationError(
                        f"Access to excluded column `{resolved_tbl}.{col_l}` is not permitted.",
                        code="blocked_column",
                    )
            else:
                for vis_tbl in visible_tables:
                    if col_l in per_table_exclusions.get(vis_tbl, frozenset()):
                        raise SQLValidationError(
                            f"Access to excluded column `{vis_tbl}.{col_l}` is not permitted.",
                            code="blocked_column",
                        )

        # Enforce per-SELECT join and self-join caps cleanly without summing across UNIONs.
        if isinstance(scope.expression, exp.Select):
            joins = scope.expression.args.get("joins") or []
            if len(joins) > MAX_JOINS_PER_SELECT:
                raise SQLValidationError(
                    f"Query exceeds maximum allowed JOINs ({MAX_JOINS_PER_SELECT}) in a SELECT block.",
                    code="too_many_joins",
                )

            has_where = bool(scope.expression.args.get("where"))
            for join_node in joins:
                kind_u = (join_node.kind or "").strip().upper()
                has_cond = bool(join_node.args.get("on") or join_node.args.get("using"))
                if kind_u == "CROSS" and not has_cond:
                    raise SQLValidationError(
                        "Unconditioned CROSS JOIN without ON/USING is not permitted.",
                        code="unconditioned_join",
                    )
                if not has_cond and not has_where:
                    raise SQLValidationError(
                        "Comma join or JOIN without ON/USING/WHERE condition is not permitted.",
                        code="unconditioned_join",
                    )

            for tbl_l, count in physical_counts.items():
                if count > MAX_SELF_JOINS_PER_SELECT:
                    raise SQLValidationError(
                        f"Query exceeds maximum self-joins ({MAX_SELF_JOINS_PER_SELECT}) for table `{tbl_l}` in a SELECT block.",
                        code="too_many_self_joins",
                    )


def _check_all_columns_fallback_overlay(
    expr: exp.Expression,
    *,
    per_table_exclusions: dict[str, frozenset[str]],
    global_exclusions: frozenset[str],
) -> None:
    """Defense-in-depth scan over all Column nodes in case any fell outside `scope.columns`."""
    all_excluded_any_table = set(global_exclusions)
    for cols in per_table_exclusions.values():
        all_excluded_any_table.update(cols)

    for col_node in expr.find_all(exp.Column):
        col_l = col_node.name.strip().lower()
        if col_l in BLOCKED_COLUMNS:
            raise SQLValidationError(
                f"Access to sensitive column `{col_l}` is not permitted.",
                code="blocked_column",
            )
        if col_l in global_exclusions:
            raise SQLValidationError(
                f"Access to excluded column `{col_l}` is not permitted.",
                code="blocked_column",
            )


def _validate_columns_via_qualify(
    expr: exp.Expression,
    *,
    sqlglot_schema: dict[str, dict[str, str]],
) -> None:
    """Run sqlglot `qualify()` on a disposable lowercased copy to catch hallucinated columns."""
    val_copy = expr.copy()
    for ident in val_copy.find_all(exp.Identifier):
        ident.set("this", ident.name.lower())
        ident.set("quoted", False)

    try:
        qualify(
            val_copy,
            dialect="mysql",
            schema=sqlglot_schema,
            validate_qualify_columns=True,
            quote_identifiers=False,
        )
    except OptimizeError as exc:
        raise SQLValidationError(
            f"Unknown or unresolvable column against allowed schema: {exc}",
            code="unknown_column",
        ) from exc
    except SqlglotError as exc:
        raise SQLValidationError(
            f"Column/schema validation failed: {exc}",
            code="unknown_column",
        ) from exc


def _is_pure_single_row_aggregate(expr: exp.Select) -> bool:
    """Return True when top-level SELECT computes aggregates without GROUP BY."""
    if expr.args.get("group"):
        return False
    for proj in expr.expressions:
        if any(True for _ in proj.find_all(exp.AggFunc)):
            return True
    return False


def _enforce_limit_on_ast(
    expr: exp.Expression,
    *,
    default_limit: int,
    max_limit: int,
) -> None:
    """Enforce or clamp top-level LIMIT directly on the untouched AST expression."""
    limit_node = expr.args.get("limit")
    offset_node = expr.args.get("offset")

    if offset_node is not None:
        offset_val = offset_node.expression
        if (
            not isinstance(offset_val, exp.Literal)
            or offset_val.is_string
            or not str(offset_val.this).isdigit()
        ):
            raise SQLValidationError(
                "Unsupported OFFSET syntax. Use a non-negative integer OFFSET.",
                code="invalid_limit",
            )

    if limit_node is None:
        if isinstance(expr, exp.Select) and _is_pure_single_row_aggregate(expr):
            return
        expr.set("limit", exp.Limit(expression=exp.Literal.number(default_limit)))
        return

    limit_val = limit_node.expression
    if (
        not isinstance(limit_val, exp.Literal)
        or limit_val.is_string
        or not str(limit_val.this).isdigit()
    ):
        raise SQLValidationError(
            "Unsupported LIMIT syntax. Use a simple non-negative integer LIMIT clause.",
            code="invalid_limit",
        )

    capped = min(int(limit_val.this), max_limit)
    limit_node.set("expression", exp.Literal.number(capped))


def validate_sql(
    sql: str,
    *,
    default_limit: int = 50,
    max_limit: int = 100,
    db_name: str | None = None,
    schema_path: Path | None = None,
) -> str:
    """Validate SQL via AST + static allowlist + deny overlays and emit safe MySQL SQL."""
    clean_sql = _preparse_scan_and_clean(sql)

    try:
        parsed = sqlglot.parse(clean_sql, read="mysql")
    except ParseError as exc:
        kw = _detect_blocked_keyword_hint(clean_sql)
        if kw:
            raise SQLValidationError(
                f"Operation or keyword `{kw}` is not allowed in read-only mode.",
                code="blocked_keyword",
            ) from exc
        raise SQLValidationError(
            "Invalid SQL syntax.",
            code="invalid_sql",
        ) from exc

    statements = [stmt for stmt in parsed if stmt is not None]
    if len(statements) != 1:
        raise SQLValidationError(
            "Exactly one SQL SELECT statement is required.",
            code="multiple_statements",
        )

    expr = statements[0]
    _check_forbidden_nodes_and_variables(expr)
    _check_stars(expr)
    _check_blocked_functions(expr)

    sqlglot_schema, per_table_exclusions, global_exclusions = _get_schema_context(schema_path)
    active_db = (db_name or get_settings().DB_NAME).strip().lower()

    _check_scopes_tables_overlays_and_joins(
        expr,
        sqlglot_schema=sqlglot_schema,
        per_table_exclusions=per_table_exclusions,
        global_exclusions=global_exclusions,
        active_db=active_db,
    )
    _check_all_columns_fallback_overlay(
        expr,
        per_table_exclusions=per_table_exclusions,
        global_exclusions=global_exclusions,
    )
    _validate_columns_via_qualify(expr, sqlglot_schema=sqlglot_schema)
    _enforce_limit_on_ast(expr, default_limit=default_limit, max_limit=max_limit)

    return expr.sql(dialect="mysql", comments=False)
