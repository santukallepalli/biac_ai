package com.biac.vehicle.fleet.service;

import java.util.Date;
import java.util.List;

import com.biac.vehicle.fleet.entity.VehicleInspection;
import com.biac.vehicle.fleet.model.InspectionDetails;
import com.biac.vehicle.fleet.model.InspectionRequest;

public interface VehicleInspectionService {

VehicleInspection saveVehicleInspection(VehicleInspection vehicleInspection);
	
	List<VehicleInspection> getAllInspectedVehicles();
	
	VehicleInspection getInspectedVehicle(int inspectionId);
	
	VehicleInspection editInspectedVehicle(VehicleInspection vehicleInspection);
	
	List<InspectionRequest> getAllInspectionMasterDetails();
	
	
	List<InspectionDetails> getDetailsByParameterParentIdAndVehicleRegId(int paramaterParentId,int vehicleRegId,String Year,String Period);
	
	
	List<VehicleInspection> findDateAndVehicleRegId(Date effectiveDate, int vehicleRegId); 
}
