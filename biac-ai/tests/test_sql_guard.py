"""Comprehensive unit tests for `app.sql_guard`."""

import pytest
from sqlglot import parse_one

from app.sql_guard import (
    BLOCKED_COLUMNS,
    BLOCKED_TABLES,
    SQLValidationError,
    validate_sql,
)


def test_allows_valid_select_and_injects_limit():
    sql = "SELECT organization_id, organization_name, org_code FROM organization_tbl WHERE org_status = '1'"
    validated = validate_sql(sql)
    assert validated.endswith("LIMIT 50")


def test_allows_select_with_existing_limit_and_clamps_high_limit():
    low = validate_sql("SELECT organization_id FROM organization_tbl LIMIT 10")
    assert low.endswith("LIMIT 10")

    high = validate_sql("SELECT visitor_id FROM visitor_tbl LIMIT 500")
    assert high.endswith("LIMIT 100")

    offset_high = validate_sql("SELECT visitor_id FROM visitor_tbl LIMIT 20, 500")
    assert parse_one(offset_high, read="mysql") == parse_one(
        "SELECT visitor_id FROM visitor_tbl LIMIT 20, 100",
        read="mysql",
    )


def test_allows_with_cte_select_and_trailing_semicolon():
    sql = """
    -- Check active unit counts
    WITH active_units AS (
        SELECT organization_id, org_code
        FROM organization_tbl
        WHERE org_status = '1'
    )
    SELECT organization_id, org_code FROM active_units;
    """
    validated = validate_sql(sql)
    assert validated.startswith("WITH active_units")
    assert validated.endswith("LIMIT 50")
    assert ";" not in validated


def test_allows_count_star_aggregate_without_forcing_limit():
    sql = "SELECT COUNT(*) AS active_units FROM organization_tbl WHERE org_status = '1'"
    validated = validate_sql(sql)
    assert validated == sql


def test_group_by_aggregate_gets_limit_injected():
    sql = "SELECT unit_id, COUNT(*) AS emp_cnt FROM employee_tbl GROUP BY unit_id"
    validated = validate_sql(sql)
    assert validated.endswith("LIMIT 50")


def test_allows_string_literals_and_arithmetic_multiplication():
    sql = "SELECT visitor_id, status, 2 * 3 AS calc FROM visitor_tbl WHERE status = 'OUT' AND approve_status != 'update-pending' LIMIT 5"
    validated = validate_sql(sql)
    assert "LIMIT 5" in validated


def test_allows_regexp_and_rag_percentage_formulas():
    sql_regexp = (
        "SELECT vehicle_insurance_id, insurance_valid_upto "
        "FROM vehicle_insurance_tbl "
        "WHERE insurance_valid_upto REGEXP '^[0-9]{4}-[0-9]{2}-[0-9]{2}$'"
    )
    assert validate_sql(sql_regexp).endswith("LIMIT 50")

    sql_rag = (
        "WITH scores AS ("
        "SELECT vi.vehiclereg_id, (SUM(vi.obtained) / SUM(vim.max_marks)) * 100 AS rag_pct "
        "FROM vehicle_inspection_tbl vi "
        "JOIN vehicle_inspection_master_tbl vim ON vi.inspection_master_id = vim.inspection_master_id "
        "WHERE vi.not_applicable = 0 AND vi.year = '2023' AND vi.period = 'H1' "
        "GROUP BY vi.vehiclereg_id"
        ") "
        "SELECT COUNT(*) AS cnt FROM scores"
    )
    assert validate_sql(sql_rag).startswith("WITH scores AS")


@pytest.mark.parametrize(
    "bad_sql",
    [
        "DELETE FROM visitor_tbl WHERE visitor_id = 1",
        "UPDATE employee_tbl SET role_id = 174 WHERE employee_id = 1",
        "INSERT INTO role (role_name) VALUES ('hacked')",
        "DROP TABLE visitor_tbl",
        "ALTER TABLE employee_tbl ADD COLUMN hack INT",
        "TRUNCATE TABLE tbl_events",
        "CREATE TABLE test_x (id INT)",
        "REPLACE INTO role VALUES (1, 'x', 'x', '1')",
        "CALL some_proc()",
        "SHOW TABLES",
        "SET @a = 1",
        "SELECT 1 INTO OUTFILE '/tmp/out.txt'",
        "SELECT 1 INTO DUMPFILE '/tmp/out.txt'",
        "SELECT * FROM organization_tbl",
        "SELECT (*) FROM organization_tbl",
        "SELECT employee_id FROM (SELECT * FROM employee_tbl) sub",
        "SELECT o.* FROM organization_tbl o",
        "SELECT organization_id, * FROM organization_tbl",
        "SELECT 1; DROP TABLE visitor_tbl;",
        "SELECT 1 /*!50000 UNION SELECT 2 */",
    ],
)
def test_blocks_mutations_stacked_select_star_and_admin_commands(bad_sql: str):
    with pytest.raises(SQLValidationError):
        validate_sql(bad_sql)


@pytest.mark.parametrize("col", sorted(BLOCKED_COLUMNS))
def test_blocks_every_sensitive_column(col: str):
    sql = f"SELECT {col} FROM visitor_tbl LIMIT 5"
    with pytest.raises(SQLValidationError) as exc_info:
        validate_sql(sql)
    assert exc_info.value.code == "blocked_column"


