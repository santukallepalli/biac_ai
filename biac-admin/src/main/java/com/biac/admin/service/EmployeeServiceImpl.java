package com.biac.admin.service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.mail.MessagingException;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.biac.admin.entity.Employee;
import com.biac.admin.entity.Role;
import com.biac.admin.model.EmployeeResponse;
import com.biac.admin.model.EmployeeVo;
import com.biac.admin.model.ServiceResponse;
import com.biac.admin.repository.EmployeeRepository;
import com.biac.admin.repository.RoleRepository;

@Service
public class EmployeeServiceImpl implements EmployeeService {
	
	
	@PersistenceContext
    private EntityManager em;
	
	@Autowired
	private EmployeeRepository employeeRepository;
	
	@Autowired
	private RoleRepository roleRepository;
	
	
	@Autowired
	public EmailUtils emailUtils;

	@Override
	public Employee createEmployee(Employee employee) {
		Employee dbEmployee = null;
		boolean newEmployee = false;
		try {
			if(employee.getEmployeeId() == null){
				newEmployee =true;
			}
			employee.setCreatedDate(new Date());
			employee.setPassword("Biac@123");
			dbEmployee = employeeRepository.save(employee);
			if(newEmployee && dbEmployee != null){
				StringBuilder sb = new StringBuilder();
				sb.append("Hi "+dbEmployee.getFirstName() + ",\r\n");
				sb.append("Welcome to BIACONE gate Security Management system.. Your credentials are as follows:-:-  \r\n");
				sb.append("User Name :-."+ dbEmployee.getUserName());
				sb.append("Password :-."+ dbEmployee.getPassword());
				String url = "https://biacone.com";
				sb.append("Login Link:-  <a href=\"" + url +"\">" + "Login"+ "</a> and start using the system.\r\n");
				sb.append("If you have any questions at any time, give us a call at +919502433644 or mail us at biacsecurity@brandix.com . We're here to support you.  \r\n");
				sb.append("Welcome to BIACONE!\r\n");
				sb.append("Your BIAC Security team.");
				//emailUtils.sendEmail(email, "Forgot Password", sb.toString());
				emailUtils.sendEmail(employee.getEmail(), "Employee Registration", sb.toString());
				Thread.sleep(5000);
			}
				
		} catch (Exception e) {
			e.printStackTrace();
		}
		return dbEmployee;
	}

	
	
	@Override
	public List<Employee> retrieveAllEmployees() {
		List<Employee> employeresponseList =  new ArrayList<>();
		List<Employee> employeList =  employeeRepository.findAll();
		List<Role> roleList = roleRepository.findAll();
		for (Employee employee : employeList) {
			
			Employee employeeResponse = new Employee();
		
			employeeResponse.setCompanyId(employee.getCompanyId());
			employeeResponse.setCreatedBy(employee.getCreatedBy());
			employeeResponse.setCreatedDate(employee.getCreatedDate());
			employeeResponse.setDepartmentId(employee.getDepartmentId());
			employeeResponse.setDesignationId(employee.getDesignationId());
			employeeResponse.setDob(employee.getDob());
			employeeResponse.setEmail(employee.getEmail());
			employeeResponse.setEmployeeCode(employee.getEmployeeCode());
			employeeResponse.setEmployeeId(employee.getEmployeeId());
			employeeResponse.setFirstName(employee.getFirstName());
			employeeResponse.setGender(employee.getGender());
			employeeResponse.setIsActive(employee.getIsActive());
			employeeResponse.setIsInternal(employee.getIsInternal());
			employeeResponse.setLastName(employee.getLastName());
			employeeResponse.setMiddleName(employee.getMiddleName());
			employeeResponse.setMobile(employee.getMobile());
			employeeResponse.setPassword(employee.getPassword());
			employeeResponse.setUnitId(employee.getUnitId());
			employeeResponse.setUpdatedBy(employee.getUpdatedBy());
			employeeResponse.setUpdatedDate(employee.getUpdatedDate());
			employeeResponse.setUserName(employee.getUserName());
			employeeResponse.setAddresses(employee.getAddresses());
			employeeResponse.setRoleId(employee.getRoleId());
			employeeResponse.setAadharNumber(employee.getAadharNumber());
//			List<Role> roleresList = roleList.stream().filter(role ->role.getRoleId().equals(employee.getRoleId())).collect(Collectors.toList());
//			if(employee.getRoleId()!=null && roleresList!=null && roleresList.size() >0) {
//				employeeResponse.setAssginRole(roleresList.get(0).getRoleName());
//			}
			employeresponseList.add(employeeResponse);
		}
		return employeresponseList;
	}
	
	
	
	
	
	
//	@Override
//	public List<Employee> retrieveAllEmployees() {
//		List<Employee> employeresponseList =  new ArrayList<>();
//		List<Employee> employeList =  employeeRepository.findAll();
//		List<Role> roleList = roleRepository.findAll();
//		for (Employee employee : employeList) {
//			List<Role> roleresList = roleList.stream().filter(role ->role.getRoleId().equals(employee.getRoleId())).collect(Collectors.toList());
//			if(employee.getRoleId()!=null && roleresList!=null && roleresList.size() >0) {
//			employee.setAssginRole(roleresList.get(0).getRoleName());
//			}
//			employeresponseList.add(employee);
//		}
//		return employeresponseList;
//	}

