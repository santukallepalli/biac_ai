package com.biac.admin.model;

public class EVO {
	
	private Long employeeId;
	private String EmpName;
	
	public EVO(Long employeeId, String empName) {
		super();
		this.employeeId = employeeId;
		this.EmpName = empName;
	
	}
	public Long getEmployeeId() {
		return employeeId;
	}
	public void setEmployeeId(Long employeeId) {
		this.employeeId = employeeId;
	}
	public String getEmpName() {
		return EmpName;
	}
	public void setEmpName(String empName) {
		EmpName = empName;
	}
		
}
