package com.biac.vehicle.fleet.service;

import java.util.List;

import com.biac.vehicle.fleet.entity.VendorBuses;
import com.biac.vehicle.fleet.model.VendorDetails;
import com.biac.vehicle.fleet.model.VendorRequest;

public interface VendorBusesService {

	VendorBuses saveVendorBuses(VendorBuses vendorBuses);
	
//	VendorBuses saveVendorBuses(FleetRequest vendor);

//	VendorRequest saveVendorBuses(VendorRequest vendor);
	
//	List<VendorBuses> getVendorNames();

	VendorBuses getVendorBuses(int vendorId);

	VendorBuses editVendorBuses(VendorBuses vendorBuses);
	
//	List<VendorBuses> getAllVendorBusesById(int vendorId);
	
	List<VendorRequest> getAllVendorBuses();
	
	List<VendorDetails> getIsActiveVendorName();
	
	void isActiveUpdation(int vendorId, Boolean  isActive);
}
