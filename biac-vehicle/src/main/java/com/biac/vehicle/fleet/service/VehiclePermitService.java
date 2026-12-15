package com.biac.vehicle.fleet.service;

import java.util.List;

import com.biac.vehicle.fleet.entity.VehiclePermit;
import com.biac.vehicle.fleet.model.PermitRequest;

public interface VehiclePermitService {

	VehiclePermit saveVehiclePermit(VehiclePermit vehiclePermit);
	
//	VehiclePermit saveVehiclePermit(PermitRequest permit);
	
	
	List<VehiclePermit> getAllPermitedVehicles();
	
	VehiclePermit getPermitedVehicle(int vehiclepermitId);
	
	VehiclePermit editPermitedVehicle(VehiclePermit vehiclePermit);
	
	List<PermitRequest> getAllPermitedVehiclesNosAndNames();
	
	void isActiveUpdate(int vehiclepermitId, Boolean  isActive);
	
	List<VehiclePermit> getListByUnitID(int unitID);
	
	VehiclePermit getPermited(int vehicleRegId);
	
	void uploadDoc(int vehiclepermitId,String documentUploadUrl);
	
	List<VehiclePermit> getListByVendorID(int vendorId);
}
