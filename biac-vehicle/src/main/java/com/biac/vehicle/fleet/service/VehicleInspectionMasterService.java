package com.biac.vehicle.fleet.service;

import java.util.List;

import com.biac.vehicle.fleet.entity.VehicleInspectionMaster;
import com.biac.vehicle.fleet.model.ParameterRequest;

public interface VehicleInspectionMasterService {

	VehicleInspectionMaster saveVehicleInspectionMaster(VehicleInspectionMaster vehicleInspectionMaster);

	List<VehicleInspectionMaster> getAllInspectedMasterVehicles();

	VehicleInspectionMaster getInspectedMasterVehicle(int inspectionMasterId);

	VehicleInspectionMaster editInspectedMasterVehicle(VehicleInspectionMaster vehicleInspectionMaster);
	
	List<VehicleInspectionMaster> getAllInspectionMasterDetails(int paramaterParentId);
	
	List<ParameterRequest> findByEffectiveDate(int paramaterParentId);
	
	List<ParameterRequest> findByCurrentDateWithParameterParentId(int paramaterParentId);
	
	
	VehicleInspectionMaster findByEffectiveToDate(int paramaterParentId);
	
	
	
//	List<VehicleInspectionMaster> findByIdAndDate(Date createDate,int paramaterParentId);
	
	
//	List<ParameterDetails> getDetails(int paramaterParentId);
}
