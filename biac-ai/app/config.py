"""Typed application configuration loaded from `.env` and environment variables."""

from functools import lru_cache
from pathlib import Path

from dotenv import load_dotenv
from pydantic import Field
from pydantic_settings import BaseSettings, SettingsConfigDict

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
    AUTH_DB_USER: str = ""
    AUTH_DB_PASSWORD: str = ""

    GEMINI_API_KEY: str = ""
    GEMINI_MODEL: str = "gemini-2.5-flash"
    GEMINI_FALLBACK_MODEL: str = "gemini-3.5-flash"
    GEMINI_SYNTHESIS_MODEL: str = ""
    GEMINI_RETRY_BACKOFF_SECONDS: float = Field(default=1.5, ge=0.0, le=5.0)
    GEMINI_CALL_TIMEOUT_SECONDS: float = Field(default=20.0, ge=1.0, le=120.0)
    GEMINI_THINKING_LEVEL_SQL: str = "MINIMAL"
    GEMINI_THINKING_LEVEL_SYNTHESIS: str = "MINIMAL"
    GEMINI_MAX_OUTPUT_TOKENS_SQL: int = Field(default=2048, ge=128, le=8192)
    GEMINI_MAX_OUTPUT_TOKENS_SYNTHESIS: int = Field(default=1024, ge=100, le=8192)

    MAX_HISTORY_TURNS_FOR_LLM: int = Field(default=3, ge=0, le=10)
    MAX_SQL_ROWS_FOR_SYNTHESIS: int = Field(default=25, ge=1, le=100)
    ENABLE_SCHEMA_PRUNING: bool = True
    SCHEMA_PRUNING_THRESHOLD: int = Field(default=12, ge=1, le=100)
    ENABLE_GREETING_FAST_PATH: bool = True
    ENABLE_SIMPLE_RESULT_FAST_FORMAT: bool = True
    RESPONSE_CACHE_TTL_SECONDS: int = Field(default=90, ge=0, le=3600)
    RESPONSE_CACHE_MAX_ENTRIES: int = Field(default=256, ge=0, le=5000)

    ALLOWED_ORIGINS: str = "http://localhost:4200"
    QUERY_TIMEOUT_SECONDS: int = Field(default=10, ge=1, le=60)
    MAX_ROWS: int = Field(default=50, ge=1, le=100)
    MAX_LIMIT_CAP: int = Field(default=100, ge=1, le=500)
    SCHEMA_CACHE_TTL_SECONDS: int = Field(default=1800, ge=60)
    REQUIRE_REVIEWED_SCHEMA: bool = False

    EXPOSE_SQL_IN_RESPONSE: bool = False
    RATE_LIMIT_IP_PER_MINUTE: int = Field(default=30, ge=1, le=10000)
    RATE_LIMIT_USER_PER_MINUTE: int = Field(default=20, ge=1, le=10000)
    AUTH_RATE_LIMIT_USER_PER_MINUTE: int = Field(default=10, ge=1, le=10000)
    TRUSTED_PROXIES: str = "127.0.0.1,::1"
    AUDIT_LOG_PATH: str = "logs/audit.jsonl"
    AUDIT_LOG_MAX_BYTES: int = Field(default=5 * 1024 * 1024, ge=1024)
    AUDIT_LOG_BACKUP_COUNT: int = Field(default=10, ge=1, le=100)
    CHAT_REQUEST_TIMEOUT_SECONDS: int = Field(default=55, ge=5, le=300)
    RBAC_ENABLED: bool = False
    RBAC_ALLOWED_ROLE_IDS: str = ""
    JWT_AUTH_ENABLED: bool = False
    JWT_SECRET_KEY: str = ""
    JWT_EXPIRE_MINUTES: int = Field(default=480, ge=5, le=1440)

    @property
    def rbac_allowed_role_ids_set(self) -> frozenset[int]:
        """Parse comma-separated RBAC_ALLOWED_ROLE_IDS into positive role IDs."""
        role_ids: set[int] = set()
        for raw_item in self.RBAC_ALLOWED_ROLE_IDS.split(","):
            token = raw_item.strip()
            if not token:
                continue
            try:
                parsed = int(token)
            except ValueError:
                continue
            if parsed > 0:
                role_ids.add(parsed)
        return frozenset(role_ids)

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


@lru_cache(maxsize=1)
def get_settings() -> Settings:
    """Return cached settings instance."""
    return Settings()
