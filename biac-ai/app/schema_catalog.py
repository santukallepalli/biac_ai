"""Static schema allowlist loader with deny overlays, review gate, and offline DB introspection."""

from __future__ import annotations

import json
import logging
import re
import time
from dataclasses import dataclass, field
from pathlib import Path
from typing import Any

from sqlalchemy import text

from app.config import Settings, get_settings
from app.db import get_engine
from app.sql_guard import BLOCKED_COLUMNS, BLOCKED_TABLES

logger = logging.getLogger(__name__)

ALLOWED_SCHEMA_PATH = Path(__file__).resolve().parent / "allowed_schema.json"

CORE_TABLES_ORDER: tuple[str, ...] = (
    "organization_tbl",
    "employee_tbl",
    "role",
    "access_privilege",
    "config_tbl",
    "config_type_tbl",
    "visitor_tbl",
    "visiting_details",
    "visiting_schedule_tbl",
    "visitor_gate_transaction_tbl",
    "visitor_unit_transaction_tbl",
    "additional_visitor_tbl",
    "additional_visitor_gate_transaction_tbl",
    "additional_visitor_unit_transaction_tbl",
    "contract_agency_tbl",
    "contract_agency_staff_tbl",
    "security_clearance_tbl",
    "vendor_type_master_tbl",
    "contractor_worker_tbl",
    "contractor_supervisory_tbl",
    "contractor_driver_tbl",
    "pass_generation_tbl",
    "pass_generation_schedule_tbl",
    "pass_transaction_tbl",
    "unit_pass_transaction_tbl",
    "vehiclereg_tbl",
    "vehicle_type_master_tbl",
    "vehicle_insurance_tbl",
    "vehicle_fitness_tbl",
    "vehicle_permit_tbl",
    "vehicle_pollution_tbl",
    "vehicle_roadtax_tbl",
    "vehicle_parameters_tbl",
    "vehicle_inspection_parameter_tbl",
    "vehicle_inspection_master_tbl",
    "vehicle_inspection_tbl",
    "vehicle_others_tbl",
    "vendor_buses_tbl",
    "vehicle_tbl",
    "route_master_tbl",
    "revised_routes_tbl",
    "route_trans_tbl",
    "tbl_events",
    "tbl_employees",
    "tbl_department",
)

IGNORED_UTILITY_TABLES: frozenset[str] = frozenset(
    {
        "hibernate_sequence",
        "vehicle_insureancecsv",
        "vehicleroadtaxcsv",
    }
)

LEGACY_EMPTY_TABLES: frozenset[str] = frozenset(
    {
        "driver_pass_tbl",
        "groups",
        "labour_pass_tbl",
        "multi_unitpass_tbl",
        "user_group",
        "vehicle_pass_tbl",
        "vehicle_transaction_tbl",
        "vehicle_department_tbl",
        "vehicle_employee_tbl",
        "vehicle_events_tbl",
    }
)

HIDDEN_TABLES: frozenset[str] = (
    BLOCKED_TABLES | IGNORED_UTILITY_TABLES | LEGACY_EMPTY_TABLES
)

