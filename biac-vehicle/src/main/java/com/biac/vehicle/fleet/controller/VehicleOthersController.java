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

import com.biac.vehicle.fleet.entity.VehicleOthers;
import com.biac.vehicle.fleet.entity.VehicleReg;
import com.biac.vehicle.fleet.service.VehicleOthersService;

@CrossOrigin(origins ="*", allowedHeaders = "*",maxAge = 3600)
@RestController
@RequestMapping("api/vehicleOthers")
public class VehicleOthersController {

	@Autowired
	private VehicleOthersService vOService;
	
	@PostMapping("")
	public VehicleOthers save(@RequestBody VehicleOthers vehicleOthers) {
		return vOService.saveVehicle(vehicleOthers);
	}
	
	@GetMapping("/all")
	public List<VehicleOthers> getAllList() {
		return vOService.getAllVehicles();
	}
	
	@GetMapping("/{vehicleOthersId}")
	public VehicleOthers getByVehicleOthersId(@PathVariable("vehicleOthersId")int vehicleOthersId) {
		return vOService.getVehicle(vehicleOthersId);
	}
	
	
	@GetMapping("/regId")
	public List<VehicleOthers> getByRegId(@RequestParam int registrationId) {
		return vOService.getRegistrationId(registrationId);
	}
	
	@GetMapping("/unitIdAndRegId")
	public List<VehicleOthers> getByUnitIdAndRegId(@RequestParam int registrationId,@RequestParam int unitID) {
		return vOService.getByUnitIdAndRegistrationId(registrationId, unitID);
	}
	
	@GetMapping("/unitIdAndRegIdAndVendorId")
	public List<VehicleOthers> getByUnitIdAndRegIdAndVendorId(@RequestParam int registrationId,@RequestParam int unitID,@RequestParam int vendorId) {
		return vOService.getByUnitIdRegIdAndVendorId(registrationId, unitID, vendorId);
	}
	
	
	@GetMapping("/unitId")
	public List<VehicleOthers> getByUnitId(@RequestParam ("unitID")Integer unitID) {
		return vOService.getByUnitId(unitID);
	}


	@GetMapping("/vehicleForAndVendorId")
	public List<VehicleOthers> getByVehicleForAndVendorId(@RequestParam String vehicleFor,@RequestParam int vendorId) {
		return vOService.getByVehicleForAndVendorId(vehicleFor, vendorId);
	}

	
	@GetMapping("/unitIdAndVendorId")
	public List<VehicleOthers> getByUnitIdAndVendorId(@RequestParam int unitID,@RequestParam int vendorId) {
		return vOService.getByUnitIdAndVendorId(unitID, vendorId);
	}
	
	
	@GetMapping("/vendorId")
	public List<VehicleOthers> getDetailsByVendorId(@RequestParam(name="vendorId")int vendorId) {
		return vOService.getListByVendorId(vendorId);
	}
	

}
