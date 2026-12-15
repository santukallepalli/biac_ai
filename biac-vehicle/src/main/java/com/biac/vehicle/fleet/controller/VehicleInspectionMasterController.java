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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.biac.vehicle.fleet.entity.VehicleInspectionMaster;
import com.biac.vehicle.fleet.model.ParameterRequest;
import com.biac.vehicle.fleet.service.VehicleInspectionMasterService;

@CrossOrigin(origins ="*", allowedHeaders = "*",maxAge = 3600)
@RestController
@RequestMapping("api/vehicleInspectionMaster")
public class VehicleInspectionMasterController {

	@Autowired
	private VehicleInspectionMasterService vIMService;
	
	
	@PostMapping("")
	public VehicleInspectionMaster save(@RequestBody VehicleInspectionMaster vehicleInspectionMaster) {
		return vIMService.saveVehicleInspectionMaster(vehicleInspectionMaster);
	}
	
	@GetMapping("/all")
	public List<VehicleInspectionMaster> getAllMasterInspectedVehicles(){
		return vIMService.getAllInspectedMasterVehicles();
	}
	
	@GetMapping("/{inspectionMasterId}")
	public VehicleInspectionMaster getVehicle(@PathVariable(name="inspectionMasterId")Integer inspectionMasterId) {
		return vIMService.getInspectedMasterVehicle(inspectionMasterId);
	}
	
	@PutMapping(value ="/{inspectionMasterId}")
	public VehicleInspectionMaster editVehicle(@RequestBody VehicleInspectionMaster vehicleInspectionMaster) {
		return vIMService.editInspectedMasterVehicle(vehicleInspectionMaster);
	}

	
	@GetMapping(value ="id/{paramaterParentId}")
	public List<VehicleInspectionMaster> getdetails(@PathVariable(name="paramaterParentId")Integer paramaterParentId){
		return vIMService.getAllInspectionMasterDetails(paramaterParentId);
	}
	
	
	@GetMapping("/date")
	public List<ParameterRequest> findByDate(@RequestParam("paramaterParentId") int paramaterParentId) {
		
	
		return vIMService.findByEffectiveDate(paramaterParentId);
	}
	
	@GetMapping("/dateById")
	public List<ParameterRequest> findByDateByParameterParentId(@RequestParam("paramaterParentId") int paramaterParentId) {
		
		return vIMService.findByCurrentDateWithParameterParentId(paramaterParentId);
	}
	
	@GetMapping(value ="parentid/{paramaterParentId}")
	public VehicleInspectionMaster findByEffectiveToDate(@PathVariable(name="paramaterParentId")Integer paramaterParentId) {
		return vIMService.findByEffectiveToDate(paramaterParentId);
	}
	
	
	
	
	
//	@GetMapping("/search")
//	public List<VehicleInspectionMaster> getCreateDateAndParameterId(@DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @RequestParam("createDate") Date createDate,
//				@RequestParam("paramaterParentId") int paramaterParentId){
//		
//		System.out.println(createDate +" , "+paramaterParentId);
//		return vIMService.findByIdAndDate(createDate, paramaterParentId);
//	}
	
	
}
