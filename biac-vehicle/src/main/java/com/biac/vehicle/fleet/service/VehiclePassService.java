package com.biac.vehicle.fleet.service;

import java.util.List;

import com.biac.vehicle.fleet.entity.VehiclePass;

public interface VehiclePassService {

	VehiclePass saveLabour(VehiclePass vehiclePass);
	
    List<VehiclePass> getAllVehiclePass();
	
    VehiclePass getVehiclePassById(Long vehiclePassId);
	
    VehiclePass editVehiclePass(VehiclePass vehiclePass);

}
