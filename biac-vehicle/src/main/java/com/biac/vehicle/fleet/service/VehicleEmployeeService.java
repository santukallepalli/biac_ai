package com.biac.vehicle.fleet.service;

import java.util.List;

import com.biac.vehicle.fleet.entity.VehicleEmployee;
import com.biac.vehicle.fleet.model.MEmployeeRequest;

public interface VehicleEmployeeService {

VehicleEmployee saveEmp(VehicleEmployee vehicleEmployee);
	
	List<VehicleEmployee> getallEmployees();
	
	VehicleEmployee getEmp(int employeeId);
	
	VehicleEmployee editEmp(VehicleEmployee vehicleEmployee);
	
	void updateTLastName(String tLastName,int iEmployeeNum);
	
	List<MEmployeeRequest> getIdAndRouteNo();
	
	void employeeInactive(int iEmployeeNum);
	
}
