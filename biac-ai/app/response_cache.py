"""Bounded, strictly RBAC-isolated in-memory TTL response cache for standalone queries."""

from __future__ import annotations

import hashlib
import json
import threading
import time
from collections import OrderedDict
from collections.abc import Callable
from typing import Any

from app.db import UserAccessContext


def normalize_question_for_cache(question: str) -> str:
    """Normalize whitespace and casing for deterministic standalone query cache lookup."""
    return " ".join(str(question or "").strip().lower().split())


def build_rbac_cache_key(
    *,
    question: str,
    user_access: UserAccessContext | None,
    ist_date: str,
) -> str:
    """Build a collision-resistant SHA-256 key bound strictly to all RBAC and scope boundaries.

    Guarantees zero cross-unit or cross-role leakage by binding scope, role_id, unit_ids,
    sorted allowed modules, sorted allowed tables, IST date, and normalized question.
    """
    if user_access is None:
        boundary = {
            "scope": "all",
            "role_id": None,
            "unit_ids": [],
            "modules": [],
            "allowed_tables": [],
        }
    else:
        unit_ids = (
            [int(user_access.unit_id)]
            if user_access.scope == "unit" and user_access.unit_id is not None
            else []
        )
        boundary = {
            "scope": str(user_access.scope),
            "role_id": int(user_access.role_id),
            "unit_ids": unit_ids,
            "modules": sorted(set(user_access.modules)),
            "allowed_tables": sorted(set(user_access.allowed_tables)),
        }

    payload = {
        "boundary": boundary,
        "ist_date": str(ist_date),
        "q": normalize_question_for_cache(question),
    }
    encoded = json.dumps(payload, sort_keys=True, separators=(",", ":")).encode("utf-8")
    return hashlib.sha256(encoded).hexdigest()


def is_cache_eligible(
    *,
    history: list[dict[str, str]] | None,
    ttl_seconds: int,
    max_entries: int,
) -> bool:
    """Cache ONLY standalone queries (empty conversation history) when TTL cache is enabled."""
    if int(ttl_seconds) <= 0 or int(max_entries) <= 0:
        return False
    if history:
        return False
    return True


class ResponseCache:
    """Thread-safe bounded LRU + TTL cache designed for single-worker FastAPI deployment."""

    def __init__(self, *, clock: Callable[[], float] = time.monotonic) -> None:
        self._clock = clock
        self._lock = threading.Lock()
        self._entries: OrderedDict[str, tuple[float, Any]] = OrderedDict()

    def clear(self) -> None:
        """Remove all cached entries."""
        with self._lock:
            self._entries.clear()

    def __len__(self) -> int:
        with self._lock:
            return len(self._entries)

    def get(self, key: str, *, ttl_seconds: int) -> Any | None:
        """Return cached value if present and unexpired, or None."""
        if int(ttl_seconds) <= 0:
            return None
        now = self._clock()
        with self._lock:
            entry = self._entries.get(key)
            if entry is None:
                return None
            expires_at, value = entry
            if now >= expires_at:
                self._entries.pop(key, None)
                return None
            self._entries.move_to_end(key)
            return value

    def set(
        self,
        key: str,
        value: Any,
        *,
        ttl_seconds: int,
        max_entries: int,
    ) -> None:
        """Store value with bounded LRU eviction and TTL expiry."""
        ttl = int(ttl_seconds)
        cap = int(max_entries)
        if ttl <= 0 or cap <= 0:
            return
        now = self._clock()
        with self._lock:
            if key in self._entries:
                self._entries.pop(key, None)
            # Evict expired entries first, then oldest LRU entries while over capacity.
            expired_keys = [k for k, (exp_ts, _) in self._entries.items() if now >= exp_ts]
            for ek in expired_keys:
                self._entries.pop(ek, None)
            while len(self._entries) >= cap:
                self._entries.popitem(last=False)
            self._entries[key] = (now + float(ttl), value)
            self._entries.move_to_end(key)
