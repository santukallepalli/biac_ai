package com.biac.vehicle.fleet.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.biac.vehicle.fleet.entity.DriverPass;
import com.biac.vehicle.fleet.repository.DriverPassRepository;

@Service
public class DriverPassServiceImpl implements DriverPassService {

	
	@Autowired
	private DriverPassRepository  driverPassRepos;
	
	
	@Override
	public DriverPass saveDriverPass(DriverPass driverPass) {
	
		return driverPassRepos.save(driverPass);
	}

	@Override
	public List<DriverPass> getAllDriverPass() {
		
		return driverPassRepos.findAll();
	}

	@Override
	public DriverPass getDriverPassById(Long driverPassId) {
	
		return driverPassRepos.findById(driverPassId).orElse(null);
	}

	@Override
	public DriverPass editDriverPass(DriverPass driverPass) {
		
		return driverPassRepos.save(driverPass);
	}

}
