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
from app.auth import (
    JWTAuthConfigError,
    JWTVerificationError,
    create_access_token,
    extract_bearer_token,
    validate_jwt_secret,
    validate_jwt_startup_config,
    verify_access_token,
)
from app.config import get_settings, validate_startup_config
from app.db import (
    RBACAccessError,
    UserAccessContext,
    authenticate_employee,
    build_super_admin_context,
    check_db_health,
    check_global_sql_mode,
    dispose_engine,
    resolve_user_access,
    verify_super_admin,
)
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


class AccessResponse(BaseModel):
    """Resolved AI Assistant permissions and scope metadata for the given employee."""

    allowed: bool
    roleId: int | None = None
    roleName: str | None = None
    unitId: int | None = None
    scope: Literal["all", "unit"] | None = None
    modules: list[str] = Field(default_factory=list)
    reason: str | None = None


class TokenRequest(BaseModel):
    """Credential payload exchanged for an HS256 AI access token."""

    userName: str = Field(..., min_length=1, max_length=255)
    password: str = Field(..., min_length=1, max_length=255)


class TokenResponse(BaseModel):
    """Signed JWT token response payload."""

    accessToken: str
    tokenType: Literal["bearer"] = "bearer"
    expiresIn: int


@asynccontextmanager
async def lifespan(_app: FastAPI):
    """Validate security, JWT, and schema settings on startup, then dispose DB pools on shutdown."""
    validate_jwt_startup_config(settings)
    validate_startup_config(settings)
    _assert_safe_cors_middleware(_app)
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


def _assert_safe_cors_middleware(fastapi_app: FastAPI) -> None:
    """Guard against enabling allow_credentials=True when wildcard '*' is in allow_origins."""
    for mw in fastapi_app.user_middleware:
        if mw.cls is CORSMiddleware:
            origins = mw.kwargs.get("allow_origins") or ()
            creds = bool(mw.kwargs.get("allow_credentials", False))
            if creds and any("*" in str(origin) for origin in origins):
                raise ValueError(
                    "CORS misconfiguration: allow_credentials must be False when allow_origins contains '*'."
                )


def configure_cors_middleware(
    fastapi_app: FastAPI,
    allow_origins: list[str],
    *,
    allow_credentials: bool = False,
) -> None:
    """Attach CORSMiddleware with explicit wildcard+credentials safety enforcement."""
    # Safety invariant: wildcard '*' origins are safe only with allow_credentials=False (Bearer JWT header auth).
    if allow_credentials and any("*" in str(origin) for origin in allow_origins):
        raise ValueError(
            "CORS misconfiguration: allow_credentials must be False when allow_origins contains '*'."
        )
    fastapi_app.add_middleware(
        CORSMiddleware,
        allow_origins=allow_origins,
        allow_credentials=allow_credentials,
        allow_methods=["GET", "POST", "OPTIONS"],
        allow_headers=[
            "Authorization",
            "Content-Type",
            "Accept",
            "Origin",
            "X-Requested-With",
            "X-Skip-Loader",
        ],
    )


app = FastAPI(
    title="BIACONE Read-Only AI Admin Assistant",
    version="1.0.0",
    lifespan=lifespan,
)

