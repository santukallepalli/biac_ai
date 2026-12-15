# BIACONE (Integrated Management System) — Comprehensive Technical Handover Document

**Prepared For:** Gemini 3.1 Pro (Senior Software Architect & Coding Prompt Engineer)  
**Prepared By:** Gemini 3.8 Flash High (Senior Software Engineer & Project Knowledge Analyst)  
**Workspace Root:** `c:\Users\naray\BIAC_Projects\`  
**Evidence Policy:** Every architectural claim, symbol name, route, endpoint, table, and defect in this document was verified directly against source files on disk across the Angular frontend (`biacone`), Spring Boot backends (`biac-admin`, `biac-vms`, `biac-vehicle`), the newly built BIACONE AI Assistant (`biac-ai` backend + `src/app/ai-assistant/` Angular UI), and live MySQL `biac` (`INFORMATION_SCHEMA` / read-only queries). External .NET/APK/SMTP/SMS services remain flagged under **Missing Information / Assumptions**.

---

## 1. Project Overview

### 1.1 Identity & Purpose
* **System Name:** **BIACONE** — *Brandix India Apparel City (BIAC) Integrated Management System (IMS)* (also configured as `brandix` in Angular CLI and commented as *Adhistan Integrated Industrial Park (Formerly Brandix India Apparel City Pvt Ltd)* in `welcome.component.html`).
* **Vendor / Builder:** **Deo Apps** (`deoappscenter.com`).
* **Domain:** Enterprise industrial park physical security, visitor management, contractor/vendor onboarding, worker & vehicle pass issuance/barcode gate-tracking, fleet statutory document compliance, bus RAG (Red-Amber-Green) safety inspections, and shift-wise fleet transport monitoring across multiple industrial units inside the SEZ/industrial park.
* **Workspace Scope (`c:\Users\naray\BIAC_Projects\`):**
  1. `biacone_tot_March16_26 - driving liceence\biacone\` — **Angular 8 SPA frontend** (includes the Super-Admin-only floating AI Assistant widget in `src/app/ai-assistant/`, plus 20 historical `src*.zip` source backups totaling 2,541 MB / ~2.5 GB).
  2. `biac-admin\` — **Spring Boot 2.2.2.RELEASE WAR backend** (Auth, Organization/Unit hierarchy, Employees, Roles, Master Data `Config`/`ConfigType`, Dynamic Menus/Access Privileges, Password Emails).
  3. `biac-vms\` — **Spring Boot 2.2.2.RELEASE WAR backend** (Visitor Management System: pre-registration, multi-day/multi-unit/foreigner/interview/vehicle gate passes, approvals, SMS OTPs, greylist/blocking, check-in/out).
  4. `biac-vehicle\` — **Spring Boot 2.2.2.RELEASE WAR backend** (Vendor/Contractor Firm Registration, 3-stage Security/Safety/Admin-HOD Clearances, Driver/Supervisor/Worker & Vehicle Masters, Pass Generation & Barcode Gate Scanning, Vehicle Compliance Documents, RAG Inspections, Bus Route & Shift Status Reporting).
  5. `biac-ai\` (plus archive `biac-ai.zip`) — **Python FastAPI Read-Only AI Admin Assistant microservice** (two-step Google Gemini Text-to-SQL + Answer Synthesis pipeline scoped strictly to active Super Admins `role_id = 174`, enforcing AST-level SQL read-only/PII validation across 45 sanitized operational tables in MySQL `biac`).

> [!IMPORTANT]
> **No Version Control:** There are no `.git` repositories in any of the 4 workspace folders. Code snapshots were manually zipped (`src_IMS_*.zip` up to `src_IMS_Mar04_25.zip`) inside the frontend folder, and the parent folder name carries a manual feature note (`biacone_tot_March16_26 - driving liceence`).

### 1.2 Architecture Snapshot & Missing Components Outside Workspace
Three external capabilities are referenced by the Angular app or static pages, whose source code **does not exist** in `c:\Users\naray\BIAC_Projects\`:
1. **External .NET/IIS Analytics & Screener APIs:**
   * `http://biacdashboards.deoappscenter.com/api/DashBoard/...` (`environment.ts`, `dashboard.services.ts`)
   * `https://deoscreenerapi.deoappscenter.com/api/Screener/...` (hardcoded in `screener.services.ts`, bypassing `environment.ts`)
   * `https://biacfar.deoappscenter.com/` (`environment.prod.ts` — declared as `fleetReport`, unused in `src/app`)
2. **Android Mobile App APK:** Linked via Google Drive download URL in `app.component.html`, consuming `/api/admin/privileges/MobileMenu/{roleId}` (`is_Access = 2`) and `/GetVisitorDetailsApi` / `/GetVisitorDetailsByOtp/{otp}`.
3. **Database Schema & Hardware Feed Producers:** No SQL DDL dump, Flyway/Liquibase migrations, or hardware RFID/biometric sync daemon code exists here. Hardware reader events are read directly from `tbl_events`, `tbl_employees`, `tbl_department`, and `route_trans_tbl`.

---

## 2. Business Requirements

### 2.1 Multi-Unit Security & Gate Control Hierarchy
The industrial park operates as a parent organization with child **Units** (`organization_tbl`).
* **Main Gate Security:** Controls entry/exit into the industrial park perimeter (`VISITOR_GATE_TRANSACTION_TBL`, `PASS_TRANSACTION_TBL`).
* **Unit Security / Unit Approvers:** Controls approvals, check-in/check-out, and compliance at individual manufacturing/tenant units (`VISITOR_UNIT_TRANSACTION_TBL`, `UNIT_PASS_TRANSACTION_TBL`).
* **Park / Central Super-Unit Bypass:** Specific magic IDs are treated as park-wide/super-unit views in backend queries and components (`unitId == 7` across `PassGenerationServiceImpl` and `VehicleServiceImpl`, `UnitID == 41` in `VehicleServiceImpl`, and `RoleID == 174` in `ContractAgencyServiceImpl`).

### 2.2 Core Business Workflows
1. **Visitor Management (VMS):** Employees or reception register four primary visitor classes (Official, Foreigner with visa/passport/`cForm`, Interview with resume/document upload, One-Day Work) plus Vehicle Gate Pass (import/export), Other-Unit Gate Pass, and Multi-Unit Gate Pass. Supports unit approval/rejection, OTP SMS delivery, main-gate photo capture + check-in/out, unit-level check-in/out, multi-visitor (`additional_visitor_tbl`) individual tracking, and Blacklist/GreyList blocking/unblocking.
2. **Contractor / Vendor Onboarding & Multi-Stage Clearance:** Vendors (`contract_agency_tbl`) register firm details and projected headcount (`contract_agency_staff_tbl`), upload statutory security clearance documents (`security_clearance_tbl`), and undergo multi-stage review: **Security Clearance** -> **Safety Approval** -> **Admin-HOD Approval** -> **Firm Status (`Approve`/`Reject`)**.
3. **Contract Workforce & Vehicle Pass Lifecycle:** Approved contractors register Workers (`passFor=1`), Supervisors (`passFor=2`), Drivers (`passFor=3`), and Vehicles (`passFor=4`), submit pass requests (`pass_generation_tbl`), pass **Unit Security Approval** (`unitApproval`, `submission='Security Pending'`) and **Central Security Approval** (`approvedStatus='Approve'`), get a 6-digit client-generated `barCodeId`, print physical barcode badges, and scan badges at both Main Gate and Unit Security checkpoints.
4. **Fleet Statutory Compliance & Document Alerts:** Track bus/vehicle registrations and 5 statutory certificates (Insurance, Fitness, Permit, Pollution, Road Tax) with expiry tracking, file uploads, and vendor compliance percentages.
5. **Vehicle RAG Inspection & Rating:** Configure parent parameter groups (`vehicle_parameters_tbl`), inspection checklist parameters (`vehicle_inspection_parameter_tbl`), and effective-dated max mark templates (`vehicle_inspection_master_tbl`), then score vehicles half-yearly/periodically (`H1`/`H2`) into Red (`<=40%`), Amber (`40-80%`), and Green (`>80%`).
6. **Bus Transport Shift & Route Tracking:** Monitor shift arrival/departure counts, unit-wise percentages, missed/not-available vehicles, and spare vehicles using automated hardware reader events (`tbl_events`/`tbl_employees`) or manual route mode (`route_master_tbl`, `revised_routes_tbl`, `route_trans_tbl`), plus live TV/kiosk **Screener** & **Main-Scanner** dashboards.
7. **Super-Admin Read-Only AI Operations Assistant (`biac-ai` + `src/app/ai-assistant/`):** Allows active Super Admins (`role_id = 174`, `LOWER(active_status) = 'true'`) to ask natural-language operational questions across all 6 BIACONE modules (Units/Admin, Visitors/Gate Passes, Contractor Passes, Vendors/Clearances, Fleet Compliance/RAG, and Bus Routes/Shifts) with conversational multi-turn memory, strict server-side PII blocking, and zero database write capability.

---

## 3. Technology Stack

### 3.1 Frontend (`biacone/`)
Verified from `package.json`, `angular.json`, `tsconfig.json`, and `src/index.html`:
* **Framework:** Angular `~8.2.14` (`@angular/core`, `forms`, `router`, `common`, `http`, `platform-browser`), Angular CLI `~8.3.20`, TypeScript `~3.5.3` (target `es2015`), RxJS `~6.4.0`.
* **UI & Styling:**
  * Metronic Layout5 commercial admin template (`src/assets/global/`, `src/assets/layouts/layout5/`, `src/assets/pages/`, `src/assets/apps/`).
  * Bootstrap `^4.4.1` (npm) **AND** CDN Bootstrap `5.3.3` + `bootstrap-icons` loaded in `src/index.html` alongside Metronic's bundled FontAwesome and CDN FontAwesome `4.7.0`.
  * PrimeNG `^9.0.0-rc.2` + `primeicons` `^2.0.0` (`Toast`, `ConfirmDialog`, `MessageService`, `ConfirmationService`).
  * `ng-bootstrap` `^5.3.1` (`NgbModal`, `NgbTabset`, etc.).
* **Data Grids, Charts & Widgets:**
  * `angular-datatables` `^8.0.0`, `datatables.net` `^1.10.20`, `datatables.net-buttons` (`^1.6.2`, plus `jszip` `^3.5.0`, `pdfmake` configured in `angular.json`), `jquery` `^3.4.1`.
  * **CanvasJS** (`src/assets/canvasJs/canvasjs.min.js`) — used in dashboards (`VisitorDashboardComponent`, `UnitDashboardComponent`, `WelcomeComponent`) and fleet charts.
  * `ngx-barcode` `^0.3.0` — physical pass barcode rendering.
  * `ng-multiselect-dropdown` `^0.2.10`, `ng-select2-component` `^7.1.4`, `ngx-export-as` `^1.4.0`, `ngx-order-pipe` `^2.0.4`.
  * `bn-ng-idle` `^1.0.1` (300s idle logout timer), `ng4-loading-spinner` `^1.2.3` (HTTP loading overlay; bypassed for `/biac-ai/` calls via `SpinnerInterceptor`).
  * **AI Assistant UI (`src/app/ai-assistant/`):** Zero external dependencies; uses custom inline SVGs, scoped `.biac-ai-*` Brandix glassmorphic CSS3, custom circular brand assets (`src/assets/images/brandix-molecule-logo.png`, `src/assets/images/deo-apps-logo.png`), and a built-in XSS-safe Markdown formatter (HTML-escaped before formatting, zero `bypassSecurityTrustHtml`, TypeScript `~3.5.3` compatible).

### 3.2 Backends (`biac-admin`, `biac-vms`, `biac-vehicle`)
Verified from each service's `pom.xml` and `application.properties`:
* **Platform:** Spring Boot `2.2.2.RELEASE`, Java `1.8`, Maven Packaging: `war` (each main class extends `SpringBootServletInitializer` for external servlet container deployment such as Apache Tomcat).
* **Starters & Libraries:**
  * `spring-boot-starter-web`, `spring-boot-starter-data-jpa`, `spring-boot-starter-test` (runtime excludes `junit-vintage-engine`).
  * `mysql:mysql-connector-java` (`runtime`), Hibernate dialect `org.hibernate.dialect.MySQL5InnoDBDialect`, `spring.jpa.hibernate.ddl-auto=update`.
  * `biac-admin` adds: `commons-beanutils:1.9.4`, `spring-boot-starter-mail` (Gmail SMTP), `spring-boot-starter-validation`.
  * `biac-vms` adds: `org.apache.httpcomponents:httpclient:4.5` (**declared twice identically** in `pom.xml` lines 50–61).
  * `biac-vehicle` adds: `org.apache.httpcomponents:httpclient:4.5`.
