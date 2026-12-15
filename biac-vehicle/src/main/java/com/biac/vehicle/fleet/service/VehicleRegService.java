package com.biac.vehicle.fleet.service;

import java.util.List;

import com.biac.vehicle.fleet.entity.VehicleReg;
import com.biac.vehicle.fleet.model.MParameterValidityDates;
import com.biac.vehicle.fleet.model.MParameterValidityPercent;
import com.biac.vehicle.fleet.model.MVehicleAllDetails;
import com.biac.vehicle.fleet.model.NameRequest;
import com.biac.vehicle.fleet.model.VehicleDropDown;
import com.biac.vehicle.fleet.model.VehicleRegDetails;

public interface VehicleRegService {

	VehicleReg saveVehicle(VehicleReg vehicleReg);
	
	List<VehicleReg> getAllVehicles();
	
	VehicleReg getVehicle(int vehicleRegId);
	
	VehicleReg editVehicle(VehicleReg vehicleReg);
	
	List<NameRequest> getAllNamesAndDetails();
	
//	List<VehicleReg> getAllWithVendorName();
	
//<VendorNameRequest> getAllVendorNames();
	
	List<VehicleRegDetails> getVehicleNoAndId(int vendorId);
	
	void isActiveUpdate(int vehicleRegId, Boolean  isActive);
	
	List<VehicleReg> getListByUnitID(int unitID);
	
	void uploadDoc(int vehicleRegId,String documentUploadUrl);
	
	List<VehicleReg> getListByUnitIDAndVendorId(int unitID,int vendorId);
	
	List<VehicleReg> getListByVendorId(int vendorId);
	
	List<MVehicleAllDetails> getAllVehicleDetailsByVehicleRegId(int vehicleRegId);
	
    List<VehicleDropDown> getVehicleDropDown(int vendorId,int unitID);
	
	List<MParameterValidityDates> getMParameterValidityDates(int vehicleRegId);
	
	List<MParameterValidityPercent> getMParameterValidityPercent(int vendorId);
	
	
}
