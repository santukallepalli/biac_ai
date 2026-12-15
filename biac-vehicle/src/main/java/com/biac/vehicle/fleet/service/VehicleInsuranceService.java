package com.biac.vehicle.fleet.service;

import java.util.List;

import com.biac.vehicle.fleet.entity.VehicleInsurance;
import com.biac.vehicle.fleet.model.InsuranceRequest;

public interface VehicleInsuranceService {

	VehicleInsurance saveInsurance(VehicleInsurance vehicleInsurance);

	List<VehicleInsurance> getAllVehicleInsurance();

	VehicleInsurance getVehicleInsurance(int vehicleInsuranceId);

	VehicleInsurance editVehicleInsurance(VehicleInsurance vehicleInsurance);
	
	List<InsuranceRequest> getAllVendorNamesAndVehicleNos();
	
	void isActiveUpdate(int vehicleInsuranceId, Boolean  isActive);
	
	
	List<VehicleInsurance> getListByUnitID(int unitID);
	
	
	VehicleInsurance getVehicle(int vehicleRegId);
	
	void uploadDoc(int vehicleInsuranceId,String documentUploadUrl);
	
	List<VehicleInsurance> getListByVendorID(int vendorId);
	
}
