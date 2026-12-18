"""Database engine management, Super Admin authorization, and read-only SQL execution."""

from __future__ import annotations

import json
import logging
import time
from collections.abc import Iterable
from dataclasses import dataclass
from datetime import date, datetime, time as dt_time, timedelta
from decimal import Decimal
from functools import lru_cache
from pathlib import Path
from typing import Any
from urllib.parse import quote_plus

import pymysql.err
from sqlalchemy import create_engine, event, text
from sqlalchemy.engine import Engine
from sqlalchemy.exc import OperationalError, ProgrammingError, SQLAlchemyError

from app.config import Settings, get_settings, validate_db_ssl_ca

logger = logging.getLogger(__name__)

SUPER_ADMIN_ROLE_ID = 174
MYSQL_TIMEOUT_ERROR_CODES = {1969, 3024}
DISALLOWED_SQL_MODES: frozenset[str] = frozenset(
    {"ANSI_QUOTES", "NO_BACKSLASH_ESCAPES"}
)

_engine: Engine | None = None
_auth_engine: Engine | None = None
_auth_engine_key: tuple[str, str, int, str, bool, str] | None = None


def sanitize_sql_mode(mode_str: str | None) -> str:
    """Remove ANSI_QUOTES and NO_BACKSLASH_ESCAPES from a MySQL sql_mode string."""
    if not mode_str or not isinstance(mode_str, str):
        return ""
    kept = [
        part.strip()
        for part in mode_str.split(",")
        if part.strip() and part.strip().upper() not in DISALLOWED_SQL_MODES
    ]
    return ",".join(kept)


def configure_session_sql_mode(dbapi_connection: Any) -> None:
    """Strip ANSI_QUOTES and NO_BACKSLASH_ESCAPES on every newly opened DBAPI connection."""
    cur = dbapi_connection.cursor()
    try:
        cur.execute("SELECT @@SESSION.sql_mode")
        row = cur.fetchone()
        raw_mode = str(row[0]) if row and row[0] is not None else ""
        normalized_current = ",".join(
            part.strip() for part in raw_mode.split(",") if part.strip()
        )
        cleaned = sanitize_sql_mode(raw_mode)
        if cleaned != normalized_current:
            cur.execute("SET SESSION sql_mode = %s", (cleaned,))
            logger.info(
                "Normalized session sql_mode for parser parity (stripped ANSI_QUOTES/NO_BACKSLASH_ESCAPES)."
            )
    finally:
        cur.close()


def attach_pool_sql_mode_listener(engine: Engine) -> None:
    """Attach SQLAlchemy `connect` event listener enforcing `sql_mode` parser parity."""

    @event.listens_for(engine, "connect")
    def _on_connect(dbapi_connection: Any, _connection_record: Any) -> None:
        configure_session_sql_mode(dbapi_connection)


def check_global_sql_mode(settings: Settings | None = None) -> str | None:
    """Check @@GLOBAL.sql_mode and log a warning if unsafe parser-mismatch modes are enabled."""
    engine = get_engine(settings)
    with engine.connect() as conn:
        try:
            conn.exec_driver_sql("SET SESSION TRANSACTION READ ONLY")
            global_mode = conn.execute(text("SELECT @@GLOBAL.sql_mode")).scalar()
            mode_str = str(global_mode or "")
            active_flags = {
                part.strip().upper() for part in mode_str.split(",") if part.strip()
            }
            risky = sorted(active_flags & DISALLOWED_SQL_MODES)
            if risky:
                logger.warning(
                    "MySQL global sql_mode includes %s; session connections strip these modes for parser parity.",
                    ", ".join(risky),
                )
            return mode_str
        finally:
            conn.rollback()


class QueryTimeoutError(Exception):
    """Raised when MySQL aborts a query due to MAX_EXECUTION_TIME."""


class QueryExecutionError(Exception):
    """Raised when MySQL fails executing a validated SQL query."""

    def __init__(self, message: str, orig_error: str | None = None) -> None:
        super().__init__(message)
        self.message = message
        self.orig_error = orig_error or message


def _build_mysql_url(
    settings: Settings,
    *,
    db_user: str | None = None,
    db_password: str | None = None,
) -> str:
    """Construct a PyMySQL connection URL with URL-escaped credentials."""
    user = quote_plus(settings.DB_USER if db_user is None else db_user)
    password = quote_plus(settings.DB_PASSWORD if db_password is None else db_password)
    return (
        f"mysql+pymysql://{user}:{password}@"
        f"{settings.DB_HOST}:{settings.DB_PORT}/{settings.DB_NAME}"
        "?charset=utf8mb4"
    )