* **Built Artifacts Present:** Compiled Eclipse/STS `.war` and `.war.original` binaries (~36–41 MB each) exist inside `target/` in all 3 backend directories. `biac-admin` also contains a stale Eclipse `bin/` folder.

### 3.3 AI Microservice (`biac-ai/`)
Verified from `biac-ai/requirements.txt`, `app/config.py`, and `.env`:
* **Runtime & Web Framework:** Python `>=3.10` (running inside `biac-ai/venv/`), `fastapi>=0.115.0,<1.0.0`, `uvicorn[standard]>=0.30.0,<1.0.0`, `pydantic>=2.7.0,<3.0.0`, `pydantic-settings>=2.2.0,<3.0.0`, `python-dotenv>=1.0.1,<2.0.0`.
* **AI Integration:** Official `google-genai>=1.0.0,<2.0.0` SDK. `.env` configures primary `GEMINI_MODEL=gemini-3.5-flash-lite` and fallback `GEMINI_FALLBACK_MODEL=gemini-2.5-flash` (code defaults in `config.py`/`.env.example`: `gemini-2.5-flash` / `gemini-3.5-flash`).
* **Database & SQL Safety:** `SQLAlchemy>=2.0.29,<3.0.0`, `PyMySQL>=1.1.1,<2.0.0`, `cryptography>=42.0.0`, `sqlparse>=0.5.0,<1.0.0`.
* **Timezone & Testing:** `tzdata>=2024.1` (IST `Asia/Kolkata`, with `UTC+05:30` fallback), `pytest>=8.0.0,<9.0.0`, `httpx>=0.27.0,<1.0.0`.

---

## 4. Architecture Overview

### 4.1 High-Level Component Topology
```mermaid
flowchart LR
    Browser["Angular 8 SPA (biacone)\nHashLocationStrategy /#/"]

    subgraph "Spring Boot WARs (Shared MySQL 'biac')"
        Admin["biac-admin\nContext: /biac-admin\nAuth, Org, Emp, Role, Menu, Config"]
        VMS["biac-vms\nContext: /biac-vms\nPort 8081 | Visitors, OTP, Gate/Unit Tx"]
        Vehicle["biac-vehicle\nContext: /biac-vehicle\nVendors, Passes, Fleet Docs, RAG, Routes"]
    end

    subgraph "Python Read-Only AI Service"
        AI["biac-ai (FastAPI :8000)\nContext: /biac-ai\nSuper Admin Check, SQL Guard, Gemini 2-Step"]
        Gemini["Google Gemini API\n(gemini-3.5-flash-lite / 2.5-flash fallback)"]
    end

    subgraph "External APIs (Source Not In Workspace)"
        DashAPI[".NET DashBoard API\nbiacdashboards.deoappscenter.com"]
        ScreenAPI[".NET Screener API\ndeoscreenerapi.deoappscenter.com"]
        SMS["SMS Gateways\nInstaAlerts, Fast2SMS, mGage"]
        SMTP["Gmail SMTP\nsmtp.gmail.com:587"]
    end

    DB[("MySQL Schema: biac\nPorts 3306 / 4100 (62 tables)")]
    HW["External Biometric/RFID Hardware\nwrites tbl_events, route_trans_tbl"]

    Browser -->|"REST/JSON & Multipart"| Admin
    Browser -->|"REST/JSON & Multipart"| VMS
    Browser -->|"REST/JSON & Multipart"| Vehicle
    Browser -->|"POST /biac-ai/chat\n(roleId=174 only)"| AI
    Browser -->|"GET Analytics"| DashAPI
    Browser -->|"GET/POST Screener"| ScreenAPI

    Admin --> DB
    VMS --> DB
    Vehicle --> DB
    AI -->|"Read-Only Session\n(45 sanitized tables)"| DB
    AI -->|"Step 1 SQL & Step 2 Synthesis"| Gemini
    HW --> DB
    DashAPI -. "Inferred same/synced DB" .-> DB
    ScreenAPI -. "Inferred same/synced DB" .-> DB

    Admin --> SMTP
    VMS --> SMS
    Vehicle --> SMS
```

### 4.2 Inter-Service Communication Pattern
* **Zero Direct Java-to-Java HTTP Calls:** None of `biac-admin`, `biac-vms`, or `biac-vehicle` use `RestTemplate`, `WebClient`, or internal HTTP calls to each other.
* **Shared-Database Integration:** All 3 WARs point to the single MySQL `biac` schema and read across module boundaries via raw native SQL queries:
  * `biac-admin` (`VisitorDetailsNewApi` + `EmployeeServiceImpl.getVisitorDetailsApiByOtp`) directly queries `visitor_tbl`, `visiting_details`, `visiting_schedule_tbl`, `organization_tbl`, `employee_tbl`.
  * `biac-vms` (`VisitorServiceImpl`, `VisitorRepository`) directly joins `organization_tbl` and `employee_tbl`.
  * `biac-vehicle` (`ContractAgencyServiceImpl`, `PassGenerationServiceImpl`, `RouteTransServiceImpl`, `VehicleServiceImpl`) directly joins `organization_tbl`, `tbl_employees`, `tbl_department`, and `tbl_events`.

### 4.3 Runtime Ports & Environment Mismatch
| Component | Port / Runtime | Context / Prefix | Configured Datasource URL | `environment.ts` (Dev) | `environment.prod.ts` (Prod) |
|---|---|---|---|---|---|
| `biac-admin` | Default (`8080`, `#8090` commented) | `/biac-admin` | `jdbc:mysql://localhost:4100/biac?erverTimezone=UTC` *(typo: `erverTimezone`)* | `https://biacone.com/biac-admin/` | `https://biacone.com/biac-admin/` |
| `biac-vms` | `8081` | `/biac-vms` | `jdbc:mysql://localhost:3306/biac?serverTimezone=UTC` | `https://biacone.com/biac-vms/` | `https://biacone.com/biac-vms/` |
| `biac-vehicle` | Default (`8080`, `#8082` commented) | `/biac-vehicle` | `jdbc:mysql://localhost:4100/biac?erverTimezone=UTC` *(typo: `erverTimezone`)* | `https://biacone.com/biac-vehicle/` | `https://biacone.com/biac-vehicle/` |
| `biac-ai` | `8000` (`APP_PORT=8000`, Uvicorn) | `/biac-ai` | `mysql+pymysql://root:...@localhost:3306/biac?charset=utf8mb4` | `http://localhost:8000/biac-ai/` | `https://biacone.com/biac-ai/` |

* Notice dev `environment.ts` points existing Java APIs to `https://biacone.com/...` unless commented localhost URLs are toggled, whereas `aiApiUrl` is already wired to `http://localhost:8000/biac-ai/` in dev and `https://biacone.com/biac-ai/` in prod. Also note `biac-admin` and `biac-vehicle` both default to Tomcat/embedded port `8080` if run standalone without an external Tomcat server hosting separate WAR contexts.

---

## 5. Folder Structure

```text
c:\Users\naray\BIAC_Projects\
├── biacone_tot_March16_26 - driving liceence\
│   └── biacone\                              # Angular 8 workspace (project name: "brandix")
│       ├── angular.json, package.json, tsconfig*.json, tslint.json, karma.conf.js
│       ├── report.20200409.184839.23720.0.001.json  # Legacy 2020 Node crash dump
│       ├── src.zip, src_*.zip (20 files)    # 2,541 MB (~2.5 GB) manual historical ZIP backups
│       ├── src\
│       │   ├── index.html, main.ts, styles.css
│       │   ├── environments\                 # environment.ts, environment.prod.ts (both include aiApiUrl)
│       │   ├── assets\                       # Metronic CSS/JS, CanvasJS, logos (brandix-molecule-logo.png, deo-apps-logo.png)
│       │   └── app\
│       │       ├── app.module.ts, app-routing.module.ts, app.component.*
│       │       ├── auth.service.ts, common.service.ts, privileges.service.ts
│       │       ├── visitor.service.ts, visitortransaction.service.ts
│       │       ├── ai-assistant\             # Super-Admin floating AI Copilot (component.{ts,html,css}, service.ts)
│       │       ├── auth\                     # Login, ResetPassword, AdminGuard (unused), broken auth.guard.spec.ts
│       │       ├── spinner\                  # HttpInterceptor (bypasses /biac-ai/) + Ng4LoadingSpinnerService wrapper
│       │       ├── welcome\                  # Post-login landing page (Adhistan/Brandix hero)
│       │       ├── admin\                    # Role, Privileges, Org/Units, Employees, MasterData, TransferAll (stub)
│       │       ├── dashboard\                # VisitorDashboard, UnitDashboard, Screener, MainScanner
│       │       ├── vms\                      # 4 visitor types, approvals, gatepass lists, greylist, multi/other/vehicle pass
│       │       ├── vendor\                   # FirmReg, SecurityClearance, 3 approvals, Driver/Supervisor/Worker/VehicleDetails
│       │       ├── pass\                     # PassGeneration, PassApproval, Print, MultiUnit, UnitSecurity, Barcode, Legacy Labour/Vehicle stubs
│       │       └── vehicle\                  # VehicleReg, Compliance Docs, RAG Masters/Inspection/Status, RouteMaster/Revised, Shift Reports, Gatepass
├── biac-ai\  (+ biac-ai.zip archive)         # Standalone Python FastAPI Read-Only AI Microservice
│   ├── .env, .env.example, requirements.txt, README.md
│   ├── venv\                                 # Local Python virtual environment
│   ├── app\
│   │   ├── main.py                           # FastAPI app, lifespan cache warm-up, CORS, /biac-ai/health & /biac-ai/chat
│   │   ├── config.py                         # Typed Pydantic Settings (.env loading, timeouts, row caps, model names)
│   │   ├── db.py                             # SQLAlchemy/PyMySQL pool, role_id=174 auth, read-only executor (direct cursor)
│   │   ├── schema_catalog.py                 # Live INFORMATION_SCHEMA loader (45 sanitized tables + DOMAIN_HINTS)
│   │   ├── sql_guard.py                      # AST/token read-only & PII validator (7 blocked tables, 73 blocked columns)
│   │   ├── prompts.py                        # Step 1 Text-to-SQL & Step 2 Answer Synthesis system instructions
│   │   └── ai_service.py                     # Two-step Gemini pipeline, 503/429 fallback/backoff, 1 SQL repair pass
│   └── tests\
│       ├── test_api.py                       # FastAPI TestClient, DB/resilience unit tests & 11 live Gemini tests
│       └── test_sql_guard.py                 # SQL guard & PII/DML blocking tests (162 total tests collected)
├── biac-admin\                               # 59 main + 1 test Java files + stale bin\ (65 files) + target\*.war
│   └── src\main\java\com\biac\admin\
│       ├── BiacAdminApplication.java
│       ├── controller\                       # 7 REST controllers (CommonController is empty)
│       ├── entity\                           # 11 @Entity classes + Privilege.java (empty) + VisitorDetailsNewApi DTO (13 files)
│       ├── model\                            # 13 VOs / response wrappers
│       ├── repository\                       # 9 Spring Data repos + OrgAddressRepository.java (empty) (10 files)
│       └── service\                          # 6 services + 6 impls + EmailUtils (CommonServiceImpl is empty) (15 files)
├── biac-vms\                                 # 50 main + 1 test Java files + target\*.war + webapp\files\documents\WebsiteModifications.doc
│   └── src\main\java\com\biac\vms\
│       ├── VisitorManagementSystemApplication.java
│       ├── controller\                       # 8 REST controllers
│       ├── entity\                           # 8 JPA entities + VisitorRequest wrapper (9 files)
│       ├── model\                            # 6 response/API projection models
│       ├── repository\                       # 8 Spring Data repositories
│       ├── service\                          # 8 service interfaces + 8 impls (16 files)
│       ├── util\SMSUtil.java                 # InstaAlerts & Fast2SMS HTTP integrations
│       └── visitorenum\VisitorEnum.java      # REGISTERED, IN, OUT, ACTIVE, INACTIVE, BLOCK
└── biac-vehicle\                             # 245 main + 1 test Java files + target\*.war + webapp\files\{docs,documents,photos} (test uploads)
    └── src\main\java\com\biac\vehicle\
        ├── BiacVehicleApplication.java
        ├── util\SMSUtil.java                 # mGage SMS integration
        └── fleet\
            ├── controller\                   # 36 REST controllers
            ├── entity\                       # 36 @Entity classes + StatutoryDt.java (37 files)
            ├── model\                        # 62 DTO / @ConstructorResult mapping POJOs
            ├── repository\                   # 36 Spring Data repositories
            └── service\                      # 36 service interfaces + 36 impls (72 files)
```