configure_cors_middleware(
    app,
    settings.allowed_origins_list,
    allow_credentials=False,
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


def _allowed_schema_tables_for_request() -> frozenset[str] | None:
    try:
        catalog = schema_catalog_service.get_catalog(settings=settings)
        if catalog.tables:
            return frozenset(catalog.tables.keys())
    except Exception as exc:
        logger.warning("Falling back to default allowed schema list during access resolution: %s", exc)
    return None


def _resolve_request_identity(
    request: Request,
    fallback_employee_id: int | None,
) -> tuple[int | None, str]:
    """Resolve authenticated employee ID cleanly from Bearer JWT or fallback parameter."""
    raw_auth = request.headers.get("authorization")
    bearer_token = extract_bearer_token(raw_auth)

    if settings.JWT_AUTH_ENABLED:
        if bearer_token is None:
            raise JWTVerificationError("missing_token", "Authentication token is required.")
        emp_id = verify_access_token(bearer_token, settings)
        return emp_id, "verified_jwt"

    if raw_auth is not None and len((settings.JWT_SECRET_KEY or "").strip()) >= 32:
        if bearer_token is None:
            raise JWTVerificationError("malformed_token", "Invalid Authorization header.")
        emp_id = verify_access_token(bearer_token, settings)
        return emp_id, "verified_jwt"

    return fallback_employee_id, "unverified_body_id"


@router.post("/auth/token", response_model=TokenResponse)
def issue_auth_token(payload: TokenRequest, request: Request) -> TokenResponse:
    """Validate BIACONE credentials read-only and issue an HS256 signed JWT."""
    request_id = str(uuid4())
    start_mono = time.monotonic()
    client_ip = resolve_client_ip(request, settings.trusted_proxies_set)

    def _elapsed_ms() -> int:
        return int((time.monotonic() - start_mono) * 1000)

    allowed, retry_after = rate_limiter.check_and_record_auth(
        client_ip=client_ip,
        username=payload.userName,
        ip_limit=settings.RATE_LIMIT_IP_PER_MINUTE,
        username_limit=settings.AUTH_RATE_LIMIT_USER_PER_MINUTE,
    )
    if not allowed:
        audit_logger.log_event(
            request_id=request_id,
            claimed_employee_id=None,
            auth_mode="password_login",
            client_ip=client_ip,
            question="auth:token",
            generated_sql=None,
            row_count=0,
            status="rate_limited",
            error_code="rate_limited",
            latency_ms=_elapsed_ms(),
        )
        raise HTTPException(
            status_code=status.HTTP_429_TOO_MANY_REQUESTS,
            detail="Rate limit exceeded. Please wait before trying again.",
            headers={"Retry-After": str(retry_after)},
        )

    try:
        validate_jwt_secret(settings)
    except JWTAuthConfigError:
        raise HTTPException(
            status_code=status.HTTP_503_SERVICE_UNAVAILABLE,
            detail="JWT authentication signing is not configured.",
        )

    try:
        emp_id = authenticate_employee(payload.userName, payload.password, settings=settings)
    except Exception:
        raise HTTPException(
            status_code=status.HTTP_503_SERVICE_UNAVAILABLE,
            detail="Unable to verify credentials right now.",
        )

    if emp_id is None:
        audit_logger.log_event(
            request_id=request_id,
            claimed_employee_id=None,
            auth_mode="password_login",
            client_ip=client_ip,
            question="auth:token",
            generated_sql=None,
            row_count=0,
            status="blocked",
            error_code="invalid_credentials",
            latency_ms=_elapsed_ms(),
            rbac_blocked=True,
        )
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Invalid credentials",
        )

    token, expires_in = create_access_token(emp_id, settings)
    audit_logger.log_event(
        request_id=request_id,
        claimed_employee_id=emp_id,
        auth_mode="password_login",
        client_ip=client_ip,
        question="auth:token",
        generated_sql=None,
        row_count=0,
        status="ok",
        error_code=None,
        latency_ms=_elapsed_ms(),
    )
    return TokenResponse(
        accessToken=token,
        tokenType="bearer",
        expiresIn=expires_in,
    )


@router.get("/access", response_model=AccessResponse)
def get_access(request: Request, employeeId: int | None = None) -> AccessResponse:
    """Resolve active BIACONE employee AI permissions and scope dynamically from MySQL."""
    try:
        resolved_employee_id, _auth_mode = _resolve_request_identity(request, employeeId)
    except JWTVerificationError as exc:
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail=exc.message,
            headers={"WWW-Authenticate": "Bearer"},
        )
    except JWTAuthConfigError:
        raise HTTPException(
            status_code=status.HTTP_503_SERVICE_UNAVAILABLE,
            detail="JWT authentication is misconfigured.",
        )

    if resolved_employee_id is None or resolved_employee_id <= 0:
        return AccessResponse(
            allowed=False,
            modules=[],
            reason="missing_employee_id",
        )

    allowed_schema_tables = _allowed_schema_tables_for_request()
    try:
        ctx = resolve_user_access(
            resolved_employee_id,
            settings=settings,
            allowed_schema_tables=allowed_schema_tables,
        )
        return AccessResponse(
            allowed=True,
            roleId=ctx.role_id,
            roleName=ctx.role_name,
            unitId=ctx.unit_id,
            scope="all" if ctx.scope == "all" else "unit",
            modules=list(ctx.modules),
            reason=None,
        )
    except RBACAccessError as exc:
        return AccessResponse(
            allowed=False,
            roleId=exc.role_id,
            roleName=exc.role_name,
            unitId=exc.unit_id,
            scope=None,
            modules=[],
            reason=exc.reason,
        )
    except Exception as exc:
        logger.warning("Access verification failed for employeeId=%s: %s", resolved_employee_id, exc)
        raise HTTPException(
            status_code=status.HTTP_503_SERVICE_UNAVAILABLE,
            detail="Unable to verify AI Assistant permissions right now.",
        )


