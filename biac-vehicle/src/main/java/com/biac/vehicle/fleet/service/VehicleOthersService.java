package com.biac.vehicle.fleet.service;

import java.util.List;

import com.biac.vehicle.fleet.entity.VehicleOthers;
import com.biac.vehicle.fleet.entity.VehicleReg;

public interface VehicleOthersService {
	
	 VehicleOthers saveVehicle(VehicleOthers vehicleOthers);
		
		List<VehicleOthers> getAllVehicles();
		
		VehicleOthers getVehicle(int vehicleOthersId);
		
		List<VehicleOthers> getRegistrationId(int registrationId);
		
		List<VehicleOthers> getByUnitIdAndRegistrationId(int registrationId,int unitID);
		
		List<VehicleOthers> getByUnitIdRegIdAndVendorId(int registrationId,int unitID,int vendorId);
		
		List<VehicleOthers> getByUnitId(int unitID);
		
		List<VehicleOthers> getByVehicleForAndVendorId(String vehicleFor,int vendorId);
		
		List<VehicleOthers> getByUnitIdAndVendorId(int unitID,int vendorId);
		
		List<VehicleOthers> getListByVendorId(int vendorId);
		
}