DOMAIN_HINTS_SECTIONS: dict[str, str] = {
    "admin": "- Admin & Lookups: `organization_tbl` = Units (`organization_id` = `unit_id`; `org_status = '1'` marks the 18 active tenant/manufacturing units, while `organization_id = 7` BIAC central park has `org_status = '0'`; `org_display_name` is ALWAYS `NULL` — match units via `organization_name` such as `'Brandix Apparel India 1'`, `'Brandix Apparel India 2'`, `'Brandix Apparel India 3'`, `'Brandix Intimate India Pvt Ltd'`, `'Teejay India Private Ltd'`, `'RIBEST RIBBONS AND BOWS INDIA PVT. LTD.'`, `'Brandix India Apparel City'` or `org_code` `'BAI 1'`, `'BAI 2'`, `'BAI 3'`, `'BII 4'`, `'Teejay'`, `'Ribbon'`, `'BIAC'`). NEVER join `tbl_department.id_department = organization_tbl.organization_id` (unrelated ID sequences; `tbl_department` only has `id_department`, `t_desc_department`, `istype` with values `'BAI-1'`, `'BAI-2'`, `'BAI-3'`, `'BII'`, `'TEEJAY'`, `'Ribbon'`). `employee_tbl` (`LOWER(active_status) = 'true'`, `role_id` -> `role.role_id`; `department_id` & `designation_id` resolve via `config_tbl.config_id` joined with `config_type_tbl`), `role` (`employee_tbl.role_id = role.role_id`, `status = '1'`), `access_privilege` (`access = '1'`/`'0'`, `role_id`, `module_id`/`sub_module_id`/`activity_id` -> `config_tbl.config_id`).",
    "visitor": "- Visitors (VMS) & Unregistered Visitor Vehicles: `visiting_details vd` -> `visiting_schedule_tbl vs` (`vd.visiting_details_id = vs.visiting_details_id`) -> `visitor_gate_transaction_tbl vgt` / `visitor_unit_transaction_tbl vut` (`vs.visiting_schedule_id = vgt.visiting_schedule_id` / `vut.visiting_schedule_id`; **never** join `vd.visiting_details_id` directly to `vgt.visiting_schedule_id`). `vd.visitor_id = visitor_tbl.visitor_id`. `visiting_details` has NO `create_date` column (use `visitor_tbl.create_date` or `vs.start_date`); `vgt` timestamps use `vgt.date` & `vgt.gate_checkin_and_checkout` (`vut`: `vut.date` & `vut.unit_checkin_and_checkout`). Typo: `vd.visting_company_id` = Unit `organization_id`; `whom_to_meet` = `employee_tbl.employee_id`. `vd.visitor_type` (`'1'`=Official/Domestic, `'2'`=Foreigner, `'3'`=Interview, `'4'`=1-Day/Temp Pass, `'5'`=Dedicated Vehicle Gate Pass) stores unregistered plates in `vech_no` (`!= ''` & `!= 'None'`) and vehicle type in `type_of_vech`, alongside `visitor_tbl.container_no`, `cleaner_name`, `idproof_type`, `visa_type`, `visa_expiry_date`. Group visitors: `additional_visitor_tbl.visitor_id = vd.visitor_id` (`vd.additional_visitor_additional_visitor_id` is always NULL), plus `additional_visitor_gate_transaction_tbl`, `additional_visitor_unit_transaction_tbl`. Gate/unit logs: `vgt.gate_status` (`'IN'`/`'OUT'`), `vut.units_status` (`'IN'`/`'OUT'`).",
    "pass": "- Passes: `pass_generation_tbl` (`passfor` `'1'`..`'4'`, `unit_approval`, `approved_status`; guard `passvalid_todate` outliers `< '2000-01-01'` or `> '2100-01-01'`) + `pass_generation_schedule_tbl` (`from_date`/`to_date` always NULL; use `gatepass_checkin`/`gatepass_checkout`, `gatepass_status`, `unit_status`) + `pass_transaction_tbl` (`pass_for` `1`..`4` in 2023-2025, legacy 2022 has NULL/0; `gate_status` `'IN'`/`'OUT'`; `unit_status` always NULL) + `unit_pass_transaction_tbl` (`unit_gate_status`). `pass_id` maps via `pass_for`/`passfor` (`1`=Worker `contractor_worker_tbl`, `2`=Supervisor `contractor_supervisory_tbl`, `3`=Driver `contractor_driver_tbl`, `4`=Vehicle `vehicle_others_tbl`).",
    "indexing": "- High-Volume Table Indexing Note: `tbl_events`, `pass_transaction_tbl`, `visitor_tbl`, `visiting_details`, `visiting_schedule_tbl`, `visitor_gate_transaction_tbl`, and `visitor_unit_transaction_tbl` are ONLY indexed on their PRIMARY KEY (no index on `date`/`create_date`/`visiting_schedule_id`). For recent-N queries, order by PRIMARY KEY `DESC` (`pass_transaction_id`, `visiting_details_id`, `visitor_gate_transaction_id`, `id_auto_events`) or pre-limit `vgt` (`ORDER BY visitor_gate_transaction_id DESC LIMIT 2000`) before joining to avoid 10s timeouts.",
    "vendor": "- Vendors & Contractor Staff: `contract_agency_tbl` (`contractor_id`=`vendor_id`; NO `is_active` column exists, `isapproved` is always `0`, `vendor_type` is always `NULL` — join `vendor_typemaster_id` -> `vendor_type_master_tbl`; `status` ONLY uses `'Approve'`/`'Reject'`/`''`/NULL and NEVER `'Active'`, so active/approved vendors = `status = 'Approve'`; stages `security_submission`, `clearance_submission`, `hod_admin_approval_submission`; guard `contract_license_expirydate` `< '2000-01-01'` or `> '2100-01-01'`). `vendor_typemaster_id` -> `vendor_type_master_tbl`; headcount in `contract_agency_staff_tbl`; refs in `security_clearance_tbl`. Contractor staff (`contractor_worker_tbl`, `contractor_driver_tbl`, `contractor_supervisory_tbl`) use `status` `'Active'`/`'InActive'` and `id_prooftype`; `contractor_driver_tbl` also tracks `driverid_licenseid_available` (`'true'`/`'false'`), `driverid_licenseid_validity` (guard `< '2000-01-01'`/`> '2100-01-01'`), `vehicle_no` (`driverid_type` is always NULL). `vehicle_others_tbl` (`vehicle_for`: `'1'`=Worker, `'2'`=Supervisor, `'3'`=Driver; `status` `'Active'`/`'InActive'`; has NO `vehicle_no` column—get `vehicle_reg_no` via `registration_id` -> `vehiclereg_tbl.vehiclereg_id`).",
    "fleet": "- Fleet Compliance & RAG Inspections: `vehiclereg_tbl vr` (`is_active = 1`) joins `vehicle_type_master_tbl vtm` safely via `CAST(vtm.vehicle_type_id AS CHAR) = vr.vehicle_type OR LOWER(vtm.vehicle_type) = LOWER(vr.vehicle_type)`, and joins `vehicle_insurance_tbl`, `vehicle_fitness_tbl`, `vehicle_permit_tbl`, `vehicle_pollution_tbl`, `vehicle_roadtax_tbl` via `vehiclereg_id` (guard `insurance_valid_upto REGEXP '^[0-9]{4}-[0-9]{2}-[0-9]{2}$'` and ignore outlier dates `< '2000-01-01'`). RAG: `vehicle_inspection_tbl vi` -> `vehiclereg_tbl vr` -> `vehicle_inspection_master_tbl vim` -> `vehicle_parameters_tbl vp` and `vehicle_inspection_parameter_tbl vip` (`vim.inspection_parameter_id = vip.inspection_parameter_id`). Filter `vi.not_applicable = 0`; ignore `root_id`; `year` (`'2012'`, `'2020'`-`'2023'`), `period` (`'H1'`, `'H2'`). Score = `(SUM(vi.obtained)/SUM(vim.max_marks))*100` (Red `<=40`, Amber `>40 AND <=80`, Green `>80`).",
    "routes": "- Routes, Operators, Shifts & RFID Events: `route_trans_tbl` = active manual bus route log (`26-10-2023` to `03-02-2025`; `id_reader`: `1`=IN, `2`=OUT [exits stop `2024-08-02`]; `trans_datetime` `'DD-MM-YYYY HH:MM:SS'`; `route_trans_tbl.unit_id` is 99.99% NULL — ALWAYS join `route_trans_tbl rt -> route_master_tbl rm (rt.route_id = rm.route_id) -> organization_tbl o (rm.unid_id = o.organization_id)`). `route_master_tbl` (`is_active = 1`, `unid_id` = Unit `organization_id`), `revised_routes_tbl` (`shift_id` `'1'`/`'2'`/`'3'`, `revised_date` VARCHAR `'DD-MM-YYYY'`; Shift A `05:00-11:00`, Shift B `12:00-17:00`, Shift C `18:00-23:59`). `tbl_events` = legacy automated RFID feed ending `04-05-2023` (zero rows after May 2023; ignore year-`2001` clock glitches; covers buses 58.6% and non-bus RFID vehicles 41.4%; `id_reader`: `3`=MG1 IN, `4`=MG1 OUT, `2`=MG2 OUT 1, `1`=MG2 OUT 2, `0`=panel; `dt_event_real` `'DD-MM-YYYY HH:MM:SS'`) joins `tbl_employees` (`id_emp_num = i_employee_num`; `COALESCE(e_visitor_disable, 0) = 0`, `t_fax` `'1'`=regular bus/`'2'`=spare/`'3'`=other, `t_first_name`=Vehicle No, `t_last_name`=Route No, `t_middle_name`=Vendor Name) and `tbl_department` (`id_department`, `t_desc_department`, `istype = 1`; distinct from `organization_tbl`). `vendor_buses_tbl` = legacy 2020 8-row list (active bus operators are in `contract_agency_tbl` with `vendor_typemaster_id = 2`).",
}

