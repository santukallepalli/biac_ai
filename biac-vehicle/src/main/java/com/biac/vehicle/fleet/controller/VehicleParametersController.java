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

import com.biac.vehicle.fleet.entity.VehicleParameters;
import com.biac.vehicle.fleet.service.VehicleParametersService;

@CrossOrigin(origins ="*", allowedHeaders = "*",maxAge = 3600)
@RestController
@RequestMapping("api/vehicleParameters")
public class VehicleParametersController {
	
	@Autowired
	private VehicleParametersService vPService;

	
	@PostMapping("")
	public VehicleParameters save(@RequestBody VehicleParameters vehicleParameters) {
		return vPService.saveVehicleParameters(vehicleParameters);
	}
	
	@GetMapping("/all")
	public List<VehicleParameters> getAllVehicles(){
		return vPService.getAllVehicleParameters();
	}
	
	@GetMapping("/{paramaterParentId}")
	public VehicleParameters getVehicleParameters(@PathVariable(name="paramaterParentId")Integer paramaterParentId) {
		return vPService.getVehicleParameters(paramaterParentId);
	}
	
	@PutMapping(value ="/{paramaterParentId}")
	public VehicleParameters editVehicleParameters(@RequestBody VehicleParameters vehicleParameters) {
		return vPService.editVehicleParameters(vehicleParameters);
	}

}
