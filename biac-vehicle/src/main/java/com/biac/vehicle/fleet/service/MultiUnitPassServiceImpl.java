package com.biac.vehicle.fleet.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.biac.vehicle.fleet.entity.MultiUnitPass;
import com.biac.vehicle.fleet.repository.MultiUnitPassRepository;

@Service
public class MultiUnitPassServiceImpl implements MultiUnitPassService {

	@Autowired
	private MultiUnitPassRepository  multiUnitPassRepository; 
	
	@Override
	public MultiUnitPass saveMultiUnitPass(MultiUnitPass multiUnitPass) {
	
		return multiUnitPassRepository.save(multiUnitPass);
	}

}