def _build_mysql_connect_args(cfg: Settings) -> dict[str, Any]:
    """Construct PyMySQL connect_args with verified TLS verification when enabled."""
    args: dict[str, Any] = {
        "connect_timeout": 5,
        "read_timeout": cfg.QUERY_TIMEOUT_SECONDS + 2,
        "write_timeout": 5,
    }
    if cfg.DB_SSL_REQUIRED:
        ca_path = validate_db_ssl_ca(True, cfg.DB_SSL_CA)
        args["ssl_ca"] = str(ca_path)
        args["ssl_verify_cert"] = True
        args["ssl_verify_identity"] = True
    return args


def get_engine(settings: Settings | None = None) -> Engine:
    """Create or return the singleton SQLAlchemy Engine with connection pooling."""
    global _engine
    if _engine is None:
        cfg = settings or get_settings()
        engine = create_engine(
            _build_mysql_url(cfg),
            pool_size=5,
            max_overflow=10,
            pool_pre_ping=True,
            pool_recycle=1800,
            connect_args=_build_mysql_connect_args(cfg),
        )
        attach_pool_sql_mode_listener(engine)
        _engine = engine
    return _engine


def get_auth_engine(settings: Settings | None = None) -> Engine:
    """Return dedicated auth Engine when configured; fall back cleanly to get_engine() when both blank."""
    global _auth_engine, _auth_engine_key
    cfg = settings or get_settings()
    auth_user = (cfg.AUTH_DB_USER or "").strip()
    auth_password = (cfg.AUTH_DB_PASSWORD or "").strip()
    if not auth_user and not auth_password:
        return get_engine(cfg)
    if not auth_user or not auth_password:
        raise ValueError(
            "Both AUTH_DB_USER and AUTH_DB_PASSWORD must be configured together "
            "(partial auth DB configuration is not permitted)."
        )

    ssl_ca_clean = (cfg.DB_SSL_CA or "").strip()
    key = (auth_user, cfg.DB_HOST, int(cfg.DB_PORT), cfg.DB_NAME, bool(cfg.DB_SSL_REQUIRED), ssl_ca_clean)
    if _auth_engine is None or _auth_engine_key != key:
        if _auth_engine is not None:
            _auth_engine.dispose()
        engine = create_engine(
            _build_mysql_url(
                cfg,
                db_user=auth_user,
                db_password=cfg.AUTH_DB_PASSWORD,
            ),
            pool_size=2,
            max_overflow=5,
            pool_pre_ping=True,
            pool_recycle=1800,
            connect_args=_build_mysql_connect_args(cfg),
        )
        attach_pool_sql_mode_listener(engine)
        _auth_engine = engine
        _auth_engine_key = key
    return _auth_engine


def dispose_engine() -> None:
    """Dispose the global SQLAlchemy connection pools cleanly on shutdown."""
    global _engine, _auth_engine, _auth_engine_key
    if _engine is not None:
        _engine.dispose()
        _engine = None
    if _auth_engine is not None:
        _auth_engine.dispose()
        _auth_engine = None
    _auth_engine_key = None


def _serialize_value(value: Any) -> Any:
    """Convert MySQL driver types (Decimal, date, BIT bytes, timedelta) to JSON-safe values."""
    if value is None:
        return None
    if isinstance(value, (bool, int, float, str)):
        return value
    if isinstance(value, Decimal):
        return int(value) if value == int(value) else float(value)
    if isinstance(value, (datetime, date, dt_time)):
        return value.isoformat()
    if isinstance(value, timedelta):
        return str(value)
    if isinstance(value, (bytes, bytearray)):
        if len(value) == 1 and value in (b"\x00", b"\x01"):
            return bool(value[0])
        return value.decode("utf-8", errors="replace")
    return str(value)


def check_db_health(settings: Settings | None = None) -> bool:
    """Verify live MySQL connectivity using a read-only `SELECT 1` probe."""
    engine = get_engine(settings)
    with engine.connect() as conn:
        try:
            conn.exec_driver_sql("SET SESSION TRANSACTION READ ONLY")
            val = conn.execute(text("SELECT 1")).scalar()
            return val == 1
        finally:
            conn.rollback()


