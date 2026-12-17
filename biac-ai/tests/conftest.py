"""Shared pytest fixtures for state isolation across tests."""

from __future__ import annotations

from pathlib import Path

import pytest

import app.main as main_module
from app.audit import AuditLogger
from app.rate_limit import rate_limiter


@pytest.fixture(autouse=True)
def _isolate_rate_limiter_and_audit_log(tmp_path: Path, monkeypatch: pytest.MonkeyPatch):
    """Reset in-memory rate limiter, response cache, and audit logs during tests."""
    rate_limiter.clear()
    main_module.ai_service.clear_cache()
    temp_audit = AuditLogger(
        log_path=tmp_path / "test_audit.jsonl",
        max_bytes=1024 * 1024,
        backup_count=2,
    )
    monkeypatch.setattr(main_module, "audit_logger", temp_audit)
    yield temp_audit
    temp_audit.close()
    main_module.ai_service.clear_cache()
    rate_limiter.clear()
