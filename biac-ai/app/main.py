"""FastAPI entrypoint for the BIACONE Read-Only AI Admin Assistant microservice."""

from __future__ import annotations

import logging
import time
from contextlib import asynccontextmanager
from typing import Literal
from uuid import uuid4

from fastapi import APIRouter, FastAPI, HTTPException, Request, status
from fastapi.exception_handlers import request_validation_exception_handler
from fastapi.exceptions import RequestValidationError
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import JSONResponse
from pydantic import BaseModel, Field, field_validator

from app.ai_service import AIServiceConfigError, RequestDeadlineExceeded, ai_service
from app.audit import audit_logger
from app.config import get_settings
from app.db import check_db_health, check_global_sql_mode, dispose_engine, verify_super_admin
from app.rate_limit import rate_limiter, resolve_client_ip
from app.schema_catalog import schema_catalog_service

settings = get_settings()
audit_logger.configure(
    log_path=settings.AUDIT_LOG_PATH,
    max_bytes=settings.AUDIT_LOG_MAX_BYTES,
    backup_count=settings.AUDIT_LOG_BACKUP_COUNT,
)

logging.basicConfig(
    level=getattr(logging, settings.LOG_LEVEL.upper(), logging.INFO),
    format="%(asctime)s %(levelname)s [%(name)s] %(message)s",
)
logger = logging.getLogger(__name__)


class ChatHistoryItem(BaseModel):
    """Single message turn from recent conversation context."""

    role: Literal["user", "assistant"]
    content: str = Field(..., min_length=1, max_length=4000)

    @field_validator("content", mode="before")
    @classmethod
    def _strip_content(cls, value: object) -> object:
        if isinstance(value, str):
            return value.strip()
        return value


class ChatRequest(BaseModel):
    """Request payload for `/biac-ai/chat`.

    `employeeId` is optional in schema validation so missing values return HTTP 403
    instead of FastAPI's default 422.
    """

    employeeId: int | None = None
    question: str = Field(..., min_length=1, max_length=1000)
    history: list[ChatHistoryItem] = Field(default_factory=list, max_length=20)

    @field_validator("history", mode="before")
    @classmethod
    def _ignore_blank_history_items(cls, raw_history: object) -> object:
        """Drop empty or whitespace-only history entries before item validation."""
        if not isinstance(raw_history, list):
            return raw_history
        cleaned: list[object] = []
        for item in raw_history:
            if isinstance(item, dict):
                content = item.get("content")
                if not isinstance(content, str) or not content.strip():
                    continue
                cleaned.append({**item, "content": content.strip()})
            elif isinstance(item, ChatHistoryItem):
                if item.content and item.content.strip():
                    cleaned.append(item)
            else:
                cleaned.append(item)
        return cleaned


class ChatResponse(BaseModel):
    """Structured response payload returned to Super Admins."""

    answer: str
    sql: str | None = None
    rowCount: int = 0
    executionMs: int = 0


class HealthResponse(BaseModel):
    """Minimal public health check response verifying DB availability."""

    status: str


@asynccontextmanager
async def lifespan(_app: FastAPI):
    """Load static schema allowlist (enforcing review gate) and dispose DB pool on shutdown."""
    try:
        catalog = schema_catalog_service.get_catalog(force_refresh=True, settings=settings)
        logger.info(
            "Startup catalog ready (%s): cached %d sanitized tables.",
            catalog.status,
            catalog.table_count,
        )
    except RuntimeError:
        raise
    except Exception as exc:
        logger.warning("Startup schema load encountered an error: %s", exc)

    try:
        if check_db_health(settings):
            check_global_sql_mode(settings)
            logger.info("Startup complete: MySQL connection healthy.")
        else:
            logger.warning("Startup health check returned False for MySQL database.")
    except Exception as exc:
        logger.warning("Startup DB health probe deferred due to error: %s", exc)
    yield
    audit_logger.close()
    dispose_engine()
    logger.info("Shutdown complete: SQLAlchemy engine disposed.")


app = FastAPI(
    title="BIACONE Read-Only AI Admin Assistant",
    version="1.0.0",
    lifespan=lifespan,
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=settings.allowed_origins_list,
    allow_credentials=True,
    allow_methods=["GET", "POST", "OPTIONS"],
    allow_headers=["*"],
)


@app.exception_handler(RequestValidationError)
async def validation_exception_handler(
    request: Request, exc: RequestValidationError
) -> JSONResponse:
    """Log failing validation field paths without exposing request content or PII."""
    error_summary = [
        {
            "loc": ".".join(str(part) for part in err.get("loc", ())),
            "type": err.get("type", "validation_error"),
            "msg": err.get("msg", "Invalid field"),
        }
        for err in exc.errors()
    ]
    logger.warning(
        "Request validation error on %s %s: %s",
        request.method,
        request.url.path,
        error_summary,
    )
    return await request_validation_exception_handler(request, exc)


@app.exception_handler(Exception)
async def global_exception_handler(_request: Request, exc: Exception) -> JSONResponse:
    """Catch unhandled errors without exposing raw stack traces or secrets."""
    logger.exception("Unhandled error in biac-ai: %s", exc)
    return JSONResponse(
        status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
        content={"detail": "An unexpected internal error occurred."},
    )


router = APIRouter(prefix="/biac-ai", tags=["BIACONE AI"])


