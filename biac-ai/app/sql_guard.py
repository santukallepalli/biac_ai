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

# Direct unit-scoping column for unit-partitioned operational tables.
UNIT_SCOPED_COLUMNS: dict[str, str] = {
    "employee_tbl": "unit_id",
    "visitor_gate_transaction_tbl": "unit_id",
    "visitor_unit_transaction_tbl": "unit_id",
    "additional_visitor_gate_transaction_tbl": "unit_id",
    "additional_visitor_unit_transaction_tbl": "unit_id",
    "pass_generation_tbl": "unit_id",
    "pass_generation_schedule_tbl": "unit_id",
    "pass_transaction_tbl": "unit_id",
    "unit_pass_transaction_tbl": "unit_id",
    "contract_agency_tbl": "unit_id",
    "contract_agency_staff_tbl": "unit_id",
    "contractor_driver_tbl": "unit_id",
    "contractor_supervisory_tbl": "unit_id",
    "contractor_worker_tbl": "unit_id",
    "vehiclereg_tbl": "unit_id",
    "vehicle_others_tbl": "unit_id",
    "vehicle_fitness_tbl": "unit_id",
    "vehicle_insurance_tbl": "unit_id",
    "vehicle_permit_tbl": "unit_id",
    "vehicle_pollution_tbl": "unit_id",
    "vehicle_roadtax_tbl": "unit_id",
    "revised_routes_tbl": "unit_id",
    "visiting_details": "visting_company_id",
    "route_master_tbl": "unid_id",
    "organization_tbl": "organization_id",
}

# Child tables without direct reliable unit columns must join a scoped parent table:
# child_table -> ((child_key, parent_table, parent_key), ...)
PARENT_JOIN_UNIT_TABLES: dict[str, tuple[tuple[str, str, str], ...]] = {
    "visitor_tbl": (
        ("visitor_id", "visiting_details", "visitor_id"),
        ("visitor_id", "visitor_gate_transaction_tbl", "visitor_id"),
        ("visitor_id", "visitor_unit_transaction_tbl", "visitor_id"),
    ),
    "visiting_schedule_tbl": (
        ("visiting_details_id", "visiting_details", "visiting_details_id"),
        ("visiting_schedule_id", "visitor_gate_transaction_tbl", "visiting_schedule_id"),
        ("visiting_schedule_id", "visitor_unit_transaction_tbl", "visiting_schedule_id"),
    ),
    "additional_visitor_tbl": (
        ("visitor_id", "visiting_details", "visitor_id"),
        ("additional_visitor_id", "visiting_details", "additional_visitor_additional_visitor_id"),
        ("additional_visitor_id", "additional_visitor_gate_transaction_tbl", "additional_visitor_id"),
        ("additional_visitor_id", "additional_visitor_unit_transaction_tbl", "additional_visitor_id"),
    ),
    "security_clearance_tbl": (
        ("contractor_id", "contract_agency_tbl", "contractor_id"),
    ),
    "vehicle_inspection_tbl": (
        ("vehiclereg_id", "vehiclereg_tbl", "vehiclereg_id"),
    ),
    "route_trans_tbl": (
        ("route_id", "route_master_tbl", "route_id"),
    ),
}

# Safe shared reference / lookup tables that do not carry unit-private operational data.
GLOBAL_LOOKUP_TABLES: frozenset[str] = frozenset(
    {
        "config_tbl",
        "config_type_tbl",
        "role",
        "vehicle_type_master_tbl",
        "vendor_type_master_tbl",
        "vehicle_parameters_tbl",
        "vehicle_inspection_parameter_tbl",
        "vehicle_inspection_master_tbl",
        "vendor_buses_tbl",
        "access_privilege",
    }
)

# Legacy cross-unit tables lacking trustworthy unit keys for non-Super-Admin isolation.
UNSCOPABLE_LEGACY_TABLES: frozenset[str] = frozenset(
    {
        "tbl_events",
        "tbl_employees",
        "tbl_department",
        "vehicle_tbl",
    }
)

ALL_UNIT_SCOPED_COL_NAMES: frozenset[str] = frozenset(UNIT_SCOPED_COLUMNS.values())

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
        "aadhaar_number",
        "aadhaar_no",
        "driver_aadhar_number",
        "driver_aadhaar_number",
        "opting_driver_aadhar_no",
        "opting_driver_aadhaar_no",
        "passport_number",
        "passport_no",
        "visa_number",
        "visa_no",
        "identity_type",
        "identity_no",
        "identity_number",
        "idproof_number",
        "idproof_no",
        "id_proofno",
        "id_proof_no",
        "id_proof_number",
        "driver_identity_no",
        "opting_driver_identity_no",
        "driving_license_no",
        "driving_licence_no",
        "license_number",
        "licence_number",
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
DEFAULT_MAX_OFFSET = 500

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