DOMAIN_HINTS = "\n".join(
    [
        "BIACONE Schema Relationships & Domain Rules (All 6 Modules):",
        DOMAIN_HINTS_SECTIONS["admin"],
        DOMAIN_HINTS_SECTIONS["visitor"],
        DOMAIN_HINTS_SECTIONS["pass"],
        DOMAIN_HINTS_SECTIONS["indexing"],
        DOMAIN_HINTS_SECTIONS["vendor"],
        DOMAIN_HINTS_SECTIONS["fleet"],
        DOMAIN_HINTS_SECTIONS["routes"],
    ]
)

# Verified module/domain table groups (strictly referencing tables in CORE_TABLES_ORDER).
_PRUNE_DOMAIN_GROUPS: dict[str, dict[str, Any]] = {
    "admin": {
        "tables": frozenset(
            {
                "organization_tbl",
                "employee_tbl",
                "role",
                "access_privilege",
                "config_tbl",
                "config_type_tbl",
            }
        ),
        "hint_section": "admin",
        "keywords": (
            "employee",
            "employees",
            "emp",
            "staff",
            "admin",
            "role",
            "roles",
            "privilege",
            "privileges",
            "permission",
            "permissions",
            "access_privilege",
            "department",
            "designation",
            "config",
            "organization",
            "organisation",
            "active unit",
            "active units",
            "unit list",
            "how many unit",
            "how many units",
            "list unit",
            "list units",
            "plant",
            "plants",
            "host",
            "whom to meet",
            "approver",
        ),
    },
    "visitor": {
        "tables": frozenset(
            {
                "visitor_tbl",
                "visiting_details",
                "visiting_schedule_tbl",
                "visitor_gate_transaction_tbl",
                "visitor_unit_transaction_tbl",
                "additional_visitor_tbl",
                "additional_visitor_gate_transaction_tbl",
                "additional_visitor_unit_transaction_tbl",
            }
        ),
        "hint_section": "visitor",
        "keywords": (
            "visitor",
            "visitors",
            "visit",
            "visits",
            "visiting",
            "guest",
            "guests",
            "appointment",
            "appointments",
            "checkin",
            "check-in",
            "check in",
            "checkout",
            "check-out",
            "check out",
            "maingate",
            "main gate",
            "gate entry",
            "night permission",
            "vip",
            "idproof",
            "id proof",
            "driving license",
            "driving licence",
            "aadhar",
            "passport",
            "visa",
            "container",
            "cleaner",
            "unregistered",
            "accompanying",
            "group visitor",
            "car",
            "cars",
            "bike",
            "bikes",
            "two wheeler",
            "two-wheeler",
            "lorry",
            "lorries",
            "van",
            "vans",
            "auto",
            "truck",
            "trucks",
            "delivery",
            "vehicle gate pass",
        ),
    },
    "pass": {
        "tables": frozenset(
            {
                "pass_generation_tbl",
                "pass_generation_schedule_tbl",
                "pass_transaction_tbl",
                "unit_pass_transaction_tbl",
                "vehicle_others_tbl",
                "vehiclereg_tbl",
            }
        ),
        "hint_section": "pass",
        "keywords": (
            "pass",
            "passes",
            "gatepass",
            "gatepasses",
            "gate pass",
            "gate passes",
            "pass_for",
            "passfor",
            "pass transaction",
            "pass generation",
            "swipe",
            "swipes",
            "card swipe",
            "worker pass",
            "driver pass",
            "supervisor pass",
            "vehicle pass",
        ),
    },
    "vendor": {
        "tables": frozenset(
            {
                "contract_agency_tbl",
                "contract_agency_staff_tbl",
                "security_clearance_tbl",
                "vendor_type_master_tbl",
                "contractor_worker_tbl",
                "contractor_supervisory_tbl",
                "contractor_driver_tbl",
                "config_tbl",
            }
        ),
        "hint_section": "vendor",
        "keywords": (
            "vendor",
            "vendors",
            "contractor",
            "contractors",
            "agency",
            "agencies",
            "contract agency",
            "worker",
            "workers",
            "labour",
            "labor",
            "supervisor",
            "supervisors",
            "supervisory",
            "driver",
            "drivers",
            "clearance",
            "clearances",
            "security clearance",
            "safety clearance",
            "hod",
            "license",
            "licence",
            "contract",
        ),
    },
    "fleet_core": {
        "tables": frozenset(
            {
                "vehiclereg_tbl",
                "vehicle_type_master_tbl",
                "vehicle_others_tbl",
                "vehicle_tbl",
            }
        ),
        "hint_section": "fleet",
        "keywords": (
            "fleet",
            "vehiclereg",
            "registered vehicle",
            "registered vehicles",
            "company vehicle",
            "vehicle type",
        ),
    },
    "fleet_compliance": {
        "tables": frozenset(
            {
                "vehiclereg_tbl",
                "vehicle_type_master_tbl",
                "vehicle_insurance_tbl",
                "vehicle_fitness_tbl",
                "vehicle_permit_tbl",
                "vehicle_pollution_tbl",
                "vehicle_roadtax_tbl",
            }
        ),
        "hint_section": "fleet",
        "keywords": (
            "insurance",
            "fitness",
            "permit",
            "permits",
            "pollution",
            "puc",
            "road tax",
            "roadtax",
            "road-tax",
            "compliance",
            "statutory",
            "expiry",
            "expired",
            "expiring",
            "valid upto",
            "validity",
            "renewal",
        ),
    },
    "fleet_rag": {
        "tables": frozenset(
            {
                "vehiclereg_tbl",
                "vehicle_type_master_tbl",
                "vehicle_inspection_tbl",
                "vehicle_inspection_master_tbl",
                "vehicle_inspection_parameter_tbl",
                "vehicle_parameters_tbl",
            }
        ),
        "hint_section": "fleet",
        "keywords": (
            "rag",
            "inspection",
            "inspections",
            "inspect",
            "parameter",
            "parameters",
            "score",
            "scores",
            "red",
            "amber",
            "green",
            "h1",
            "h2",
        ),
    },
    "bus_routes": {
        "tables": frozenset(
            {
                "route_master_tbl",
                "revised_routes_tbl",
                "route_trans_tbl",
                "vendor_buses_tbl",
                "contract_agency_tbl",
            }
        ),
        "hint_section": "routes",
        "keywords": (
            "bus",
            "buses",
            "busses",
            "route",
            "routes",
            "shift",
            "shifts",
            "shift a",
            "shift b",
            "shift c",
            "morning shift",
            "afternoon shift",
            "night shift",
            "revised",
            "cancelled route",
            "canceled route",
            "transport",
            "bus operator",
            "shuttle",
        ),
    },
    "rfid_events": {
        "tables": frozenset(
            {
                "tbl_events",
                "tbl_employees",
                "tbl_department",
            }
        ),
        "hint_section": "routes",
        "keywords": (
            "rfid",
            "event",
            "events",
            "tbl_events",
            "tbl_employees",
            "tbl_department",
            "spare bus",
            "mg1",
            "mg2",
            "id_reader",
            "scan",
            "scans",
            "2020",
            "2021",
            "2022",
            "2023",
            "legacy",
        ),
    },
}

