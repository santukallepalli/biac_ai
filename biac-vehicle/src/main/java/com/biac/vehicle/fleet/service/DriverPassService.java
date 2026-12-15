package com.biac.vehicle.fleet.service;

import java.util.List;

import com.biac.vehicle.fleet.entity.DriverPass;

public interface DriverPassService {

	
	DriverPass saveDriverPass(DriverPass driverPass);
	
    List<DriverPass> getAllDriverPass();
	
    DriverPass getDriverPassById(Long driverPassId);
	
    DriverPass editDriverPass(DriverPass driverPass);

	
}