---

## 6. Frontend Implementation

### 6.1 Bootstrapping & Module Organization
* **Entry Points:** `src/main.ts` bootstraps `AppModule` (`src/app/app.module.ts`).
* **Eager Feature Modules:** All 6 feature modules are eagerly imported in `AppModule` (zero lazy loading via `loadChildren`):
  1. `AdminModule` (`src/app/admin/admin.module.ts`)
  2. `AuthModule` (`src/app/auth/auth.module.ts`)
  3. `VehicleModule` (`src/app/vehicle/vehicle.module.ts`)
  4. `VendorModule` (`src/app/vendor/vendor.module.ts`)
  5. `PassModule` (`src/app/pass/pass.module.ts`)
  6. `DashboardModule` (`src/app/dashboard/dashboard.module.ts`)
  * *VMS components* and `AiAssistantComponent` (`src/app/ai-assistant/ai-assistant.component.ts`) are declared directly in `AppModule`.
* **Global Services & Interceptors:**
  * `HashLocationStrategy` (`useHash: true` -> all URLs use `/#/...`).
  * `SpinnerInterceptor` (`src/app/spinner/interceptors/spinner.interceptor.ts`, `HTTP_INTERCEPTORS`, `multi: true`) wraps HTTP requests in `spinnerService.show()` / `.hide()` on `finalize`, with an early pass-through (`if (request.url.includes('/biac-ai/')) return next.handle(request);`) so AI chat requests do not block the portal screen.
  * `BnNgIdleService` watches user activity in `AppComponent.ngOnInit()`.
* **AI Widget Mounting Hook (`app.component.html` line 274):** `<app-ai-assistant *ngIf="isUserLoggedIn() && roleId == 174 && pagePath !== 'screener'"></app-ai-assistant>` mounts the floating copilot exclusively for logged-in Super Admins outside `/screener` and `/main-scanner` kiosks.

### 6.2 Routing, Navigation & Idle Watch (`app-routing.module.ts`, `app.component.ts`)
* **77 Flat Top-Level Routes** in `app-routing.module.ts` lines 100–191 (no child route trees, no `canActivate` guards).
* **Layout & Chrome Suppression:** `AppComponent` listens to `Router` events (`RoutesRecognized`):
  * Sets `isLogin = false` (hides sidebar/top nav) on `'/login'`, `'/'`, `'/screener'`, `'/main-scanner'`.
  * Enforces manual auth check: if `!authService.isLoggedIn()` on routes other than `/screener`, redirects to `/login`.
  * Excludes `/screener` and `/main-scanner` from the `300`-second idle timeout (`bnIdle.startWatching(300)` -> alerts and calls `logout()`).
* **Dynamic 4-Level Menu:** `AppComponent.getModules(roleId)` calls `PrivilegesService.getDynamicMenu(roleId)` (`GET api/admin/privileges/menu/{roleId}`). Note `app.component.ts` manually suppresses menus with `menuId` `35`, `36`, or `37`, and `app.component.html` includes a permanently hidden anchor (`display: none`) to `/main-scanner`.

### 6.3 State Management & Form Architecture
* **No Redux/NgRx:** State relies on:
  1. `sessionStorage` (`'user'` stores full serialized `Employee` JSON including `roleId`, `unitId`, etc.; `'Loginstatus' = '1'`; `'FirmId'` used transiently when navigating between Vendor and Vehicle pages).
  2. **RxJS `Subject` Event Buses inside Angular Services** (e.g., `employeeCreatedObservable` / `employeeEditObservable`, `visitorActionObservable`, `PassCreatedObservable` / `PassActionObservable`) to synchronize sibling `-form` and `-list` components.
  3. **Query Parameters (`ActivatedRoute.queryParams`)** for multi-page transitions (`firmregId`, `approvalby`, `passId`, `passFor`, `vendorId`).
* **Forms & Grids:** Mixture of Angular Reactive Forms (`FormBuilder`, `FormGroup`) and Template-Driven (`[(ngModel)]`) controls across feature components, rendered inside `DataTableDirective` (`angular-datatables`) with Excel/PDF/Print exports. Note several components trigger hidden modal buttons via jQuery (`$('#showData').trigger('click')`).

### 6.4 Authentication & Authorization (`auth.service.ts`, `admin.guard.ts`)
* `AuthService.authenticate(username, password)` posts `{ userName, password }` to `api/admin/employee/login`.
* If `response` is truthy (`Employee` JSON), sets `sessionStorage.setItem('Loginstatus', '1')` and `sessionStorage.setItem('user', JSON.stringify(response))`.
* `_clearRedirect()` only calls `sessionStorage.removeItem('user')` (leaving `'Loginstatus'`), whereas `AppComponent.logout()` calls `sessionStorage.clear()`.
* **`AdminGuard` is Dead Code:** `admin.guard.ts` checks `this.auth.isAdmin`, which is never assigned anywhere, and no route attaches `canActivate: [AdminGuard]`.
* **`auth.guard.spec.ts` is Broken:** Imports `./auth.guard` which does not exist on disk.

### 6.5 Super-Admin AI Assistant Widget (`src/app/ai-assistant/`)
Implemented as an isolated, zero-dependency Brandix crimson glassmorphic copilot compatible with Angular `~8.2.14` and TypeScript `~3.5.3`:
* **Files:** `ai-assistant.service.ts` (`AiAssistantService`, `AiChatMessage`, `AiChatRequest`, `AiChatResponse`), `ai-assistant.component.ts` (`AiAssistantComponent`, `PROMPT_POOL`), `ai-assistant.component.html`, and `ai-assistant.component.css`.
* **Strict CSS Isolation & Metronic Overrides:** Every selector uses the `.biac-ai-*` prefix, floating elements sit at `z-index: 1035` (above `.go2top` `999` and fixed navbar `1030`, below Bootstrap modals `1050+` and spinner `9998`), and `!important` overrides neutralize Metronic's global `components.min.css` `border-radius: 0 !important` rule. Zero optional chaining (`?.`) or nullish coalescing (`??`) is used.
* **Custom Brand Logo Integration:**
  1. Bottom-right circular FAB orb (`brandix-molecule-logo.png`, morphing cleanly to white `×` on open).
  2. Top-left obsidian-glass header medallion (`brandix-molecule-logo.png` + pulsing emerald dot).
  3. Elevated circular Hero Welcome medallion (`deo-apps-logo.png` + concentric pulse rings).
* **Cross-Module Dynamic Quick-Start Prompts:** `PROMPT_POOL` holds 24 verified operational questions across 6 categories (`VENDORS`, `BUS SHIFTS`, `VISITORS`, `GATE PASSES`, `FLEET`, `UNITS` — 4 per module). `refreshQuickStartPrompts(avoidPrevious)` uses Fisher-Yates shuffling to pick 4 distinct categories without repeating the previous 4 IDs on init, fresh panel open, `clearChat()`, or **New ideas** click (never auto-swapping on a timer).
* **Conversational State & Controls:**
  * Reads `employeeId` and `firstName` from `sessionStorage.getItem('user')`; conversation messages stay strictly **in memory only** for the active session (no persistent chat `sessionStorage`).
  * Sends the last 8 non-error messages (`buildRequestHistory()`, capped at 1000 chars per item) on `POST /biac-ai/chat`.
  * Supports compact/expanded toggle (`toggleExpand()`), `Esc` key dismissal (`@HostListener('document:keydown.escape')`), hidden clear button when empty (`*ngIf="!showHeroWelcome"`), and a 2-click inline `Clear?` confirm (`confirmClearPending`, 3s auto-reset).
  * End-user UI intentionally hides `"READ-ONLY"` badges and SQL queries (`sql` drawer removed from template while backend contract stays intact).
* **Thinking Loader, Adaptive Word-by-Word Streaming & Reading-First Scroll:**
  * Displays a 4-stage non-technical shimmer thinking card cycling every 1800ms.
  * **Adaptive progressive reveal:** Tokenizes successful replies (`/\s*\S+\s*/g`), reveals `Math.max(1, Math.ceil(tokens.length / 75))` chunks every `24ms` (~0.5–1.1s short, ~1.8s long), runs `balancePartialMarkdown()` before `formatMarkdown()` to close unclosed `` ` `` / `**` / `*` tokens mid-stream, displays `.biac-ai-stream-cursor` + **Show all** pill (`finishActiveStream()`), swaps to unclipped **Copy** / **Copied!** on completion, skips animation under `prefers-reduced-motion` or `<= 2` tokens, and renders errors immediately with an inline **Retry** pill (`failedPrompt`).
  * **Reading-first smart scroll:** Submitting a prompt calls `scrollToBottom(true)` to show the thinking loader; when a reply arrives (and the admin was near the bottom `isNearBottom(140)` or on turn 1), `scrollToMessageTop(replyIndex, true)` aligns the inner `.biac-ai-messages` container (`getBoundingClientRect()`, `-12px` top padding, never `scrollIntoView()`) to line 1 of the new reply without hijacking manual scroll-up. A floating **Latest** pill appears whenever scroll distance from bottom exceeds `120px`.
  * **XSS-Safe Markdown:** `formatMarkdown()` calls `escapeHtml()` before converting headings (`#`–`####`), `<ul>`/`<ol>` lists, `` `inline code` ``, `**bold**`, and `*italic*`, bound directly via `[innerHTML]` (Angular built-in sanitization, never `bypassSecurityTrustHtml`).

---

## 7. Backend Implementation

### 7.1 Service-by-Service Architecture

#### A. `biac-admin` (`com.biac.admin.*`, 7 active controllers)
* **`EmployeeController` (`/api/admin/employee`)**: CRUD for `Employee`, `POST /login` (native login query in `EmployeeServiceImpl`—not repo), `/unit/{unitId}`, `/getEmployeeDetails/{unitId}`, `/employeeStatusUpdation`, `/forgotPassword/{email}` (emails existing password via `EmailUtils`), `/resetPassword`, `/GetVisitorDetailsByOtp/{otp}`.
* **`OrganizationController` (`/api/admin/organization`)**: CRUD for parent companies and child units (`isParentOrg=1`, `parentOrgId`), `/units/{orgId}`, `/allUnits`, `/orgStatusUpdation`, `/search`.
* **`ConfigController` (`/api/admin`)**: Master-data parameter types (`ConfigType`) & parameters (`Config`, such as departments/designations/menu modules), `/configStatusUpdation`.
* **`PrivilegesController` (`/api/admin/privileges`)**: Saves `AccessPrivilege` matrix entries, fetches role privileges `/{roleId}`, builds 4-level web menu `/menu/{roleId}` and mobile menu `/MobileMenu/{roleId}` (`is_Access=2`) using `@NamedNativeQuery` on `ConfigType`.
* **`RoleController` (`/api/admin/role`)**: Role CRUD & deletion.
* **`UserGroupController` (`/api/userGroup`)**: Single `POST` endpoint saving `UserGroup` (unused by Angular frontend).
* **`CommonController`**: **Empty class** (zero endpoints).

#### B. `biac-vms` (`com.biac.vms.*`, 8 controllers)
* **`VisitorController` (`/api/vms/visitor`)**: Save main/other-unit/reassigned visitors (generates 4-digit random OTP & sends SMS), search/list by unit, status, mobile, date range, OTP, greylist (`/greylist`, `/getGreyList`), photo upload (`/uploadImage`), foreigner doc upload (`/uploadDocument`), interview doc upload (`/uploadInterviewDoc`), approval/rejection (`/visitorApproval`), main gate checkout (`/mainGateCheckOut`), visitor cancel (`/visitorCancel` + cancel SMS), API projections (`/GetVisitorDetailsApi`, `/GetApprovalVisitorDetailsApi`, `/GetVisitorDetailsByOtp/{otp}`, `/GetVisitorsbyUnit`, `/GetVisitorTransactions`).
* **`VisitingScheduleController` (`/api/vms/visitor`)**: Unit check-in/out updates, main gate check-in/out status updates, start/end date edits, `PUT /approve`.
* **`VisitingDetailsController` (`/api/vms/visitor/details`)**: `PUT /unBlockVisitor`.
* **`AdditionalVisitorController` (`/api/vms/additionalVisitor`)**: Fetch and update individual group members' gate/unit status and timestamps.
* **`VisitorGateTransactionController`, `VisitorUnitTransactionController`, `AdditionalVisitorGateTransactionController`, `AdditionalVisitorUnitTransactionController`**: Append audit/log records and simultaneously update the primary visitor/schedule/additional-visitor status & check-in/out timestamps (using `ZoneId.of("GMT+05:30")`).