def verify_super_admin(
    employee_id: int,
    settings: Settings | None = None,
) -> dict[str, Any] | None:
    """Check server-side that `employee_id` exists, is active, and holds `role_id = 174`."""
    if employee_id <= 0:
        return None

    engine = get_engine(settings)
    stmt = text(
        """
        SELECT employee_id, unit_id, role_id, active_status, first_name, last_name
        FROM employee_tbl
        WHERE employee_id = :employee_id
          AND role_id = :role_id
          AND LOWER(active_status) = 'true'
        LIMIT 1
        """
    )
    with engine.connect() as conn:
        try:
            conn.exec_driver_sql("SET SESSION TRANSACTION READ ONLY")
            row = (
                conn.execute(
                    stmt,
                    {"employee_id": employee_id, "role_id": SUPER_ADMIN_ROLE_ID},
                )
                .mappings()
                .first()
            )
            return dict(row) if row is not None else None
        finally:
            conn.rollback()


def authenticate_employee(
    username: str,
    password: str,
    settings: Settings | None = None,
) -> int | None:
    """Verify active BIACONE credentials read-only against employee_tbl and organization_tbl."""
    if not username or not password:
        return None

    cfg = settings or get_settings()
    using_dedicated_auth = bool(
        (cfg.AUTH_DB_USER or "").strip() and (cfg.AUTH_DB_PASSWORD or "").strip()
    )
    engine = get_auth_engine(cfg)
    # Use BINARY cast so MySQL default case-insensitive collations cannot match altered password casing.
    # Portal-wide follow-up: migrate legacy BIACONE employee_tbl.password storage from plaintext to salted bcrypt/argon2 hashes across all Java/auth services.
    stmt = text(
        """
        SELECT e.employee_id
        FROM employee_tbl e
        LEFT JOIN organization_tbl og ON e.unit_id = og.organization_id
        WHERE e.user_name = :username
          AND CAST(e.password AS BINARY) = CAST(:password AS BINARY)
          AND LOWER(TRIM(COALESCE(e.active_status, ''))) = 'true'
          AND og.org_status = 1
        LIMIT 1
        """
    )
    try:
        with engine.connect() as conn:
            try:
                conn.exec_driver_sql("SET SESSION TRANSACTION READ ONLY")
                row = (
                    conn.execute(
                        stmt,
                        {"username": username, "password": password},
                    )
                    .mappings()
                    .first()
                )
                if row is None:
                    return None
                return _parse_positive_int(row.get("employee_id"))
            finally:
                conn.rollback()
    except (OperationalError, ProgrammingError, pymysql.err.MySQLError) as exc:
        err_code = _extract_mysql_code(exc)
        logger.error(
            "Credential verification DB error (dedicated_auth=%s, mysql_code=%s).",
            using_dedicated_auth,
            err_code,
        )
        raise QueryExecutionError("Authentication database check failed.") from exc


ALLOWED_SCHEMA_FILE = Path(__file__).resolve().parent / "allowed_schema.json"

COMMON_LOOKUP_TABLES: frozenset[str] = frozenset(
    {
        "organization_tbl",
        "config_tbl",
        "config_type_tbl",
    }
)

_ADMIN_MODULE_TABLES: frozenset[str] = frozenset(
    {
        "employee_tbl",
        "role",
        "organization_tbl",
        "config_tbl",
        "config_type_tbl",
    }
)

_VISITOR_MODULE_TABLES: frozenset[str] = frozenset(
    {
        "visitor_tbl",
        "visiting_details",
        "visiting_schedule_tbl",
        "visitor_gate_transaction_tbl",
        "visitor_unit_transaction_tbl",
        "additional_visitor_tbl",
        "additional_visitor_gate_transaction_tbl",
        "additional_visitor_unit_transaction_tbl",
    }
)

_VEHICLE_MODULE_TABLES: frozenset[str] = frozenset(
    {
        "vehiclereg_tbl",
        "vehicle_others_tbl",
        "vehicle_type_master_tbl",
        "vehicle_fitness_tbl",
        "vehicle_insurance_tbl",
        "vehicle_permit_tbl",
        "vehicle_pollution_tbl",
        "vehicle_roadtax_tbl",
        "vehicle_inspection_tbl",
        "vehicle_inspection_master_tbl",
        "vehicle_inspection_parameter_tbl",
        "vehicle_parameters_tbl",
        "route_master_tbl",
        "revised_routes_tbl",
        "route_trans_tbl",
        "vendor_buses_tbl",
    }
)