_CROSS_MODULE_FALLBACK_PATTERNS: tuple[re.Pattern[str], ...] = (
    re.compile(r"\ball\s+modules\b", re.IGNORECASE),
    re.compile(r"\ball\s+tables\b", re.IGNORECASE),
    re.compile(r"\bacross\s+biacone\b", re.IGNORECASE),
    re.compile(r"\bexecutive\s+(?:overview|summary|dashboard)\b", re.IGNORECASE),
    re.compile(r"\beverything\s+today\b", re.IGNORECASE),
)

_VEHICLE_PLATE_RE = re.compile(r"\b[a-z]{2}\s*-?\s*\d{1,2}\s*-?\s*[a-z]{0,3}\s*-?\s*\d{3,4}\b", re.IGNORECASE)
_GENERAL_VEHICLE_TERMS_RE = re.compile(
    r"\b(?:vehicle|vehicles|vechil|vechile|vechicle|plate|number\s+plate)\b",
    re.IGNORECASE,
)

_GROUP_KEYWORD_REGEXES: dict[str, tuple[re.Pattern[str], ...]] = {
    group_key: tuple(
        re.compile(r"\b" + re.escape(kw) + r"\b", re.IGNORECASE)
        for kw in spec["keywords"]
    )
    for group_key, spec in _PRUNE_DOMAIN_GROUPS.items()
}


