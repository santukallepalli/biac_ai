package com.biac.vehicle.fleet.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.biac.vehicle.fleet.entity.MultiUnitPass;
import com.biac.vehicle.fleet.service.MultiUnitPassService;

@CrossOrigin(origins ="*", allowedHeaders = "*",maxAge = 3600)
@RestController
@RequestMapping("api/multiUnitPass")
public class MultiUnitPassController {

	@Autowired
	private MultiUnitPassService mService;
	
	@PostMapping("")
	public MultiUnitPass save(@RequestBody MultiUnitPass multiUnitPass) {
		return mService.saveMultiUnitPass(multiUnitPass);
	}
	
}
