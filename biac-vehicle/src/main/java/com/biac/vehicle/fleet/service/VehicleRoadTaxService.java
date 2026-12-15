package com.biac.vehicle.fleet.service;

import java.util.List;

import com.biac.vehicle.fleet.entity.VehicleRoadTax;
import com.biac.vehicle.fleet.model.RoadTaxRequest;

public interface VehicleRoadTaxService {

	VehicleRoadTax saveVehicleRoadTax(VehicleRoadTax vehicleRoadTax);
	
//	VehicleRoadTax saveVehicleRoadTax(RoadTaxRequest roadTax);
	
	
	List<VehicleRoadTax> getAllVehiclesRoadTax();
	
	VehicleRoadTax getVehicleRoadTax(int vehicleroadtaxId);
	
	VehicleRoadTax editVehicleRoadTax(VehicleRoadTax vehicleRoadTax);
	
	List<RoadTaxRequest> getAllRoadTaxWithNamesAndVechicleNos();
	
	void isActiveUpdate(int vehicleroadtaxId, Boolean  isActive);
	
	
	List<VehicleRoadTax> getListByUnitID(int unitID);
	
	
	VehicleRoadTax getDetails(int vehicleRegId);
	
	void uploadDoc(int vehicleroadtaxId,String documentUploadUrl);
	
	List<VehicleRoadTax> getListByVendorID(int vendorId);
	
	
}
