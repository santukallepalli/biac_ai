package com.biac.admin.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.biac.admin.entity.Employee;
import com.biac.admin.model.EmployeeResponse;
import com.biac.admin.model.LoginVO;
import com.biac.admin.model.ResetPasswordVO;
import com.biac.admin.model.ServiceResponse;
import com.biac.admin.service.EmployeeService;

@RestController
@CrossOrigin(origins="*", allowedHeaders="*")
@RequestMapping("/api/admin/employee")
public class EmployeeController {

	@Autowired
	private EmployeeService empService;
	@PostMapping("")
	public Employee addEmployee(@RequestBody Employee employee) {
		
		return empService.createEmployee(employee);
		
	}
	
	@GetMapping("/{empId}")
	public Employee getEmployee(@PathVariable("empId") Long empId) {
		Optional<Employee> emp = empService.retrieveEmployee(empId);
		if(emp.isPresent()) {
			return emp.get();
		}else
			return emp.orElse(new Employee());
	}
	
	
	@GetMapping("")
	public List<Employee> getEmployees() {
		return empService.retrieveAllEmployees();
	}
	
	
	
//	@GetMapping("")
//	public List<Employee> getEmployees() {
//		return empService.retrieveAllEmployees();
//	}
	
	@GetMapping("/unit/{unitId}")
	public List<Employee> getEmployeesByOrganization(@PathVariable(name = "unitId")Integer unitId) {
		return empService.retrieveEmployeesByUnit(unitId);
	}
	@PostMapping("/login")
	public Employee login(@RequestBody LoginVO loginVO) {
		return empService.login(loginVO.getUserName(), loginVO.getPassword());
		//System.out.println();
	}
	
	
	@GetMapping("/employeeStatusUpdation")
	public ServiceResponse employeeStatusUpdation(@RequestParam Long employeeId,@RequestParam String isActive) {
		empService.employeeStatusUpdation(employeeId, isActive);
		return new ServiceResponse("success", "Asset type employee status updation successfully");
	}
	
//	 @GetMapping("/getEmployeeDetails/{employeeId}")
//	 public Object getEmployeeDetails(@PathVariable(name = "employeeId")Long employeeId) {
//		 return empService.getEmployeeDetails(employeeId);
//	 }
	 
	
	
	
	 @GetMapping("/getEmployeeDetails/{unitId}")
	 public List<Employee> getEmployeeDetails(@PathVariable(name = "unitId") Integer unitId) {
		 return empService.getEmployeeDetails(unitId);
	 }
	
	 @GetMapping("/forgotPassword/{email}")
	 public ServiceResponse forgotPassword(@PathVariable(name = "email") String email) {
		return empService.forgotPassword(email);
	 }
	 
	 @PostMapping("/resetPassword")
	 public ServiceResponse resetPassword(@RequestBody ResetPasswordVO resetPasswordVO) {
		return empService.resetPassword(resetPasswordVO.getEmail(),resetPasswordVO.getPassword(),resetPasswordVO.getConfirmPassword());
	 }
	 @GetMapping("/GetVisitorDetailsByOtp/{otp}")
	 public Object getVisitorDetailsApiByOtp(@PathVariable(name = "otp")Integer otp) {
		 return empService.getVisitorDetailsApiByOtp(otp);
	 }
}