_VENDOR_MODULE_TABLES: frozenset[str] = frozenset(
    {
        "contract_agency_tbl",
        "contract_agency_staff_tbl",
        "vendor_type_master_tbl",
        "security_clearance_tbl",
        "contractor_driver_tbl",
        "contractor_supervisory_tbl",
        "contractor_worker_tbl",
    }
)

_PASS_MODULE_TABLES: frozenset[str] = frozenset(
    {
        "pass_generation_tbl",
        "pass_generation_schedule_tbl",
        "pass_transaction_tbl",
        "unit_pass_transaction_tbl",
    }
)

MODULE_NAMES: dict[int, str] = {
    14: "Admin",
    15: "Visitor",
    16: "Vehicle",
    31: "Vendor",
    32: "Pass",
    35: "Visitor Management",
    36: "Vehicle Management",
}

MODULE_TABLES_MAP: dict[int, frozenset[str]] = {
    14: _ADMIN_MODULE_TABLES,
    15: _VISITOR_MODULE_TABLES,
    16: _VEHICLE_MODULE_TABLES,
    31: _VENDOR_MODULE_TABLES,
    32: _PASS_MODULE_TABLES,
    35: _VISITOR_MODULE_TABLES,
    36: _VEHICLE_MODULE_TABLES,
}


class RBACAccessError(Exception):
    """Structured authorization error raised when a user cannot access the AI service."""

    def __init__(
        self,
        reason: str,
        message: str,
        *,
        status_code: int = 403,
        role_id: int | None = None,
        role_name: str | None = None,
        unit_id: int | None = None,
    ) -> None:
        super().__init__(message)
        self.reason = reason
        self.message = message
        self.status_code = status_code
        self.role_id = role_id
        self.role_name = role_name
        self.unit_id = unit_id


@dataclass(frozen=True)
class UserAccessContext:
    """Resolved server-side RBAC permissions and data-scoping boundaries."""

    employee_id: int
    role_id: int
    role_name: str
    unit_id: int | None
    scope: str  # "all" for Super Admin (174), "unit" for RBAC unit roles
    modules: tuple[str, ...]
    module_ids: tuple[int, ...]
    allowed_tables: frozenset[str]
    first_name: str | None = None
    last_name: str | None = None

    @property
    def is_super_admin(self) -> bool:
        """Return True only when this context belongs to global Super Admin (role_id = 174)."""
        return self.role_id == SUPER_ADMIN_ROLE_ID and self.scope == "all"


@lru_cache(maxsize=1)
def _load_default_allowed_schema_tables() -> frozenset[str]:
    try:
        raw = json.loads(ALLOWED_SCHEMA_FILE.read_text(encoding="utf-8"))
        tables = raw.get("tables", {})
        if isinstance(tables, dict):
            return frozenset(str(name).strip().lower() for name in tables.keys() if str(name).strip())
    except Exception:
        logger.warning("Failed to load default allowed_schema.json table names", exc_info=True)
    return frozenset()


def _parse_int_or_none(value: Any) -> int | None:
    if value is None or isinstance(value, bool):
        return None
    try:
        return int(str(value).strip())
    except (TypeError, ValueError):
        return None


def _parse_positive_int(value: Any) -> int | None:
    parsed = _parse_int_or_none(value)
    if parsed is None or parsed <= 0:
        return None
    return parsed


def build_super_admin_context(
    user_row: dict[str, Any],
    *,
    allowed_schema_tables: Iterable[str] | None = None,
) -> UserAccessContext:
    """Construct full-scope UserAccessContext from a verified Super Admin record."""
    schema_tables = (
        frozenset(str(t).strip().lower() for t in allowed_schema_tables if str(t).strip())
        if allowed_schema_tables is not None
        else _load_default_allowed_schema_tables()
    )
    all_module_ids = tuple(sorted(MODULE_NAMES))
    return UserAccessContext(
        employee_id=int(user_row["employee_id"]),
        role_id=SUPER_ADMIN_ROLE_ID,
        role_name=str(user_row.get("role_name") or "Super Admin").strip() or "Super Admin",
        unit_id=_parse_positive_int(user_row.get("unit_id")),
        scope="all",
        modules=tuple(dict.fromkeys(MODULE_NAMES[mid] for mid in all_module_ids)),
        module_ids=all_module_ids,
        allowed_tables=schema_tables,
        first_name=user_row.get("first_name"),
        last_name=user_row.get("last_name"),
    )