#### C. `biac-vehicle` (`com.biac.vehicle.*`, 36 controllers across 4 domains)
1. **Vendor & Staff Domain:** `ContractAgencyController` (`/api/contractAgency`), `ContractAgencyStaffController` (`/api/contractAgencyStaff`), `SecurityClearanceController` (`/api/securityClearance`, multi-doc upload), `VendorTypeMasterController`, `ContractorDriverController`, `ContractorSupervisorController`, `ContractorWorkerController` (each with photo upload).
2. **Pass Generation & Security Domain:** `PassGenerationController` (`/api/passGeneration`, 26 endpoints covering PassFor 1–4 queries, barcode lookup, main gate check-in/out, entry logs via `PassTransaction` and `UnitPassTransaction`), `PassGenerationScheduleController` (`/api/passGenerationSchedule`), `PassTransactionController`, `UnitPassTransactionController`, `MultiUnitPassController`, plus legacy `LabourPassController` (`/api/labourPass`), `DriverPassController` (`/api/driverPass`), `VehiclePassController` (`/api/vehiclePass`).
3. **Fleet Compliance & Vehicle Masters Domain:** `VehicleRegController` (`/api/vehicleReg`), `VehiclePollutionController`, `VehicleFitnessController`, `VehicleInsuranceController`, `VehiclePermitController`, `VehicleRoadTaxController` (all 6 support PDF/image document upload to `/files/...`), `VehicleTypeMasterController`, `VehicleOthersController` (misc vehicles & driver opt-ins), `VendorBusesController`.
4. **RAG Inspection & Shift Operations Domain:** `VehicleParametersController`, `VehicleInspectionParameterController`, `VehicleInspectionMasterController`, `VehicleInspectionController`, `RouteController` (`/api/routemster` *[sic]*), `RevisedRouteController` (`/api/Revisedroutes`), `RouteTransController` (`/api/routetrans`), `VehicleDepartmentController` (`tblDepartment`), `VehicleEmployeeController` (`tblEmployees`), `VehicleEventsController` (`tblEvents`), `VehicleTransactionController`, plus `VehicleController` (`/api/vehicle`, mixing vehicle gate passes with OTP SMS + 25+ native SQL compliance, RAG, and shift report endpoints).

### 7.2 File Upload & Storage Mechanism
* Uploads across `biac-vms` (`VisitorController`) and `biac-vehicle` (`SecurityClearanceController`, `Contractor*Controller`, `Vehicle*Controller`, `LabourPassController`) write uploaded bytes directly to the servlet container's exploded directory via `context.getRealPath(...)` (e.g., `files/docs/`, `files/photos/`, `files/documents/`, `files/download/`), then store the full absolute HTTP URL built with `ServletUriComponentsBuilder.fromCurrentContextPath()` in MySQL columns.
* **Risk:** Redeploying a new `.war` or restarting a non-exploded Tomcat directory wipes previously uploaded files while leaving stale URLs in the database. Existing test uploads are even committed inside `biac-vehicle/src/main/webapp/files/` and `biac-vms/src/main/webapp/files/`.

### 7.3 Error Handling & Validation
* **No Global Exception Handler:** None of the 3 backends have `@ControllerAdvice`, `@RestControllerAdvice`, or `@ExceptionHandler`. Exceptions fall through to Spring Boot's default error response (HTTP 500 white-label JSON).
* **Validation Disabled at JPA Level:** Both `biac-vms` and `biac-vehicle` set `spring.jpa.properties.javax.persistence.validation.mode=none`.
* **Minimal `@Transactional` Guards & Catchless Native Queries:** `EntityManager.createNativeQuery(...).getSingleResult()` in `VehicleServiceImpl` and `PassGenerationServiceImpl.getBarCodebyPassID` is not wrapped in `try/catch (NoResultException)`.

### 7.4 `biac-ai` Read-Only AI Microservice (`c:\Users\naray\BIAC_Projects\biac-ai\`)
Standalone FastAPI service (`com`/module `app.*`) exposing two endpoints under prefix `/biac-ai`:
* **`app/main.py`:**
  * `lifespan` warms up `schema_catalog_service` on startup and disposes the SQLAlchemy engine cleanly on shutdown. Configures `CORSMiddleware` from `ALLOWED_ORIGINS`, a privacy-safe `RequestValidationError` handler (logs field path only), and global 500 fallback.
  * `GET /biac-ai/health` -> `HealthResponse` (`status`, `service`, `database`, `schemaCatalogLoaded`, `tableCount`).
  * `POST /biac-ai/chat` -> validates `ChatRequest` (`employeeId: int | None` — missing/null returns `403` rather than `422`; `question` 1–1000 chars; `history` up to 20 `ChatHistoryItem`s 1–4000 chars, dropping blank entries) and performs **server-side Super Admin verification** (`verify_super_admin(employeeId)` checking `employee_tbl` for `role_id = 174` AND `LOWER(active_status) = 'true'`) before returning `ChatResponse` (`answer`, `sql`, `rowCount`, `executionMs`).
* **`app/config.py`:** `Settings` (`pydantic-settings`) reading `.env` with `QUERY_TIMEOUT_SECONDS=10` (`MAX_EXECUTION_TIME = 10000ms`), `MAX_ROWS=50`, `MAX_LIMIT_CAP=100`, `SCHEMA_CACHE_TTL_SECONDS=1800`, `GEMINI_MODEL`, `GEMINI_FALLBACK_MODEL`, and `GEMINI_RETRY_BACKOFF_SECONDS=1.5` (bounded `<= 5.0s`).
* **`app/db.py`:** Singleton pooled SQLAlchemy/PyMySQL engine (`pool_size=5`, `max_overflow=10`, `pool_pre_ping=True`). Every query runs inside `SET SESSION TRANSACTION READ ONLY` + `SET SESSION MAX_EXECUTION_TIME = ...` + `conn.rollback()`. Executes validated SQL directly via DBAPI `cur.execute(sql)` (with no `args`) so `%` inside `DATE_FORMAT`, `STR_TO_DATE`, and `LIKE '%...%'` never triggers PyMySQL formatting errors, then normalizes `Decimal`/`datetime`/`BIT`/bytes via `_serialize_value()`.
* **`app/sql_guard.py`:** Defense-in-depth AST/token validator (`validate_sql()` using `sqlparse` + parenthesis-depth flattening):
  * Strips comments safely while blocking `/*!...` MySQL conditional comments and multiple statements (`;`).
  * Enforces single `SELECT` or `WITH ... SELECT` only; blocks DML/DDL keywords (`BLOCKED_KEYWORDS`, allowing scalar string function `REPLACE(...)` inside expressions while strictly blocking `REPLACE INTO` / `REPLACE tbl`), dangerous functions (`SLEEP`, `BENCHMARK`, `LOAD_FILE`, lock functions), system schemas (`information_schema`, `performance_schema`, `mysql`, `sys`), **7 blocked tables** (`users`, `employee_tbl_addresses`, `address_tbl`, `contact_tbl`, `hibernate_sequence`, `vehicle_insureancecsv`, `vehicleroadtaxcsv`), **73 blocked columns** (`password`, `token`, `user_name`, `otp`, Aadhaar/Passport/Visa/PAN/ID-proof numbers, phones/mobiles, emails, home addresses, DOBs, uploaded file paths, `barcode_id`/`barcode_url`, `contract_license_no` — while allowing non-PII category/expiry columns like `idproof_type`, `id_prooftype`, `visa_type`, `visa_expiry_date`), and `SELECT *` / `.*` (permitting `COUNT(*)` and multiplication).
  * Automatically injects default `LIMIT` (50) for non-scalar queries and clamps explicit limits to `MAX_LIMIT_CAP` (100).
* **`app/schema_catalog.py`:** Loads live `INFORMATION_SCHEMA.COLUMNS`, excludes `BLOCKED_TABLES` (7), `IGNORED_UTILITY_TABLES` (3 overlap), `LEGACY_EMPTY_TABLES` (10 empty/1-row shadow tables), and `BLOCKED_COLUMNS` (73), caches the **45 active operational tables** in deterministic `CORE_TABLES_ORDER`, and appends verified `DOMAIN_HINTS`.
* **`app/prompts.py` & `app/ai_service.py`:**
  * **Two-Step Gemini Pipeline:** Step 1 (`_generate_sql_plan`, `temperature=0.0`, structured JSON `SQLGenerationPlan {can_answer, sql, reason}`) -> `validate_sql()` -> up to 1 automatic SQL/structural repair pass (`_build_repair_prompt`) -> `execute_readonly_query()` -> Step 2 (`_synthesize_answer`, `temperature=0.2`, executive summary formatting).
  * **Context & Grounding:** Passes IST datetime (`Asia/Kolkata`), schema prompt, and up to `MAX_HISTORY_MESSAGES = 8` (capped at `600` chars each) to both Step 1 and Step 2; injects deterministic `infer_data_source_labels(sql)` (`Verified Data Source`) and runs `_scrub_sensitive_row_keys()` before Step 2.
  * **Resilience:** `_generate_with_fallback()` tries `GEMINI_MODEL` -> `GEMINI_FALLBACK_MODEL` across `MAX_TRANSIENT_ROUNDS = 2` with configurable backoff on `503`/`429`, returning a clean `BUSY_RESPONSE_MESSAGE` with `sql=None, rowCount=0, executionMs=0` if Step 1 or Step 2 hits sustained capacity limits.
  * **Universal Behavioral Rules (`prompts.py`):** History-aware greeting continuity (no mid-chat re-introductions), shorthand/elliptical follow-up resolution, mandatory `COUNT`/`GROUP BY` aggregation on broad exploratory questions, operational person name inclusion, cross-domain `UNION ALL` specific vehicle plate lookup (`vehiclereg_tbl` + `visiting_details`/`visitor_tbl`), and PK `DESC` ordering on unindexed high-volume tables.

---

## 8. Database Architecture

All three applications connect to **one shared MySQL database named `biac`** using Hibernate `ddl-auto=update`.

> [!NOTE]
> **Critical Architectural Characteristic — Weak Foreign Keys:** Only a handful of tables use formal JPA `@ManyToOne` / `@OneToMany` / `@OneToOne` `@JoinColumn` foreign keys. Most cross-module and intra-module links (such as `unitId`/`unitID`, `whomToMeet`, `contractorId`/`vendorId`, `passId`, `vehicleRegId`, `department`, `roleId`, `registrationId`, `paramaterParentId`) are stored as un-constrained `int`/`Integer`/`Long`/`String` scalar IDs and resolved via native SQL subqueries or client-side loops in Angular.

### 8.1 Table Inventory & Relationships by Module

