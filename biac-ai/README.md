# BIACONE Read-Only AI Admin Assistant (`biac-ai`)

Standalone FastAPI microservice enabling **Super Admins (`role_id = 174`)** to ask natural-language questions against the live BIACONE MySQL `biac` database using Google Gemini and strict read-only SQL enforcement.

## Folder Structure

```text
biac-ai/
├── app/
│   ├── __init__.py
│   ├── main.py             # FastAPI app, lifespan, CORS, endpoints (/biac-ai/health, /biac-ai/chat)
│   ├── config.py           # Pydantic settings loaded from .env
│   ├── db.py               # SQLAlchemy/PyMySQL pooling, Super Admin check, read-only executor
│   ├── schema_catalog.py   # Cached INFORMATION_SCHEMA loader + sensitive column stripping + hints
│   ├── sql_guard.py        # Multi-layer SQL AST/token read-only & denylist validator
│   ├── prompts.py          # Explicit system instructions for Text-to-SQL and Answer Synthesis
│   └── ai_service.py       # Two-step Gemini pipeline with 1 SQL repair pass
├── tests/
│   ├── __init__.py
│   ├── test_sql_guard.py   # Read-only, LIMIT, SELECT *, and sensitive column blocking tests
│   └── test_api.py         # FastAPI TestClient health, 403 auth, and live chat verification
├── .env.example
├── .gitignore
├── requirements.txt
└── README.md
```

## Setup (Windows PowerShell)

1. Navigate to the service directory:
   ```powershell
   cd c:\Users\naray\BIAC_Projects\biac-ai
   ```

2. Create and activate a virtual environment:
   ```powershell
   python -m venv venv
   .\venv\Scripts\Activate.ps1
   ```

3. Install dependencies:
   ```powershell
   pip install -r requirements.txt
   ```

4. Configure environment variables:
   ```powershell
   Copy-Item .env.example .env
   ```
   Edit `.env` and set `DB_PASSWORD` and `GEMINI_API_KEY`.

## Running the Service

Install exact pinned production dependencies from `requirements.lock`:

```powershell
pip install -r requirements.lock
```

Run Uvicorn with a **single worker** (`--workers 1` is required for in-memory rate limiting and rotating audit file logging):

```powershell
uvicorn app.main:app --host 127.0.0.1 --port 8001 --workers 1
```

- Health Check: `GET http://127.0.0.1:8001/biac-ai/health`
- Chat Endpoint: `POST http://127.0.0.1:8001/biac-ai/chat`

### Production Security & Network Exposure

- **Loopback Binding & Single Worker:** Always bind Uvicorn to loopback (`SERVER_HOST=127.0.0.1`, `SERVER_PORT=8001`, `APP_HOST=127.0.0.1`) with `--workers 1`. A single worker is required so the in-memory sliding-window rate limiter and rotating JSONL audit writer (`logs/audit.jsonl`) remain consistent across requests.
- **Reverse Proxy & Firewall Restriction:** Never expose `biac-ai` directly on a public interface or `0.0.0.0`. Place it behind your reverse proxy (Nginx / IIS) and host firewall so only authorized BIACONE portal traffic can reach `/biac-ai/*`, and set `TRUSTED_PROXIES` strictly to your proxy IP(s) so right-to-left `X-Forwarded-For` client IP resolution cannot be spoofed.
- **Seamless Portal Session & Audit Labeling:** The BIACONE widget operates inside the existing Super Admin portal session without a separate AI login screen. `/biac-ai/chat` validates `employeeId` as an active Super Admin (`role_id = 174`), enforces IP-first rate limiting, keeps `EXPOSE_SQL_IN_RESPONSE=false` by default, and logs every request with `claimed_employee_id` (`auth_mode: "unverified_body_id"`) and `client_ip` in `logs/audit.jsonl`. Keep the `/biac-ai/` port unreachable from untrusted networks.

### Example Request

```json
{
  "employeeId": 221,
  "question": "How many active units exist in BIACONE?",
  "history": []
}
```

## Running Tests

```powershell
pytest -v
```