def _extract_matched_groups(text: str) -> tuple[set[str], set[str]]:
    """Return `(matched_group_keys, extra_explicit_tables)` for a normalized text."""
    matched_groups: set[str] = set()
    explicit_tables: set[str] = set()
    text_l = text.lower()

    for group_key, patterns in _GROUP_KEYWORD_REGEXES.items():
        if any(pat.search(text_l) for pat in patterns):
            matched_groups.add(group_key)

    for tbl_name in CORE_TABLES_ORDER:
        if re.search(r"\b" + re.escape(tbl_name) + r"\b", text_l):
            explicit_tables.add(tbl_name)
            for group_key, spec in _PRUNE_DOMAIN_GROUPS.items():
                if tbl_name in spec["tables"]:
                    matched_groups.add(group_key)

    # Cross-domain vehicle / registration plate questions span Visitor Gate Passes, Passes, and Registered Fleet,
    # unless explicitly scoped to unregistered/visitor vehicles or specific fleet/bus domains without a plate lookup.
    explicit_unreg_visitor = (
        "unregistered" in text_l
        or ("visitor" in matched_groups and not any(w in text_l for w in ("fleet", "registered", "contractor", "pass")))
    )
    specific_fleet_or_bus = bool(
        matched_groups & {"fleet_compliance", "fleet_rag", "fleet_core", "bus_routes", "rfid_events"}
    )
    if _VEHICLE_PLATE_RE.search(text_l):
        matched_groups.update({"visitor", "pass", "fleet_core"})
        explicit_tables.add("contractor_driver_tbl")
    elif _GENERAL_VEHICLE_TERMS_RE.search(text_l) and not explicit_unreg_visitor and not specific_fleet_or_bus:
        matched_groups.update({"visitor", "pass", "fleet_core"})

    # Visitor host lookups reference employee_tbl (`whom_to_meet`).
    if "visitor" in matched_groups and any(
        re.search(pat, text_l) for pat in (r"\bhost\b", r"\bwhom\b", r"\bmeet\b", r"\bemployee\b")
    ):
        explicit_tables.add("employee_tbl")

    return matched_groups, explicit_tables


def normalize_reviewed_exclusions(
    raw_exclusions: object,
) -> tuple[dict[str, frozenset[str]], frozenset[str]]:
    """Normalize `reviewed_exclusions` JSON object into per-table and global column sets."""
    per_table: dict[str, frozenset[str]] = {}
    global_cols: set[str] = set()
    if not isinstance(raw_exclusions, dict):
        return per_table, frozenset()

    for tbl_key, cols in raw_exclusions.items():
        tbl_l = str(tbl_key).strip().lower()
        if not isinstance(cols, (list, tuple, set, frozenset)):
            continue
        cleaned = {str(c).strip().lower() for c in cols if str(c).strip()}
        if not cleaned:
            continue
        if tbl_l in {"*", "__global__", "global"}:
            global_cols.update(cleaned)
        else:
            per_table[tbl_l] = frozenset(cleaned)

    return per_table, frozenset(global_cols)


def _clean_plain_data_type(data_type: object) -> str:
    """Extract plain MySQL data type (never `enum(...)` or parenthesized width) for sqlglot."""
    raw = str(data_type or "varchar").strip()
    base = raw.split("(")[0].strip().upper()
    if not base or base in {"ENUM", "SET"}:
        return "VARCHAR"
    return base


