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

import com.biac.vehicle.fleet.entity.VendorBuses;
import com.biac.vehicle.fleet.model.ServiceResponse;
import com.biac.vehicle.fleet.model.VendorDetails;
import com.biac.vehicle.fleet.model.VendorRequest;
import com.biac.vehicle.fleet.service.VendorBusesService;

@CrossOrigin(origins ="*", allowedHeaders = "*",maxAge = 3600)
@RestController
@RequestMapping("api/vendorBuses")
public class VendorBusesController {

	@Autowired
	private VendorBusesService vBService;
	
	@PostMapping("")
	public VendorBuses saveVendorBuses(@RequestBody VendorBuses vendorBuses) {
		return vBService.saveVendorBuses(vendorBuses);
	}
	
	
//	@PostMapping("")
//	public VendorRequest save(@RequestBody VendorRequest vendor) {
//		return vBService.saveVendorBuses(vendor);
//	}
	

//	@PostMapping("")
//	public VendorBuses saveVendorBuses(@RequestBody FleetRequest request) {
//		return vBService.saveVendorBuses(request);
//	}
	
	@GetMapping("/all")
	public List<VendorRequest> getVendorBuses(){
		return vBService.getAllVendorBuses();
	}
	
	
//	@GetMapping("/all")
//	public List<VendorBuses> getAllVendorBuses(){
//		return vBService.getAllVendorBuses();
//	}
	
	@GetMapping("/{vendorId}")
	public VendorBuses getVehicleBuses(@PathVariable(name="vendorId")Integer vendorId) {
		return vBService.getVendorBuses(vendorId);
	}
	
	@PutMapping(value ="/{vendorId}")
	public VendorBuses editVehicleBuses(@RequestBody VendorBuses vendorBuses) {
		return vBService.editVendorBuses(vendorBuses);
	}

	
	
	@GetMapping("/getDetails")
	public  List<VendorDetails> getAllVendorNamesAndIds() {
		return vBService.getIsActiveVendorName();
	}
	
	
	@GetMapping("/isActiveUpdation")
	public ServiceResponse isActiveUpdation(@RequestParam(name="vendorId") int vendorId,@RequestParam(name="isActive") Boolean isActive) {
		vBService.isActiveUpdation(vendorId, isActive);
		String message= null;
		if(isActive) {
			message = "isActive activated successfully";
		}else {
			message = "isActive deactivated successfully";
		}
		return new ServiceResponse("success", message);
	}
	
	
	
	
	
	
	
//	@GetMapping("/activeNames")
//	public List<VendorBuses> getAllVendornamesByIsActive(String flag){
//		return vBService.getIsActiveVendorName(flag);
//	}
	
	
	
	
	
//	@GetMapping("/allNames")
//	public List<VendorBuses> getAllVendorNames(){
//		return vBService.getVendorNames();
//	}
	
	
}
