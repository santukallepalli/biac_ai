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

import com.biac.vehicle.fleet.entity.DriverPass;
import com.biac.vehicle.fleet.service.DriverPassService;

@CrossOrigin(origins ="*", allowedHeaders = "*",maxAge = 3600)
@RestController
@RequestMapping("api/driverPass")
public class DriverPassController {

	@Autowired
	private DriverPassService dPService;
	
	@PostMapping("")
	public DriverPass saveDriverPass(@RequestBody DriverPass driverPass) {
		return dPService.saveDriverPass(driverPass);
	}
	
	
	@GetMapping("/all")
	public List<DriverPass> getAllDriverPass() {
		return dPService.getAllDriverPass();
	}
	
	@GetMapping("/{driverPassId}")
	public DriverPass getDriverPass(@PathVariable("driverPassId")Long driverPassId) {
		return dPService.getDriverPassById(driverPassId);
	}
	
	@PutMapping(value="/{driverPassId}")
	public DriverPass editLabourPass(@RequestBody DriverPass driverPass) {
		return dPService.editDriverPass(driverPass);
	}
}