#### A. `biac-admin` Tables (11 Entities — `Privilege.java` is empty; `VisitorDetailsNewApi.java` is a non-entity DTO)
| Entity Class | MySQL Table | Primary Key | Explicit JPA Relations & Key Links |
|---|---|---|---|
| `Organization` | `organization_tbl` | `orgId` (`@Id`) | `@OneToOne` -> `Address` (`ADDRESS_ID`), `Contact` (`CONTACT_ID`); hierarchical self-link via `parentOrgId`, `isParentOrg` |
| `Address` | `address_tbl` | `addressId` | Referenced by `Organization` & `Employee` |
| `Contact` | `contact_tbl` | `contactId` | Referenced by `Organization` |
| `Employee` | `employee_tbl` | `employeeId` | `@OneToMany` -> `Address`; scalar `unitId` -> `organization_tbl`, `roleId` -> `role`, `departmentId`/`designationId` -> `config_tbl` |
| `Role` | `role` | `roleId` | Referenced by `Employee.roleId` and `AccessPrivilege.roleId` |
| `ConfigType` | `config_type_tbl` | `configTypeId` | Holds master categories, menu modules, `@NamedNativeQuery` queries, and `subModulesMapping` (`ConfigVO`) |
| `Config` | `config_tbl` | `configId` | `@ManyToOne` -> `ConfigType` (`CONFIG_TYPE_ID`); self-hierarchy via `isParentModuleID`, `isParentId`; menu access flag `is_Access` (`2` = Mobile) |
| `AccessPrivilege` | Default (`access_privilege`) | `accessId` (`ACCESS_PRIVILEGE_ID`) | Scalar `roleId`, `moduleId`, `subModuleId`, `activityId`, boolean `access` |
| `User` | `users` | `userId` | `@OneToMany(mappedBy="user")` -> `UserGroup` *(unused by frontend)* |
| `Group` | `groups` | `groupId` | `@OneToMany(mappedBy="group")` -> `UserGroup` *(unused by frontend)* |
| `UserGroup` | `user_group` | `userGroupId` | `@ManyToOne` -> `User` (`user_id`), `Group` (`group_id`) *(unused by frontend)* |

#### B. `biac-vms` Tables (8 Entities)
| Entity Class | MySQL Table | Primary Key | Explicit JPA Relations & Key Links |
|---|---|---|---|
| `Visitor` | `VISITOR_TBL` | `visitorId` | `@OneToMany` -> `VisitingDetails`, `AdditionalVisitor` |
| `VisitingDetails` | `VISITING_DETAILS` | `visitorDetailsId` | `@ManyToOne` -> `Visitor` (`VISITOR_ID`); `@OneToMany` -> `VisitingSchedule`; scalar `visitingCompanyId` (`organization_tbl`), `whomToMeet` (`employee_tbl`) |
| `VisitingSchedule` | `VISITING_SCHEDULE_TBL` | `visitingScheduleId` | `@ManyToOne` -> `VisitingDetails` (`VISITING_DETAILS_ID`); tracks `otp`, `mainGateStatus`, `unitStatus`, check-in/out times |
| `AdditionalVisitor` | `ADDITIONAL_VISITOR_TBL` | `additionalVisitorId` | `@ManyToOne` -> `Visitor` (`VISITOR_ID`); tracks group member gate & unit check-in/out |
| `VisitorGateTransaction` | `VISITOR_GATE_TRANSACTION_TBL` | `visitorGateTransactionId` | Scalar `visitorId`, `visitingScheduleId` |
| `VisitorUnitTransaction` | `VISITOR_UNIT_TRANSACTION_TBL` | `visitorUnitTransactionId` | Scalar `visitorId`, `visitingScheduleId` |
| `AdditionalVisitorGateTransaction` | `ADDITIONAL_VISITOR_GATE_TRANSACTION_TBL` | *(int PK)* | Scalar `visitorId`, `additionalVisitorId` |
| `AdditionalVisitorUnitTransaction` | `ADDITIONAL_VISITOR_UNIT_TRANSACTION_TBL` | *(int PK)* | Scalar `visitorId`, `additionalVisitorId` |

#### C. `biac-vehicle` Tables (36 `@Entity` Classes + 1 Non-Entity Helper `StatutoryDt`)
*(All JPA `@OneToMany`/`@ManyToOne` links in `ContractAgency`/`ContractAgencyStaff` are commented out; every relationship below is a logical scalar ID reference.)*
* **Vendor & Onboarding:** `CONTRACT_AGENCY_TBL` (`contractorId`), `CONTRACT_AGENCY_STAFF_TBL` (`contractAgencyStaffId`), `SECURITY_CLEARANCE_TBL` (`securityClearanceId`), `VENDOR_TYPE_MASTER_TBL` (`vendorTypeMasterId`), `CONTRACTOR_DRIVER_TBL` (`contractorDriverId`), `CONTRACTOR_SUPERVISORY_TBL` (`contractorSupervisoryId`), `CONTRACTOR_WORKER_TBL` (`contractorWorkerId`).
* **Pass Workflow:**
  * Active Flow: `PASS_GENERATION_TBL` (`passGenerationId`; polymorphic `passId` resolved by `passFor` `1..4` -> Worker/Supervisor/Driver/`VEHICLE_OTHERS_TBL`, `vendorId` -> `CONTRACT_AGENCY_TBL`, `unitID` -> `organization_tbl`, `barCodeId`), `PASS_GENERATION_SCHEDULE_TBL` (`passGenerationScheduleId`), `PASS_TRANSACTION_TBL` (`passTransactionId`), `UNIT_PASS_TRANSACTION_TBL` (`unitpassTransactionId`), `MULTI_UNITPASS_TBL` (`multiUnitPassId`).
  * Legacy/Standalone Tables: `LABOUR_PASS_TBL` (`labourPassId`), `DRIVER_PASS_TBL` (`driverPassId`), `VEHICLE_PASS_TBL` (`vehiclePassId`).
* **Fleet Masters & Compliance Docs:**
  * `VEHICLEREG_TBL` (`vehicleRegId`, `vendorId`, `unitID`, `vehicleType`), `VEHICLE_TYPE_MASTER_TBL` (`vehicleTypeID`), `VEHICLE_OTHERS_TBL` (`vehicleOthersId`, `registrationId`, `vendorId`, `unitID`).
  * `VEHICLE_INSURANCE_TBL`, `VEHICLE_FITNESS_TBL`, `VEHICLE_PERMIT_TBL`, `VEHICLE_POLLUTION_TBL`, `VEHICLE_ROADTAX_TBL` (all join via scalar `vehicleRegId`, `vendorId`, `unitID`).
  * `VENDOR_BUSES_TBL` (`vendorId`) — legacy bus vendor master alongside `CONTRACT_AGENCY_TBL`.
* **Vehicle Gate Pass & RAG Inspection:**
  * `VEHICLE_TBL` (`vehicleGatePassId` + holds 23 `@SqlResultSetMapping` definitions for fleet/RAG/shift reports).
  * `VEHICLE_PARAMETERS_TBL` (`paramaterParentId`), `VEHICLE_INSPECTION_PARAMETER_TBL` (`inspectionParameterId`), `VEHICLE_INSPECTION_MASTER_TBL` (`inspectionMasterId`, links parent + parameter + `maxMarks` + effective dates), `VEHICLE_INSPECTION_TBL` (`inspectionId`, links `inspectionMasterId` + `vehicleRegId` + `year`/`period` + `obtained`/`notapplicable`).
* **Routes & Biometric/RFID Hardware Tables:**
  * `ROUTE_MASTER_TBL` (`routeID`, `unitID` stored in column `unid_id` *[sic]*), `REVISED_ROUTES_TBL` (`revisedID`, `routeID`, `unitID`, `shiftID`, `RevisedDate`), `ROUTE_TRANS_TBL` (`routetransID`, `routeID`, `idreader`, `transDateTime`).
  * Legacy Hardware Attendance/Access-Control Tables: `tblDepartment` (`IdDepartment`, `tDescDepartment`), `tblEmployees` (`iEmployeeNum`, `tFirstName` used as VehicleNo, `tLastName` used as RouteNo, `tMiddleName` used as Vendor, `tPosition` used as `"BUS"`/VehicleType, `tFax`=`1`/`2` for regular/spare, `eVisitorDisable`), `tblEvents` (`IdAutoEvents`, `IdEmpNum`, `IdReader`=`3` for IN vs `!=3` for OUT, `dtEventReal`), `VEHICLE_TRANSACTION_TBL` (`transactionId`, largely unused).

### 8.2 Live MySQL `biac` Inventory & Verified Data Truths (from `biac-ai` Forensic Audits)
Querying the live `biac` schema (62 total tables) established exact storage partitions and several subtle data/join traps that `biac-ai` guards against:
* **62-Table AI Partition:** **45** active operational tables exposed in `SchemaCatalogService` (sanitized), **7** blocked in `sql_guard.py` (4 PII/auth tables `users`, `address_tbl`, `contact_tbl`, `employee_tbl_addresses` + 3 utility/scratch tables `hibernate_sequence`, `vehicle_insureancecsv`, `vehicleroadtaxcsv`), and **10** hidden empty/legacy shadow tables (`driver_pass_tbl`, `groups`, `labour_pass_tbl`, `multi_unitpass_tbl`, `user_group`, `vehicle_pass_tbl`, `vehicle_transaction_tbl`, `vehicle_department_tbl`, `vehicle_employee_tbl`, `vehicle_events_tbl`).
* **Unit & Department Mismatch:** `organization_tbl.org_status = '1'` covers the 18 active tenant units while central BIAC park (`organization_id = 7`) currently has `org_status = '0'`; `org_display_name` is `NULL` on all 21 rows; `'Unit-'` text never appears (stored as `'Brandix Apparel India 1..3'` / `org_code` `'BAI 1..3'`, etc.). `tbl_department.id_department` uses an unrelated ID sequence from `organization_tbl.organization_id` (`BAI-3` is `id_department = 4` vs `organization_id = 3`).
* **Active Bus Logs vs Legacy RFID Feed:** `tbl_events` (~1.14M rows) was the RFID gate feed from `17-12-2020` to **`04-05-2023`** only (zero rows in 2024–2025, plus year-`2001` clock glitches). Active manual bus shift logging lives in `route_trans_tbl` (~130K rows, `26-10-2023` to `03-02-2025`, `trans_datetime` VARCHAR `'DD-MM-YYYY HH:MM:SS'`, `id_reader = 1` IN / `2` OUT); `route_trans_tbl.unit_id` is 99.99% `NULL`, so units always resolve via `route_trans_tbl rt -> route_master_tbl rm (rt.route_id = rm.route_id) -> organization_tbl o (rm.unid_id = o.organization_id)`.
* **Vendors:** `contract_agency_tbl` has no `is_active` column (`isapproved` is always `0`, `vendor_type` is always `NULL` — resolve via `vendor_typemaster_id` -> `vendor_type_master_tbl`); `status` stores `'Approve'` / `'Reject'` / `''` / `NULL` (never `'Active'`); `contract_license_expirydate` has both `< '2000-01-01'` and `> '2100-01-01'` outliers.
* **VMS & Unregistered Visitor Vehicles:** `visiting_details` has no `create_date` column (`visting_company_id` maps to unit ID, `additional_visitor_additional_visitor_id` is always `NULL`), `visitor_type = '5'` identifies dedicated Vehicle Gate Passes (`vech_no`, `type_of_vech`), and gate swipes strictly follow the 3-table chain `visiting_details vd -> visiting_schedule_tbl vs (vd.visiting_details_id = vs.visiting_details_id) -> visitor_gate_transaction_tbl vgt (vs.visiting_schedule_id = vgt.visiting_schedule_id)`.
* **Passes & Indexing:** High-volume tables (`tbl_events`, `pass_transaction_tbl`, `visitor_tbl`, `visiting_details`, `visiting_schedule_tbl`, `visitor_gate_transaction_tbl`, `visitor_unit_transaction_tbl`) lack secondary indexes on date/join columns, requiring primary-key `DESC` ordering or bounded inner slices; `pass_transaction_tbl.unit_status` is always `NULL` (`unit_pass_transaction_tbl` stores unit swipes); `pass_generation_schedule_tbl.from_date`/`to_date` are always `NULL`; `vehicle_others_tbl` lacks `vehicle_no` (resolve via `registration_id -> vehiclereg_tbl`).
* **Fleet & Outliers:** `vehiclereg_tbl.vehicle_type` mixes numeric IDs and raw text strings; `vehicle_insurance_tbl.insurance_valid_upto` is VARCHAR with malformed strings (`REGEXP '^[0-9]{4}-[0-9]{2}-[0-9]{2}$'` required); `vehicle_tbl.status` is `NULL` on all rows (31 legacy 2021 rows). Date outliers (`< '2000-01-01'` or `> '2100-01-01'`) also exist in `passvalid_todate`, `driverid_licenseid_validity`, `pollution_validity`, and `roadtax_validity`.

---

## 9. API Integrations

