package com.biac.vehicle.fleet.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.biac.vehicle.fleet.entity.VehiclePass;
import com.biac.vehicle.fleet.repository.VehiclePassRepository;

@Service
public class VehiclePassServiceImpl implements VehiclePassService {

	@Autowired
	private VehiclePassRepository  vehiclePassRepos;
	
	@Override
	public VehiclePass saveLabour(VehiclePass vehiclePass) {
		
		return vehiclePassRepos.save(vehiclePass);
	}

	@Override
	public List<VehiclePass> getAllVehiclePass() {
		
		return vehiclePassRepos.findAll();
	}

	@Override
	public VehiclePass getVehiclePassById(Long vehiclePassId) {
		
		return vehiclePassRepos.findById(vehiclePassId).orElse(null);
	}

	@Override
	public VehiclePass editVehiclePass(VehiclePass vehiclePass) {
		
		return vehiclePassRepos.save(vehiclePass);
	}

}