def resolve_user_access(
    employee_id: int,
    settings: Settings | None = None,
    *,
    allowed_schema_tables: Iterable[str] | None = None,
) -> UserAccessContext:
    """Resolve authenticated BIACONE user's role, unit scope, and allowed tables.

    Always verifies active user status against MySQL `employee_tbl` JOIN `role`
    and module grants in `access_privilege`. Only `role_id = 174` receives
    `scope = "all"`. All other permitted roles require `RBAC_ENABLED = True`,
    an allowlisted active role (when configured), a valid positive `unit_id`,
    and at least one mapped module grant.
    """
    if employee_id <= 0:
        raise RBACAccessError(
            "inactive_or_missing_user",
            "Only active authorized BIACONE accounts can access the AI Assistant.",
        )

    cfg = settings or get_settings()
    engine = get_engine(cfg)
    user_stmt = text(
        """
        SELECT
            e.employee_id,
            e.unit_id,
            e.role_id,
            e.active_status,
            e.first_name,
            e.last_name,
            r.role_name,
            r.status AS role_status
        FROM employee_tbl e
        LEFT JOIN role r ON e.role_id = r.role_id
        WHERE e.employee_id = :employee_id
          AND LOWER(TRIM(COALESCE(e.active_status, ''))) = 'true'
        LIMIT 1
        """
    )
    priv_stmt = text(
        """
        SELECT DISTINCT module_id
        FROM access_privilege
        WHERE role_id = :role_id
          AND LOWER(TRIM(COALESCE(CAST(access AS CHAR), ''))) IN ('1', 'true')
        ORDER BY module_id
        """
    )

    with engine.connect() as conn:
        try:
            conn.exec_driver_sql("SET SESSION TRANSACTION READ ONLY")
            raw_row = (
                conn.execute(user_stmt, {"employee_id": int(employee_id)})
                .mappings()
                .first()
            )
            if raw_row is None:
                raise RBACAccessError(
                    "inactive_or_missing_user",
                    "Only active authorized BIACONE accounts can access the AI Assistant.",
                )

            row = dict(raw_row)
            role_id = _parse_int_or_none(row.get("role_id"))
            role_name = str(row.get("role_name") or "").strip() or (
                f"Role {role_id}" if role_id is not None else "Unknown"
            )
            unit_id = _parse_positive_int(row.get("unit_id"))

            if role_id == SUPER_ADMIN_ROLE_ID:
                return build_super_admin_context(
                    row,
                    allowed_schema_tables=allowed_schema_tables,
                )

            if not cfg.RBAC_ENABLED:
                raise RBACAccessError(
                    "rbac_disabled_non_super_admin",
                    "Only authorized Super Admin accounts can access the BIACONE AI Assistant.",
                    role_id=role_id,
                    role_name=role_name,
                    unit_id=unit_id,
                )

            role_status = str(row.get("role_status") or "").strip().lower()
            if (
                role_id is None
                or role_id <= 0
                or row.get("role_name") is None
                or role_status not in {"1", "true", "active"}
            ):
                raise RBACAccessError(
                    "inactive_or_missing_role",
                    "Your assigned role is missing or inactive and cannot access the AI Assistant.",
                    role_id=role_id,
                    role_name=role_name,
                    unit_id=unit_id,
                )

            allowlist = cfg.rbac_allowed_role_ids_set
            if not allowlist or role_id not in allowlist:
                raise RBACAccessError(
                    "role_not_allowlisted",
                    "AI Assistant access is not enabled for your role yet.",
                    role_id=role_id,
                    role_name=role_name,
                    unit_id=unit_id,
                )

            if unit_id is None:
                raise RBACAccessError(
                    "missing_unit_id",
                    "Your account is missing a valid unit assignment and cannot access the AI Assistant.",
                    role_id=role_id,
                    role_name=role_name,
                    unit_id=None,
                )

            priv_rows = conn.execute(priv_stmt, {"role_id": role_id}).fetchall()
        finally:
            conn.rollback()

    raw_module_ids: list[int] = []
    for priv_row in priv_rows:
        parsed_mid = _parse_positive_int(priv_row[0])
        if parsed_mid is not None and parsed_mid in MODULE_TABLES_MAP:
            raw_module_ids.append(parsed_mid)

    mapped_module_ids = tuple(dict.fromkeys(raw_module_ids))
    if not mapped_module_ids:
        raise RBACAccessError(
            "no_mapped_modules",
            "Your role does not have AI Assistant access for any supported BIACONE module.",
            role_id=role_id,
            role_name=role_name,
            unit_id=unit_id,
        )

    schema_tables = (
        frozenset(str(t).strip().lower() for t in allowed_schema_tables if str(t).strip())
        if allowed_schema_tables is not None
        else _load_default_allowed_schema_tables()
    )
    permitted_tables: set[str] = set(COMMON_LOOKUP_TABLES)
    for mid in mapped_module_ids:
        permitted_tables.update(MODULE_TABLES_MAP[mid])
    permitted_tables &= schema_tables

    if not permitted_tables:
        raise RBACAccessError(
            "no_mapped_modules",
            "Your role does not have AI Assistant access for any supported BIACONE module.",
            role_id=role_id,
            role_name=role_name,
            unit_id=unit_id,
        )

    return UserAccessContext(
        employee_id=int(row["employee_id"]),
        role_id=role_id,
        role_name=role_name,
        unit_id=unit_id,
        scope="unit",
        modules=tuple(dict.fromkeys(MODULE_NAMES[mid] for mid in mapped_module_ids)),
        module_ids=mapped_module_ids,
        allowed_tables=frozenset(permitted_tables),
        first_name=row.get("first_name"),
        last_name=row.get("last_name"),
    )


