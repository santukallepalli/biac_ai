"""Typed application configuration loaded from `.env` and environment variables."""

from functools import lru_cache
import logging
from pathlib import Path
from urllib.parse import urlparse

from dotenv import load_dotenv
from pydantic import Field
from pydantic_settings import BaseSettings, SettingsConfigDict

logger = logging.getLogger(__name__)
DEFAULT_SUPER_ADMIN_ROLE_ID = 174

BASE_DIR = Path(__file__).resolve().parent.parent
ENV_FILE = BASE_DIR / ".env"

# Load `.env` explicitly if present without overriding real OS environment variables.
if ENV_FILE.exists():
    load_dotenv(dotenv_path=ENV_FILE, override=False)


class Settings(BaseSettings):
    """Runtime settings for the BIACONE AI microservice."""

    model_config = SettingsConfigDict(
        env_file=str(ENV_FILE),
        env_file_encoding="utf-8",
        extra="ignore",
        case_sensitive=True,
    )

    SERVER_HOST: str = "127.0.0.1"
    SERVER_PORT: int = 8001
    APP_HOST: str = "127.0.0.1"
    APP_PORT: int = 8000
    LOG_LEVEL: str = "INFO"

    DB_HOST: str = "localhost"
    DB_PORT: int = 3306
    DB_USER: str = "root"
    DB_PASSWORD: str = ""
    DB_NAME: str = "biac"
    DB_SSL_REQUIRED: bool = False
    DB_SSL_CA: str = ""
    AUTH_DB_USER: str = ""
    AUTH_DB_PASSWORD: str = ""

    GEMINI_API_KEY: str = ""
    GEMINI_MODEL: str = "gemini-3.5-flash-lite"
    GEMINI_FALLBACK_MODEL: str = "gemini-3.6-flash"
    GEMINI_RETRY_BACKOFF_SECONDS: float = Field(default=1.5, ge=0.0, le=5.0)
    GEMINI_CALL_TIMEOUT_SECONDS: float = Field(default=20.0, ge=1.0, le=120.0)
    STEP2_MAX_OUTPUT_TOKENS: int = Field(default=3072, ge=256, le=8192)

    ALLOWED_ORIGINS: str = "http://localhost:4200"
    QUERY_TIMEOUT_SECONDS: int = Field(default=10, ge=1, le=60)
    MAX_ROWS: int = Field(default=50, ge=1, le=100)
    MAX_LIMIT_CAP: int = Field(default=100, ge=1, le=500)
    MAX_OFFSET: int = Field(default=500, ge=0, le=5000)
    SCHEMA_CACHE_TTL_SECONDS: int = Field(default=1800, ge=60)
    REQUIRE_REVIEWED_SCHEMA: bool = True

    EXPOSE_SQL_IN_RESPONSE: bool = False
    RATE_LIMIT_IP_PER_MINUTE: int = Field(default=30, ge=1, le=10000)
    RATE_LIMIT_USER_PER_MINUTE: int = Field(default=20, ge=1, le=10000)
    AUTH_RATE_LIMIT_USER_PER_MINUTE: int = Field(default=10, ge=1, le=10000)
    TRUSTED_PROXIES: str = "127.0.0.1,::1"
    AUDIT_LOG_PATH: str = "logs/audit.jsonl"
    AUDIT_LOG_MAX_BYTES: int = Field(default=5 * 1024 * 1024, ge=1024)
    AUDIT_LOG_BACKUP_COUNT: int = Field(default=10, ge=1, le=100)
    CHAT_REQUEST_TIMEOUT_SECONDS: int = Field(default=55, ge=5, le=300)
    RBAC_ENABLED: bool = True
    RBAC_ALLOWED_ROLE_IDS: str = ""
    JWT_AUTH_ENABLED: bool = True
    JWT_SECRET_KEY: str = ""
    JWT_EXPIRE_MINUTES: int = Field(default=480, ge=5, le=1440)

    @property
    def rbac_allowed_role_ids_set(self) -> frozenset[int]:
        """Parse comma-separated RBAC_ALLOWED_ROLE_IDS; blank fails closed to Super Admin."""
        return parse_rbac_allowed_role_ids(self.RBAC_ALLOWED_ROLE_IDS)

    @property
    def allowed_origins_list(self) -> list[str]:
        """Parse comma-separated CORS allowed origins."""
        return [
            origin.strip()
            for origin in self.ALLOWED_ORIGINS.split(",")
            if origin.strip()
        ]

    @property
    def trusted_proxies_set(self) -> set[str]:
        """Parse comma-separated trusted reverse proxy IPs or CIDR ranges."""
        return {
            proxy.strip()
            for proxy in self.TRUSTED_PROXIES.split(",")
            if proxy.strip()
        }

    @property
    def query_timeout_ms(self) -> int:
        """Return MySQL MAX_EXECUTION_TIME in milliseconds."""
        return int(self.QUERY_TIMEOUT_SECONDS * 1000)