	@Override
	public Optional<Employee> retrieveEmployee(Long id) {
		return employeeRepository.findById(id);
	}

	@Override
	public void deleteEmployee(Long id) {
		employeeRepository.deleteById(id);
	}

	@Override
	public List<Employee> retrieveEmployeesByUnit(Integer unitId) {
		return employeeRepository.findEmployeesByUnit(unitId);
	}

	@Override
	public Employee login(String userName, String password) {
		Employee emp=new Employee();
		List<Employee> result = this.em.createNativeQuery("SELECT emp.employee_id as EmpId , concat( emp.first_name,\" \", emp.last_name) as EmpName FROM employee_tbl emp left join organization_tbl og on emp.unit_id=og.organization_id  where user_name='"+userName+"' and password='"+password+"' and active_status='True' and og.org_status=1 ","Employeemapping").getResultList();
		if(result.size()>0)
		{
			System.out.println("True");
		
		
		return employeeRepository.login(userName, password);
		}
		else
		{
			System.out.println("False");
			return emp;
		}
	}

	@Override
	public void employeeStatusUpdation(Long employeeId, String isActive) {
		employeeRepository.statusEmployeeUpdationById(employeeId, isActive);
		
	}

//	@Override
//	public Object getEmployeeDetails(Long employeeId) {
//		 Object result = this.em.createNativeQuery("SELECT et.dob,et.email,et.employee_code as employeeCode,et.employee_id as employeeId,CONCAT(et.first_name,' ',et.last_name) as empName\r\n" + 
//		 		",et.gender,et.mobile\r\n" + 
//		 		",atb.address_line_1 as addressLine1,atb.address_line_2 as addressLine2,atb.city,atb.state,atb.country,atb.zipcode as zipCode,\r\n" + 
//		 		" ot.organization_name as orgName,ct.config_val as Department,ct2.config_val as Designation , rl.role_name as roleName\r\n" + 
//		 		" FROM employee_tbl et inner \r\n" + 
//		 		" join employee_tbl_addresses eta on et.employee_id=eta.employee_employee_id join address_tbl atb on atb.address_id=eta.addresses_address_id\r\n" + 
//		 		" join  organization_tbl ot on ot.organization_id=et.unit_id \r\n" + 
//		 		" join config_tbl ct on ct.config_id=et.department_id\r\n" + 
//		 		" join config_tbl ct2 on ct2.config_id=et.designation_id\r\n" + 
//		 		" join role rl on rl.role_id=et.role_id where employee_id='"+employeeId+"' "+
//			 		"   ", "EmployeeDetailsmapping").getSingleResult();
//				return result;
//		}

	
	@Override
	public List<Employee> getEmployeeDetails(Integer unitId) {
		List<Employee> result = this.em.createNativeQuery("SELECT employee_id as EmpId , concat( first_name,\" \", last_name) as EmpName   FROM employee_tbl where unit_id='"+unitId+"' and active_status='True' ","Employeemapping").getResultList();
				return result;
		}

