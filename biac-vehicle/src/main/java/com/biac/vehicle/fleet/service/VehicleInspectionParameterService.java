package com.biac.vehicle.fleet.service;

import java.util.Date;
import java.util.List;

import com.biac.vehicle.fleet.entity.VehicleInspectionParameter;
import com.biac.vehicle.fleet.model.ParameterRequest;
import com.biac.vehicle.fleet.model.ParameterValues;

public interface VehicleInspectionParameterService {

	VehicleInspectionParameter saveVehicleInspectionParameter(VehicleInspectionParameter vehicleInspectionParameter);

	List<VehicleInspectionParameter> getAllInspectedParameterVehicles();

	VehicleInspectionParameter getInspectedParameterVehicle(int inspectionParameterId);

	VehicleInspectionParameter editInspectedParameterVehicle(VehicleInspectionParameter vehicleInspectionParameter);

	List<ParameterRequest> getByEffectiveDateAndParameterParentId(int paramaterParentId,Date effectiveDate);
	
	List<VehicleInspectionParameter> getAllInspectionParameterDetails(int paramaterParentId);
	
	List<ParameterValues> getAllDetails();
}