@router.get("/health", response_model=HealthResponse)
def health_check() -> HealthResponse:
    """Verify FastAPI and live MySQL connectivity without leaking internal metadata."""
    try:
        db_ok = check_db_health(settings)
        if not db_ok:
            raise HTTPException(
                status_code=status.HTTP_503_SERVICE_UNAVAILABLE,
                detail="Database health probe failed.",
            )
        return HealthResponse(status="ok")
    except HTTPException:
        raise
    except Exception as exc:
        logger.warning("Health check failed: %s", exc)
        raise HTTPException(
            status_code=status.HTTP_503_SERVICE_UNAVAILABLE,
            detail="MySQL database is unreachable.",
        )


@router.post("/chat", response_model=ChatResponse)
def chat_endpoint(payload: ChatRequest, request: Request) -> ChatResponse:
    """Rate-limit, authorize Super Admin, enforce deadline, audit, and answer."""
    request_id = str(uuid4())
    start_mono = time.monotonic()
    client_ip = resolve_client_ip(request, settings.trusted_proxies_set)

    def _elapsed_ms() -> int:
        return int((time.monotonic() - start_mono) * 1000)

    allowed, retry_after = rate_limiter.check_and_record(
        client_ip=client_ip,
        claimed_employee_id=payload.employeeId,
        ip_limit=settings.RATE_LIMIT_IP_PER_MINUTE,
        user_limit=settings.RATE_LIMIT_USER_PER_MINUTE,
    )
    if not allowed:
        audit_logger.log_event(
            request_id=request_id,
            claimed_employee_id=payload.employeeId,
            auth_mode="unverified_body_id",
            client_ip=client_ip,
            question=payload.question,
            generated_sql=None,
            row_count=0,
            status="rate_limited",
            error_code="rate_limited",
            latency_ms=_elapsed_ms(),
        )
        raise HTTPException(
            status_code=status.HTTP_429_TOO_MANY_REQUESTS,
            detail="Rate limit exceeded. Please wait before sending another request.",
            headers={"Retry-After": str(retry_after)},
        )

    if payload.employeeId is None:
        audit_logger.log_event(
            request_id=request_id,
            claimed_employee_id=None,
            auth_mode="unverified_body_id",
            client_ip=client_ip,
            question=payload.question,
            generated_sql=None,
            row_count=0,
            status="blocked",
            error_code="missing_employee_id",
            latency_ms=_elapsed_ms(),
        )
        raise HTTPException(
            status_code=status.HTTP_403_FORBIDDEN,
            detail="Access denied: employeeId is required and must belong to an active Super Admin.",
        )

    admin_user = verify_super_admin(payload.employeeId, settings=settings)
    if admin_user is None:
        audit_logger.log_event(
            request_id=request_id,
            claimed_employee_id=payload.employeeId,
            auth_mode="unverified_body_id",
            client_ip=client_ip,
            question=payload.question,
            generated_sql=None,
            row_count=0,
            status="blocked",
            error_code="forbidden_non_super_admin",
            latency_ms=_elapsed_ms(),
        )
        raise HTTPException(
            status_code=status.HTTP_403_FORBIDDEN,
            detail="Access denied: only active Super Admins (role_id = 174) are authorized.",
        )

    question = payload.question.strip()
    if not question:
        audit_logger.log_event(
            request_id=request_id,
            claimed_employee_id=payload.employeeId,
            auth_mode="unverified_body_id",
            client_ip=client_ip,
            question=payload.question,
            generated_sql=None,
            row_count=0,
            status="error",
            error_code="empty_question",
            latency_ms=_elapsed_ms(),
        )
        raise HTTPException(
            status_code=status.HTTP_422_UNPROCESSABLE_ENTITY,
            detail="Question must not be empty.",
        )

    history_dicts = [{"role": h.role, "content": h.content} for h in payload.history]
    deadline = start_mono + float(settings.CHAT_REQUEST_TIMEOUT_SECONDS)

    try:
        result = ai_service.answer_question(
            question=question,
            history=history_dicts,
            settings=settings,
            deadline=deadline,
        )
    except RequestDeadlineExceeded:
        audit_logger.log_event(
            request_id=request_id,
            claimed_employee_id=payload.employeeId,
            auth_mode="unverified_body_id",
            client_ip=client_ip,
            question=question,
            generated_sql=None,
            row_count=0,
            status="timeout",
            error_code="request_timeout",
            latency_ms=_elapsed_ms(),
        )
        raise HTTPException(
            status_code=status.HTTP_504_GATEWAY_TIMEOUT,
            detail="Request timed out while processing your question. Please narrow your scope and try again.",
        )
    except AIServiceConfigError:
        audit_logger.log_event(
            request_id=request_id,
            claimed_employee_id=payload.employeeId,
            auth_mode="unverified_body_id",
            client_ip=client_ip,
            question=question,
            generated_sql=None,
            row_count=0,
            status="error",
            error_code="ai_config_error",
            latency_ms=_elapsed_ms(),
        )
        raise HTTPException(
            status_code=status.HTTP_503_SERVICE_UNAVAILABLE,
            detail="AI service is not configured yet (missing GEMINI_API_KEY).",
        )

    audit_logger.log_event(
        request_id=request_id,
        claimed_employee_id=payload.employeeId,
        auth_mode="unverified_body_id",
        client_ip=client_ip,
        question=question,
        generated_sql=result.sql,
        row_count=result.row_count,
        status=result.outcome_status,
        error_code=result.error_code,
        latency_ms=_elapsed_ms(),
    )

    exposed_sql = result.sql if settings.EXPOSE_SQL_IN_RESPONSE else None
    return ChatResponse(
        answer=result.answer,
        sql=exposed_sql,
        rowCount=result.row_count,
        executionMs=result.execution_ms,
    )


app.include_router(router)