	@Override
	public ServiceResponse forgotPassword(String email) {
		String message = ""; 
		String status = ""; 
		ServiceResponse response = new ServiceResponse(); 
		try {
			if(email != null) {
				Employee employee = employeeRepository.findEmployeesByEmail(email);
				if(employee != null) {
					StringBuilder sb = new StringBuilder();
					sb.append("Hi "+employee.getFirstName() + ",\r\n");
					sb.append("Welcome to BIACONE gate Security Management system.. You would like change the credentials . Please click the following link for changing your credentials:-  \r\n");
					sb.append("Click on the below link to reset your password.");
					String url = "https://biacone.com/#/resetPassword";
					sb.append("Link:-  <a href=\"" + url +"\">" + "click here"+ "</a>\r\n");
					sb.append("If you have any questions at any time, give us a call at +919502433644 or mail us at biacsecurity@brandix.com . We're here to support you.  \r\n");
					sb.append("Welcome to BIACONE!\r\n");
					sb.append("Your BIAC Security team.");
					emailUtils.sendEmail(email, "Forgot Password", sb.toString());
					message="Email sent successfully";
					status = "Success";
				}else {
					message="Email does not exist.";
					status = "Failed";
				}
			}else {
				status = "Failed";
			}
			response.setStatus(status);
			response.setMessage(message);
		} catch (MessagingException e) {
			
			e.printStackTrace();
		}
		return response;
	}

	@Override
	public  ServiceResponse resetPassword(String email, String password, String confirmPassword) {
		String message = ""; 
		String status = ""; 
		ServiceResponse response = new ServiceResponse();
		if(email == null || email.equalsIgnoreCase("")) {
			message = "Please enter email.";
			status = "Failed";
		}else {
			if(password.equals(confirmPassword)) {
				Employee employee = employeeRepository.findEmployeesByEmail(email);
				if(employee != null) {
					employee.setPassword(password);
					Employee dbEmployee = employeeRepository.save(employee);
					if(dbEmployee != null) {
						message="Email reset successfully.";
						status = "Success";
					}else {
						message="Email reset failed.";
						status = "Failed";
					}
				}
			}else {
				message = "Password and Confirm Password are not matched.";
				status = "Failed";
			}
		}
		
		response.setStatus(status);
		response.setMessage(message);
		return response;
	}
	
	@Override
	public Object getVisitorDetailsApiByOtp(Integer otp) {
		 Object result = this.em.createNativeQuery("SELECT vs.visitor_full_name as visitorFullName, vs.container_no as containerNumber,vs.phone as phoneNo,vs.visitor_id as visitorId ,vd.visting_company_id as visitingCompanyId,approve_status as approveStatus , if(vs.email!=\" \",vs.email,\"NO\") as email ,vs.visitor_address as visitorAddress,vs.profile_picture as profilePicture, if(vd.vech_no!=\" \",vd.vech_no,\"NO\") as vehicleNo,vd.visiting_purpose as visitingPurpose,vst.start_time_of_day as startTimeOfDay,vst.end_time_of_day as endTimeOfDay,vst.start_date as startDate,vd.whom_to_meet as whomToMeet,vs.status , ot.organization_name as UnitName,CONCAT(et.first_name,' ',et.last_name) as EmpName,vst.visiting_schedule_id as visitingScheduleId ,vs.coming_from as visitorCompanyName,vs.idproof_number as idProofNumber, vst.otp as PassCode, vst.from_time as CheckIN,vst.to_time as CheckOUT, if(vs.night_permission!=\"true\",\"NO\",\"YES\") as nightPermission, if(vst.is_multiple_times!=\"Y\",\"NO\",\"YES\") as Multientry  FROM visitor_tbl vs  join visiting_details vd  on vd.visitor_id=vs.visitor_id  join  visiting_schedule_tbl vst on vst.visiting_details_id= vd.visiting_details_id join organization_tbl ot on ot.organization_id=vd.visting_company_id join  employee_tbl et on et.employee_id=vd.whom_to_meet and DATE(CONVERT_TZ(now(), '+00:00', '+05:30')) between vst.start_date and vst.end_date  and vst.otp='"+otp+"' and  vs.status!=\"CANCEL\" ","VisitorDetailsmapping").getSingleResult();
			return result;
	}
	


}