def load_live_schema(
    cfg: Settings | None = None,
) -> dict[str, dict[str, dict[str, Any]]]:
    """Introspect live MySQL `INFORMATION_SCHEMA.COLUMNS` strictly for offline export/drift tools."""
    settings = cfg or get_settings()
    engine = get_engine(settings)
    query = text(
        """
        SELECT TABLE_NAME, COLUMN_NAME, DATA_TYPE, COLUMN_TYPE, COLUMN_KEY
        FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = :db_name
        ORDER BY TABLE_NAME, ORDINAL_POSITION
        """
    )

    with engine.connect() as conn:
        try:
            conn.exec_driver_sql("SET SESSION TRANSACTION READ ONLY")
            rows = conn.execute(query, {"db_name": settings.DB_NAME}).mappings().all()
        finally:
            conn.rollback()

    tables: dict[str, dict[str, dict[str, Any]]] = {}
    for row in rows:
        tbl = str(row["TABLE_NAME"]).lower()
        col = str(row["COLUMN_NAME"]).lower()
        dtype = _clean_plain_data_type(row["DATA_TYPE"]).lower()
        col_type = str(row["COLUMN_TYPE"] or dtype).lower()
        col_key = str(row["COLUMN_KEY"] or "")

        if tbl in HIDDEN_TABLES:
            continue
        if col in BLOCKED_COLUMNS:
            continue

        tables.setdefault(tbl, {})[col] = {
            "data_type": dtype,
            "column_type": col_type,
            "pk": col_key == "PRI",
        }

    return {t: c for t, c in tables.items() if c}


def load_allowed_schema_file(schema_path: Path | None = None) -> dict[str, Any]:
    """Load raw JSON allowlist from `app/allowed_schema.json`."""
    target = schema_path or ALLOWED_SCHEMA_PATH
    if not target.exists():
        raise FileNotFoundError(
            f"Static schema allowlist file not found at {target}. "
            "Run `python scripts/export_allowed_schema.py` first."
        )
    data = json.loads(target.read_text(encoding="utf-8"))
    if not isinstance(data, dict) or not isinstance(data.get("tables"), dict):
        raise ValueError(f"Invalid allowed_schema.json format at {target}.")
    return data


def enforce_reviewed_schema_gate(
    schema_data: dict[str, Any],
    settings: Settings,
) -> str:
    """Warn on DRAFT static schema and raise RuntimeError if REQUIRE_REVIEWED_SCHEMA is True."""
    status_val = str(schema_data.get("_status", "DRAFT")).strip().upper() or "DRAFT"
    if status_val != "REVIEWED":
        logger.warning(
            "Static schema allowlist status is '%s' (not 'REVIEWED'). "
            "Human review of scripts/allowed_schema_review.txt and app/allowed_schema.json is required before production.",
            status_val,
        )
        if getattr(settings, "REQUIRE_REVIEWED_SCHEMA", False):
            raise RuntimeError(
                f"Startup refused: REQUIRE_REVIEWED_SCHEMA=True requires allowed_schema.json `_status` == 'REVIEWED' (found '{status_val}')."
            )
    return status_val


def build_sqlglot_schema_and_overlays(
    schema_path: Path | None = None,
) -> tuple[dict[str, dict[str, str]], dict[str, frozenset[str]], frozenset[str]]:
    """Return `(sqlglot_schema, per_table_exclusions, global_exclusions)` with deny overlays applied."""
    raw = load_allowed_schema_file(schema_path)
    per_table_excl, global_excl = normalize_reviewed_exclusions(
        raw.get("reviewed_exclusions", {})
    )
    sqlglot_schema: dict[str, dict[str, str]] = {}

    for tbl_name, cols in raw["tables"].items():
        tbl_l = str(tbl_name).strip().lower()
        if not tbl_l or tbl_l in HIDDEN_TABLES or not isinstance(cols, dict):
            continue
        tbl_excl = per_table_excl.get(tbl_l, frozenset())
        col_map: dict[str, str] = {}
        for col_name, meta in cols.items():
            col_l = str(col_name).strip().lower()
            if not col_l:
                continue
            if col_l in BLOCKED_COLUMNS or col_l in tbl_excl or col_l in global_excl:
                continue
            dtype = meta.get("data_type", "varchar") if isinstance(meta, dict) else "varchar"
            col_map[col_l] = _clean_plain_data_type(dtype)
        if col_map:
            sqlglot_schema[tbl_l] = col_map

    return sqlglot_schema, per_table_excl, global_excl


