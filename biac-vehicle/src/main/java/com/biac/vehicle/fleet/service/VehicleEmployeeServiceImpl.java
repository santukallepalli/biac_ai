package com.biac.vehicle.fleet.service;

import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.biac.vehicle.fleet.entity.VehicleEmployee;
import com.biac.vehicle.fleet.model.MContractDrivers;
import com.biac.vehicle.fleet.model.MEmployeeRequest;
import com.biac.vehicle.fleet.repository.VehicleEmployeeRepository;

@Service
public class VehicleEmployeeServiceImpl implements VehicleEmployeeService {

	@PersistenceContext
    private EntityManager em;
	
	
	@Autowired
	private VehicleEmployeeRepository vERepos;
	
	@Override
	public VehicleEmployee saveEmp(VehicleEmployee vehicleEmployee) {
		
		return vERepos.save(vehicleEmployee);
	}

	@Override
	public List<VehicleEmployee> getallEmployees() {
		
		return vERepos.findAll();
	}

	@Override
	public VehicleEmployee getEmp(int employeeId) {
		
		return vERepos.findById(employeeId).orElse(null);
	}

	@Override
	public VehicleEmployee editEmp(VehicleEmployee vehicleEmployee) {
		
		return vERepos.save(vehicleEmployee);
	}

	@Override
	public void updateTLastName(String tLastName, int iEmployeeNum) {
		vERepos.updatetLastNameById(tLastName, iEmployeeNum);
		
	}

	@Override
	public List<MEmployeeRequest> getIdAndRouteNo() {
		
		List<MEmployeeRequest>  results = this.em.createNativeQuery("select  i_employee_num as ID, t_last_name as RouteNo ,t_first_name as VehicleNo from  tbl_employees ", "MEmployeeRequestmapping").getResultList();
						
		return results;
	}

	@Override
	public void employeeInactive(int iEmployeeNum) {
		vERepos.employeeInActive(iEmployeeNum);
		
	}





}
