package com.biac.vehicle.fleet.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.biac.vehicle.fleet.entity.DriverPass;
import com.biac.vehicle.fleet.entity.VendorTypeMaster;
import com.biac.vehicle.fleet.service.VendorTypeMasterService;

@CrossOrigin(origins ="*", allowedHeaders = "*",maxAge = 3600)
@RestController
@RequestMapping("api/vendorTypeMaster")
public class VendorTypeMasterController {
	
	@Autowired
	private VendorTypeMasterService  service;
	
	@PostMapping("")
	public VendorTypeMaster saveVendorTypeMaster(@RequestBody VendorTypeMaster vendorTypeMaster) {
		return service.saveVendorTypeMaster(vendorTypeMaster);
	}
	
	
	@GetMapping("/all")
	public List<VendorTypeMaster> getAllVendorTypeMaster() {
		return service.getAllVendorTypeMaster();
	}
	
	@GetMapping("/{vendorTpyeMasterId}")
	public VendorTypeMaster getVendorTypeMaster(@PathVariable("vendorTpyeMasterId")Long vendorTpyeMasterId) {
		return service.getById(vendorTpyeMasterId);
	}

}
