package com.biac.vehicle.fleet.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.biac.vehicle.fleet.entity.ContractorWorker;
import com.biac.vehicle.fleet.repository.ContractorWorkerRepository;

@Service
public class ContractorWorkerServiceImpl implements ContractorWorkerService {

	@Autowired
	private ContractorWorkerRepository  contractorWorkerRepository;
	
	@Override
	public ContractorWorker saveContractorWorker(ContractorWorker contractorWorker) {
		
		return contractorWorkerRepository.save(contractorWorker);
	}

	@Override
	public List<ContractorWorker> getAllContractorWorkers() {
		
		return contractorWorkerRepository.findAll();
	}

	@Override
	public ContractorWorker getById(int contractorWorkerId) {
		
		return contractorWorkerRepository.findById(contractorWorkerId).orElse(null);
	}

	@Override
	public void updateStatus(int contractorWorkerId, String status) {
		contractorWorkerRepository.statusUpdationById(contractorWorkerId, status);
		
	}

	@Override
	public List<ContractorWorker> getByUnitContractorId(int unitID, int contractorId) {
		
		return contractorWorkerRepository.getByUnitIdAndContractorId(unitID, contractorId);
	}

	@Override
	public void photoUpload(int contractorWorkerId, String photourl) {
		contractorWorkerRepository.uploadPhoto(contractorWorkerId, photourl);	
	}

	@Override
	public List<ContractorWorker> getByContractorId(int contractorId) {
		
		return contractorWorkerRepository.getByContractorId(contractorId);
	}

}
