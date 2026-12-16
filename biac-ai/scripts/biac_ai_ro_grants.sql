-- BIACONE Read-Only AI Admin Assistant — Least-Privilege MySQL Grants
-- Schema Status : REVIEWED
-- Target Account: 'biac_ai_ro'@'%' on `biac`
-- Approved Tables: 45
--
-- IMPORTANT CONNECTION HOST NOTE:
-- * On Linux/macOS, 'localhost' uses the MySQL Unix socket, whereas connections
--   to 127.0.0.1 or a remote app server use TCP ('127.0.0.1' or '<APP_SERVER_IP>').
-- * Pass `--host 127.0.0.1` or `--host <APP_SERVER_IP>` when biac-ai connects via TCP.
-- * Replace '<CHANGE_ME_STRONG_PASSWORD>' before executing in MySQL.

CREATE USER IF NOT EXISTS 'biac_ai_ro'@'%' IDENTIFIED BY '<CHANGE_ME_STRONG_PASSWORD>' WITH MAX_USER_CONNECTIONS 10;
ALTER USER 'biac_ai_ro'@'%' WITH MAX_USER_CONNECTIONS 10;
REVOKE ALL PRIVILEGES, GRANT OPTION FROM 'biac_ai_ro'@'%';

GRANT SELECT (`access`, `access_privilege_id`, `activity_id`, `module_id`, `role_id`, `sub_module_id`) ON `biac`.`access_privilege` TO 'biac_ai_ro'@'%';
GRANT SELECT (`additional_visitor_gate_transaction_id`, `additional_visitor_id`, `date`, `gate_checkin_and_checkout`, `gate_status`, `unit_id`, `visitor_id`) ON `biac`.`additional_visitor_gate_transaction_tbl` TO 'biac_ai_ro'@'%';
GRANT SELECT (`actual_checkin`, `actual_checkout`, `additional_visitor_id`, `maingate_status`, `person_name`, `remarks`, `status`, `unit_checkin`, `unit_checkout`, `unit_status`, `visitor_id`) ON `biac`.`additional_visitor_tbl` TO 'biac_ai_ro'@'%';
GRANT SELECT (`additional_visitor_id`, `additional_visitor_unit_transaction_id`, `date`, `remarks`, `unit_checkin_and_checkout`, `unit_id`, `unit_status`, `visitor_id`) ON `biac`.`additional_visitor_unit_transaction_tbl` TO 'biac_ai_ro'@'%';
GRANT SELECT (`active_status`, `config_id`, `config_type_id`, `config_val`, `config_val2`, `config_val3`, `config_value_desc`, `is_access`, `is_parent`, `is_parent_id`, `is_parent_moduleid`) ON `biac`.`config_tbl` TO 'biac_ai_ro'@'%';
GRANT SELECT (`active_status`, `config_type_desc`, `config_type_id`, `config_type_name`, `isparent_type_id`) ON `biac`.`config_type_tbl` TO 'biac_ai_ro'@'%';
GRANT SELECT (`contract_agencystaff_id`, `contractor_id`, `no_of_contractdrivers`, `no_of_contractvehicles`, `no_of_supervisingstaff`, `no_of_temporarypasses_obtainedfrom_unit`, `no_of_workers`, `remarks`, `shift_timings`, `unit_id`) ON `biac`.`contract_agency_staff_tbl` TO 'biac_ai_ro'@'%';
GRANT SELECT (`clearance_submission`, `contract_license`, `contract_license_expirydate`, `contractor_id`, `date_of_establishment`, `firmname`, `from_date`, `hod_admin_approval_submission`, `isapproved`, `name_of_owner`, `nature_of_contractwork`, `no_of_contractdrivers`, `no_of_contractvehicles`, `no_of_supervisingstaff`, `no_of_temporarypasses_obtainedfrom_unit`, `no_of_workers`, `period_of_work`, `rejected_remarks`, `remarks`, `security_submission`, `shift_timings`, `short_name`, `status`, `submission`, `to_date`, `unit_id`, `vendor_type`, `vendor_typemaster_id`, `whether_firm_is`) ON `biac`.`contract_agency_tbl` TO 'biac_ai_ro'@'%';
GRANT SELECT (`contractor_driver_id`, `contractor_id`, `designation`, `driver_name`, `driverid_licenseid_available`, `driverid_licenseid_validity`, `driverid_type`, `gender`, `id_prooftype`, `remarks`, `status`, `unit_id`, `vehicle_no`) ON `biac`.`contractor_driver_tbl` TO 'biac_ai_ro'@'%';
GRANT SELECT (`contractor_id`, `contractor_supervisory_id`, `country`, `designation`, `gender`, `id_prooftype`, `name_of_supervisor`, `personal_vehiclereg_no`, `remarks`, `status`, `unit_id`, `visa_type`) ON `biac`.`contractor_supervisory_tbl` TO 'biac_ai_ro'@'%';
GRANT SELECT (`contractor_id`, `contractor_worker_id`, `designation`, `gender`, `id_prooftype`, `name_of_worker`, `remarks`, `status`, `unit_id`, `vehicle_no`) ON `biac`.`contractor_worker_tbl` TO 'biac_ai_ro'@'%';
GRANT SELECT (`active_status`, `company_id`, `create_by`, `create_date`, `department_id`, `designation_id`, `employee_code`, `employee_id`, `first_name`, `gender`, `is_internal`, `last_name`, `middle_name`, `role_id`, `unit_id`, `updated_by`, `updated_date`) ON `biac`.`employee_tbl` TO 'biac_ai_ro'@'%';
GRANT SELECT (`address_id`, `contact_id`, `create_by`, `create_date`, `is_parent_org`, `org_code`, `org_desc`, `org_display_name`, `org_division`, `org_email`, `org_location`, `org_logo`, `org_phone_no`, `org_remarks`, `org_status`, `org_website`, `organization_id`, `organization_name`, `parent_org_id`, `updated_by`, `updated_date`) ON `biac`.`organization_tbl` TO 'biac_ai_ro'@'%';
GRANT SELECT (`checkin_time`, `checkout_time`, `from_date`, `gatepass_checkin`, `gatepass_checkout`, `gatepass_status`, `pass_generation_id`, `pass_generation_schedule_id`, `to_date`, `unit_checkin`, `unit_checkout`, `unit_id`, `unit_status`) ON `biac`.`pass_generation_schedule_tbl` TO 'biac_ai_ro'@'%';
GRANT SELECT (`approved_status`, `approvedby`, `days`, `department`, `gatepass_status`, `letter_no`, `others`, `pass_generation_id`, `pass_id`, `passfor`, `passvalid_days`, `passvalid_fromdate`, `passvalid_todate`, `refference`, `rejected_remarks`, `remarks`, `submission`, `type_of_pass`, `unit_approval`, `unit_id`, `vendor_id`, `work_location`) ON `biac`.`pass_generation_tbl` TO 'biac_ai_ro'@'%';
GRANT SELECT (`date`, `gate_checkin_and_checkout`, `gate_status`, `pass_for`, `pass_generation_schedule_id`, `pass_id`, `pass_transaction_id`, `unit_checkin_and_checkout`, `unit_id`, `unit_status`) ON `biac`.`pass_transaction_tbl` TO 'biac_ai_ro'@'%';
GRANT SELECT (`revised_date`, `revised_id`, `route_id`, `shift_id`, `unit_id`) ON `biac`.`revised_routes_tbl` TO 'biac_ai_ro'@'%';
GRANT SELECT (`role_desc`, `role_id`, `role_name`, `status`) ON `biac`.`role` TO 'biac_ai_ro'@'%';
GRANT SELECT (`is_active`, `route_code`, `route_id`, `route_name`, `unid_id`) ON `biac`.`route_master_tbl` TO 'biac_ai_ro'@'%';
GRANT SELECT (`id_reader`, `route_id`, `route_trans_id`, `trans_datetime`, `unit_id`) ON `biac`.`route_trans_tbl` TO 'biac_ai_ro'@'%';
GRANT SELECT (`companys_profile`, `contractor_id`, `date`, `letter_refference_no`, `security_clearance_id`) ON `biac`.`security_clearance_tbl` TO 'biac_ai_ro'@'%';
GRANT SELECT (`id_department`, `istype`, `t_desc_department`) ON `biac`.`tbl_department` TO 'biac_ai_ro'@'%';
GRANT SELECT (`b_access_denied`, `b_antp_immun`, `b_colora`, `b_colorb`, `b_colorg`, `b_colorr`, `b_email_notifications`, `b_enabled_count`, `b_extended`, `b_handicap`, `b_interlock_group_immunity`, `b_master_user`, `b_new_counter`, `b_valid_date`, `b_visit_date`, `bhlxarm`, `dt_emp_date`, `dt_start_date`, `dt_stop_date`, `dt_visit_date_time`, `dual_authentication_force_timezone`, `dual_authentication_immunity_timezone`, `dual_authentication_timezone_is_enabled`, `e_visitor_disable`, `emp_num_company`, `i_antipassback_immunity`, `i_counter`, `i_employee_num`, `i_visitor_department`, `i_visitor_enable_area`, `i_visitor_user`, `id_access_group`, `id_department`, `id_outputs_group`, `id_time_group`, `t_car`, `t_fax`, `t_first_name`, `t_last_name`, `t_middle_name`, `t_notes`, `t_position`, `t_visitor_user`, `v_color`, `w_card_and_card_group`, `w_parking_sub_group`) ON `biac`.`tbl_employees` TO 'biac_ai_ro'@'%';
GRANT SELECT (`b_camera_popup`, `camera_id`, `dt_event_real`, `dt_event_upload`, `e_alarm_handler`, `i_card_code`, `i_event_num`, `i_event_source`, `i_event_sub_type`, `i_event_type`, `i_site_code`, `i_site_code_int`, `id_auto_events`, `id_card_slot`, `id_door`, `id_emp_num`, `id_emp_slot`, `id_input`, `id_output`, `id_panel`, `id_reader`, `remarks`, `t_desc`, `t_full_name`, `terminal_id`, `w_car_parking_sub_group`) ON `biac`.`tbl_events` TO 'biac_ai_ro'@'%';
GRANT SELECT (`date`, `pass_for`, `pass_generation_schedule_id`, `pass_id`, `unit_gate_checkin_and_checkout`, `unit_gate_status`, `unit_id`, `unit_pass_transaction_id`) ON `biac`.`unit_pass_transaction_tbl` TO 'biac_ai_ro'@'%';
GRANT SELECT (`create_date`, `description`, `fitness_validity`, `is_active`, `is_fitness_submitted`, `is_fitness_valid`, `unit_id`, `vehicle_fitness_id`, `vehiclereg_id`, `vendor_id`) ON `biac`.`vehicle_fitness_tbl` TO 'biac_ai_ro'@'%';
GRANT SELECT (`create_date`, `effective_date`, `effective_to_date`, `inspection_id`, `inspection_master_id`, `inspection_parameter_id`, `is_active`, `max_marks`, `parameter_parent_id`, `parameter_parent_name`, `remarks`, `sno`) ON `biac`.`vehicle_inspection_master_tbl` TO 'biac_ai_ro'@'%';
GRANT SELECT (`description`, `inspection_parameter_id`, `inspection_parameter_name`, `is_active`, `is_mandatory`, `parameter_parent_id`) ON `biac`.`vehicle_inspection_parameter_tbl` TO 'biac_ai_ro'@'%';
GRANT SELECT (`effective_date`, `inspection_id`, `inspection_master_id`, `is_active`, `not_applicable`, `obtained`, `period`, `remarks`, `root_id`, `vehiclereg_id`, `year`) ON `biac`.`vehicle_inspection_tbl` TO 'biac_ai_ro'@'%';
GRANT SELECT (`basic_premium`, `create_date`, `insurance_company_name`, `insurance_valid_upto`, `is_active`, `is_insurance_submitted`, `is_insurance_valid`, `remarks`, `taxes`, `total_amount`, `unit_id`, `vehicle_insurance_id`, `vehicle_number`, `vehiclereg_id`, `vendor_id`, `vendor_name`) ON `biac`.`vehicle_insurance_tbl` TO 'biac_ai_ro'@'%';
GRANT SELECT (`driver_identity_type`, `driver_name`, `opting_driver_identity_type`, `opting_driver_name`, `registration_id`, `remarks`, `status`, `unit_id`, `vehicle_for`, `vehicle_others_id`, `vendor_id`) ON `biac`.`vehicle_others_tbl` TO 'biac_ai_ro'@'%';
GRANT SELECT (`create_date`, `description`, `inspection_master_id`, `is_active`, `parameter_parent_id`, `parameter_parent_name`) ON `biac`.`vehicle_parameters_tbl` TO 'biac_ai_ro'@'%';
GRANT SELECT (`create_date`, `description`, `is_active`, `is_permit_submitted`, `is_permit_valid`, `permit_validity`, `unit_id`, `vehicle_permit_id`, `vehiclereg_id`, `vendor_id`) ON `biac`.`vehicle_permit_tbl` TO 'biac_ai_ro'@'%';
GRANT SELECT (`create_date`, `description`, `is_active`, `is_pollution_submitted`, `is_pollution_valid`, `pollution_validity`, `unit_id`, `vehicle_pollution_id`, `vehiclereg_id`, `vendor_id`) ON `biac`.`vehicle_pollution_tbl` TO 'biac_ai_ro'@'%';
GRANT SELECT (`create_date`, `description`, `is_active`, `is_roadtax_submitted`, `is_roadtax_valid`, `roadtax_validity`, `unit_id`, `vehicle_roadtax_id`, `vehiclereg_id`, `vendor_id`) ON `biac`.`vehicle_roadtax_tbl` TO 'biac_ai_ro'@'%';
GRANT SELECT (`checkin_from_date`, `checkin_time`, `checkin_to_date`, `checkout_time`, `cleaner_name`, `container_no`, `create_date`, `create_user`, `driver_name`, `from_date`, `gatepass_type`, `gender`, `multiple_days`, `multiple_times`, `purpose_of_visit`, `status`, `to_date`, `type_of_vehicle`, `unit`, `vehicle_gatepass_id`, `vehicle_number`) ON `biac`.`vehicle_tbl` TO 'biac_ai_ro'@'%';
GRANT SELECT (`is_fitness`, `is_insurance`, `is_permit`, `is_pollution`, `is_registration`, `is_roadtax`, `status`, `unit_id`, `vehicle_type`, `vehicle_type_id`) ON `biac`.`vehicle_type_master_tbl` TO 'biac_ai_ro'@'%';
GRANT SELECT (`description`, `effective_date`, `is_active`, `manufacture`, `manufacture_date`, `seating_capacity`, `unit_id`, `vehicle_reg_no`, `vehicle_type`, `vehiclereg_id`, `vendor_id`) ON `biac`.`vehiclereg_tbl` TO 'biac_ai_ro'@'%';
GRANT SELECT (`create_date`, `description`, `is_active`, `status`, `vendor_id`, `vendor_name`) ON `biac`.`vendor_buses_tbl` TO 'biac_ai_ro'@'%';
GRANT SELECT (`description`, `status`, `unit_id`, `vendor_type`, `vendor_typemaster_id`) ON `biac`.`vendor_type_master_tbl` TO 'biac_ai_ro'@'%';
GRANT SELECT (`additional_visitor_additional_visitor_id`, `block_status`, `is_active`, `is_material`, `is_multi_person_visiting`, `list_of_visitors`, `material_description`, `no_of_visitors`, `reason`, `request_registered_empcode`, `type_of_vech`, `unq_visiting_code`, `vech_no`, `visiting_details_id`, `visiting_purpose`, `visitor_id`, `visitor_type`, `visting_company_id`, `visting_person_id`, `visting_person_id_name`, `whom_to_meet`) ON `biac`.`visiting_details` TO 'biac_ai_ro'@'%';
GRANT SELECT (`between_days`, `end_date`, `end_time_of_day`, `from_time`, `is_active`, `is_approved`, `is_multiple_days`, `is_multiple_times`, `maingate_status`, `reason`, `remarks`, `start_date`, `start_time_of_day`, `to_time`, `unit_checkin`, `unit_checkout`, `unit_status`, `visiting_details_id`, `visiting_schedule_id`) ON `biac`.`visiting_schedule_tbl` TO 'biac_ai_ro'@'%';
GRANT SELECT (`date`, `gate_checkin_and_checkout`, `gate_status`, `unit_id`, `visiting_schedule_id`, `visitor_gate_transaction_id`, `visitor_id`) ON `biac`.`visitor_gate_transaction_tbl` TO 'biac_ai_ro'@'%';
GRANT SELECT (`approve_status`, `city`, `cleaner_name`, `coming_from`, `company_name`, `container_no`, `country`, `create_by`, `create_date`, `gender`, `identity_type_name`, `idproof_type`, `is_vip`, `multiple_entry`, `nationality`, `night_permission`, `rejected_remarks`, `single_entry`, `state`, `status`, `update_by`, `update_date`, `visa_expiry_date`, `visa_type`, `visitor_enum`, `visitor_full_name`, `visitor_id`) ON `biac`.`visitor_tbl` TO 'biac_ai_ro'@'%';
GRANT SELECT (`date`, `unit_checkin_and_checkout`, `unit_id`, `units_status`, `visiting_schedule_id`, `visitor_id`, `visitor_unit_transaction_id`) ON `biac`.`visitor_unit_transaction_tbl` TO 'biac_ai_ro'@'%';