### 9.1 Internal REST APIs (`biacone` -> Spring Boot Backends)
| Angular Service (`src/app/...`) | Backend Base Path | Primary Operations |
|---|---|---|
| `auth.service.ts` | `biac-admin/api/admin/employee/` | `login`, `forgotPassword/{email}`, `resetPassword` |
| `employee.service.ts` | `biac-admin/api/admin/employee` | Employee CRUD, `/unit/{unitId}`, `/employeeStatusUpdation` |
| `organization.service.ts` | `biac-admin/api/admin/organization` | Org & unit CRUD, `/parentOrganizations`, `/units/{orgId}`, `/allUnits`, `/orgStatusUpdation` |
| `parameter.service.ts` | `biac-admin/api/admin/config*` | `configType`, `config`, `config/{configTypeName}`, `configStatusUpdation` |
| `role.service.ts` | `biac-admin/api/admin/role` & `biac/admin/common` | Role CRUD *(plus dead `common` reference)* |
| `privileges.service.ts` | `biac-admin/api/admin/privileges` | Save/get role matrix, `/menu/{roleId}` |
| `visitor.service.ts` | `biac-vms/api/vms/visitor/` & `additionalVisitor/` | Visitor CRUD, `/saveotherUnit`, `/reassign`, `/search*`, `/greylist`, `/visitorApproval`, `/uploadImage`, `/uploadDocument`, `/uploadInterviewDoc`, `/visitorCancel`, `/mainGateCheckOut` |
| `visitortransaction.service.ts` | `biac-vms/api/vms/*Transaction/` | Post gate & unit transactions for primary & additional visitors |
| `vendor/*.service*.ts` | `biac-vehicle/api/*` | `contractAgency`, `contractAgencyStaff`, `securityClearance`, `contractorDriver`, `contractorSupervisor`, `contractorWorker`, `vendorTypeMaster` |
| `pass/*.service*.ts` | `biac-vehicle/api/*` | `passGeneration`, `passGenerationSchedule`, `passTransaction`, `unitpassTransaction`, `labourPass` (`vehicle-passrequest.service.ts` is 0 bytes) |
| `vehicle/services/*.ts` | `biac-vehicle/api/*` | `vehicle`, `vehicleReg`, `vehiclePollution`, `vehicleFitness`, `vehicleInsurance`, `vehiclePermit`, `vehicleRoadTax`, `vehicleTypeMaster`, `vehicleOthers`, `vendorBuses`, `vehicleParameters`, `vehicleInspectionParameter`, `vehicleInspectionMaster`, `vehicleInspection`, `routemster`, `routetrans`, `Revisedroutes`, `vehicleEvents`, `vehicleEmployee` |
| `ai-assistant/ai-assistant.service.ts` | `biac-ai` (`http://localhost:8000/biac-ai/` dev, `https://biacone.com/biac-ai/` prod) | `POST chat` (`{ employeeId, question, history }` -> `{ answer, sql, rowCount, executionMs }`) |
| `biac-ai` -> MySQL + Gemini API | Local `localhost:3306/biac` + `generativelanguage.googleapis.com` (`google-genai`) | `GET /biac-ai/health`, `POST /biac-ai/chat` (Step 1 Text-to-SQL & Step 2 Synthesis) |

### 9.2 External Third-Party & Remote Services
1. **SMS Gateways (`biac-vms` & `biac-vehicle`):**
   * **InstaAlerts (`biac-vms/.../SMSUtil.java`):** `https://api.instaalerts.zone/SendSMS/sendmsg.php` (used for OTP and cancellation SMS alongside DLT templates).
   * **Fast2SMS DLT (`biac-vms/.../SMSUtil.java`):** `https://www.fast2sms.com/dev/bulkV2` (DLT sender `BIACOM`, template IDs `169135`, `169134`).
   * **mGage (`biac-vehicle/.../SMSUtil.java`):** `http://mgage.solutions/SendSMS/sendmsg.php` (plain HTTP! Sends OTP for `VehicleServiceImpl.saveVehicle` Gate Pass).
2. **Email SMTP (`biac-admin/.../EmailUtils.java` & `application.properties`):** Gmail SMTP (`smtp.gmail.com:587`, TLS) used by `EmployeeServiceImpl` via `EmailUtils.sendEmail(...)` for employee onboarding and forgot-password password-delivery emails.
3. **External .NET Analytics & Screener APIs:**
   * `DashboardService` (`http://biacdashboards.deoappscenter.com/api/DashBoard/`): `GetVisitorDBDetails`, `GetUnitVisitorDBDetails`, `GetVisitorDetailsbyVisitorType`, `GetVisitorDetailsbyUnit`.
   * `ScreenerService` (`https://deoscreenerapi.deoappscenter.com/api/Screener/`): 29 endpoints covering unit lists, visitor/pass/shift/route live screener telemetry, quarterly metrics, and chart series.

---

## 10. Feature-by-Feature Explanation

### Feature 1: Authentication, RBAC & Dynamic Menu
* **Internal Flow:** `LoginComponent` posts `{ userName, password }` -> `biac-admin` `EmployeeController.login` -> `EmployeeServiceImpl` executes native SQL against `employee_tbl` -> returns `Employee` JSON -> frontend stores JSON in `sessionStorage` -> `AppComponent` fetches `/api/admin/privileges/menu/{roleId}` -> `PrivilegesServiceImpl` queries `config_type_tbl`, `config_tbl`, and `access_privilege` to assemble 4-level `ModuleMenuVO` trees.
* **Files:** `login.component.ts`, `reset-password.component.ts`, `auth.service.ts`, `privileges.service.ts`, `assign-privileges.component.ts`, `role.component.ts`, `EmployeeController.java`, `PrivilegesController.java`, `ConfigType.java`.
* **Status:** **Partially Implemented / Insecure.** Works functionally for login/menu/password reset, but lacks JWT/sessions, hashes, or route guards (`AdminGuard` unused; `auth.guard.spec.ts` broken; `User`/`Group`/`UserGroup` unused).

### Feature 2: Organization, Employees & Master Data Administration
* **Internal Flow:** `NewOrgComponent` + `OrganizationComponent` + `OrgListComponent` manage 3-tab org/unit creation (`general`, `address`, `contact`) persisted in `organization_tbl` -> `address_tbl` + `contact_tbl`. `ExternalEmployeeComponent` (`EmpGeneralComponent`, `EmpAddressComponent`, `EmployeeListComponent`) manages employees. `MasterdatamanagementComponent` edits dynamic parameters (`Config`) under `ConfigType`.
* **Status:** `Organization`, `ManageOrganization`, `Employee`, `Masterdatamanagement` **Completed**; **`TransferAllComponent` (`/admin/transfer`) is Pending / Mockup Only** (11-line empty TS + static HTML with hardcoded "John Doe" / "Jane Smith"). Also note `EmployeeServiceImpl.createEmployee` resets every saved/updated employee's password to `"Biac@123"`!

### Feature 3: Visitor Management System (VMS)
* **Internal Flow:** `VisitorComponent` switches between `OfficialComponent`, `ForeignerComponent`, `InterviewComponent`, `OnedayworkComponent` (all populating `VisitorRequest` -> `Visitor` + `VisitingDetails` + `VisitingSchedule` + `AdditionalVisitor[]`). Multi-unit/other-unit/vehicle passes use dedicated forms (`OtherunitGatepassComponent`, `MultiunitgatepassComponent`, `VehiclegatepassComponent`). `VisitorServiceImpl.save()` assigns a 4-digit OTP and sends SMS via `SMSUtil`. Approvers review via `VisitorapprovalComponent` or `VisitorapprovalbyunitComponent` -> `GET /visitorApproval`. Gate guards record photos (`/uploadImage`), main-gate IN/OUT (`VisitorGateTransactionServiceImpl`), unit IN/OUT (`VisitorUnitTransactionServiceImpl`), and group member IN/OUT (`AdditionalVisitor*`). Blocked visitors appear in `VisitorGreylistComponent` (`/greylist`, `/unBlockVisitor`).
* **Status:** **Completed with Critical Bugs** (see Section 13: Rejection bug in `VisitorServiceImpl`, filename-instead-of-bytes bug in `VisitorController.visitorStatusUpdationByDocument`, `approveStatus` overwrite in 4 frontend forms, missing colon in `HH:mmss` time formatting).

### Feature 4: Vendor Registration & 3-Stage Security Clearances
* **Internal Flow:** `FirmFormComponent` creates `ContractAgency` (`CONTRACT_AGENCY_TBL`) + `ContractAgencyStaff` (`CONTRACT_AGENCY_STAFF_TBL`). `SecurityclearenceComponent` uploads 5 documents (`cOfCertificate`, `companysProfile`, `cOfValidContract`, `pfAndEsi`, `otherSecurity`) to `SecurityClearanceController.uploadDocument`. Clearances proceed sequentially through `SecurityclearencestatusComponent` (`securitySubmission`), `SafteyapprovalstatusComponent` (`clearanceSubmission`), and `AdminhodapprovalComponent` (`hodAdminApprovalSubmission`), each opening `SecurityApprovalComponent` with `?firmregId=...&approvalby=...`. Once approved, vendors register Staff (`DriverFormComponent`, `SupervisorFormComponent`, `WorkerFormComponent` -> photo upload) and Vehicles.
* **Status:** **Completed with Defects** (`securityclearance.service.ts` URL typo with spaces; `worker-form.component.ts` line 125 populates `contractorDriverId` instead of `contractorWorkerId`; Aadhaar `ValidateIDProff` query in `ContractAgencyServiceImpl` has SQLi + quote mismatch).

### Feature 5: Pass Generation, Approval, Printing & Barcode Gate Scanning
* **Internal Flow:** `PassgenerationFormComponent` + `PassgenerationListComponent` select `vendorId`, `passFor` (`1`=Worker, `2`=Supervisor, `3`=Driver, `4`=Vehicle via `VehicleOthers`), date range, and submit `PassGeneration` (`PASS_GENERATION_TBL`, `gatePassStatus='REGISTERED'`). Unit approvers use `PassunitsecurityapprovalComponent` (`unitApproval='Approve'`, `submission='Security Pending'`). Central approvers use `PassapprovalComponent` / `PassapprovallistComponent`, which **generate a 6-digit `barCodeId` in Angular** (`getRandombarCode(6)`) and approve (`approvedStatus='Approve'`). `PassprintComponent` and `VehiclepassprintComponent` render badges using `ngx-barcode`. Security checkpoints scan barcodes in `PassunitsecurityBarcodeComponent` (main gate -> `PassTransactionServiceImpl` + `/insertAndUpdate` / `/checkOutUpdate`) and `PassunitsecurityComponent` (unit gate -> `UnitPassTransactionServiceImpl` + `PassGenerationScheduleServiceImpl`), while `PassentryComponent` and `PassunitsecurityEntryComponent` show entry/exit logs. `PassmultiunitapprovalComponent` duplicates entries into `MULTI_UNITPASS_TBL` & `PASS_GENERATION_TBL`.
* **Status:** **Active `PassGeneration` flow Completed (with SQL bug on `passFor=2` non-HQ queries & unguarded `getSingleResult`)**; **Legacy `labour-*` & `vehicle-*` pass routes/components are Pending/Stubs** (`LabourPassapprovalComponent`, `LabourPassgenerationComponent`, `VehiclePassrequestComponent`, `VehiclePassapprovalComponent`, `VehiclePassgenerationComponent`, and `vehicle-passrequest.service.ts` are Angular CLI placeholders or static mockups, even though `/vehiclepass*` routes are registered in `app-routing.module.ts` and `LabourPassController`/`DriverPassController`/`VehiclePassController` still sit in `biac-vehicle`).