@router.post("/chat", response_model=ChatResponse)
def chat_endpoint(payload: ChatRequest, request: Request) -> ChatResponse:
    """Rate-limit, verify JWT/RBAC authorization, enforce deadline, audit, and answer."""
    request_id = str(uuid4())
    start_mono = time.monotonic()
    client_ip = resolve_client_ip(request, settings.trusted_proxies_set)

    def _elapsed_ms() -> int:
        return int((time.monotonic() - start_mono) * 1000)

    try:
        resolved_employee_id, auth_mode = _resolve_request_identity(request, payload.employeeId)
    except JWTVerificationError as jwt_exc:
        allowed_unauth, retry_after_unauth = rate_limiter.check_and_record(
            client_ip=client_ip,
            claimed_employee_id=None,
            ip_limit=settings.RATE_LIMIT_IP_PER_MINUTE,
            user_limit=settings.RATE_LIMIT_USER_PER_MINUTE,
        )
        if not allowed_unauth:
            audit_logger.log_event(
                request_id=request_id,
                claimed_employee_id=None,
                auth_mode="jwt_invalid",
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
                headers={"Retry-After": str(retry_after_unauth)},
            )
        audit_logger.log_event(
            request_id=request_id,
            claimed_employee_id=None,
            auth_mode="jwt_invalid",
            client_ip=client_ip,
            question=payload.question,
            generated_sql=None,
            row_count=0,
            status="blocked",
            error_code=jwt_exc.reason,
            latency_ms=_elapsed_ms(),
            rbac_blocked=True,
        )
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail=jwt_exc.message,
            headers={"WWW-Authenticate": "Bearer"},
        )
    except JWTAuthConfigError:
        raise HTTPException(
            status_code=status.HTTP_503_SERVICE_UNAVAILABLE,
            detail="JWT authentication is misconfigured.",
        )

    allowed, retry_after = rate_limiter.check_and_record(
        client_ip=client_ip,
        claimed_employee_id=resolved_employee_id,
        ip_limit=settings.RATE_LIMIT_IP_PER_MINUTE,
        user_limit=settings.RATE_LIMIT_USER_PER_MINUTE,
    )
    if not allowed:
        audit_logger.log_event(
            request_id=request_id,
            claimed_employee_id=resolved_employee_id,
            auth_mode=auth_mode,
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

    if resolved_employee_id is None:
        audit_logger.log_event(
            request_id=request_id,
            claimed_employee_id=None,
            auth_mode=auth_mode,
            client_ip=client_ip,
            question=payload.question,
            generated_sql=None,
            row_count=0,
            status="blocked",
            error_code="missing_employee_id",
            latency_ms=_elapsed_ms(),
            rbac_blocked=True,
        )
        raise HTTPException(
            status_code=status.HTTP_403_FORBIDDEN,
            detail="Access denied: employeeId is required and must belong to an authorized account.",
        )

    allowed_schema_tables = _allowed_schema_tables_for_request()
    user_access: UserAccessContext
    if not settings.RBAC_ENABLED:
        admin_user = verify_super_admin(resolved_employee_id, settings=settings)
        if admin_user is None:
            audit_logger.log_event(
                request_id=request_id,
                claimed_employee_id=resolved_employee_id,
                auth_mode=auth_mode,
                client_ip=client_ip,
                question=payload.question,
                generated_sql=None,
                row_count=0,
                status="blocked",
                error_code="forbidden_non_super_admin",
                latency_ms=_elapsed_ms(),
                rbac_blocked=True,
            )
            raise HTTPException(
                status_code=status.HTTP_403_FORBIDDEN,
                detail="Access denied: only active Super Admins (role_id = 174) are authorized.",
            )
        user_access = build_super_admin_context(
            admin_user,
            allowed_schema_tables=allowed_schema_tables,
        )
    else:
        try:
            user_access = resolve_user_access(
                resolved_employee_id,
                settings=settings,
                allowed_schema_tables=allowed_schema_tables,
            )
        except RBACAccessError as access_exc:
            audit_logger.log_event(
                request_id=request_id,
                claimed_employee_id=resolved_employee_id,
                auth_mode=auth_mode,
                client_ip=client_ip,
                question=payload.question,
                generated_sql=None,
                row_count=0,
                status="blocked",
                error_code=access_exc.reason,
                latency_ms=_elapsed_ms(),
                role_id=access_exc.role_id,
                unit_id=access_exc.unit_id,
                scope=None,
                rbac_blocked=True,
            )
            raise HTTPException(
                status_code=access_exc.status_code,
                detail=access_exc.message,
            )

    question = payload.question.strip()
    if not question:
        audit_logger.log_event(
            request_id=request_id,
            claimed_employee_id=resolved_employee_id,
            auth_mode=auth_mode,
            client_ip=client_ip,
            question=payload.question,
            generated_sql=None,
            row_count=0,
            status="error",
            error_code="empty_question",
            latency_ms=_elapsed_ms(),
            role_id=user_access.role_id,
            unit_id=user_access.unit_id,
            scope=user_access.scope,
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
            user_access=user_access,
        )
    except RequestDeadlineExceeded:
        audit_logger.log_event(
            request_id=request_id,
            claimed_employee_id=resolved_employee_id,
            auth_mode=auth_mode,
            client_ip=client_ip,
            question=question,
            generated_sql=None,
            row_count=0,
            status="timeout",
            error_code="request_timeout",
            latency_ms=_elapsed_ms(),
            role_id=user_access.role_id,
            unit_id=user_access.unit_id,
            scope=user_access.scope,
        )
        raise HTTPException(
            status_code=status.HTTP_504_GATEWAY_TIMEOUT,
            detail="Request timed out while processing your question. Please narrow your scope and try again.",
        )
    except AIServiceConfigError:
        audit_logger.log_event(
            request_id=request_id,
            claimed_employee_id=resolved_employee_id,
            auth_mode=auth_mode,
            client_ip=client_ip,
            question=question,
            generated_sql=None,
            row_count=0,
            status="error",
            error_code="ai_config_error",
            latency_ms=_elapsed_ms(),
            role_id=user_access.role_id,
            unit_id=user_access.unit_id,
            scope=user_access.scope,
        )
        raise HTTPException(
            status_code=status.HTTP_503_SERVICE_UNAVAILABLE,
            detail="AI service is not configured yet (missing GEMINI_API_KEY).",
        )

    is_rbac_block = (
        result.outcome_status == "blocked"
        and result.error_code
        in {
            "rbac_table_forbidden",
            "unit_scope_violation",
            "unit_scope_required",
            "unit_scope_unsupported",
            "missing_unit_id",
        }
    )
    audit_logger.log_event(
        request_id=request_id,
        claimed_employee_id=resolved_employee_id,
        auth_mode=auth_mode,
        client_ip=client_ip,
        question=question,
        generated_sql=result.sql,
        row_count=result.row_count,
        status=result.outcome_status,
        error_code=result.error_code,
        latency_ms=_elapsed_ms(),
        role_id=user_access.role_id,
        unit_id=user_access.unit_id,
        scope=user_access.scope,
        rbac_blocked=is_rbac_block,
    )

    exposed_sql = result.sql if settings.EXPOSE_SQL_IN_RESPONSE else None
    return ChatResponse(
        answer=result.answer,
        sql=exposed_sql,
        rowCount=result.row_count,
        executionMs=result.execution_ms,
    )


app.include_router(router)