-- -----------------------------------------------------------------------------
-- Dedicated Least-Privilege Auth Credential Verification User
-- Target Account: 'biac_ai_auth'@'%' on `biac`
-- Strictly limited to columns read by `authenticate_employee()` (`/biac-ai/auth/token`).
-- Set AUTH_DB_USER and AUTH_DB_PASSWORD in `.env`; leave blank to reuse DB_USER.
-- Replace '<CHANGE_ME_STRONG_AUTH_PASSWORD>' before executing in MySQL.
-- -----------------------------------------------------------------------------
CREATE USER IF NOT EXISTS 'biac_ai_auth'@'%' IDENTIFIED BY '<CHANGE_ME_STRONG_AUTH_PASSWORD>' WITH MAX_USER_CONNECTIONS 10;
ALTER USER 'biac_ai_auth'@'%' WITH MAX_USER_CONNECTIONS 10;
REVOKE ALL PRIVILEGES, GRANT OPTION FROM 'biac_ai_auth'@'%';
GRANT SELECT (`active_status`, `employee_id`, `password`, `unit_id`, `user_name`) ON `biac`.`employee_tbl` TO 'biac_ai_auth'@'%';
GRANT SELECT (`org_status`, `organization_id`) ON `biac`.`organization_tbl` TO 'biac_ai_auth'@'%';

FLUSH PRIVILEGES;