### Feature 6: Fleet Statutory Compliance & Vehicle Management
* **Internal Flow:** `VehicleregistrationFormComponent` registers vehicles (`VEHICLEREG_TBL`), linked to compliance submodules (`Pollutioncertificate`, `Vehiclefitness`, `Vehicleinsurance`, `Vehiclepermit`, `Roadtax`) with uploaded PDF/image certificates. `ReportComponent`, `DocumentstatusFleetComponent`, and `StatutorydocumentsComponent` query `VehicleServiceImpl` native compliance SQL endpoints (`StatutoryDocStatus`, `StatutoryDocReport`, `VehicleDetailsReport`, `VehicleDocumentStatus`, `GetDocNotifications`). `VehiclemastersComponent` configures `VehicleTypeMaster`. `VehicleothersComponent` + `VehicleapplypassComponent` register miscellaneous vehicles (`passFor=4`) and opt-in drivers. `VendorbusesComponent` manages `VENDOR_BUSES_TBL` (partially superseded by `ContractAgency` where `vendorTypeMasterId=2`, causing case-sensitive `'Vendorbuses.model'` import errors across 15+ files).
* **Status:** **Operational with Severe Query Bugs** (hardcoded `23`/`56` dummy scores in `StatutoryDocStatus`, wrong `unit_id=1` in `PollutionExpired`, broken scalar subqueries in `VehicleDetailsReport`, `GatepassComponent`'s `ExportFormComponent` is an empty static HTML mockup).

### Feature 7: Vehicle RAG Inspection & Status
* **Internal Flow:** `Vehiclemasters` / `InspectionheadersComponent` (`VehicleParameters` + `VehicleInspectionMaster` max marks & effective dates) and `InspectionparamatersComponent` (`VehicleInspectionParameter`) define checklists. `VehicleinspectionComponent` scores each bus per year/period (`H1`/`H2` -> `VEHICLE_INSPECTION_TBL`). `RagstatusComponent`, `RagvehiclestatusComponent`, `RagvehiclestatuslistComponent`, and `RagstatusvehiclewiseComponent` visualize Red/Amber/Green scores and parameter breakdowns.
* **Status:** **Partially Broken.** `RagstatusComponent` hardcodes `this.selperiod = "H2"` overriding calculated `H1`/`H2`. `VehicleServiceImpl.RagStatus` hardcodes `vr.vendor_id=1`, and `RagStatusByUnit` filters `vi.not_applicable=1` and `vr.unit_id=1`. Meanwhile, 5 RAG sub-tab components (`vehicleinspection-exterior`, `-lights`, `-mandatory`, `-mechanical`, `-spares`) contain *Lorem Ipsum* placeholder HTML.

### Feature 8: Bus Route Masters, Shift Entry/Exit & Dashboards/Screener
* **Internal Flow:** Two parallel tracking modes exist in `VehicleServiceImpl`:
  1. **Hardware Reader Mode:** `VehiclestatusreportComponent`, `VehicleentryexiststatusComponent`, `VehiclestatusnotavailableComponent`, `SparevehicledetailsComponent`, `OthervehiclestatusComponent` query `tbl_department`, `tbl_employees`, and `tbl_events` (`id_reader=3` vs `!=3`).
  2. **Manual / Route Mode:** `RouteMasterComponent` (`route_master_tbl`), `RoutesRevisedComponent` (`revised_routes_tbl`), `VehiclestatusManualComponent`, `VehicleentryexiststatusManualComponent`, and `RouteTransController` (`route_trans_tbl`).
  * Live kiosks (`ScannerComponent` `/screener` and `MainScannerComponent` `/main-scanner`) pull telemetry from `deoscreenerapi.deoappscenter.com`, and `VisitorDashboardComponent` / `UnitDashboardComponent` mix `biacdashboards.deoappscenter.com` with hardcoded dummy data.
* **Status:** **Partially Implemented / Fragile.** `getAllDailyReport` & `getAllVehicleWiseReport` execute empty SQL (`""`); `DelayIncidentRegisterComponent`, `VehicleStatusReportDailyComponent`, and `VehicleWiseStatusReportComponent` are static HTML mockups with 11-line empty TS files; `VisitorDashboardComponent` hardcodes chart data; `VehiclestatusManualComponent` leaks a 15-second `setInterval`.

### Feature 9: Super-Admin Read-Only AI Admin Assistant (`biac-ai` & `ai-assistant`)
* **Internal Flow:** Logged-in Super Admins (`roleId == 174`, non-screener routes) see the floating Brandix FAB in `app.component.html` (`<app-ai-assistant>`). Clicking opens the frosted-glass drawer with a 4-card cross-module starter grid shuffled from a 24-prompt pool (`PROMPT_POOL`). Submitting a question sends `{ employeeId, question, history }` to `POST /biac-ai/chat` (bypassing `SpinnerInterceptor` via `/biac-ai/` URL match). FastAPI verifies `employee_tbl` (`role_id = 174`, `active_status = 'true'`), runs Gemini Step 1 (`SQLGenerationPlan`) against the cached 45-table sanitized catalog (`DOMAIN_HINTS` + `prompts.py`), validates SQL with `sql_guard.py` (with up to 1 repair pass), executes read-only (`SET SESSION TRANSACTION READ ONLY`, `MAX_EXECUTION_TIME = 10000ms`), and formats a grounded executive summary in Step 2. The Angular widget aligns the viewport to line 1 (`scrollToMessageTop`), streams the reply word-by-word with Markdown balancing, and transitions from **Show all** to **Copy** on finish.
* **Files:** `biacone/src/app/ai-assistant/{ai-assistant.component.{ts,html,css}, ai-assistant.service.ts}`, `spinner.interceptor.ts`, `app.component.html`, `environment*.ts`, and `biac-ai/app/{main,config,db,schema_catalog,sql_guard,prompts,ai_service}.py`.
* **Status:** **Completed for Local/Dev Execution; Phase 3 Production Deployment Pending.**
  * Angular dev build (`npx ng build`, Node `v14.21.3`) exits cleanly (`0`) with zero warnings inside `src/app/ai-assistant/*`.
  * `biac-ai` test suite has **162 collected tests** (`test_api.py` + `test_sql_guard.py`): `151` offline/DB unit & API tests verified passing in the latest offline run (`11` live Gemini integration tests exist separately in `test_api.py`).
  * Production deployment wiring (hosting Uvicorn behind Nginx/reverse proxy at `https://biacone.com/biac-ai/` and updating `ALLOWED_ORIGINS`) is pending.

---

## 11. Existing Implementation Status

| Status | Modules / Components / Endpoints |
|---|---|
| **Implemented & Active** | Auth Login/Reset/Menu (`biac-admin`), Org/Units/Employees/Roles/MasterData/Privileges, VMS Official/Foreigner/Interview/OneDay/OtherUnit/MultiUnit/Vehicle Pass + Approvals + Greylist, Vendor FirmReg/SecurityClearance/3-Stage Approvals/Staff, PassGeneration/UnitApproval/CentralApproval/BarcodePrint/Gate&UnitScanning, Fleet Compliance Docs & VehicleReg, RAG Headers/Parameters/Entry/Status, RouteMaster/RoutesRevised, Manual & Event Bus Reports, Screener & MainScanner UIs, **Super-Admin Read-Only AI Assistant (`biac-ai` FastAPI + `src/app/ai-assistant/` Angular UI, dev/local verified)** |
| **Partially Implemented** | Pass Lifecycle (`PassGeneration` works, legacy `LabourPass`/`DriverPass`/`VehiclePass` split & incomplete); Fleet Reporting (`StatutoryDocStatus` returns real counts + dummy `23`/`56`, `RagStatus` hardcodes `vendor_id=1`); `VisitorDashboardComponent` (API calls mixed with hardcoded chart series); `GatepassComponent` (`ImportFormComponent` active, `ExportFormComponent` unimplemented HTML mockup) |
| **Unimplemented / Stubs / Static Mockups** | `Admin`: `TransferAllComponent`, `CommonController`, `CommonServiceImpl`, `OrgAddressRepository`, `Privilege`, `User`/`Group`/`UserGroup` (no UI). `Pass`: `LabourPassapprovalComponent`, `LabourPassgenerationComponent`, `VehiclePassrequestComponent` (parent/form/list), `VehiclePassapprovalComponent`, `VehiclePassgenerationComponent`, `vehicle-passrequest.service.ts` (0 bytes). `Vehicle`: `DelayIncidentRegisterComponent`, `VehicleStatusReportDailyComponent`, `VehicleWiseStatusReportComponent`, `vehicleinspection-{exterior,lights,mandatory,mechanical,spares}` (*Lorem Ipsum*), `VehicleServiceImpl.getAllDailyReport`/`getAllVehicleWiseReport` (empty `""` SQL), `ConfigServiceImpl.getConfigType` & `updateVisitor` (`return null`). |

---

## 12. Pending Development Tasks

1. **Complete Pending UI Features & Wire Empty Stubs:** Replace static/CLI stubs for Employee/Vendor Transfer (`TransferAllComponent`), Export Vehicle Gatepass (`ExportFormComponent`), Delay Incident Register, Daily/Vehicle-wise Status Reports, and either complete or delete the dead `/vehiclepass*` & `/labour*` pass components.
2. **Real Driving License Verification (`biacone_tot_March16_26 - driving liceence`):** Commented-out Driving License regex validators in 7 components (`official`, `interview`, `onedaywork`, `vehiclegatepass`, `driver-form`, `supervisor-form`, `worker-form`) need proper optional/conditional DL validation rather than disabled regexes.
3. **Replace Dummy / Hardcoded Metrics:** Replace dummy chart arrays in `VisitorDashboardComponent`, dummy `23`/`56` in `VehicleRepository` & `VehicleServiceImpl.StatutoryDocStatus`, and hardcoded `H2` / `vendor_id=1` / `unit_id=1` filters in RAG calculations.
4. **Implement Server-Side Authentication & RBAC Enforcement:** Add Spring Security/JWT (or session tokens), password hashing (BCrypt), and route/API authorization instead of client-only `sessionStorage` + unused `AdminGuard`.
5. **Externalize File Storage:** Migrate multipart uploads from `context.getRealPath(...)` to persistent external storage (disk mount / S3 / Nginx static alias).
6. **Externalize Configuration & Secrets:** Move DB credentials, Gmail SMTP password, and InstaAlerts/Fast2SMS/mGage keys out of properties/source files into environment variables or secret vault config, and bring `.NET` `Dashboard`/`Screener` URLs into `environment*.ts`.
7. **Phase 3 Production Deployment of `biac-ai`:** Deploy `biac-ai` (`uvicorn app.main:app` or Gunicorn+Uvicorn workers) as a managed service on the server, proxy `https://biacone.com/biac-ai/` -> `http://127.0.0.1:8000/biac-ai/`, update `biac-ai/.env` `ALLOWED_ORIGINS` from `http://localhost:4200` to `https://biacone.com`, ensure production `DB_PASSWORD` / `GEMINI_API_KEY` are provisioned securely, and build `biacone` with `ng build --prod`.

---

## 13. Known Bugs and Limitations

### 13.1 Critical Backend Functional Bugs
1. **Rejection Still Marks Visitor `APPROVED` & Sends OTP SMS:** `VisitorServiceImpl.visitorApprove()` (`biac-vms/.../VisitorServiceImpl.java` L633–662, invoked by `VisitorController.visitorApprovalStatus`) unconditionally sets `visitor.setApproveStatus("APPROVED")` and sends an OTP SMS whenever `phoneNo.length() == 10`, *before* calling `approveStatusRemarksUpdatedByVisitorId(...)`. Even rejected visitors get an approval OTP SMS.
2. **Foreigner Document Upload Saves Filename Bytes Instead of File Contents:** `VisitorController.visitorStatusUpdationByDocument()` (`biac-vms/.../VisitorController.java` L223–247) writes `fileName.getBytes()`, `fileNames.getBytes()`, `fileNamess.getBytes()` instead of `visaUrl.getBytes()`, `passportUrl.getBytes()`, `cFormUrl.getBytes()`, corrupting every uploaded document.
3. **NullPointerException on Optional Interview Doc Upload:** `VisitorController.uploadInterViewDocument()` (L404–405) marks `documentUploadUrl` `required=false` then calls `.getOriginalFilename()` without a null check.
4. **SQL Syntax Error in Supervisor Pass Entry Report:** `PassGenerationServiceImpl.GetPassEntryDt()` (`biac-vehicle/.../PassGenerationServiceImpl.java` L441) omits `AND`: `where ... and pt.pass_for=2 pt.unit_id='...'`, throwing SQL syntax errors for non-unit-7 supervisors.
5. **RAG Compliance Queries Hardcode `vendor_id=1`, `unit_id=1`, & `not_applicable=1`:**
   * `VehicleServiceImpl.RagStatus()` (L387, 392, 397) filters `vr.vendor_id=1` inside the numerator subquery for *every* vendor.
   * `VehicleServiceImpl.RagStatusByUnit()` (L418) filters `vi.not_applicable=1` and `vr.unit_id=1`.
   * `VehicleServiceImpl.StatutoryDocStatus()` (L222) hardcodes `unit_id=1` inside `PollutionExpired`.
   * `VehicleServiceImpl.StatutoryDocReport()` (L231) misses `vendor_id =` in `RoadTaxNotSub`, counts `is_insurance_submitted` for `ValidInsureance`, and `VehicleDetailsReport()` (L244) uses scalar subqueries without `LIMIT 1` (fails if >1 doc row exists per vehicle).
6. **Wrong MySQL `STR_TO_DATE` Format (`%H:%s` instead of `%H:%i`):** `VehicleServiceImpl` (L612, 683, 703, 786, etc.) and `RouteTransServiceImpl` (L85) use `'%d-%m-%Y %H:%s'` (`%s` parses seconds, not minutes!).
7. **Employee Update Resets Password & Sleeps 5s:** `EmployeeServiceImpl.createEmployee()` (`biac-admin/.../EmployeeServiceImpl.java` L49–65) unconditionally overwrites `employee.setPassword("Biac@123")` on both creates and edits and executes `Thread.sleep(5000)`.
8. **Unreachable Branch in Org Search & Null Return Stubs:** `OrganizationServiceImpl.searchOrganizations` has duplicate `else if(fromDate != null && toDate != null)` making `between` unreachable; `ConfigServiceImpl.getConfigType` and `updateVisitor` return `null`.

### 13.2 Critical Security Vulnerabilities
1. **Widespread SQL Injection:** Native queries concatenate raw request parameters in `EmployeeServiceImpl.login` (L154–169), `ContractAgencyServiceImpl.GetValidateIDProof` (L244), `VehicleServiceImpl`, `PassGenerationServiceImpl`, `RouteTransServiceImpl`, and `VisitorServiceImpl`.
2. **Plaintext Credentials & Secrets in Repository:**
   * MySQL root credentials in `biac-admin`, `biac-vms`, `biac-vehicle` `application.properties` (lines 3–5).
   * Gmail SMTP password in `biac-admin/.../application.properties` (lines 15–16).
   * SMS credentials/API keys in `biac-vms/.../SMSUtil.java` (lines 44–45, 99, 159–160, 211) and `biac-vehicle/.../SMSUtil.java` (lines 36–37).
   * Unrelated Word document with WordPress login credentials committed in `biac-vms/src/main/webapp/files/documents/WebsiteModifications.doc`.
   * Passwords stored plaintext and emailed plaintext (`forgotPassword`).
3. **No Backend Auth / Open CORS:** Zero Spring Security; almost all controllers declare `@CrossOrigin(origins="*", allowedHeaders="*")`. All API endpoints are publicly callable without credentials.

### 13.3 Critical Frontend Bugs & Technical Debt
1. **Overwritten `approveStatus` Field:** In edit/submit flows, `official.component.ts` (L403–404; plus duplicate `approveStatus = ""` reset at L308–309), `foreigner.component.ts` (L242–243, 295–296), `interview.component.ts` (L289–290, 430–431), and `vehiclegatepass.component.ts` (L313–314, 409–410) assign `approveStatus = this.rejectedRemarks` right after setting `approveStatus = this.approvalStatus`.
2. **Broken HTTP URLs:** `securityclearance.service.ts` appends `'/    ' + firmRegId` (4 spaces); `firmregistrationstaff.service.ts` wraps `idnumber` in single quotes; `visitor.service.ts` constructs double slashes `//uploadInterviewDoc` and `//uploadDocument`; `privileges.service.ts` retains an unused `mockapi.io` test call (L28).
3. **Time & Approval Bugs:** `visitorapproval.component.ts` formats `HH:mmss` (L682, 694) without a second colon and passes `checkout` time as `status` (L695).
4. **Validation & Copy-Paste Bugs:**
   * `Validators.min` / `Validators.max` used instead of `minLength` / `maxLength` for phone/string fields (`role`, `official`, `foreigner`, `interview`, `onedaywork`, `vehiclegatepass`).
   * `role.component.ts` (L102–105): `String(null) == null` is always false, bypassing duplicate role checks.
   * `worker-form.component.ts` (L125): assigns `WorkerData.contractorDriverId` instead of `contractorWorkerId`.
   * `ragstatus.component.ts` (L26–38): overrides computed `H1`/`H2` with `this.selperiod = "H2"`.
5. **Memory Leak & Performance:** `vehiclestatus-manual.component.ts` (L35–49) overwrites its 15s `this.polling` handle with a 30s `setInterval`, leaking the 15s interval permanently; all modules are eagerly loaded in `AppModule`; Datatables fetch whole tables client-side.
6. **Build / Portability Breakage:**
   * **Case-Sensitive Import Errors:** 15+ TS files import `Vendorbuses.model` (capital `V`) whereas the file on disk is `vendorbuses.model.ts` (fails on Linux/Docker builds).
   * **Datasource JDBC Typo:** `biac-admin` and `biac-vehicle` `application.properties` (line 2) write `erverTimezone=UTC` (missing `s`), which fails if a driver enforces `serverTimezone`.
   * **Dual Bootstrap Conflict:** npm Bootstrap `4.4.1` CSS/JS mixed with CDN Bootstrap `5.3.3` in `index.html`.
   * **Repository Bloat:** 20 `src*.zip` backups (~2.5 GB), Node crash report, uploaded test media in Java `webapp/files/`, and stale `biac-admin/bin/` missing 5 newer classes (`VisitorDetailsNewApi`, `EmployeeResponse`, `ModuleMenuVO`, `ModuleSubMenuVO`, `SubMenuVO`).

---

## 14. Coding Standards and Conventions

### 14.1 Observed Patterns
* **Frontend Naming:** Mix of PascalCase, camelCase, and inconsistent spellings (`saftey`, `securityclearence`, `vehiclestatusnotavailable`, `vech_no`, `paramater`, `vendorDriverservices`, `firmegSerive`). `tslint.json` specifies `single` quotes, `140` max line length, `kebab-case` element selectors (`app-*`), yet components routinely use double quotes, `console.log`, and commented-out code blocks.
* **Backend Layering:** Strict `Controller -> Service (Interface) -> ServiceImpl -> Repository (JpaRepository)` 4-layer split across all 3 Java services. DTO/projection classes in `biac-vehicle` follow `M<Name>` naming (`MStatutorydt`, `MPassEntryDt`) mapped via `@SqlResultSetMapping` + `@ConstructorResult` on entity classes (`Vehicle.java`, `PassGeneration.java`, `ContractAgency.java`, `RouteTrans.java`, `VehicleReg.java`), while `biac-admin`/`biac-vms` use `<Name>VO` or `*Api` DTOs.
* **Timestamps & Deletion:** Soft toggles (`isActive`, `orgStatus`, `status`) predominate over physical `DELETE`; IST timestamps (`GMT+05:30`) are converted to `LocalTime.toString()` strings in many status/transaction tables.

---

## 15. Important Technical Dependencies

* **Runtime Requirements:**
  * Node.js / Angular CLI `~8.3.20` (compatible with TypeScript `~3.5.3` and `@angular-devkit/build-angular ^0.803.20`; currently verified working under Node `v14.21.3` via NVM, while Node 18+ typically requires `--openssl-legacy-provider`).
  * Java JDK `1.8` + Maven (or `./mvnw`).
  * Python `3.10+` (`biac-ai/venv`) for the FastAPI AI Assistant service (`uvicorn app.main:app --host 0.0.0.0 --port 8000`).
  * MySQL `5.x`/`8.x` (live local MySQL verified at `localhost:3306` / `biac` schema; `biac-admin` & `biac-vehicle` dev configs still carry `4100`).
  * External Servlet Container (Apache Tomcat 8.5/9) hosting `/biac-admin`, `/biac-vms`, `/biac-vehicle` contexts.
* **External Runtime Dependencies:**
  * Outbound HTTPS/HTTP access to Google Gemini API (`generativelanguage.googleapis.com` for `biac-ai`), `smtp.gmail.com:587`, `api.instaalerts.zone`, `www.fast2sms.com`, `mgage.solutions`.
  * Client reachability to `biacone.com`, `biacdashboards.deoappscenter.com`, `deoscreenerapi.deoappscenter.com`, plus CDNs `cdn.jsdelivr.net` (Bootstrap 5.3.3 / bootstrap-icons) and `cdnjs.cloudflare.com` (FontAwesome 4.7.0) in `src/index.html`.
  * External biometric/RFID software writing directly to `tbl_events`, `tbl_employees`, `tbl_department`, and `route_trans_tbl`.

---

## 16. Recommendations and Development Considerations

### 16.1 Immediate Stabilization Priorities (P0 — Safety & Correctness)
1. **Fix `VisitorController` foreigner upload** to write actual `MultipartFile.getBytes()` instead of filename bytes, and add null checks in `uploadInterViewDocument`.
2. **Fix `VisitorServiceImpl.visitorApprove`** (called by `VisitorController.visitorApprovalStatus`) so `Reject` never flips `approveStatus` to `"APPROVED"` or triggers an approval OTP SMS; fix the 4 frontend VMS forms overwriting `approveStatus` with `rejectedRemarks`.
3. **Fix broken SQL queries in `biac-vehicle`:**
   * Add missing `AND` in `PassGenerationServiceImpl.GetPassEntryDt` L441.
   * Fix `%H:%s` -> `%H:%i` in all MySQL `STR_TO_DATE` / `DATE_FORMAT` clauses.
   * Remove hardcoded `vr.vendor_id=1`, `vr.unit_id=1`, `not_applicable=1`, `23`/`56` in `VehicleServiceImpl`.
   * Fix `RagstatusComponent` (`selperiod = "H2"` override) and `WorkerFormComponent` (`contractorDriverId` typo).
4. **Fix broken frontend service URLs** (`securityclearance.service.ts` whitespace path, double slashes in `visitor.service.ts`, quotes in `firmregistrationstaff.service.ts`) and lowercase `Vendorbuses.model` imports for Linux builds.
5. **Fix `jdbc:...&serverTimezone=UTC` typo** (`erverTimezone`) in `biac-admin` and `biac-vehicle`.

### 16.2 Security & Architecture Hardening (P1)
1. **Rotate all exposed credentials immediately** (DB, Gmail app password, InstaAlerts, Fast2SMS, mGage) and move configuration to externalized Spring profiles / environment variables.
2. **Eliminate SQL Injection:** Convert every string-concatenated `em.createNativeQuery(...)` across all 3 services to parameterized queries (`:param` / `?1`).
3. **Implement Proper Auth & RBAC:** Replace plaintext login + `sessionStorage` with signed JWT (or Spring Session + `SecurityFilterChain`), BCrypt password hashing, unit/role-scoped endpoint authorization, and active Angular `CanActivate` route guards.
4. **Harden File Storage:** Replace `context.getRealPath(...)` with a configurable external upload directory mapped through a Spring `ResourceHandler` or Nginx static location.

### 16.3 Maintainability & Modernization Guidelines for Gemini 3.1 Pro (P2)
1. **Initialize Git & Clean Repo:** Initialize Git, ignore `target/`, `bin/`, `node_modules/`, `dist/`, remove the 20 `src*.zip` archives and committed uploaded media files (`WebsiteModifications.doc`, test photos/PDFs) from source directories after archiving safely.
2. **Schema Formalization:** Export the live production MySQL `biac` schema (`mysqldump --no-data`) including triggers, views, stored procedures, and seed data for `config_type_tbl`, `config_tbl`, `role`, `organization_tbl`—because **the current codebase relies heavily on pre-seeded `Config`/`Role`/`UnitID` magic IDs (`unitId=7`, `unitId=41`, `RoleID=174`, `menuId=35..37`)**.
3. **Before Editing Any Reporting Feature:** Confirm with the user whether `biacdashboards.deoappscenter.com` / `deoscreenerapi.deoappscenter.com` source code exists elsewhere, as those APIs power live Screener, Main Scanner, and Dashboard charts independently of the 3 Java WARs.
4. **Guardrails When Extending `biac-ai` & `src/app/ai-assistant/`:**
   * Keep TypeScript `~3.5.3` syntax rules in `biacone` (never introduce `?.` optional chaining or `??` nullish coalescing), preserve `.biac-ai-*` CSS scoping + `!important` `border-radius` overrides against Metronic, and never call `bypassSecurityTrustHtml` or `scrollIntoView()`.
   * Keep all `biac-ai/app/prompts.py` behavioral rules universal and module-agnostic (no hardcoded test phrases/plates), never weaken `sql_guard.py` (`BLOCKED_TABLES` / `BLOCKED_COLUMNS`), and re-run `.\venv\Scripts\pytest.exe -v` after any prompt/schema/guard change.

---

## PROJECT KNOWLEDGE TRANSFER COMPLETE — READY FOR GEMINI 3.1 PRO
