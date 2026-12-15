"""Database engine management, Super Admin authorization, and read-only SQL execution."""

from __future__ import annotations

import logging
import time
from datetime import date, datetime, time as dt_time, timedelta
from decimal import Decimal
from typing import Any
from urllib.parse import quote_plus

import pymysql.err
from sqlalchemy import create_engine, event, text
from sqlalchemy.engine import Engine
from sqlalchemy.exc import OperationalError, ProgrammingError, SQLAlchemyError

from app.config import Settings, get_settings

logger = logging.getLogger(__name__)

SUPER_ADMIN_ROLE_ID = 174
MYSQL_TIMEOUT_ERROR_CODES = {1969, 3024}
DISALLOWED_SQL_MODES: frozenset[str] = frozenset(
    {"ANSI_QUOTES", "NO_BACKSLASH_ESCAPES"}
)

_engine: Engine | None = None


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


def _build_mysql_url(settings: Settings) -> str:
    """Construct a PyMySQL connection URL with URL-escaped credentials."""
    user = quote_plus(settings.DB_USER)
    password = quote_plus(settings.DB_PASSWORD)
    return (
        f"mysql+pymysql://{user}:{password}@"
        f"{settings.DB_HOST}:{settings.DB_PORT}/{settings.DB_NAME}"
        "?charset=utf8mb4"
    )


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
            connect_args={
                "connect_timeout": 5,
                "read_timeout": cfg.QUERY_TIMEOUT_SECONDS + 2,
                "write_timeout": 5,
            },
        )
        attach_pool_sql_mode_listener(engine)
        _engine = engine
    return _engine


def dispose_engine() -> None:
    """Dispose the global SQLAlchemy connection pool cleanly on shutdown."""
    global _engine
    if _engine is not None:
        _engine.dispose()
        _engine = None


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
