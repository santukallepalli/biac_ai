"""HS256 signed JWT creation and verification helpers for BIACONE AI authentication."""

from __future__ import annotations

import base64
import hashlib
import hmac
import json
import time

from app.config import Settings

MIN_JWT_SECRET_LENGTH = 32


class JWTAuthConfigError(RuntimeError):
    """Raised when JWT signing/verification is enabled without a valid secret key."""


class JWTVerificationError(Exception):
    """Raised when a Bearer JWT is missing, malformed, tampered, or expired."""

    def __init__(self, reason: str, message: str) -> None:
        super().__init__(message)
        self.reason = reason
        self.message = message


def _b64url_encode(data: bytes) -> str:
    return base64.urlsafe_b64encode(data).rstrip(b"=").decode("ascii")


def _b64url_decode(segment: str) -> bytes:
    if not segment or not isinstance(segment, str):
        raise ValueError("Empty base64url segment.")
    pad_len = (-len(segment)) % 4
    return base64.urlsafe_b64decode((segment + ("=" * pad_len)).encode("ascii"))


def validate_jwt_secret(settings: Settings) -> bytes:
    """Validate JWT_SECRET_KEY (>= 32 chars) and return UTF-8 HMAC signing bytes."""
    secret = (settings.JWT_SECRET_KEY or "").strip()
    if len(secret) < MIN_JWT_SECRET_LENGTH:
        raise JWTAuthConfigError(
            f"JWT_SECRET_KEY must be at least {MIN_JWT_SECRET_LENGTH} characters when JWT authentication is enabled or issuing tokens."
        )
    return secret.encode("utf-8")


def validate_jwt_startup_config(settings: Settings) -> None:
    """Fail fast during startup if JWT_AUTH_ENABLED=True without a strong JWT_SECRET_KEY."""
    if settings.JWT_AUTH_ENABLED:
        validate_jwt_secret(settings)


def extract_bearer_token(authorization: str | None) -> str | None:
    """Extract raw token from an `Authorization: Bearer <token>` header cleanly."""
    if not authorization or not isinstance(authorization, str):
        return None
    parts = authorization.strip().split()
    if len(parts) != 2 or parts[0].lower() != "bearer":
        return None
    token = parts[1].strip()
    return token or None


def create_access_token(employee_id: int, settings: Settings) -> tuple[str, int]:
    """Create an HS256 JWT containing `sub`, `emp_id`, `iat`, and `exp` claims."""
    if isinstance(employee_id, bool) or not isinstance(employee_id, int) or employee_id <= 0:
        raise ValueError("employee_id must be a positive integer.")

    secret_bytes = validate_jwt_secret(settings)
    ttl_seconds = int(settings.JWT_EXPIRE_MINUTES) * 60
    now = int(time.time())

    header = {"alg": "HS256", "typ": "JWT"}
    payload = {
        "sub": str(employee_id),
        "emp_id": int(employee_id),
        "iat": now,
        "exp": now + ttl_seconds,
    }

    header_b64 = _b64url_encode(json.dumps(header, separators=(",", ":"), sort_keys=True).encode("utf-8"))
    payload_b64 = _b64url_encode(json.dumps(payload, separators=(",", ":"), sort_keys=True).encode("utf-8"))
    signing_input = f"{header_b64}.{payload_b64}".encode("ascii")
    sig = hmac.new(secret_bytes, signing_input, hashlib.sha256).digest()
    return f"{header_b64}.{payload_b64}.{_b64url_encode(sig)}", ttl_seconds


def verify_access_token(token: str, settings: Settings) -> int:
    """Verify an HS256 JWT signature, algorithm, and expiry; return verified employee_id."""
    secret_bytes = validate_jwt_secret(settings)
    if not token or not isinstance(token, str):
        raise JWTVerificationError("missing_token", "Authentication token is required.")

    parts = token.strip().split(".")
    if len(parts) != 3 or any(not p for p in parts):
        raise JWTVerificationError("malformed_token", "Malformed authentication token.")

    header_b64, payload_b64, sig_b64 = parts
    try:
        header = json.loads(_b64url_decode(header_b64).decode("utf-8"))
    except Exception as exc:
        raise JWTVerificationError("malformed_token", "Invalid token header.") from exc

    if not isinstance(header, dict) or header.get("alg") != "HS256":
        raise JWTVerificationError("invalid_algorithm", "Unsupported or disallowed token algorithm.")

    typ = header.get("typ")
    if typ is not None and str(typ).upper() != "JWT":
        raise JWTVerificationError("malformed_token", "Invalid token type.")

    try:
        actual_sig = _b64url_decode(sig_b64)
    except Exception as exc:
        raise JWTVerificationError("malformed_token", "Malformed token signature.") from exc

    signing_input = f"{header_b64}.{payload_b64}".encode("ascii")
    expected_sig = hmac.new(secret_bytes, signing_input, hashlib.sha256).digest()
    if not hmac.compare_digest(actual_sig, expected_sig):
        raise JWTVerificationError("invalid_signature", "Invalid authentication token signature.")

    try:
        payload = json.loads(_b64url_decode(payload_b64).decode("utf-8"))
    except Exception as exc:
        raise JWTVerificationError("malformed_token", "Invalid token payload.") from exc

    if not isinstance(payload, dict):
        raise JWTVerificationError("malformed_token", "Invalid token payload.")

    raw_exp = payload.get("exp")
    if isinstance(raw_exp, bool) or not isinstance(raw_exp, (int, float)):
        raise JWTVerificationError("invalid_claims", "Token missing valid expiration claim.")
    if int(time.time()) >= int(raw_exp):
        raise JWTVerificationError("token_expired", "Authentication token has expired.")

    raw_emp_id = payload.get("emp_id")
    if isinstance(raw_emp_id, bool) or not isinstance(raw_emp_id, int) or raw_emp_id <= 0:
        raise JWTVerificationError("invalid_claims", "Token missing valid employee identity.")

    sub = payload.get("sub")
    if sub is None or str(sub).strip() != str(raw_emp_id):
        raise JWTVerificationError("invalid_claims", "Token subject claim mismatch.")

    return int(raw_emp_id)
