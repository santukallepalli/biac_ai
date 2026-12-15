package com.biac.vehicle.fleet.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.biac.vehicle.fleet.entity.VendorTypeMaster;
import com.biac.vehicle.fleet.repository.VendorTypeMasterRepository;

@Service
public class VendorTypeMasterServiceImpl implements VendorTypeMasterService {

	@Autowired
	private VendorTypeMasterRepository  vTMRepos;
	
	@Override
	public VendorTypeMaster saveVendorTypeMaster(VendorTypeMaster vendorTypeMaster) {
		
		return vTMRepos.save(vendorTypeMaster);
	}

	@Override
	public List<VendorTypeMaster> getAllVendorTypeMaster() {
	
		return vTMRepos.findAll();
	}

	@Override
	public VendorTypeMaster getById(Long vendorTpyeMasterId) {
		
		return vTMRepos.findById(vendorTpyeMasterId).orElse(null);
	}

}