def _check_ascii_identifiers(expr: exp.Expression) -> None:
    """Reject non-ASCII characters in identifier, alias, and function name AST nodes."""
    for node in expr.walk():
        if isinstance(node, exp.Identifier):
            name = node.name or ""
            if name and not name.isascii():
                raise SQLValidationError(
                    "Non-ASCII characters are not permitted in SQL identifiers.",
                    code="non_ascii_identifier",
                )
        elif isinstance(node, exp.Column):
            for part in (node.name, node.table, node.db, node.catalog):
                if part and not str(part).isascii():
                    raise SQLValidationError(
                        "Non-ASCII characters are not permitted in SQL column identifiers.",
                        code="non_ascii_identifier",
                    )
        elif isinstance(node, exp.Table):
            for part in (node.name, node.db, node.catalog):
                if part and not str(part).isascii():
                    raise SQLValidationError(
                        "Non-ASCII characters are not permitted in SQL table identifiers.",
                        code="non_ascii_identifier",
                    )
        elif isinstance(node, exp.TableAlias):
            if node.name and not str(node.name).isascii():
                raise SQLValidationError(
                    "Non-ASCII characters are not permitted in SQL aliases.",
                    code="non_ascii_identifier",
                )
        elif isinstance(node, exp.Alias):
            if node.alias and not str(node.alias).isascii():
                raise SQLValidationError(
                    "Non-ASCII characters are not permitted in SQL aliases.",
                    code="non_ascii_identifier",
                )
        elif isinstance(node, exp.Func):
            fn_name = (
                node.name if isinstance(node, exp.Anonymous) else node.sql_name()
            ) or ""
            if fn_name and not str(fn_name).isascii():
                raise SQLValidationError(
                    "Non-ASCII characters are not permitted in SQL function names.",
                    code="non_ascii_identifier",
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


_JOIN_COMPARISON_NODES: tuple[type[exp.Expression], ...] = (
    exp.EQ,
    exp.NullSafeEQ,
    exp.GT,
    exp.GTE,
    exp.LT,
    exp.LTE,
)


def _unwrap_parens(node: exp.Expression | None) -> exp.Expression | None:
    """Strip outer grouping parentheses from an AST expression."""
    curr = node
    while isinstance(curr, exp.Paren):
        curr = curr.this
    return curr


def _extract_relation_alias(rel_node: exp.Expression | None) -> str:
    """Return lowercase alias (or table name when unaliased) for a FROM/JOIN target."""
    if rel_node is None:
        return ""
    alias_or_name = getattr(rel_node, "alias_or_name", "") or ""
    if alias_or_name:
        return str(alias_or_name).strip().lower()
    name = getattr(rel_node, "name", "") or ""
    return str(name).strip().lower()


def _resolve_expr_column_aliases(
    side: exp.Expression | None,
    *,
    known_aliases: set[str],
    alias_to_table: dict[str, str],
    sqlglot_schema: dict[str, dict[str, str]],
) -> set[str] | None:
    """Return referenced relation aliases in `side` outside nested subqueries, or None if ambiguous."""
    if side is None:
        return set()
    refs: set[str] = set()
    for node in side.walk(
        prune=lambda n: isinstance(n, (exp.Select, exp.Union, exp.Subquery))
    ):
        if isinstance(node, exp.Column):
            tbl_ref = (node.table or "").strip().lower()
            if tbl_ref:
                refs.add(tbl_ref)
                continue
            col_l = (node.name or "").strip().lower()
            matched_aliases: list[str] = []
            for alias_k in known_aliases:
                phys_tbl = alias_to_table.get(alias_k)
                if phys_tbl and col_l in sqlglot_schema.get(phys_tbl, {}):
                    matched_aliases.append(alias_k)
            if len(matched_aliases) == 1:
                refs.add(matched_aliases[0])
            else:
                return None
    return refs


def _expr_satisfies_cross_table_join(
    cond: exp.Expression | None,
    *,
    new_alias: str,
    prior_aliases: set[str],
    alias_to_table: dict[str, str],
    sqlglot_schema: dict[str, dict[str, str]],
) -> bool:
    """Return True when `cond` guarantees a cross-table predicate between `new_alias` and prior aliases.

    - AND: at least one conjunct must satisfy the cross-table predicate.
    - OR: every disjunctive branch must independently satisfy a cross-table predicate
      (allows `(CAST(a.id AS CHAR) = b.type OR LOWER(a.name) = LOWER(b.name))` while
      strictly rejecting tautologies like `a.id = b.id OR 1=1`).
    """
    if not new_alias or not prior_aliases:
        return False
    node = _unwrap_parens(cond)
    if node is None:
        return False
    if isinstance(node, exp.And):
        return _expr_satisfies_cross_table_join(
            node.this,
            new_alias=new_alias,
            prior_aliases=prior_aliases,
            alias_to_table=alias_to_table,
            sqlglot_schema=sqlglot_schema,
        ) or _expr_satisfies_cross_table_join(
            node.expression,
            new_alias=new_alias,
            prior_aliases=prior_aliases,
            alias_to_table=alias_to_table,
            sqlglot_schema=sqlglot_schema,
        )
    if isinstance(node, exp.Or):
        return _expr_satisfies_cross_table_join(
            node.this,
            new_alias=new_alias,
            prior_aliases=prior_aliases,
            alias_to_table=alias_to_table,
            sqlglot_schema=sqlglot_schema,
        ) and _expr_satisfies_cross_table_join(
            node.expression,
            new_alias=new_alias,
            prior_aliases=prior_aliases,
            alias_to_table=alias_to_table,
            sqlglot_schema=sqlglot_schema,
        )
    if not isinstance(node, _JOIN_COMPARISON_NODES):
        return False

    known_aliases = prior_aliases | {new_alias}
    left_refs = _resolve_expr_column_aliases(
        node.left,
        known_aliases=known_aliases,
        alias_to_table=alias_to_table,
        sqlglot_schema=sqlglot_schema,
    )
    right_refs = _resolve_expr_column_aliases(
        node.right,
        known_aliases=known_aliases,
        alias_to_table=alias_to_table,
        sqlglot_schema=sqlglot_schema,
    )
    if not left_refs or not right_refs:
        return False
    return (left_refs == {new_alias} and right_refs <= prior_aliases) or (
        right_refs == {new_alias} and left_refs <= prior_aliases
    )


def _validate_select_joins(
    select_expr: exp.Select,
    *,
    alias_to_table: dict[str, str],
    sqlglot_schema: dict[str, dict[str, str]],
) -> None:
    """Enforce join caps and reject Cartesian/unconditioned CROSS/comma/ON-tautology joins."""
    joins = select_expr.args.get("joins") or []
    if len(joins) > MAX_JOINS_PER_SELECT:
        raise SQLValidationError(
            f"Query exceeds maximum allowed JOINs ({MAX_JOINS_PER_SELECT}) in a SELECT block.",
            code="too_many_joins",
        )
    if not joins:
        return

    from_node = select_expr.args.get("from_")
    first_alias = _extract_relation_alias(from_node.this if from_node is not None else None)
    in_scope_aliases: set[str] = {first_alias} if first_alias else set()
    where_node = select_expr.args.get("where")
    where_expr = where_node.this if where_node is not None else None

    for join_node in joins:
        kind_u = (join_node.kind or "").strip().upper()
        side_u = (join_node.side or "").strip().upper()
        method_u = (join_node.method or "").strip().upper()
        new_alias = _extract_relation_alias(join_node.this)
        on_expr = join_node.args.get("on")
        using_cols = join_node.args.get("using")

        if kind_u == "CROSS" or method_u == "NATURAL":
            raise SQLValidationError(
                "CROSS JOIN and NATURAL JOIN are not permitted to prevent Cartesian queries.",
                code="cartesian_join",
            )

        if using_cols:
            if not in_scope_aliases or not new_alias:
                raise SQLValidationError(
                    "JOIN USING requires a prior relation in scope.",
                    code="cartesian_join",
                )
        elif on_expr is not None:
            if not _expr_satisfies_cross_table_join(
                on_expr,
                new_alias=new_alias,
                prior_aliases=in_scope_aliases,
                alias_to_table=alias_to_table,
                sqlglot_schema=sqlglot_schema,
            ):
                raise SQLValidationError(
                    "JOIN ON clause must contain a valid cross-table join condition.",
                    code="cartesian_join",
                )
        else:
            # Explicit JOIN without ON/USING and non-comma kind/side (e.g., LEFT JOIN without ON) is invalid.
            if kind_u or side_u or where_expr is None:
                raise SQLValidationError(
                    "Cartesian comma join or JOIN without ON/USING/WHERE join condition is not permitted.",
                    code="cartesian_join",
                )
            if not _expr_satisfies_cross_table_join(
                where_expr,
                new_alias=new_alias,
                prior_aliases=in_scope_aliases,
                alias_to_table=alias_to_table,
                sqlglot_schema=sqlglot_schema,
            ):
                raise SQLValidationError(
                    "Comma join must contain a valid cross-table join predicate in WHERE.",
                    code="cartesian_join",
                )

        if new_alias:
            in_scope_aliases.add(new_alias)


def _check_scopes_tables_overlays_and_joins(
    expr: exp.Expression,
    *,
    sqlglot_schema: dict[str, dict[str, str]],
    per_table_exclusions: dict[str, frozenset[str]],
    global_exclusions: frozenset[str],
    active_db: str,
    allowed_tables: frozenset[str] | None = None,
    required_unit_id: int | None = None,
) -> None:
    """Enforce DB/table allowlists, RBAC module limits, deny overlays, and join caps."""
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
                if required_unit_id is not None and tbl_l in UNSCOPABLE_LEGACY_TABLES:
                    raise SQLValidationError(
                        f"Table `{tbl_l}` does not support unit-level access scoping.",
                        code="unit_scope_unsupported",
                    )
                if allowed_tables is not None and tbl_l not in allowed_tables:
                    raise SQLValidationError(
                        f"Access to table `{tbl_l}` is not permitted for your role.",
                        code="rbac_table_forbidden",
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
            _validate_select_joins(
                scope.expression,
                alias_to_table=alias_to_table,
                sqlglot_schema=sqlglot_schema,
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


def _check_offsets(expr: exp.Expression, *, max_offset: int) -> None:
    """Reject negative, non-integer, or excessive OFFSET clauses across the entire AST."""
    for offset_node in expr.find_all(exp.Offset):
        offset_val = offset_node.expression
        if (
            not isinstance(offset_val, exp.Literal)
            or offset_val.is_string
            or not str(offset_val.this).isdigit()
        ):
            raise SQLValidationError(
                f"Invalid OFFSET expression; use a non-negative integer OFFSET <= {max_offset}.",
                code="offset_exceeded",
            )
        offset_int = int(offset_val.this)
        if offset_int < 0 or offset_int > max_offset:
            raise SQLValidationError(
                f"Query OFFSET ({offset_int}) exceeds maximum allowed OFFSET ({max_offset}).",
                code="offset_exceeded",
            )


def _enforce_limit_on_ast(
    expr: exp.Expression,
    *,
    default_limit: int,
    max_limit: int,
) -> None:
    """Enforce or clamp top-level LIMIT directly on the untouched AST expression."""
    limit_node = expr.args.get("limit")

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


def build_overfetch_probe_sql(
    validated_sql: str,
    max_fetch_cap: int,
) -> tuple[str, int | None, bool]:
    """Bump top-level LIMIT by +1 on multi-row queries to detect DB truncation safely.

    Expects SQL already approved by `validate_sql()`. Never alters CTEs, ORDER BY,
    JOINs, or RBAC WHERE filters. Falls back to `(validated_sql, None, False)` for
    pure single-row aggregates, queries without a top-level LIMIT, or unexpected ASTs.
    """
    if not isinstance(validated_sql, str) or not validated_sql.strip() or int(max_fetch_cap) <= 0:
        return validated_sql, None, False

    try:
        parsed = sqlglot.parse(validated_sql, read="mysql")
    except ParseError:
        return validated_sql, None, False

    statements = [stmt for stmt in parsed if stmt is not None]
    if len(statements) != 1:
        return validated_sql, None, False

    expr = statements[0]
    if not isinstance(expr, (exp.Select, exp.Union)):
        return validated_sql, None, False

    if isinstance(expr, exp.Select) and _is_pure_single_row_aggregate(expr):
        if not any(isinstance(node, exp.Window) for node in expr.walk()):
            return validated_sql, None, False

    limit_node = expr.args.get("limit")
    if limit_node is None:
        return validated_sql, None, False

    limit_val = limit_node.expression
    if (
        not isinstance(limit_val, exp.Literal)
        or limit_val.is_string
        or not str(limit_val.this).isdigit()
    ):
        return validated_sql, None, False

    effective_cap = min(int(limit_val.this), int(max_fetch_cap))
    if effective_cap <= 0:
        return validated_sql, None, False

    has_group_by = isinstance(expr, exp.Select) and bool(expr.args.get("group"))
    limit_node.set("expression", exp.Literal.number(effective_cap + 1))
    return expr.sql(dialect="mysql", comments=False), effective_cap, has_group_by


def _unwrap_paren(node: exp.Expression | None) -> exp.Expression | None:
    while isinstance(node, exp.Paren):
        node = node.this
    return node


def _split_conjuncts(node: exp.Expression | None) -> list[exp.Expression]:
    curr = _unwrap_paren(node)
    if curr is None:
        return []
    if isinstance(curr, exp.And):
        return _split_conjuncts(curr.this) + _split_conjuncts(curr.expression)
    return [curr]


def _walk_scope_nodes(node: exp.Expression):
    """Yield AST nodes within a single SELECT scope without entering child SELECTs."""
    yield node
    for child in node.iter_expressions():
        if isinstance(child, (exp.Select, exp.Union)):
            continue
        yield from _walk_scope_nodes(child)


def _parse_unit_literal(node: exp.Expression | None) -> tuple[bool, int | None]:
    curr = _unwrap_paren(node)
    if (
        isinstance(curr, exp.Neg)
        and isinstance(curr.this, exp.Literal)
        and not curr.this.is_string
    ):
        try:
            return True, -int(str(curr.this.this).strip())
        except ValueError:
            return True, None
    if isinstance(curr, exp.Literal):
        raw = str(curr.this).strip()
        if not curr.is_string:
            try:
                return True, int(raw)
            except ValueError:
                return True, None
        if raw.lstrip("+-").isdigit():
            try:
                return True, int(raw)
            except ValueError:
                return True, None
        return True, None
    return False, None


def _scope_depth(scope: Scope) -> int:
    depth = 0
    curr = scope.parent
    while curr is not None:
        depth += 1
        curr = curr.parent
    return depth


def _unit_col_for_table(tbl_l: str) -> str | None:
    if tbl_l in UNIT_SCOPED_COLUMNS:
        return UNIT_SCOPED_COLUMNS[tbl_l]
    if tbl_l == "route_trans_tbl":
        return "unit_id"
    return None


def _resolve_scope_column(
    col_node: exp.Column,
    *,
    local_aliases: dict[str, str],
    ancestor_aliases: dict[str, str],
    sqlglot_schema: dict[str, dict[str, str]],
) -> tuple[str, str, str, bool] | None:
    """Resolve `col_node` to `(alias_k, tbl_l, col_l, is_local)`. Returns None if ambiguous."""
    col_l = col_node.name.strip().lower()
    if not col_l:
        return None
    tbl_raw = (col_node.table or "").strip().lower()
    if tbl_raw:
        if tbl_raw in local_aliases:
            return (tbl_raw, local_aliases[tbl_raw], col_l, True)
        if tbl_raw in ancestor_aliases:
            return (tbl_raw, ancestor_aliases[tbl_raw], col_l, False)
        return None

    local_matches = [
        (alias_k, tbl_l)
        for alias_k, tbl_l in local_aliases.items()
        if col_l in sqlglot_schema.get(tbl_l, {})
    ]
    if len(local_matches) == 1:
        alias_k, tbl_l = local_matches[0]
        return (alias_k, tbl_l, col_l, True)
    if len(local_matches) > 1:
        return None

    ancestor_matches = [
        (alias_k, tbl_l)
        for alias_k, tbl_l in ancestor_aliases.items()
        if col_l in sqlglot_schema.get(tbl_l, {})
    ]
    if len(ancestor_matches) == 1:
        alias_k, tbl_l = ancestor_matches[0]
        return (alias_k, tbl_l, col_l, False)
    return None


def _node_contains_unit_col(
    subtree: exp.Expression | None,
    *,
    local_aliases: dict[str, str],
    ancestor_aliases: dict[str, str],
    sqlglot_schema: dict[str, dict[str, str]],
) -> bool:
    if subtree is None:
        return False
    for node in _walk_scope_nodes(subtree):
        if isinstance(node, exp.Column):
            resolved = _resolve_scope_column(
                node,
                local_aliases=local_aliases,
                ancestor_aliases=ancestor_aliases,
                sqlglot_schema=sqlglot_schema,
            )
            if resolved is not None:
                _, tbl_l, col_l, _ = resolved
                if col_l == _unit_col_for_table(tbl_l):
                    return True
    return False


def _inspect_scope_unit_violations(
    select_expr: exp.Select,
    *,
    required_unit_id: int,
    local_aliases: dict[str, str],
    ancestor_aliases: dict[str, str],
    sqlglot_schema: dict[str, dict[str, str]],
) -> None:
    """Reject OR/NOT, inequality, range, NULL, and wrong-unit comparisons on unit columns."""
    disallowed_cmp_types = (
        exp.NEQ,
        exp.GT,
        exp.GTE,
        exp.LT,
        exp.LTE,
        exp.Like,
        exp.ILike,
        exp.Between,
    )

    for node in _walk_scope_nodes(select_expr):
        if isinstance(node, (exp.Or, exp.Not)):
            if _node_contains_unit_col(
                node,
                local_aliases=local_aliases,
                ancestor_aliases=ancestor_aliases,
                sqlglot_schema=sqlglot_schema,
            ):
                raise SQLValidationError(
                    "Boolean OR/NOT expressions involving unit columns are not allowed for unit-scoped access.",
                    code="unit_scope_violation",
                )
        elif isinstance(node, disallowed_cmp_types):
            if _node_contains_unit_col(
                node,
                local_aliases=local_aliases,
                ancestor_aliases=ancestor_aliases,
                sqlglot_schema=sqlglot_schema,
            ):
                raise SQLValidationError(
                    f"Non-equality comparison on a unit column is not permitted; filter strictly to unit {required_unit_id}.",
                    code="unit_scope_violation",
                )
        elif isinstance(node, exp.Is):
            if isinstance(node.expression, exp.Null) and _node_contains_unit_col(
                node.this,
                local_aliases=local_aliases,
                ancestor_aliases=ancestor_aliases,
                sqlglot_schema=sqlglot_schema,
            ):
                raise SQLValidationError(
                    "IS NULL checks on unit scoping columns are not permitted.",
                    code="unit_scope_violation",
                )
        elif isinstance(node, exp.In):
            target = _unwrap_paren(node.this)
            if isinstance(target, exp.Column):
                resolved = _resolve_scope_column(
                    target,
                    local_aliases=local_aliases,
                    ancestor_aliases=ancestor_aliases,
                    sqlglot_schema=sqlglot_schema,
                )
                if resolved is not None and resolved[2] == _unit_col_for_table(resolved[1]):
                    items = node.expressions or []
                    if node.args.get("query") is not None or not items:
                        raise SQLValidationError(
                            f"IN clause on unit column must match only unit {required_unit_id}.",
                            code="unit_scope_violation",
                        )
                    for item in items:
                        is_lit, val = _parse_unit_literal(item)
                        if not is_lit or val != required_unit_id:
                            raise SQLValidationError(
                                f"Access to unit ID outside authorized unit {required_unit_id} is not permitted.",
                                code="unit_scope_violation",
                            )
        elif isinstance(node, exp.EQ):
            left = _unwrap_paren(node.this)
            right = _unwrap_paren(node.expression)
            for col_side, other_side in ((left, right), (right, left)):
                if not isinstance(col_side, exp.Column):
                    continue
                resolved = _resolve_scope_column(
                    col_side,
                    local_aliases=local_aliases,
                    ancestor_aliases=ancestor_aliases,
                    sqlglot_schema=sqlglot_schema,
                )
                if resolved is None or resolved[2] != _unit_col_for_table(resolved[1]):
                    continue
                is_lit, lit_val = _parse_unit_literal(other_side)
                if is_lit:
                    if lit_val != required_unit_id:
                        raise SQLValidationError(
                            f"Access to unit ID {lit_val} is not permitted for unit {required_unit_id}.",
                            code="unit_scope_violation",
                        )
                elif not isinstance(other_side, exp.Column):
                    raise SQLValidationError(
                        f"Unit column must be compared directly to unit {required_unit_id} or equijoined.",
                        code="unit_scope_violation",
                    )


def _enforce_unit_scope(
    expr: exp.Expression,
    *,
    required_unit_id: int,
    sqlglot_schema: dict[str, dict[str, str]],
) -> None:
    """Deterministically verify every SELECT/CTE/subquery/UNION branch enforces `required_unit_id`."""
    scopes = sorted(traverse_scope(expr), key=_scope_depth)
    scope_aliases_map: dict[int, dict[str, str]] = {}
    scope_scoped_map: dict[int, set[str]] = {}

    for scope in scopes:
        if not isinstance(scope.expression, exp.Select):
            continue

        select_expr = scope.expression
        joins = select_expr.args.get("joins") or []
        join_by_node_id: dict[int, exp.Join] = {id(j.this): j for j in joins if j.this is not None}

        local_aliases: dict[str, str] = {}
        alias_side: dict[str, str] = {}
        alias_join: dict[str, exp.Join | None] = {}

        for src_key, (node, src) in scope.selected_sources.items():
            if not isinstance(src, exp.Table):
                continue
            alias_k = src_key.strip().lower()
            tbl_l = src.name.strip().lower()
            local_aliases[alias_k] = tbl_l
            join_node = join_by_node_id.get(id(node))
            side = (join_node.side or "").strip().upper() if join_node is not None else ""
            alias_side[alias_k] = side
            alias_join[alias_k] = join_node

        scope_aliases_map[id(scope)] = local_aliases

        ancestor_aliases: dict[str, str] = {}
        ancestor_scoped: dict[str, tuple[str, bool]] = {}
        parent_s = scope.parent
        while parent_s is not None:
            p_aliases = scope_aliases_map.get(id(parent_s), {})
            p_scoped = scope_scoped_map.get(id(parent_s), set())
            for p_alias, p_tbl in p_aliases.items():
                ancestor_aliases.setdefault(p_alias, p_tbl)
                ancestor_scoped.setdefault(p_alias, (p_tbl, p_alias in p_scoped))
            parent_s = parent_s.parent

        _inspect_scope_unit_violations(
            select_expr,
            required_unit_id=required_unit_id,
            local_aliases=local_aliases,
            ancestor_aliases=ancestor_aliases,
            sqlglot_schema=sqlglot_schema,
        )

        if not local_aliases:
            scope_scoped_map[id(scope)] = set()
            continue

        where_conj = _split_conjuncts(
            select_expr.args["where"].this if select_expr.args.get("where") else None
        )
        inner_conj: list[exp.Expression] = list(where_conj)
        left_on_conj: dict[str, list[exp.Expression]] = {}

        for alias_k, side in alias_side.items():
            join_node = alias_join[alias_k]
            if join_node is None:
                continue
            on_conj = _split_conjuncts(join_node.args.get("on"))
            if side == "":
                inner_conj.extend(on_conj)
            elif side == "LEFT":
                left_on_conj[alias_k] = where_conj + on_conj

        def _extract_equalities(conjuncts: list[exp.Expression]):
            direct_eq_units: set[tuple[str, str]] = set()
            col_eq_pairs: list[tuple[tuple[str, str, str, bool], tuple[str, str, str, bool]]] = []
            for pred in conjuncts:
                pred = _unwrap_paren(pred)
                if isinstance(pred, exp.In):
                    target = _unwrap_paren(pred.this)
                    if isinstance(target, exp.Column) and pred.args.get("query") is None:
                        resolved = _resolve_scope_column(
                            target,
                            local_aliases=local_aliases,
                            ancestor_aliases=ancestor_aliases,
                            sqlglot_schema=sqlglot_schema,
                        )
                        items = pred.expressions or []
                        if (
                            resolved is not None
                            and resolved[3]
                            and items
                            and all(_parse_unit_literal(i) == (True, required_unit_id) for i in items)
                        ):
                            direct_eq_units.add((resolved[0], resolved[2]))
                elif isinstance(pred, exp.EQ):
                    left = _unwrap_paren(pred.this)
                    right = _unwrap_paren(pred.expression)
                    l_col = (
                        _resolve_scope_column(
                            left,
                            local_aliases=local_aliases,
                            ancestor_aliases=ancestor_aliases,
                            sqlglot_schema=sqlglot_schema,
                        )
                        if isinstance(left, exp.Column)
                        else None
                    )
                    r_col = (
                        _resolve_scope_column(
                            right,
                            local_aliases=local_aliases,
                            ancestor_aliases=ancestor_aliases,
                            sqlglot_schema=sqlglot_schema,
                        )
                        if isinstance(right, exp.Column)
                        else None
                    )
                    if l_col is not None and l_col[3] and _parse_unit_literal(right) == (True, required_unit_id):
                        direct_eq_units.add((l_col[0], l_col[2]))
                    elif r_col is not None and r_col[3] and _parse_unit_literal(left) == (True, required_unit_id):
                        direct_eq_units.add((r_col[0], r_col[2]))
                    elif l_col is not None and r_col is not None:
                        col_eq_pairs.append((l_col, r_col))
                        col_eq_pairs.append((r_col, l_col))
            return direct_eq_units, col_eq_pairs

        where_direct, where_pairs = _extract_equalities(where_conj)
        inner_direct, inner_pairs = _extract_equalities(inner_conj)
        left_equalities = {
            ak: _extract_equalities(conj) for ak, conj in left_on_conj.items()
        }

        scoped_aliases: set[str] = set()

        # 1. Direct unit-column equality on each table's required unit column.
        for alias_k, tbl_l in local_aliases.items():
            req_col = _unit_col_for_table(tbl_l)
            if not req_col:
                continue
            side = alias_side[alias_k]
            if side == "":
                if (alias_k, req_col) in inner_direct:
                    scoped_aliases.add(alias_k)
            elif side == "LEFT":
                l_direct, _ = left_equalities.get(alias_k, (set(), []))
                if (alias_k, req_col) in l_direct:
                    scoped_aliases.add(alias_k)
            else:
                # RIGHT / FULL join preserved aliases must filter in WHERE directly.
                if (alias_k, req_col) in where_direct:
                    scoped_aliases.add(alias_k)

        # 2. Fixed-point propagation across unit equijoins and verified parent joins.
        changed = True
        while changed:
            changed = False
            for alias_k, tbl_l in local_aliases.items():
                if alias_k in scoped_aliases or tbl_l in GLOBAL_LOOKUP_TABLES:
                    continue

                side = alias_side[alias_k]
                req_col = _unit_col_for_table(tbl_l)

                if side == "":
                    active_pairs = inner_pairs
                elif side == "LEFT":
                    active_pairs = left_equalities.get(alias_k, (set(), []))[1]
                else:
                    active_pairs = where_pairs

                # Check transitive unit-column equijoin: alias_k.req_col = scoped_other.other_unit_col
                if req_col:
                    for lhs, rhs in active_pairs:
                        if lhs[3] and lhs[0] == alias_k and lhs[2] == req_col:
                            other_alias, other_tbl, other_col, other_is_local = rhs
                            if other_col == _unit_col_for_table(other_tbl):
                                if other_is_local:
                                    if other_alias in scoped_aliases and alias_side.get(other_alias, "") == "":
                                        scoped_aliases.add(alias_k)
                                        changed = True
                                        break
                                else:
                                    _, parent_ok = ancestor_scoped.get(other_alias, ("", False))
                                    if parent_ok:
                                        scoped_aliases.add(alias_k)
                                        changed = True
                                        break
                    if alias_k in scoped_aliases:
                        continue

                # Check documented parent-join scoping for child tables without direct unit columns.
                parent_rules = PARENT_JOIN_UNIT_TABLES.get(tbl_l)
                if parent_rules:
                    for lhs, rhs in active_pairs:
                        if not (lhs[3] and lhs[0] == alias_k):
                            continue
                        child_key = lhs[2]
                        parent_alias, parent_tbl, parent_key, parent_is_local = rhs
                        if (child_key, parent_tbl, parent_key) not in parent_rules:
                            continue
                        if parent_is_local:
                            # Parent must be base/INNER and already scoped (never LEFT-joined parent!).
                            if (
                                parent_alias in scoped_aliases
                                and alias_side.get(parent_alias, "") == ""
                            ):
                                scoped_aliases.add(alias_k)
                                changed = True
                                break
                        else:
                            _, parent_ok = ancestor_scoped.get(parent_alias, ("", False))
                            if parent_ok:
                                scoped_aliases.add(alias_k)
                                changed = True
                                break

        scope_scoped_map[id(scope)] = scoped_aliases

        for alias_k, tbl_l in local_aliases.items():
            if tbl_l in GLOBAL_LOOKUP_TABLES:
                continue
            if alias_k not in scoped_aliases:
                raise SQLValidationError(
                    f"Query on `{tbl_l}` must include an explicit filter restricting data to unit {required_unit_id}.",
                    code="unit_scope_required",
                )


def validate_sql(
    sql: str,
    *,
    default_limit: int = 50,
    max_limit: int = 100,
    max_offset: int | None = None,
    db_name: str | None = None,
    schema_path: Path | None = None,
    allowed_tables: set[str] | frozenset[str] | None = None,
    required_unit_id: int | None = None,
) -> str:
    """Validate SQL via AST + static allowlist + RBAC unit scope and emit safe MySQL SQL."""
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
    _check_ascii_identifiers(expr)
    _check_stars(expr)
    _check_blocked_functions(expr)

    cfg = get_settings()
    sqlglot_schema, per_table_exclusions, global_exclusions = _get_schema_context(schema_path)
    active_db = (db_name or cfg.DB_NAME).strip().lower()
    effective_max_offset = int(cfg.MAX_OFFSET) if max_offset is None else int(max_offset)

    normalized_allowed = (
        frozenset(str(t).strip().lower() for t in allowed_tables if str(t).strip())
        if allowed_tables is not None
        else None
    )

    _check_scopes_tables_overlays_and_joins(
        expr,
        sqlglot_schema=sqlglot_schema,
        per_table_exclusions=per_table_exclusions,
        global_exclusions=global_exclusions,
        active_db=active_db,
        allowed_tables=normalized_allowed,
        required_unit_id=required_unit_id,
    )
    _check_all_columns_fallback_overlay(
        expr,
        per_table_exclusions=per_table_exclusions,
        global_exclusions=global_exclusions,
    )
    if required_unit_id is not None:
        _enforce_unit_scope(
            expr,
            required_unit_id=int(required_unit_id),
            sqlglot_schema=sqlglot_schema,
        )
    _validate_columns_via_qualify(expr, sqlglot_schema=sqlglot_schema)
    _check_offsets(expr, max_offset=effective_max_offset)
    _enforce_limit_on_ast(expr, default_limit=default_limit, max_limit=max_limit)

    return expr.sql(dialect="mysql", comments=False)
