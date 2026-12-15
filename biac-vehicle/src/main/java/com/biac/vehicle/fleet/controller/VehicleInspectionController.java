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

import com.biac.vehicle.fleet.entity.VehicleInspection;
import com.biac.vehicle.fleet.model.InspectionDetails;
import com.biac.vehicle.fleet.model.InspectionRequest;
import com.biac.vehicle.fleet.service.VehicleInspectionService;

@CrossOrigin(origins ="*", allowedHeaders = "*",maxAge = 3600)
@RestController
@RequestMapping("api/vehicleInspection")
public class VehicleInspectionController {
	
	@Autowired
	private VehicleInspectionService vIService;
	
	@PostMapping("")
	public VehicleInspection saveVehicleInspection(@RequestBody VehicleInspection vehicleInspection) {
		return vIService.saveVehicleInspection(vehicleInspection);
	}
	
	@GetMapping("/all")
	public List<VehicleInspection> getAllInspectedVehicles() {
		return vIService.getAllInspectedVehicles();
	}
	
	
	@GetMapping("/getDetails")
	public List<InspectionRequest> getDetails() {
		return vIService.getAllInspectionMasterDetails();
	}
	
	
	@GetMapping("/{inspectionId}")
	public VehicleInspection getInspection(@PathVariable(name="inspectionId")Integer  inspectionId) {
		return vIService.getInspectedVehicle(inspectionId);
	}
	
	@PutMapping(value="/{inspectionId}")
	public VehicleInspection editInspectedVehicle(@RequestBody VehicleInspection vehicleInspection) {
		return vIService.editInspectedVehicle(vehicleInspection);
	}
	
	
	@GetMapping("/values")
	public List<InspectionDetails> getInspectionDetails(@RequestParam(name="paramaterParentId")Integer  paramaterParentId,
			@RequestParam(name="vehicleRegId")Integer  vehicleRegId,
			@RequestParam(name="Year")String  Year,@RequestParam(name="Period")String  Period) {
		return vIService.getDetailsByParameterParentIdAndVehicleRegId(paramaterParentId, vehicleRegId,Year,Period);
	}
	
	
	 @GetMapping("/search")
		public List<VehicleInspection> findByDateAndId(@DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @RequestParam("effectiveDate") Date effectiveDate,
				@RequestParam("vehicleRegId") int vehicleRegId) {
		 
		 	System.out.println(effectiveDate +" , "+vehicleRegId);
			return vIService.findDateAndVehicleRegId(effectiveDate, vehicleRegId);	
		} 
	
	
}
