package com.biac.vehicle.fleet.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.biac.vehicle.fleet.entity.VehicleTypeMaster;
import com.biac.vehicle.fleet.service.VehicleTypeMasterService;

@CrossOrigin(origins ="*", allowedHeaders = "*",maxAge = 3600)
@RestController
@RequestMapping("api/vehicleTypeMaster")
public class VehicleTypeMasterController {
	
	@Autowired
	private VehicleTypeMasterService  vTMService;
	
	@PostMapping("")
	public VehicleTypeMaster saveMaster(@RequestBody VehicleTypeMaster vehicleTypeMaster) {
		return vTMService.save(vehicleTypeMaster);
	}

	@GetMapping("/all")
	public List<VehicleTypeMaster> getAllMasters(){
		return vTMService.getAll();
	}
	
	@GetMapping("/vehicleTypeId")
	public VehicleTypeMaster getById(@RequestParam Long vehicleTypeID) {
		return vTMService.getById(vehicleTypeID);
	}
	
	
}
