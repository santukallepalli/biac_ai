package com.biac.admin.service;

import java.util.List;
import java.util.Optional;

import com.biac.admin.entity.Employee;
import com.biac.admin.model.EmployeeResponse;
import com.biac.admin.model.EmployeeVo;
import com.biac.admin.model.ServiceResponse;

public interface EmployeeService {

	public Employee createEmployee(Employee employee);

	//public List<Employee> retrieveAllEmployees();

	public Optional<Employee> retrieveEmployee(Long id);

	public void deleteEmployee(Long id);

	public List<Employee> retrieveEmployeesByUnit(Integer unitId);

	public Employee login(String userName,String password);
	
	void employeeStatusUpdation(Long employeeId,String isActive);
	
//	Object getEmployeeDetails(Long employeeId);
	
	List<Employee> getEmployeeDetails(Integer unitId);
	
	public ServiceResponse forgotPassword(String email);

	public ServiceResponse resetPassword(String email, String password, String confirmPassword);
	
	public List<Employee> retrieveAllEmployees();
	
	Object getVisitorDetailsApiByOtp(Integer otp);



}
