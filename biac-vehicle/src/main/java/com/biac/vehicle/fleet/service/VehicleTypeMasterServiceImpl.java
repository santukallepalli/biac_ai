package com.biac.vehicle.fleet.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.biac.vehicle.fleet.entity.VehicleTypeMaster;
import com.biac.vehicle.fleet.repository.VehicleTypeMasterRepository;

@Service
public class VehicleTypeMasterServiceImpl implements VehicleTypeMasterService {

	
	@Autowired
	private VehicleTypeMasterRepository vTMRepos;
	
	@Override
	public VehicleTypeMaster save(VehicleTypeMaster vehicleTypeMaster) {
		
		return vTMRepos.save(vehicleTypeMaster);
	}

	@Override
	public List<VehicleTypeMaster> getAll() {
		
		return vTMRepos.findAll();
	}

	@Override
	public VehicleTypeMaster getById(Long vehicleTypeID) {
		
		return vTMRepos.getByVehicleTpyeId(vehicleTypeID);
	}

}