@dataclass
class SchemaCatalogData:
    """Cached representation of sanitized database tables, columns, and overlays."""

    tables: dict[str, list[str]] = field(default_factory=dict)
    raw_tables: dict[str, dict[str, dict[str, Any]]] = field(default_factory=dict)
    reviewed_exclusions: dict[str, frozenset[str]] = field(default_factory=dict)
    global_exclusions: frozenset[str] = field(default_factory=frozenset)
    auth_lookup_tables: dict[str, list[str]] = field(default_factory=dict)
    status: str = "DRAFT"
    loaded_at: float = 0.0

    @property
    def table_count(self) -> int:
        return len(self.tables)

    def to_sqlglot_schema(self) -> dict[str, dict[str, str]]:
        """Build plain-type schema dictionary suitable for sqlglot `qualify()`."""
        return {
            tbl: {
                col: _clean_plain_data_type(meta.get("data_type", "varchar"))
                for col, meta in cols.items()
            }
            for tbl, cols in self.raw_tables.items()
        }

    def filter_by_tables(
        self,
        allowed_tables: set[str] | frozenset[str] | None,
    ) -> "SchemaCatalogData":
        """Return an uncached schema slice restricted to allowed_tables (never mutates self)."""
        if allowed_tables is None:
            return self
        normalized = frozenset(
            str(name).strip().lower() for name in allowed_tables if str(name).strip()
        )
        return SchemaCatalogData(
            tables={
                tbl: list(cols)
                for tbl, cols in self.tables.items()
                if tbl.lower() in normalized
            },
            raw_tables={
                tbl: dict(cols)
                for tbl, cols in self.raw_tables.items()
                if tbl.lower() in normalized
            },
            reviewed_exclusions={
                tbl: excl
                for tbl, excl in self.reviewed_exclusions.items()
                if tbl.lower() in normalized
            },
            global_exclusions=self.global_exclusions,
            auth_lookup_tables={
                tbl: list(cols)
                for tbl, cols in self.auth_lookup_tables.items()
                if tbl.lower() in normalized
            },
            status=self.status,
            loaded_at=self.loaded_at,
        )

    def render_prompt(
        self,
        *,
        unit_scope_id: int | None = None,
        domain_sections: tuple[str, ...] | None = None,
    ) -> str:
        """Render concise sanitized table/column definitions plus BIACONE domain hints."""
        priority_idx = {name: i for i, name in enumerate(CORE_TABLES_ORDER)}
        ordered_names = sorted(
            self.tables.keys(),
            key=lambda name: (priority_idx.get(name, len(CORE_TABLES_ORDER)), name),
        )

        lines: list[str] = ["Sanitized MySQL Schema (`biac` database):"]
        for tbl_name in ordered_names:
            cols = self.tables[tbl_name]
            lines.append(f"- {tbl_name}: {', '.join(cols)}")

        lines.append("")
        if domain_sections is None:
            lines.append(DOMAIN_HINTS)
        else:
            included = set(domain_sections) | {"admin", "indexing"}
            lines.append("BIACONE Schema Relationships & Domain Rules (Relevant Modules):")
            for section_key, section_text in DOMAIN_HINTS_SECTIONS.items():
                if section_key in included:
                    lines.append(section_text)

        if unit_scope_id is not None:
            lines.append("")
            lines.append(
                f"MANDATORY UNIT-LEVEL RBAC SCOPE (unit_id = {int(unit_scope_id)}):\n"
                f"- You may ONLY query tables explicitly listed in the schema above.\n"
                f"- Every query MUST be strictly scoped to unit {int(unit_scope_id)}:\n"
                f"  * Direct tables with `unit_id`: add `<alias>.unit_id = {int(unit_scope_id)}`.\n"
                f"  * `visiting_details`: add `<alias>.visting_company_id = {int(unit_scope_id)}`.\n"
                f"  * `route_master_tbl`: add `<alias>.unid_id = {int(unit_scope_id)}`.\n"
                f"  * `organization_tbl`: add `<alias>.organization_id = {int(unit_scope_id)}`.\n"
                f"  * Child tables without direct unit columns MUST INNER JOIN their parent scoped to {int(unit_scope_id)}: "
                "`visitor_tbl` -> `visiting_details`/`visitor_gate_transaction_tbl`/`visitor_unit_transaction_tbl`, "
                "`visiting_schedule_tbl` -> `visiting_details`/`visitor_gate_transaction_tbl`/`visitor_unit_transaction_tbl`, "
                "`additional_visitor_tbl` -> `visiting_details`/`additional_visitor_gate_transaction_tbl`/`additional_visitor_unit_transaction_tbl`, "
                "`security_clearance_tbl` -> `contract_agency_tbl`, "
                "`vehicle_inspection_tbl` -> `vehiclereg_tbl`, "
                "`route_trans_tbl` -> `route_master_tbl` (`unid_id = "
                f"{int(unit_scope_id)}`).\n"
                "- Do NOT use OR conditions, !=, NOT IN, or subqueries targeting any other unit ID."
            )
        return "\n".join(lines)


