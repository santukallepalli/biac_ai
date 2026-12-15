package com.biac.vehicle.fleet.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.biac.vehicle.fleet.entity.VehicleDepartment;
import com.biac.vehicle.fleet.repository.VehicleDepartmentRepository;

@Service
public class VehicleDepartmentServiceImpl implements VehicleDepartmentService {

	@Autowired
	private VehicleDepartmentRepository vDRepos;
	
	@Override
	public VehicleDepartment saveDept(VehicleDepartment vehicleDepartment) {
		
		return vDRepos.save(vehicleDepartment);
	}

	@Override
	public List<VehicleDepartment> getallDepts() {
		
		return vDRepos.findAll();
	}

	@Override
	public VehicleDepartment getDept(int departmentId) {
		
		return vDRepos.findById(departmentId).orElse(null);
	}

	@Override
	public VehicleDepartment editDept(VehicleDepartment vehicleDepartment) {
		
		return vDRepos.save(vehicleDepartment);
	}

}