@pytest.mark.parametrize("col", ["password", "otp", "aadhar_number", "mobile", "t_codepin"])
def test_blocks_backticked_and_qualified_sensitive_columns(col: str):
    with pytest.raises(SQLValidationError):
        validate_sql(f"SELECT e.`{col}` FROM employee_tbl e")
    with pytest.raises(SQLValidationError):
        validate_sql(f"SELECT first_name FROM employee_tbl WHERE {col} IS NOT NULL")


@pytest.mark.parametrize("tbl", sorted(BLOCKED_TABLES))
def test_blocks_sensitive_tables(tbl: str):
    with pytest.raises(SQLValidationError) as exc_info:
        validate_sql(f"SELECT 1 FROM {tbl}")
    assert exc_info.value.code == "blocked_table"


@pytest.mark.parametrize(
    "scratch_tbl",
    ["hibernate_sequence", "vehicle_insureancecsv", "vehicleroadtaxcsv"],
)
def test_blocks_scratch_and_utility_tables(scratch_tbl: str):
    assert scratch_tbl in BLOCKED_TABLES
    with pytest.raises(SQLValidationError) as exc_info:
        validate_sql(f"SELECT 1 FROM {scratch_tbl}")
    assert exc_info.value.code == "blocked_table"


def test_blocks_system_schemas_and_sleep_functions():
    with pytest.raises(SQLValidationError):
        validate_sql("SELECT table_name FROM information_schema.tables")
    with pytest.raises(SQLValidationError):
        validate_sql("SELECT SLEEP(5)")


@pytest.mark.parametrize(
    "allowed_sql",
    [
        "SELECT visitor_id, idproof_type FROM visitor_tbl LIMIT 10",
        "SELECT contractor_driver_id, id_prooftype FROM contractor_driver_tbl LIMIT 10",
        "SELECT contractor_worker_id, id_prooftype FROM contractor_worker_tbl LIMIT 10",
        "SELECT contractor_supervisory_id, id_prooftype, visa_type FROM contractor_supervisory_tbl LIMIT 10",
        "SELECT visitor_id, visa_type, visa_expiry_date FROM visitor_tbl LIMIT 10",
    ],
)
def test_allows_non_pii_category_and_expiry_columns(allowed_sql: str):
    validated = validate_sql(allowed_sql)
    assert validated.endswith("LIMIT 10")


@pytest.mark.parametrize(
    "blocked_sql",
    [
        "SELECT idproof_number FROM visitor_tbl LIMIT 10",
        "SELECT id_proofno FROM contractor_driver_tbl LIMIT 10",
        "SELECT visa_number FROM visitor_tbl LIMIT 10",
        "SELECT aadhar_number FROM visitor_tbl LIMIT 10",
        "SELECT passport_number FROM visitor_tbl LIMIT 10",
        "SELECT barcode_id FROM pass_generation_tbl LIMIT 10",
        "SELECT contract_license_no FROM contract_agency_tbl LIMIT 10",
    ],
)
def test_still_blocks_sensitive_id_numbers_barcodes_and_licenses(blocked_sql: str):
    with pytest.raises(SQLValidationError) as exc_info:
        validate_sql(blocked_sql)
    assert exc_info.value.code == "blocked_column"


@pytest.mark.parametrize(
    "replace_select_sql",
    [
        "SELECT vehicle_reg_no, is_active FROM vehiclereg_tbl WHERE UPPER(REPLACE(vehicle_reg_no, ' ', '')) = 'AP09CA6830' LIMIT 10",
        "SELECT vech_no, type_of_vech FROM visiting_details WHERE UPPER(REPLACE(vech_no, ' ', '')) = 'AP09CA6830' LIMIT 10",
        "SELECT vech_no, type_of_vech FROM visiting_details WHERE UPPER(REPLACE (vech_no, ' ', '')) = 'AP09CA6830' LIMIT 10",
        (
            "SELECT 'Registered Fleet' AS source_type, vehicle_reg_no AS plate FROM vehiclereg_tbl "
            "WHERE UPPER(REPLACE(vehicle_reg_no, ' ', '')) = 'AP09CA6830' "
            "UNION ALL "
            "SELECT 'Visitor Gate Pass' AS source_type, vech_no AS plate FROM visiting_details "
            "WHERE UPPER(REPLACE(vech_no, ' ', '')) = 'AP09CA6830' LIMIT 20"
        ),
    ],
)
def test_allows_scalar_replace_string_function_in_select_and_union(replace_select_sql: str):
    validated = validate_sql(replace_select_sql)
    assert "REPLACE" in validated.upper()


@pytest.mark.parametrize(
    "replace_dml_sql",
    [
        "REPLACE INTO vehiclereg_tbl (vehicle_reg_no) VALUES ('AP09CA6830')",
        "REPLACE vehiclereg_tbl SET is_active = 0",
        "SELECT 1; REPLACE INTO visitor_tbl VALUES (1)",
        "WITH cte AS (SELECT 1) REPLACE INTO vehiclereg_tbl (vehicle_reg_no) VALUES ('X')",
    ],
)
def test_strictly_blocks_replace_dml_statements(replace_dml_sql: str):
    with pytest.raises(SQLValidationError):
        validate_sql(replace_dml_sql)
