"""Trusted-proxy right-to-left client IP resolution and IP-first sliding-window rate limiter.

DEPLOYMENT NOTE: This rate limiter stores per-process state in memory and REQUIRES
running Uvicorn/FastAPI with a single worker (`--workers 1`, especially on Windows).
"""

from __future__ import annotations

import hashlib
import ipaddress
import math
import threading
import time
from collections import deque
from typing import Callable, Iterable

from fastapi import Request

IPNetwork = ipaddress.IPv4Network | ipaddress.IPv6Network


def _parse_proxy_entries(
    trusted_proxies: Iterable[str],
) -> tuple[list[IPNetwork], set[str]]:
    """Split `trusted_proxies` into parsed IP networks and exact fallback literals."""
    networks: list[IPNetwork] = []
    literals: set[str] = set()
    for raw in trusted_proxies:
        entry = str(raw).strip()
        if not entry:
            continue
        try:
            networks.append(ipaddress.ip_network(entry, strict=False))
        except ValueError:
            literals.add(entry.lower())
    return networks, literals


def _normalize_ip(raw_ip: str) -> str | None:
    """Validate and normalize an IPv4/IPv6 string (stripping optional IPv4 :port)."""
    candidate = raw_ip.strip()
    if not candidate:
        return None
    if candidate.startswith("[") and "]" in candidate:
        candidate = candidate[1 : candidate.index("]")]
    try:
        return str(ipaddress.ip_address(candidate))
    except ValueError:
        # Handle proxy formats like `203.0.113.7:54321` cleanly
        if candidate.count(":") == 1:
            host_only = candidate.split(":", 1)[0].strip()
            try:
                return str(ipaddress.ip_address(host_only))
            except ValueError:
                return None
        return None


def _is_trusted_hop(
    candidate: str,
    networks: list[IPNetwork],
    literals: set[str],
) -> bool:
    """Return True if `candidate` matches a trusted proxy IP/CIDR or literal."""
    if candidate.lower() in literals:
        return True
    try:
        ip_obj = ipaddress.ip_address(candidate)
    except ValueError:
        return False
    return any(ip_obj in net for net in networks)


def resolve_client_ip(request: Request, trusted_proxies: Iterable[str]) -> str:
    """Resolve client IP, walking X-Forwarded-For right-to-left only for trusted peers."""
    raw_peer = (
        request.client.host
        if getattr(request, "client", None) and request.client.host
        else ""
    )
    peer_ip = _normalize_ip(raw_peer) or raw_peer.strip() or "unknown"
    networks, literals = _parse_proxy_entries(trusted_proxies)

    if not _is_trusted_hop(peer_ip, networks, literals):
        return peer_ip

    xff_header = request.headers.get("x-forwarded-for", "")
    if not xff_header:
        return peer_ip

    hops: list[str] = []
    for part in xff_header.split(","):
        parsed_ip = _normalize_ip(part)
        if parsed_ip is not None:
            hops.append(parsed_ip)

    if not hops:
        return peer_ip

    # Walk right-to-left: return the right-most hop NOT belonging to a trusted proxy.
    for hop in reversed(hops):
        if not _is_trusted_hop(hop, networks, literals):
            return hop

    return hops[0]


class SlidingWindowRateLimiter:
    """Thread-safe in-memory sliding-window rate limiter (`--workers 1` required)."""

    def __init__(
        self,
        *,
        window_seconds: float = 60.0,
        clock: Callable[[], float] | None = None,
    ) -> None:
        self.window_seconds = float(window_seconds)
        self._clock = clock or time.monotonic
        self._lock = threading.Lock()
        self._buckets: dict[str, deque[float]] = {}

    def clear(self) -> None:
        """Reset all tracked rate-limit buckets."""
        with self._lock:
            self._buckets.clear()

    def _prune_locked(self, key: str, cutoff: float) -> deque[float]:
        bucket = self._buckets.get(key)
        if bucket is None:
            return deque()
        while bucket and bucket[0] <= cutoff:
            bucket.popleft()
        if not bucket:
            self._buckets.pop(key, None)
            return deque()
        return bucket

    def _retry_after(self, bucket: deque[float], now: float) -> int:
        if not bucket:
            return 1
        remaining = (bucket[0] + self.window_seconds) - now
        return max(1, math.ceil(remaining))

    def check_and_record(
        self,
        *,
        client_ip: str,
        claimed_employee_id: int | None,
        ip_limit: int,
        user_limit: int,
    ) -> tuple[bool, int]:
        """Enforce primary per-IP limit and secondary per-(IP, employeeId) limit."""
        now = self._clock()
        cutoff = now - self.window_seconds
        ip_key = f"ip:{client_ip}"
        user_key = (
            f"ip_user:{client_ip}:{claimed_employee_id}"
            if claimed_employee_id is not None
            else None
        )

        with self._lock:
            ip_bucket = self._prune_locked(ip_key, cutoff)
            if len(ip_bucket) >= ip_limit:
                return False, self._retry_after(ip_bucket, now)

            user_bucket: deque[float] | None = None
            if user_key is not None:
                user_bucket = self._prune_locked(user_key, cutoff)
                if len(user_bucket) >= user_limit:
                    return False, self._retry_after(user_bucket, now)

            if len(self._buckets) > 4096:
                stale = [
                    k
                    for k, dq in self._buckets.items()
                    if not dq or dq[-1] <= cutoff
                ]
                for k in stale:
                    self._buckets.pop(k, None)

            ip_bucket.append(now)
            self._buckets[ip_key] = ip_bucket

            if user_key is not None and user_bucket is not None:
                user_bucket.append(now)
                self._buckets[user_key] = user_bucket

            return True, 0

    def check_and_record_auth(
        self,
        *,
        client_ip: str,
        username: str,
        ip_limit: int,
        username_limit: int,
    ) -> tuple[bool, int]:
        """Enforce both per-IP and cross-IP per-username sliding-window auth throttles."""
        now = self._clock()
        cutoff = now - self.window_seconds
        ip_key = f"ip:{client_ip}"
        normalized_user = " ".join(str(username or "").strip().lower().split())
        user_digest = (
            hashlib.sha256(normalized_user.encode("utf-8")).hexdigest()[:24]
            if normalized_user
            else None
        )
        auth_user_key = f"auth_user:{user_digest}" if user_digest is not None else None

        with self._lock:
            ip_bucket = self._prune_locked(ip_key, cutoff)
            if len(ip_bucket) >= ip_limit:
                return False, self._retry_after(ip_bucket, now)

            auth_bucket: deque[float] | None = None
            if auth_user_key is not None:
                auth_bucket = self._prune_locked(auth_user_key, cutoff)
                if len(auth_bucket) >= username_limit:
                    return False, self._retry_after(auth_bucket, now)

            if len(self._buckets) > 4096:
                stale = [
                    k
                    for k, dq in self._buckets.items()
                    if not dq or dq[-1] <= cutoff
                ]
                for k in stale:
                    self._buckets.pop(k, None)

            ip_bucket.append(now)
            self._buckets[ip_key] = ip_bucket

            if auth_bucket is not None and auth_user_key is not None:
                auth_bucket.append(now)
                self._buckets[auth_user_key] = auth_bucket

            return True, 0


rate_limiter = SlidingWindowRateLimiter(window_seconds=60.0)
