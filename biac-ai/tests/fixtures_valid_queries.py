"""Golden valid BIACONE SQL query corpus captured before Run A `sql_guard` rewrite.

Live-captured queries: 37
Supplemental query shapes: 9
Total deduplicated queries: 46
All concrete plates/identifiers have been scrubbed to synthetic placeholders."""

LIVE_CAPTURED_COUNT = 37
SUPPLEMENTAL_COUNT = 9

VALID_QUERY_CORPUS: list[dict[str, str]] = [{'source': 'live_captured',
  'question': 'i want active vendors only',
  'sql': 'SELECT c.contractor_id, c.firmname, c.name_of_owner, c.nature_of_contractwork, '
         'c.from_date, c.to_date, c.status, o.organization_name AS unit_name FROM '
         'contract_agency_tbl c LEFT JOIN organization_tbl o ON c.unit_id = o.organization_id '
         "WHERE c.status = 'Approve' LIMIT 25"},
 {'source': 'live_captured',
  'question': 'Show approved vendor count grouped by operational unit',
  'sql': 'SELECT o.organization_name AS unit_name, COUNT(c.contractor_id) AS approved_vendor_count '
         'FROM contract_agency_tbl c JOIN organization_tbl o ON c.unit_id = o.organization_id '
         "WHERE c.status = 'Approve' GROUP BY o.organization_id, o.organization_name ORDER BY "
         'approved_vendor_count DESC LIMIT 25'},
 {'source': 'live_captured',
  'question': 'Show approved vendors with expired or expiring contract licences',
  'sql': 'SELECT c.contractor_id, c.firmname, c.name_of_owner, c.contract_license, '
         'c.contract_license_expirydate, c.status, o.organization_name FROM contract_agency_tbl c '
         "LEFT JOIN organization_tbl o ON c.unit_id = o.organization_id WHERE c.status = 'Approve' "
         "AND c.contract_license_expirydate >= '2000-01-01' AND c.contract_license_expirydate <= "
         'CURDATE() ORDER BY c.contract_license_expirydate ASC LIMIT 50'},
 {'source': 'live_captured',
  'question': 'Show approved bus and transport vendor agencies',
  'sql': 'SELECT c.contractor_id, c.firmname, c.name_of_owner, c.from_date, c.to_date, c.status, '
         'o.organization_name AS unit_name FROM contract_agency_tbl c JOIN vendor_type_master_tbl '
         'vtm ON c.vendor_typemaster_id = vtm.vendor_typemaster_id LEFT JOIN organization_tbl o ON '
         "c.unit_id = o.organization_id WHERE c.status = 'Approve' AND (LOWER(vtm.vendor_type) "
         "LIKE '%bus%' OR LOWER(vtm.vendor_type) LIKE '%transport%' OR c.vendor_typemaster_id = 2) "
         'ORDER BY c.contractor_id DESC LIMIT 25'},
 {'source': 'live_captured',
  'question': 'Brandix Apparel India Unit-3 how many busses entered into morning shift on january '
              '2025',
  'sql': 'SELECT COUNT(DISTINCT rt.route_trans_id) AS total_buses_entered FROM route_trans_tbl rt '
         'JOIN route_master_tbl rm ON rt.route_id = rm.route_id JOIN organization_tbl o ON '
         'rm.unid_id = o.organization_id WHERE rt.id_reader = 1 AND (o.organization_name LIKE '
         "'%Brandix Apparel India 3%' OR o.org_code = 'BAI 3') AND STR_TO_DATE(rt.trans_datetime, "
         "'%d-%m-%Y %H:%i:%s') >= '2025-01-01 00:00:00' AND STR_TO_DATE(rt.trans_datetime, "
         "'%d-%m-%Y %H:%i:%s') <= '2025-01-31 23:59:59' AND TIME(STR_TO_DATE(rt.trans_datetime, "
         "'%d-%m-%Y %H:%i:%s')) BETWEEN '05:00:00' AND '11:00:00'"},
 {'source': 'live_captured',
  'question': 'Compare morning shift bus entries across all units in January 2025',
  'sql': 'SELECT o.organization_name AS unit_name, COUNT(rt.route_trans_id) AS morning_bus_entries '
         'FROM route_trans_tbl rt JOIN route_master_tbl rm ON rt.route_id = rm.route_id JOIN '
         'organization_tbl o ON rm.unid_id = o.organization_id WHERE rt.id_reader = 1 AND '
         "STR_TO_DATE(rt.trans_datetime, '%d-%m-%Y %H:%i:%s') >= '2025-01-01 00:00:00' AND "
         "STR_TO_DATE(rt.trans_datetime, '%d-%m-%Y %H:%i:%s') <= '2025-01-31 23:59:59' AND "
         "TIME(STR_TO_DATE(rt.trans_datetime, '%d-%m-%Y %H:%i:%s')) BETWEEN '05:00:00' AND "
         "'11:00:00' GROUP BY o.organization_name ORDER BY morning_bus_entries DESC LIMIT 25"},
 {'source': 'live_captured',
  'question': 'How many buses entered Brandix Apparel India Unit-1 in morning shift in January '
              '2025?',
  'sql': 'SELECT COUNT(*) AS morning_shift_bus_entries FROM route_trans_tbl rt JOIN '
         'route_master_tbl rm ON rt.route_id = rm.route_id JOIN organization_tbl o ON rm.unid_id = '
         "o.organization_id WHERE rt.id_reader = 1 AND (o.organization_name = 'Brandix Apparel "
         "India 1' OR o.org_code = 'BAI 1') AND STR_TO_DATE(rt.trans_datetime, '%d-%m-%Y "
         "%H:%i:%s') >= '2025-01-01 00:00:00' AND STR_TO_DATE(rt.trans_datetime, '%d-%m-%Y "
         "%H:%i:%s') <= '2025-01-31 23:59:59' AND TIME(STR_TO_DATE(rt.trans_datetime, '%d-%m-%Y "
         "%H:%i:%s')) BETWEEN '05:00:00' AND '11:00:00'"},
 {'source': 'live_captured',
  'question': 'How many active bus routes are configured for each unit?',
  'sql': 'SELECT o.organization_name AS unit_name, COUNT(rm.route_id) AS total_active_routes FROM '
         'route_master_tbl rm JOIN organization_tbl o ON rm.unid_id = o.organization_id WHERE '
         'rm.is_active = 1 GROUP BY o.organization_id, o.organization_name ORDER BY '
         'total_active_routes DESC LIMIT 25'},
 {'source': 'live_captured',
  'question': 'Show recent visitor gate entries grouped by unit',
  'sql': 'SELECT o.organization_name AS unit_name, COUNT(vgt.visitor_gate_transaction_id) AS '
         'total_entries, MAX(vgt.gate_checkin_and_checkout) AS latest_entry_time FROM '
         'visitor_gate_transaction_tbl vgt JOIN visiting_schedule_tbl vs ON '
         'vgt.visiting_schedule_id = vs.visiting_schedule_id JOIN visiting_details vd ON '
         'vs.visiting_details_id = vd.visiting_details_id JOIN organization_tbl o ON '
         "vd.visting_company_id = o.organization_id WHERE vgt.gate_status = 'IN' GROUP BY "
         'o.organization_name ORDER BY latest_entry_time DESC LIMIT 25'},
 {'source': 'live_captured',
  'question': 'Which operational units have the highest visitor counts?',
  'sql': 'SELECT o.organization_name AS unit_name, COUNT(vd.visiting_details_id) AS total_visitors '
         'FROM visiting_details vd JOIN organization_tbl o ON vd.visting_company_id = '
         'o.organization_id GROUP BY o.organization_id, o.organization_name ORDER BY '
         'total_visitors DESC LIMIT 25'},
 {'source': 'live_captured',
  'question': 'Show visitor counts grouped by status across BIACONE',
  'sql': 'SELECT status, COUNT(*) AS total_count FROM visitor_tbl GROUP BY status LIMIT 25'},
 {'source': 'live_captured',
  'question': 'Show the most recent visitor gate transactions',
  'sql': 'SELECT vgt.visitor_gate_transaction_id, vgt.date, vgt.gate_checkin_and_checkout, '
         'vgt.gate_status, vt.visitor_full_name, vt.coming_from, o.organization_name FROM '
         'visitor_gate_transaction_tbl vgt JOIN visitor_tbl vt ON vgt.visitor_id = vt.visitor_id '
         'LEFT JOIN organization_tbl o ON vgt.unit_id = o.organization_id ORDER BY '
         'vgt.visitor_gate_transaction_id DESC LIMIT 25'},
 {'source': 'live_captured',
  'question': 'Which vehicles entered recently?',
  'sql': 'SELECT vr.vehicle_reg_no, pt.date, pt.gate_checkin_and_checkout, pt.gate_status, '
         'o.organization_name FROM pass_transaction_tbl pt JOIN vehicle_others_tbl vo ON '
         'pt.pass_id = vo.vehicle_others_id JOIN vehiclereg_tbl vr ON vo.registration_id = '
         'vr.vehiclereg_id JOIN organization_tbl o ON pt.unit_id = o.organization_id WHERE '
         "pt.pass_for = 4 AND pt.gate_status = 'IN' ORDER BY pt.pass_transaction_id DESC LIMIT 10"},
 {'source': 'live_captured',
  'question': 'Show recent pass transaction counts grouped by unit',
  'sql': 'SELECT o.organization_name AS unit_name, COUNT(pt.pass_transaction_id) AS total_count '
         'FROM pass_transaction_tbl pt JOIN organization_tbl o ON pt.unit_id = o.organization_id '
         'GROUP BY o.organization_name ORDER BY total_count DESC LIMIT 25'},
 {'source': 'live_captured',
  'question': 'Show gate pass counts grouped by pass type',
  'sql': 'SELECT passfor AS pass_type, COUNT(*) AS total_count FROM pass_generation_tbl GROUP BY '
         'passfor ORDER BY total_count DESC LIMIT 25'},
 {'source': 'live_captured',
  'question': 'Which units have the highest vehicle gate transaction counts?',
  'sql': 'SELECT o.organization_name AS unit_name, COUNT(vgt.visitor_gate_transaction_id) AS '
         'total_count FROM visitor_gate_transaction_tbl vgt JOIN organization_tbl o ON vgt.unit_id '
         '= o.organization_id GROUP BY o.organization_name ORDER BY total_count DESC LIMIT 25'},
 {'source': 'live_captured',
  'question': 'Show registered fleet vehicles with expired insurance or fitness',
  'sql': 'SELECT vr.vehicle_reg_no, vtm.vehicle_type, o.organization_name, '
         'vi.insurance_valid_upto, vf.fitness_validity FROM vehiclereg_tbl vr JOIN '
         'vehicle_type_master_tbl vtm ON (CAST(vtm.vehicle_type_id AS CHAR) = vr.vehicle_type OR '
         'LOWER(vtm.vehicle_type) = LOWER(vr.vehicle_type)) LEFT JOIN organization_tbl o ON '
         'vr.unit_id = o.organization_id LEFT JOIN vehicle_insurance_tbl vi ON vr.vehiclereg_id = '
         'vi.vehiclereg_id LEFT JOIN vehicle_fitness_tbl vf ON vr.vehiclereg_id = vf.vehiclereg_id '
         'WHERE vr.is_active = 1 AND ((vi.insurance_valid_upto REGEXP '
         "'^[0-9]{4}-[0-9]{2}-[0-9]{2}$' AND vi.insurance_valid_upto < CURDATE()) OR "
         '(vf.fitness_validity IS NOT NULL AND vf.fitness_validity < CURDATE())) ORDER BY '
         'vr.vehiclereg_id DESC LIMIT 50'},
 {'source': 'live_captured',
  'question': 'Show registered vehicle count grouped by unit',
  'sql': "SELECT COALESCE(o.organization_name, 'Unknown Unit') AS unit_name, "
         'COUNT(vr.vehiclereg_id) AS total_count FROM vehiclereg_tbl vr LEFT JOIN organization_tbl '
         'o ON vr.unit_id = o.organization_id WHERE vr.is_active = 1 GROUP BY o.organization_name '
         'ORDER BY total_count DESC LIMIT 25'},
 {'source': 'live_captured',
  'question': 'Show fleet vehicles with expired pollution certificate or permit',
  'sql': 'SELECT vr.vehicle_reg_no, vtm.vehicle_type, o.organization_name, vp.pollution_validity, '
         'vpe.permit_validity FROM vehiclereg_tbl vr LEFT JOIN vehicle_type_master_tbl vtm ON '
         '(CAST(vtm.vehicle_type_id AS CHAR) = vr.vehicle_type OR LOWER(vtm.vehicle_type) = '
         'LOWER(vr.vehicle_type)) LEFT JOIN organization_tbl o ON vr.unit_id = o.organization_id '
         'LEFT JOIN vehicle_pollution_tbl vp ON vr.vehiclereg_id = vp.vehiclereg_id AND '
         'vp.is_active = 1 LEFT JOIN vehicle_permit_tbl vpe ON vr.vehiclereg_id = '
         'vpe.vehiclereg_id AND vpe.is_active = 1 WHERE vr.is_active = 1 AND '
         "((vp.pollution_validity IS NOT NULL AND vp.pollution_validity < '2026-12-14' AND "
         "vp.pollution_validity >= '2000-01-01') OR (vpe.permit_validity IS NOT NULL AND "
         "vpe.permit_validity < '2026-12-14' AND vpe.permit_validity >= '2000-01-01')) ORDER BY "
         'vr.vehicle_reg_no ASC LIMIT 50'},
 {'source': 'live_captured',
  'question': 'Show registered vehicle counts grouped by vehicle type',
  'sql': "SELECT COALESCE(vtm.vehicle_type, vr.vehicle_type, 'Unknown') AS vehicle_type_name, "
         'COUNT(*) AS total_count FROM vehiclereg_tbl vr LEFT JOIN vehicle_type_master_tbl vtm ON '
         '(CAST(vtm.vehicle_type_id AS CHAR) = vr.vehicle_type OR LOWER(vtm.vehicle_type) = '
         'LOWER(vr.vehicle_type)) WHERE vr.is_active = 1 GROUP BY COALESCE(vtm.vehicle_type, '
         "vr.vehicle_type, 'Unknown') ORDER BY total_count DESC LIMIT 25"},
 {'source': 'live_captured',
  'question': 'List all active operational units in BIACONE',
  'sql': 'SELECT organization_id, organization_name, org_code, org_location, org_phone_no FROM '
         "organization_tbl WHERE org_status = '1' ORDER BY organization_name LIMIT 25"},
 {'source': 'live_captured',
  'question': 'Show active bus route count and registered fleet count per unit',
  'sql': 'SELECT o.organization_name AS unit_name, (SELECT COUNT(DISTINCT rm.route_id) FROM '
         'route_master_tbl rm WHERE rm.unid_id = o.organization_id AND rm.is_active = 1) AS '
         'active_bus_route_count, (SELECT COUNT(vr.vehiclereg_id) FROM vehiclereg_tbl vr WHERE '
         'vr.unit_id = o.organization_id AND vr.is_active = 1) AS registered_fleet_count FROM '
         "organization_tbl o WHERE o.org_status = '1' GROUP BY o.organization_id, "
         'o.organization_name ORDER BY o.organization_name LIMIT 25'},
 {'source': 'live_captured',
  'question': 'List all active departments configured in BIACONE',
  'sql': 'SELECT id_department, t_desc_department, istype FROM tbl_department WHERE istype = 1 '
         'LIMIT 25'},
 {'source': 'live_captured',
  'question': 'Show recent revised or cancelled bus route counts by unit',
  'sql': 'SELECT o.organization_name AS unit_name, rr.shift_id, COUNT(*) AS revised_route_count '
         'FROM revised_routes_tbl rr JOIN organization_tbl o ON rr.unit_id = o.organization_id '
         'GROUP BY o.organization_name, rr.shift_id ORDER BY revised_route_count DESC LIMIT 25'},
 {'source': 'live_captured',
  'question': 'How many total active units are there in organization_tbl?',
  'sql': "SELECT COUNT(*) AS total_active_units FROM organization_tbl WHERE org_status = '1'"},
 {'source': 'live_captured',
  'question': 'Give me the count of active employees grouped by unit_id (top 5 units).',
  'sql': 'SELECT o.organization_name AS unit_name, COUNT(e.employee_id) AS active_employee_count '
         'FROM employee_tbl e JOIN organization_tbl o ON e.unit_id = o.organization_id WHERE '
         "LOWER(e.active_status) = 'true' GROUP BY o.organization_id, o.organization_name ORDER BY "
         'active_employee_count DESC LIMIT 5'},
 {'source': 'live_captured',
  'question': 'How many visitors are in visitor_tbl grouped by status?',
  'sql': 'SELECT status, COUNT(*) AS visitor_count FROM visitor_tbl GROUP BY status LIMIT 25'},
 {'source': 'live_captured',
  'question': 'which vehicle entered recently',
  'sql': 'SELECT vr.vehicle_reg_no, pt.date, pt.gate_checkin_and_checkout, pt.gate_status, '
         'o.organization_name FROM pass_transaction_tbl pt JOIN vehicle_others_tbl vo ON '
         'pt.pass_id = vo.vehicle_others_id JOIN vehiclereg_tbl vr ON vo.registration_id = '
         'vr.vehiclereg_id LEFT JOIN organization_tbl o ON pt.unit_id = o.organization_id WHERE '
         "pt.pass_for = 4 AND pt.gate_status = 'IN' ORDER BY pt.pass_transaction_id DESC LIMIT 10"},
 {'source': 'live_captured',
  'question': 'In contract_agency_tbl, show the count of Pending vendors for Security, Safety, and '
              'Admin-HOD approval stages, and how many firms have final status Approve vs Reject.',
  'sql': "SELECT SUM(CASE WHEN security_submission = 'Pending' THEN 1 ELSE 0 END) AS "
         "pending_security_count, SUM(CASE WHEN clearance_submission = 'Pending' THEN 1 ELSE 0 "
         "END) AS pending_safety_count, SUM(CASE WHEN hod_admin_approval_submission = 'Pending' "
         "THEN 1 ELSE 0 END) AS pending_admin_hod_count, SUM(CASE WHEN status = 'Approve' THEN 1 "
         "ELSE 0 END) AS approved_status_count, SUM(CASE WHEN status = 'Reject' THEN 1 ELSE 0 END) "
         'AS rejected_status_count FROM contract_agency_tbl'},
 {'source': 'live_captured',
  'question': 'How many active registered vehicles in vehiclereg_tbl have valid vs expired '
              'insurance in vehicle_insurance_tbl as of 2026-01-01?',
  'sql': 'SELECT CASE WHEN vr.is_active = 1 AND vi.is_insurance_valid = 1 AND '
         "vi.insurance_valid_upto REGEXP '^[0-9]{4}-[0-9]{2}-[0-9]{2}$' AND "
         "STR_TO_DATE(vi.insurance_valid_upto, '%Y-%m-%d') >= '2026-01-01' THEN 'Valid Insurance' "
         "ELSE 'Expired or Invalid Insurance' END AS insurance_status, COUNT(DISTINCT "
         'vr.vehiclereg_id) AS total_vehicles FROM vehiclereg_tbl vr LEFT JOIN '
         'vehicle_insurance_tbl vi ON vr.vehiclereg_id = vi.vehiclereg_id WHERE vr.is_active = 1 '
         'GROUP BY insurance_status LIMIT 25'},
 {'source': 'live_captured',
  'question': 'For vehicle inspections in year 2023 and period H1, how many vehicles fall into '
              'Red, Amber, and Green RAG categories?',
  'sql': 'SELECT RAG_Category, COUNT(*) AS vehicle_count FROM (SELECT v.vehiclereg_id, CASE WHEN '
         "(SUM(vi.obtained) / SUM(vim.max_marks)) * 100 <= 40 THEN 'Red' WHEN (SUM(vi.obtained) / "
         "SUM(vim.max_marks)) * 100 <= 80 THEN 'Amber' ELSE 'Green' END AS RAG_Category FROM "
         'vehicle_inspection_tbl vi JOIN vehicle_inspection_master_tbl vim ON '
         'vi.inspection_master_id = vim.inspection_master_id JOIN vehiclereg_tbl v ON '
         "vi.vehiclereg_id = v.vehiclereg_id WHERE vi.year = '2023' AND vi.period = 'H1' AND "
         'vi.not_applicable = 0 GROUP BY v.vehiclereg_id) AS vehicle_scores GROUP BY RAG_Category '
         'LIMIT 50'},
 {'source': 'live_captured',
  'question': 'How many active routes exist in route_master_tbl, and what is the row count grouped '
              'by shift_id in revised_routes_tbl?',
  'sql': 'SELECT (SELECT COUNT(*) FROM route_master_tbl WHERE is_active = 1) AS '
         'active_route_count, rr.shift_id, COUNT(*) AS revised_routes_count FROM '
         'revised_routes_tbl rr GROUP BY rr.shift_id LIMIT 25'},
 {'source': 'live_captured',
  'question': 'explain about the routes',
  'sql': 'SELECT o.organization_name AS unit_name, rm.route_code, rm.route_name, '
         'COUNT(rt.route_trans_id) AS total_transits, SUM(CASE WHEN rt.id_reader = 1 THEN 1 ELSE 0 '
         'END) AS total_entries, SUM(CASE WHEN rt.id_reader = 2 THEN 1 ELSE 0 END) AS total_exits '
         'FROM route_trans_tbl rt JOIN route_master_tbl rm ON rt.route_id = rm.route_id JOIN '
         'organization_tbl o ON rm.unid_id = o.organization_id WHERE rm.is_active = 1 GROUP BY '
         'o.organization_name, rm.route_code, rm.route_name ORDER BY total_transits DESC LIMIT 25'},
 {'source': 'live_captured',
  'question': 'Show recent unregistered visitor vehicles',
  'sql': 'SELECT vd.vech_no, vd.type_of_vech, vt.visitor_full_name AS associated_person, '
         'vt.create_date, vt.status, o.organization_name FROM visiting_details vd JOIN visitor_tbl '
         'vt ON vd.visitor_id = vt.visitor_id JOIN visiting_schedule_tbl vs ON '
         'vd.visiting_details_id = vs.visiting_details_id LEFT JOIN organization_tbl o ON '
         'vd.visting_company_id = o.organization_id WHERE vd.vech_no IS NOT NULL AND vd.vech_no != '
         "'' AND vd.vech_no != 'None' ORDER BY vd.visiting_details_id DESC LIMIT 10"},
 {'source': 'live_captured',
  'question': 'How many visitors used a Driving License as ID proof?',
  'sql': "SELECT COUNT(*) AS total_visitors FROM visitor_tbl WHERE idproof_type = 'Driving "
         "License'"},
 {'source': 'live_captured',
  'question': 'recently entered cars',
  'sql': 'SELECT vr.vehicle_reg_no, pt.date, pt.gate_checkin_and_checkout, pt.gate_status, '
         'o.organization_name, vo.driver_name AS associated_person FROM pass_transaction_tbl pt '
         'JOIN vehicle_others_tbl vo ON pt.pass_id = vo.vehicle_others_id JOIN vehiclereg_tbl vr '
         'ON vo.registration_id = vr.vehiclereg_id LEFT JOIN organization_tbl o ON pt.unit_id = '
         "o.organization_id WHERE pt.pass_for = 4 AND pt.gate_status = 'IN' ORDER BY "
         'pt.pass_transaction_id DESC LIMIT 10'},
 {'source': 'live_captured',
  'question': 'AP00XX0000 check this vechile status',
  'sql': "SELECT 'Registered Fleet' AS source_type, vr.vehicle_reg_no, vtm.vehicle_type, "
         'o.organization_name, vr.effective_date AS event_date, vo.driver_name AS '
         'associated_person, CAST(vr.is_active AS CHAR) AS status FROM vehiclereg_tbl vr LEFT JOIN '
         'vehicle_type_master_tbl vtm ON (CAST(vtm.vehicle_type_id AS CHAR) = vr.vehicle_type OR '
         'LOWER(vtm.vehicle_type) = LOWER(vr.vehicle_type)) LEFT JOIN organization_tbl o ON '
         'vr.unit_id = o.organization_id LEFT JOIN vehicle_others_tbl vo ON vr.vehiclereg_id = '
         "vo.registration_id WHERE REPLACE(UPPER(vr.vehicle_reg_no), ' ', '') = "
         "REPLACE(UPPER('AP00XX0000'), ' ', '') UNION ALL SELECT 'Visitor Gate Pass' AS "
         'source_type, vd.vech_no AS vehicle_reg_no, vd.type_of_vech AS vehicle_type, '
         'o.organization_name, COALESCE(vs.start_date, vt.create_date) AS event_date, '
         'vt.visitor_full_name AS associated_person, vt.status FROM visiting_details vd JOIN '
         'visitor_tbl vt ON vd.visitor_id = vt.visitor_id LEFT JOIN visiting_schedule_tbl vs ON '
         'vd.visiting_details_id = vs.visiting_details_id LEFT JOIN organization_tbl o ON '
         "vd.visting_company_id = o.organization_id WHERE REPLACE(UPPER(vd.vech_no), ' ', '') = "
         "REPLACE(UPPER('AP00XX0000'), ' ', '') LIMIT 50"},
 {'source': 'supplemental_rag_multi_join',
  'question': 'Vehicle 2023 H1 RAG scores across 5 inspection tables',
  'sql': 'WITH vehicle_scores AS (SELECT vr.vehiclereg_id, vr.vehicle_reg_no, o.organization_name, '
         '(SUM(vi.obtained) / SUM(vim.max_marks)) * 100 AS rag_pct FROM vehicle_inspection_tbl vi '
         'JOIN vehiclereg_tbl vr ON vi.vehiclereg_id = vr.vehiclereg_id JOIN '
         'vehicle_inspection_master_tbl vim ON vi.inspection_master_id = vim.inspection_master_id '
         'JOIN vehicle_parameters_tbl vp ON vim.parameter_parent_id = vp.parameter_parent_id JOIN '
         'vehicle_inspection_parameter_tbl vip ON vim.inspection_parameter_id = '
         'vip.inspection_parameter_id JOIN organization_tbl o ON vr.unit_id = o.organization_id '
         "WHERE vi.not_applicable = 0 AND vi.year = '2023' AND vi.period = 'H1' GROUP BY "
         'vr.vehiclereg_id, vr.vehicle_reg_no, o.organization_name) SELECT CASE WHEN rag_pct <= 40 '
         "THEN 'Red' WHEN rag_pct <= 80 THEN 'Amber' ELSE 'Green' END AS rag_band, COUNT(*) AS "
         'vehicle_count FROM vehicle_scores GROUP BY rag_band LIMIT 25'},
 {'source': 'supplemental_union_all_plate',
  'question': 'Cross-domain UNION ALL plate lookup with synthetic plate placeholder',
  'sql': "SELECT 'Registered Fleet' AS source_type, vr.vehicle_reg_no AS plate_no, "
         'o.organization_name AS unit_name, vo.driver_name AS associated_person, vr.effective_date '
         'AS event_date FROM vehiclereg_tbl vr LEFT JOIN organization_tbl o ON vr.unit_id = '
         'o.organization_id LEFT JOIN vehicle_others_tbl vo ON vr.vehiclereg_id = '
         "vo.registration_id WHERE UPPER(REPLACE(vr.vehicle_reg_no, ' ', '')) = 'AP00XX0000' UNION "
         "ALL SELECT 'Visitor Gate Pass' AS source_type, vd.vech_no AS plate_no, "
         'o.organization_name AS unit_name, vt.visitor_full_name AS associated_person, '
         'COALESCE(vs.start_date, vt.create_date) AS event_date FROM visiting_details vd JOIN '
         'visitor_tbl vt ON vd.visitor_id = vt.visitor_id LEFT JOIN visiting_schedule_tbl vs ON '
         'vd.visiting_details_id = vs.visiting_details_id LEFT JOIN organization_tbl o ON '
         "vd.visting_company_id = o.organization_id WHERE UPPER(REPLACE(vd.vech_no, ' ', '')) = "
         "'AP00XX0000' ORDER BY event_date DESC LIMIT 50"},
 {'source': 'supplemental_str_to_date_bus_shift',
  'question': 'STR_TO_DATE morning shift bus entries by unit',
  'sql': 'SELECT o.organization_name, COUNT(*) AS entry_count FROM route_trans_tbl rt JOIN '
         'route_master_tbl rm ON rt.route_id = rm.route_id JOIN organization_tbl o ON rm.unid_id = '
         "o.organization_id WHERE rt.id_reader = 1 AND STR_TO_DATE(rt.trans_datetime, '%d-%m-%Y "
         "%H:%i:%s') >= '2025-01-01 00:00:00' AND STR_TO_DATE(rt.trans_datetime, '%d-%m-%Y "
         "%H:%i:%s') < '2025-02-01 00:00:00' AND TIME(STR_TO_DATE(rt.trans_datetime, '%d-%m-%Y "
         "%H:%i:%s')) BETWEEN '05:00:00' AND '11:00:00' GROUP BY o.organization_name LIMIT 25"},
 {'source': 'supplemental_cte_count_star',
  'question': 'CTE + COUNT(*) scalar query without trailing LIMIT',
  'sql': 'WITH active_vendors AS (SELECT contractor_id FROM contract_agency_tbl WHERE status = '
         "'Approve') SELECT COUNT(*) AS approved_vendor_count FROM active_vendors"},
 {'source': 'supplemental_group_concat',
  'question': 'GROUP_CONCAT with SEPARATOR',
  'sql': 'SELECT vtm.vendor_type, GROUP_CONCAT(DISTINCT ca.firmname ORDER BY ca.firmname '
         "SEPARATOR ', ') AS agencies FROM contract_agency_tbl ca JOIN vendor_type_master_tbl vtm "
         "ON ca.vendor_typemaster_id = vtm.vendor_typemaster_id WHERE ca.status = 'Approve' GROUP "
         'BY vtm.vendor_type LIMIT 10'},
 {'source': 'supplemental_cast_as_char',
  'question': 'CAST AS CHAR vehicle type join',
  'sql': 'SELECT COALESCE(vtm.vehicle_type, vr.vehicle_type) AS resolved_type, COUNT(*) AS '
         'total_vehicles FROM vehiclereg_tbl vr LEFT JOIN vehicle_type_master_tbl vtm ON '
         '(CAST(vtm.vehicle_type_id AS CHAR) = vr.vehicle_type OR LOWER(vtm.vehicle_type) = '
         'LOWER(vr.vehicle_type)) WHERE vr.is_active = 1 GROUP BY resolved_type LIMIT 25'},
 {'source': 'supplemental_regexp_insurance',
  'question': 'REGEXP date guard on vehicle insurance',
  'sql': 'SELECT vr.vehicle_reg_no, vi.insurance_valid_upto FROM vehicle_insurance_tbl vi JOIN '
         'vehiclereg_tbl vr ON vi.vehiclereg_id = vr.vehiclereg_id WHERE vi.insurance_valid_upto '
         "REGEXP '^[0-9]{4}-[0-9]{2}-[0-9]{2}$' AND vi.insurance_valid_upto < '2026-01-01' ORDER "
         'BY vi.vehicle_insurance_id DESC LIMIT 20'},
 {'source': 'supplemental_limit_comma_offset',
  'question': 'Comma-style LIMIT offset, count',
  'sql': 'SELECT organization_id, org_code, organization_name FROM organization_tbl WHERE '
         "org_status = '1' ORDER BY organization_id LIMIT 2, 10"},
 {'source': 'supplemental_subquery_preslice',
  'question': 'Pre-sliced visitor_gate_transaction_tbl derived table join',
  'sql': 'SELECT vgt.visitor_gate_transaction_id, vgt.date, vgt.gate_status, vd.vech_no, '
         'vt.visitor_full_name FROM (SELECT visitor_gate_transaction_id, visiting_schedule_id, '
         "date, gate_status FROM visitor_gate_transaction_tbl WHERE gate_status = 'IN' ORDER BY "
         'visitor_gate_transaction_id DESC LIMIT 200) vgt JOIN visiting_schedule_tbl vs ON '
         'vgt.visiting_schedule_id = vs.visiting_schedule_id JOIN visiting_details vd ON '
         'vs.visiting_details_id = vd.visiting_details_id JOIN visitor_tbl vt ON vd.visitor_id = '
         "vt.visitor_id WHERE vd.vech_no IS NOT NULL AND vd.vech_no != '' AND vd.vech_no != 'None' "
         'ORDER BY vgt.visitor_gate_transaction_id DESC LIMIT 10'}]
