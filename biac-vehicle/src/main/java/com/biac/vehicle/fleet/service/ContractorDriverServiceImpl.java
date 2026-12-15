package com.biac.vehicle.fleet.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.biac.vehicle.fleet.entity.ContractorDriver;
import com.biac.vehicle.fleet.repository.ContractorDriverRepository;

@Service
public class ContractorDriverServiceImpl implements ContractorDriverService {

	@Autowired
	private ContractorDriverRepository  contractorDriverRepository;
	
	
	@Override
	public ContractorDriver saveContractorDriver(ContractorDriver contractorDriver) {
		
		return contractorDriverRepository.save(contractorDriver);
	}

	@Override
	public List<ContractorDriver> getAllContractorDriver() {
		
		return contractorDriverRepository.findAll();
	}

	@Override
	public ContractorDriver getById(int contractorDriverId) {
		
		return contractorDriverRepository.findById(contractorDriverId).orElse(null);
	}

	@Override
	public void updateStatus(int contractorDriverId, String status) {
		contractorDriverRepository.statusUpdationById(contractorDriverId, status);
		
	}

	@Override
	public List<ContractorDriver> getByUnitContractorId(int unitID, int contractorId) {
		
		return contractorDriverRepository.getByUnitIdAndContractorId(unitID, contractorId);
	}

	@Override
	public void photoUpload(int contractorDriverId, String photourl) {
		contractorDriverRepository.uploadPhoto(contractorDriverId, photourl);		
	}

	@Override
	public List<ContractorDriver> getByContractorId(int contractorId) {
		
		return contractorDriverRepository.getByContractorId(contractorId);
	}

}
