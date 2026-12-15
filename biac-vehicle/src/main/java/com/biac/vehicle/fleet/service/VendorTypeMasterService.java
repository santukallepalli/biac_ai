package com.biac.vehicle.fleet.service;

import java.util.List;

import com.biac.vehicle.fleet.entity.VendorTypeMaster;

public interface VendorTypeMasterService {

	VendorTypeMaster saveVendorTypeMaster(VendorTypeMaster vendorTypeMaster);
	
	List<VendorTypeMaster> getAllVendorTypeMaster();
	
	VendorTypeMaster getById(Long vendorTpyeMasterId);
}
