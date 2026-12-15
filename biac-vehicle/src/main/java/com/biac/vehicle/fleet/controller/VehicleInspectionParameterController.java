package com.biac.vehicle.fleet.controller;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.biac.vehicle.fleet.entity.VehicleInspectionParameter;
import com.biac.vehicle.fleet.model.ParameterRequest;
import com.biac.vehicle.fleet.model.ParameterValues;
import com.biac.vehicle.fleet.service.VehicleInspectionParameterService;

@CrossOrigin(origins ="*", allowedHeaders = "*",maxAge = 3600)
@RestController
@RequestMapping("api/vehicleInspectionParameter")
public class VehicleInspectionParameterController {
	
	@Autowired
	private VehicleInspectionParameterService vIPService;
	
	
	@PostMapping("")
	public VehicleInspectionParameter saveVehicleInspectionParameter(@RequestBody VehicleInspectionParameter vehicleInspectionParameter) {
		return vIPService.saveVehicleInspectionParameter(vehicleInspectionParameter);
	}
	
	@GetMapping("/all")
	public List<VehicleInspectionParameter> getAllInspectedParameterVehicles() {
		return vIPService.getAllInspectedParameterVehicles();
	}
	
		
	@GetMapping("/{inspectionParameterId}")
	public VehicleInspectionParameter getInspectionParameter(@PathVariable(name="inspectionParameterId")Integer  inspectionParameterId) {
		return vIPService.getInspectedParameterVehicle(inspectionParameterId);
	}
	
	@PutMapping(value="/{inspectionParameterId}")
	public VehicleInspectionParameter editInspectedParameterVehicle(@RequestBody VehicleInspectionParameter vehicleInspectionParameter) {
		return vIPService.editInspectedParameterVehicle(vehicleInspectionParameter);
	}


	@GetMapping("/getValues")
	public List<ParameterRequest> getDetails(@RequestParam(name="paramaterParentId")Integer  paramaterParentId,@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)@RequestParam(name="effectiveDate")Date  effectiveDate){
		return vIPService.getByEffectiveDateAndParameterParentId(paramaterParentId, effectiveDate);
	}
	
	
	@GetMapping(value ="id/{paramaterParentId}")
	public List<VehicleInspectionParameter> getdetails(@PathVariable(name="paramaterParentId")Integer paramaterParentId){
		return vIPService.getAllInspectionParameterDetails(paramaterParentId);
	}
	

	@GetMapping("/allDetails")
	public List<ParameterValues> getAllDetailsWithNames(){
		return vIPService.getAllDetails();
	}
	
	
}
