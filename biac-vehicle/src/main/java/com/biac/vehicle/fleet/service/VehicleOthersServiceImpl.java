package com.biac.vehicle.fleet.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.biac.vehicle.fleet.entity.VehicleOthers;
import com.biac.vehicle.fleet.repository.VehicleOthersRepository;

@Service
public class VehicleOthersServiceImpl implements VehicleOthersService {

	@Autowired
	private VehicleOthersRepository vORepos;
	
	@Override
	public VehicleOthers saveVehicle(VehicleOthers vehicleOthers) {
	
		return vORepos.save(vehicleOthers);
	}

	@Override
	public List<VehicleOthers> getAllVehicles() {
		
		return vORepos.findAll();
	}

	@Override
	public VehicleOthers getVehicle(int vehicleOthersId) {
		
		return vORepos.findById(vehicleOthersId).get();
	}

	@Override
	public List<VehicleOthers> getRegistrationId(int registrationId) {
		
		return vORepos.getByRegistrationId(registrationId);
	}

	@Override
	public List<VehicleOthers> getByUnitIdAndRegistrationId(int registrationId, int unitID) {
		
		return vORepos.getByUnitIdAndRegistrationId(registrationId, unitID);
	}

	@Override
	public List<VehicleOthers> getByUnitIdRegIdAndVendorId(int registrationId, int unitID, int vendorId) {
		
		return vORepos.getByUnitIdAndRegIdAndVendorId(registrationId, unitID, vendorId);
	}

	@Override
	public List<VehicleOthers> getByUnitId(int unitID) {
		
		return vORepos.getByUnitId(unitID);
	}

	@Override
	public List<VehicleOthers> getByVehicleForAndVendorId(String vehicleFor, int vendorId) {
	
		return vORepos.getByVendorIdAndVehicleFor(vehicleFor, vendorId);
	}

	@Override
	public List<VehicleOthers> getByUnitIdAndVendorId(int unitID, int vendorId) {
		
		return vORepos.getByUnitIdVendorId(unitID, vendorId);
	}

	@Override
	public List<VehicleOthers> getListByVendorId(int vendorId) {
	
		return vORepos.getByVendorId(vendorId);
	}

}
