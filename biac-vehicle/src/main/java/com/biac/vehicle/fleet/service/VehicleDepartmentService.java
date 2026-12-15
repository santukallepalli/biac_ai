package com.biac.vehicle.fleet.service;

import java.util.List;

import com.biac.vehicle.fleet.entity.VehicleDepartment;

public interface VehicleDepartmentService {

	VehicleDepartment saveDept(VehicleDepartment vehicleDepartment);
	
	List<VehicleDepartment> getallDepts();
	
	VehicleDepartment getDept(int departmentId);
	
	VehicleDepartment editDept(VehicleDepartment vehicleDepartment);
	
}
