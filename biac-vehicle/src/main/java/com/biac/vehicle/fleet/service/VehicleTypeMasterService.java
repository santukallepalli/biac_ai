package com.biac.vehicle.fleet.service;

import java.util.List;

import com.biac.vehicle.fleet.entity.VehicleTypeMaster;

public interface VehicleTypeMasterService {
	
	VehicleTypeMaster save(VehicleTypeMaster vehicleTypeMaster);
	
	List<VehicleTypeMaster> getAll();
	
	VehicleTypeMaster getById(Long vehicleTypeID);

}
