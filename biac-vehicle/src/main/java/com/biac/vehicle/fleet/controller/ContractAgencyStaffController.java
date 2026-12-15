package com.biac.vehicle.fleet.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.biac.vehicle.fleet.entity.ContractAgency;
import com.biac.vehicle.fleet.entity.ContractAgencyStaff;
import com.biac.vehicle.fleet.model.MContractStaff;
import com.biac.vehicle.fleet.service.ContractAgencyStaffService;

@CrossOrigin(origins ="*", allowedHeaders = "*",maxAge = 3600)
@RestController
@RequestMapping("api/contractAgencyStaff")
public class ContractAgencyStaffController {
	
	@Autowired
	private ContractAgencyStaffService  service;
	
	
	@PostMapping("")
	public ContractAgencyStaff saveContractAgencyStaff(@RequestBody ContractAgencyStaff contractAgencyStaff) {
		return service.saveContractAgencyStaff(contractAgencyStaff);
	}

	
	@GetMapping("/all")
	public List<ContractAgencyStaff> getAllContractAgencyStaff() {
		return service.getallContractAgencyStaff();
	}
	
	
	
	@GetMapping("/unitIdAndContractorId")
	public List<MContractStaff> getDetailsByUnitIDContractorId(@RequestParam(name="unitID")int unitID,@RequestParam(name="contractorId")int contractorId) {
		return service.getContractById(contractorId, unitID);
	}
	

}
