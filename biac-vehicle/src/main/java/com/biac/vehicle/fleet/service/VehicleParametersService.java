package com.biac.vehicle.fleet.service;

import java.util.List;

import com.biac.vehicle.fleet.entity.VehicleParameters;

public interface VehicleParametersService {

	VehicleParameters saveVehicleParameters(VehicleParameters vehicleParameters);

	List<VehicleParameters> getAllVehicleParameters();

	VehicleParameters getVehicleParameters(int paramaterParentId);

	VehicleParameters editVehicleParameters(VehicleParameters vehicleParameters);
}