def _extract_mysql_code(exc: Exception) -> int | None:
    orig = getattr(exc, "orig", exc)
    args = getattr(orig, "args", None)
    if args and isinstance(args[0], int):
        return args[0]
    return None


def execute_readonly_query(
    sql: str,
    *,
    timeout_seconds: float | None = None,
    deadline: float | None = None,
    max_rows: int | None = None,
    settings: Settings | None = None,
) -> tuple[list[str], list[dict[str, Any]], int]:
    """Execute validated SQL inside a read-only MySQL session with execution timeout.

    Executes directly via a DBAPI cursor (`cur.execute(sql)` with no `args`) so
    PyMySQL's `mogrify()` skips Python `%` formatting on `DATE_FORMAT`, `STR_TO_DATE`,
    and `LIKE '%...%'` queries. Caps statement timeout cleanly against `deadline`.
    """
    cfg = settings or get_settings()
    base_timeout_s = float(
        timeout_seconds if timeout_seconds is not None else cfg.QUERY_TIMEOUT_SECONDS
    )
    if deadline is not None:
        remaining = deadline - time.monotonic()
        if remaining <= 0:
            raise QueryTimeoutError("Request deadline exceeded before database query.")
        base_timeout_s = min(base_timeout_s, max(1.0, remaining))

    timeout_ms = max(1, int(base_timeout_s * 1000))
    row_cap = max_rows or cfg.MAX_ROWS
    engine = get_engine(cfg)

    start = time.perf_counter()
    with engine.connect() as conn:
        cur = None
        try:
            conn.exec_driver_sql("SET SESSION TRANSACTION READ ONLY")
            conn.exec_driver_sql(f"SET SESSION MAX_EXECUTION_TIME = {int(timeout_ms)}")

            cur = conn.connection.cursor()
            cur.execute(sql)
            columns = [desc[0] for desc in (cur.description or ())]
            fetched = cur.fetchmany(row_cap) if cur.description else []
            rows = [
                {col: _serialize_value(val) for col, val in zip(columns, row)}
                for row in fetched
            ]
            elapsed_ms = int((time.perf_counter() - start) * 1000)
            return columns, rows, elapsed_ms
        except (
            OperationalError,
            ProgrammingError,
            pymysql.err.OperationalError,
            pymysql.err.ProgrammingError,
        ) as exc:
            err_code = _extract_mysql_code(exc)
            err_msg = str(getattr(exc, "orig", exc))
            if (
                err_code in MYSQL_TIMEOUT_ERROR_CODES
                or "max_statement_time" in err_msg.lower()
                or "maximum statement execution time" in err_msg.lower()
            ):
                logger.warning("MySQL query exceeded %dms timeout", timeout_ms)
                raise QueryTimeoutError(
                    f"Query exceeded {timeout_ms // 1000}s execution limit."
                ) from exc
            logger.warning("MySQL query error (%s): %s", err_code, err_msg)
            raise QueryExecutionError("Query execution failed.", orig_error=err_msg) from exc
        except (SQLAlchemyError, pymysql.err.MySQLError) as exc:
            err_msg = str(getattr(exc, "orig", exc))
            logger.warning("Unexpected database error: %s", err_msg)
            raise QueryExecutionError("Database query error.", orig_error=err_msg) from exc
        finally:
            if cur is not None:
                try:
                    cur.close()
                except Exception:
                    pass
            conn.rollback()