def parse_rbac_allowed_role_ids(raw: str) -> frozenset[int]:
    """Parse RBAC_ALLOWED_ROLE_IDS strictly; blank fails closed to Super Admin only."""
    cleaned = (raw or "").strip()
    if not cleaned:
        return frozenset({DEFAULT_SUPER_ADMIN_ROLE_ID})

    role_ids: set[int] = set()
    for raw_item in cleaned.split(","):
        token = raw_item.strip()
        if not token:
            raise ValueError(
                "RBAC_ALLOWED_ROLE_IDS contains an empty comma-separated entry."
            )
        try:
            parsed = int(token)
        except ValueError as exc:
            raise ValueError(
                f"RBAC_ALLOWED_ROLE_IDS contains invalid non-numeric role ID token: {token!r}"
            ) from exc
        if parsed <= 0:
            raise ValueError(
                f"RBAC_ALLOWED_ROLE_IDS must contain only positive integer role IDs; got {parsed}."
            )
        role_ids.add(parsed)
    return frozenset(role_ids)


def parse_and_validate_allowed_origins(raw: str) -> list[str]:
    """Validate CORS origins: allow exact '*' or https:// origins (http:// only for localhost/127.0.0.1)."""
    stripped = (raw or "").strip()
    if stripped == "*":
        return ["*"]
    if not stripped:
        raise ValueError(
            "ALLOWED_ORIGINS cannot be blank; set '*' or explicit https:// origins."
        )

    origins: list[str] = []
    for raw_item in stripped.split(","):
        origin = raw_item.strip()
        if not origin:
            raise ValueError(
                "ALLOWED_ORIGINS contains a blank comma-separated entry."
            )
        if "*" in origin:
            raise ValueError(
                f"Wildcard '*' is allowed only as standalone ALLOWED_ORIGINS=* (not in {origin!r})."
            )
        parsed = urlparse(origin)
        scheme = (parsed.scheme or "").lower()
        hostname = (parsed.hostname or "").lower()
        if not parsed.netloc or not hostname:
            raise ValueError(f"Invalid origin in ALLOWED_ORIGINS: {origin!r}")
        if parsed.username or parsed.password or parsed.path or parsed.query or parsed.fragment:
            raise ValueError(
                f"Origin in ALLOWED_ORIGINS must be scheme + host[:port] only: {origin!r}"
            )
        if scheme == "https":
            origins.append(origin)
        elif scheme == "http":
            if hostname not in {"localhost", "127.0.0.1"}:
                raise ValueError(
                    f"Plain HTTP origin {origin!r} is forbidden in ALLOWED_ORIGINS; "
                    "use https:// (http:// is allowed only for localhost or 127.0.0.1)."
                )
            origins.append(origin)
        else:
            raise ValueError(
                f"Unsupported scheme {scheme!r} in ALLOWED_ORIGINS: {origin!r}"
            )
    return origins


def validate_db_ssl_ca(db_ssl_required: bool, db_ssl_ca: str) -> Path | None:
    """Validate DB_SSL_CA points to an existing, readable, non-empty file when TLS is required."""
    if not db_ssl_required:
        return None
    ca_raw = (db_ssl_ca or "").strip()
    if not ca_raw:
        raise ValueError(
            "DB_SSL_CA must be configured with a readable CA certificate path when DB_SSL_REQUIRED=True."
        )
    ca_path = Path(ca_raw)
    if not ca_path.is_file():
        raise ValueError(
            f"DB_SSL_CA path does not exist or is not a file: {ca_path}"
        )
    try:
        with ca_path.open("rb") as fh:
            first_byte = fh.read(1)
    except OSError as exc:
        raise ValueError(f"DB_SSL_CA file is not readable: {ca_path}") from exc
    if not first_byte:
        raise ValueError(f"DB_SSL_CA file is empty: {ca_path}")
    return ca_path


def validate_startup_config(settings: Settings) -> None:
    """Fail closed at startup on insecure CORS, RBAC allowlist, partial auth DB, or MySQL TLS config."""
    parse_and_validate_allowed_origins(settings.ALLOWED_ORIGINS)
    parse_rbac_allowed_role_ids(settings.RBAC_ALLOWED_ROLE_IDS)
    validate_db_ssl_ca(settings.DB_SSL_REQUIRED, settings.DB_SSL_CA)

    auth_user = (settings.AUTH_DB_USER or "").strip()
    auth_password = (settings.AUTH_DB_PASSWORD or "").strip()
    if bool(auth_user) != bool(auth_password):
        raise ValueError(
            "Both AUTH_DB_USER and AUTH_DB_PASSWORD must be configured together "
            "(partial auth DB configuration is not permitted)."
        )
    if settings.JWT_AUTH_ENABLED and not auth_user and not auth_password:
        logger.warning(
            "AUTH_DB_USER is not set; login verification is falling back to DB_USER. "
            "Provision a dedicated least-privilege auth DB user when ready."
        )


@lru_cache(maxsize=1)
def get_settings() -> Settings:
    """Return cached settings instance."""
    return Settings()
