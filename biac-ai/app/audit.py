"""Rotating JSONL audit logger for BIACONE AI requests.

DEPLOYMENT NOTE: `RotatingFileHandler` requires running Uvicorn with a single worker
(`--workers 1`, especially on Windows where multi-process file rotation fails).
Restrict OS directory/file permissions on `logs/` in production.
"""

from __future__ import annotations

import json
import logging
import os
import sys
import threading
from datetime import datetime, timezone
from logging.handlers import RotatingFileHandler
from pathlib import Path

BASE_DIR = Path(__file__).resolve().parent.parent
MAX_AUDIT_QUESTION_CHARS = 500


def _best_effort_chmod(path: Path, mode: int) -> None:
    """Apply restrictive POSIX/file mode where supported; ignore OS limitations."""
    try:
        os.chmod(path, mode)
    except OSError:
        pass


class AuditLogger:
    """Thread-safe rotating JSONL audit log writer (never logs query rows or secrets)."""

    def __init__(
        self,
        *,
        log_path: str | Path = "logs/audit.jsonl",
        max_bytes: int = 5 * 1024 * 1024,
        backup_count: int = 10,
    ) -> None:
        raw_path = Path(log_path)
        self.log_path = raw_path if raw_path.is_absolute() else (BASE_DIR / raw_path)
        self.max_bytes = int(max_bytes)
        self.backup_count = int(backup_count)
        self._lock = threading.Lock()
        self._handler: RotatingFileHandler | None = None
        self._logger: logging.Logger | None = None

    def _ensure_handler(self) -> logging.Logger:
        if self._logger is not None and self._handler is not None:
            return self._logger

        self.log_path.parent.mkdir(parents=True, exist_ok=True)
        _best_effort_chmod(self.log_path.parent, 0o700)

        handler = RotatingFileHandler(
            filename=str(self.log_path),
            maxBytes=self.max_bytes,
            backupCount=self.backup_count,
            encoding="utf-8",
        )
        handler.setFormatter(logging.Formatter("%(message)s"))

        audit_log = logging.getLogger(f"biac_ai.audit.{id(self)}")
        audit_log.setLevel(logging.INFO)
        audit_log.propagate = False
        audit_log.handlers.clear()
        audit_log.addHandler(handler)

        _best_effort_chmod(self.log_path, 0o600)
        self._handler = handler
        self._logger = audit_log
        return audit_log

    def configure(
        self,
        *,
        log_path: str | Path,
        max_bytes: int,
        backup_count: int,
    ) -> None:
        """Reconfigure logger target and rotation limits (closes previous handler)."""
        with self._lock:
            self.close()
            raw_path = Path(log_path)
            self.log_path = raw_path if raw_path.is_absolute() else (BASE_DIR / raw_path)
            self.max_bytes = int(max_bytes)
            self.backup_count = int(backup_count)

    def close(self) -> None:
        """Close underlying file handler cleanly (useful on shutdown or Windows tests)."""
        if self._handler is not None:
            try:
                self._handler.flush()
                self._handler.close()
            except Exception:
                pass
            if self._logger is not None:
                self._logger.removeHandler(self._handler)
            self._handler = None
        self._logger = None

    def log_event(
        self,
        *,
        request_id: str,
        claimed_employee_id: int | None,
        auth_mode: str = "unverified_body_id",
        client_ip: str = "unknown",
        question: str = "",
        generated_sql: str | None = None,
        row_count: int | None = None,
        status: str = "ok",
        error_code: str | None = None,
        latency_ms: int = 0,
        role_id: int | None = None,
        unit_id: int | None = None,
        scope: str | None = None,
        rbac_blocked: bool = False,
        llm_calls_used: int | None = None,
        cache_hit: bool = False,
        input_tokens: int = 0,
        cached_tokens: int = 0,
        output_tokens: int = 0,
        thinking_tokens: int = 0,
        total_tokens: int = 0,
        estimated_cost_usd: float = 0.0,
        execution_path: str | None = None,
    ) -> None:
        """Write one structured single-line JSON audit entry; failures warn to stderr only."""
        normalized_q = " ".join(str(question or "").split())
        if len(normalized_q) > MAX_AUDIT_QUESTION_CHARS:
            normalized_q = normalized_q[:MAX_AUDIT_QUESTION_CHARS]

        record = {
            "timestamp_utc": datetime.now(timezone.utc).isoformat(),
            "request_id": str(request_id),
            "claimed_employee_id": claimed_employee_id,
            "role_id": role_id,
            "unit_id": unit_id,
            "scope": scope,
            "rbac_blocked": bool(rbac_blocked),
            "auth_mode": str(auth_mode),
            "client_ip": str(client_ip),
            "question": normalized_q,
            "generated_sql": generated_sql,
            "row_count": row_count,
            "status": str(status),
            "error_code": error_code,
            "latency_ms": int(max(0, latency_ms)),
            "llm_calls_used": llm_calls_used,
            "cache_hit": bool(cache_hit),
            "input_tokens": int(max(0, input_tokens)),
            "cached_tokens": int(max(0, cached_tokens)),
            "output_tokens": int(max(0, output_tokens)),
            "thinking_tokens": int(max(0, thinking_tokens)),
            "total_tokens": int(max(0, total_tokens)),
            "estimated_cost_usd": float(max(0.0, estimated_cost_usd)),
            "execution_path": execution_path,
        }
        line = json.dumps(record, ensure_ascii=False)

        with self._lock:
            try:
                audit_log = self._ensure_handler()
                audit_log.info(line)
                if self._handler is not None:
                    self._handler.flush()
                _best_effort_chmod(self.log_path, 0o600)
            except Exception as exc:
                print(f"[audit_warning] Failed writing audit log entry: {exc}", file=sys.stderr)


audit_logger = AuditLogger()
