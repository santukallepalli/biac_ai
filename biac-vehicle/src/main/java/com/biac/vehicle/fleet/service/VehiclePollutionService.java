package com.biac.vehicle.fleet.service;

import java.util.List;

import com.biac.vehicle.fleet.entity.VehiclePollution;
import com.biac.vehicle.fleet.model.PollutionRequest;

public interface VehiclePollutionService {

	VehiclePollution saveVehiclePollution(VehiclePollution vehiclePollution);
	
	List<VehiclePollution> getAllVehiclePollution();
	
	VehiclePollution getVehiclePollution(int vehiclepollutionId);
	
	VehiclePollution editVehiclePollution(VehiclePollution vehiclePollution);
	
	List<PollutionRequest> getAllPollutionNameAndVehicleNo();
	
	void isActiveUpdate(int vehiclepollutionId, Boolean  isActive);
	
	List<VehiclePollution> getListByUnitID(int unitID);
	
	VehiclePollution getDetails(int vehicleRegId);
	
	void uploadDoc(int vehiclepollutionId,String documentUploadUrl);
	
	List<VehiclePollution> getListByVendorId(int vendorId);
	
	

}