def prune_schema_for_question(
    catalog: SchemaCatalogData,
    question: str,
    *,
    history: list[dict[str, str]] | None = None,
    allowed_tables: set[str] | frozenset[str] | None = None,
    enabled: bool = True,
    threshold: int = 12,
) -> tuple[SchemaCatalogData, bool, tuple[str, ...] | None]:
    """Filter catalog strictly to RBAC-allowed tables first, then prune by question keywords.

    Returns `(effective_catalog, was_pruned, domain_sections)`. Falls back safely to the
    full RBAC-permitted `rbac_catalog` whenever pruning is disabled, permitted tables are
    already small (`<= threshold`), the question has zero module matches, or the question is
    broadly cross-module.
    """
    rbac_catalog = catalog.filter_by_tables(allowed_tables)
    if not enabled or rbac_catalog.table_count <= max(1, int(threshold)):
        return rbac_catalog, False, None

    q_clean = " ".join(str(question or "").split())
    if any(pat.search(q_clean) for pat in _CROSS_MODULE_FALLBACK_PATTERNS):
        return rbac_catalog, False, None

    matched_groups, explicit_tables = _extract_matched_groups(q_clean)

    # Inherit topic from recent history turns for short follow-ups that omit module nouns.
    if not matched_groups and not explicit_tables and history:
        recent_texts = [
            str(item.get("content", ""))
            for item in history[-4:]
            if isinstance(item, dict) and str(item.get("content", "")).strip()
        ]
        if recent_texts:
            matched_groups, explicit_tables = _extract_matched_groups(" ".join(recent_texts))

    if (not matched_groups and not explicit_tables) or len(matched_groups) >= 5:
        return rbac_catalog, False, None

    selected_tables: set[str] = {"organization_tbl"} | explicit_tables
    for group_key in matched_groups:
        selected_tables.update(_PRUNE_DOMAIN_GROUPS[group_key]["tables"])

    # Strictly intersect against RBAC-permitted tables (never expand beyond RBAC).
    permitted_keys = set(rbac_catalog.tables.keys())
    selected_tables &= permitted_keys

    if len(selected_tables) <= 1 or len(selected_tables) >= rbac_catalog.table_count:
        return rbac_catalog, False, None

    section_keys = tuple(
        key
        for key in DOMAIN_HINTS_SECTIONS
        if any(_PRUNE_DOMAIN_GROUPS[g]["hint_section"] == key for g in matched_groups)
    )
    pruned_catalog = rbac_catalog.filter_by_tables(selected_tables)
    return pruned_catalog, True, section_keys


class SchemaCatalogService:
    """Loads, validates, and caches schema metadata strictly from `app/allowed_schema.json`."""

    def __init__(self, schema_path: Path | None = None) -> None:
        self._schema_path = schema_path
        self._cache: SchemaCatalogData | None = None

    def clear_cache(self) -> None:
        self._cache = None

    def get_catalog(
        self,
        *,
        force_refresh: bool = False,
        settings: Settings | None = None,
        schema_path: Path | None = None,
    ) -> SchemaCatalogData:
        """Return cached static schema catalog or reload from `allowed_schema.json`."""
        cfg = settings or get_settings()
        target_path = schema_path or self._schema_path or ALLOWED_SCHEMA_PATH
        now = time.monotonic()

        if (
            not force_refresh
            and self._cache is not None
            and (now - self._cache.loaded_at) < cfg.SCHEMA_CACHE_TTL_SECONDS
        ):
            enforce_reviewed_schema_gate({"_status": self._cache.status}, cfg)
            return self._cache

        raw_data = load_allowed_schema_file(target_path)
        status_val = enforce_reviewed_schema_gate(raw_data, cfg)
        per_table_excl, global_excl = normalize_reviewed_exclusions(
            raw_data.get("reviewed_exclusions", {})
        )

        tables_display: dict[str, list[str]] = {}
        sanitized_raw: dict[str, dict[str, dict[str, Any]]] = {}

        for tbl_name, cols in raw_data["tables"].items():
            tbl_l = str(tbl_name).strip().lower()
            if not tbl_l or tbl_l in HIDDEN_TABLES or not isinstance(cols, dict):
                continue
            tbl_excl = per_table_excl.get(tbl_l, frozenset())

            col_descriptions: list[str] = []
            col_meta_map: dict[str, dict[str, Any]] = {}
            for col_name, meta in cols.items():
                col_l = str(col_name).strip().lower()
                if not col_l:
                    continue
                if col_l in BLOCKED_COLUMNS or col_l in tbl_excl or col_l in global_excl:
                    continue
                if isinstance(meta, dict):
                    dtype = _clean_plain_data_type(meta.get("data_type", "varchar")).lower()
                    col_type = str(meta.get("column_type") or dtype).lower()
                    is_pk = bool(meta.get("pk", False))
                else:
                    dtype = "varchar"
                    col_type = "varchar"
                    is_pk = False

                suffix = " PK" if is_pk else ""
                col_descriptions.append(f"{col_l}({dtype}{suffix})")
                col_meta_map[col_l] = {
                    "data_type": dtype,
                    "column_type": col_type,
                    "pk": is_pk,
                }

            if col_descriptions:
                tables_display[tbl_l] = col_descriptions
                sanitized_raw[tbl_l] = col_meta_map

        auth_tables = raw_data.get("auth_lookup_tables", {})
        if not isinstance(auth_tables, dict):
            auth_tables = {}

        self._cache = SchemaCatalogData(
            tables=tables_display,
            raw_tables=sanitized_raw,
            reviewed_exclusions=per_table_excl,
            global_exclusions=global_excl,
            auth_lookup_tables=auth_tables,
            status=status_val,
            loaded_at=now,
        )
        logger.info(
            "Loaded static schema catalog (%s) with %d tables",
            status_val,
            len(tables_display),
        )
        return self._cache


schema_catalog_service = SchemaCatalogService()
