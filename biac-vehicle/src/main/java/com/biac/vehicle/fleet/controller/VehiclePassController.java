package com.biac.vehicle.fleet.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.biac.vehicle.fleet.entity.VehiclePass;
import com.biac.vehicle.fleet.service.VehiclePassService;

@CrossOrigin(origins ="*", allowedHeaders = "*",maxAge = 3600)
@RestController
@RequestMapping("api/vehiclePass")
public class VehiclePassController {

	@Autowired
	private VehiclePassService vPService;
	
	
	@PostMapping("")
	public VehiclePass saveVehiclePass(@RequestBody VehiclePass vehiclePass) {
		return vPService.saveLabour(vehiclePass);
	}
	
	
	@GetMapping("/all")
	public List<VehiclePass> getAllVehiclePass() {
		return vPService.getAllVehiclePass();
	}
	
	@GetMapping("/{vehiclePassId}")
	public VehiclePass getVehiclePass(@PathVariable("vehiclePassId")Long vehiclePassId) {
		return vPService.getVehiclePassById(vehiclePassId);
	}
	
	@PutMapping(value="/{vehiclePassId}")
	public VehiclePass editVehiclePass(@RequestBody VehiclePass vehiclePass) {
		return vPService.editVehiclePass(vehiclePass);
	}
}
