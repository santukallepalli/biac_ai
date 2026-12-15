package com.biac.vehicle.fleet.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.biac.vehicle.fleet.entity.ContractorSupervisory;
import com.biac.vehicle.fleet.repository.ContractorSupervisoryRepository;

@Service
public class ContractorSupervisorServiceImpl implements ContractorSupervisorService {

	@Autowired
	private ContractorSupervisoryRepository  contractorSupervisoryRepository;
	
	
	@Override
	public ContractorSupervisory saveContractorSupervisor(ContractorSupervisory contractorSupervisor) {
		
		return contractorSupervisoryRepository.save(contractorSupervisor);
	}

	@Override
	public List<ContractorSupervisory> getallContractorSupervisor() {
		
		return contractorSupervisoryRepository.findAll();
	}

	@Override
	public ContractorSupervisory getContract(int contractorSupervisoryId) {
		
		return contractorSupervisoryRepository.findById(contractorSupervisoryId).orElse(null);
	}

	@Override
	public void updateStatus(int contractorSupervisoryId, String status) {
		contractorSupervisoryRepository.statusUpdationById(contractorSupervisoryId, status);
		
	}

	@Override
	public List<ContractorSupervisory> getByUnitContractorId(int unitID, int contractorId) {
	
		return contractorSupervisoryRepository.getByUnitIdAndContractorId(unitID, contractorId);
	}

	@Override
	public void photoUpload(int contractorSupervisoryId, String photourl) {
		contractorSupervisoryRepository.uploadPhoto(contractorSupervisoryId, photourl);		
	}

	@Override
	public List<ContractorSupervisory> getByContractorId(int contractorId) {
		
		return contractorSupervisoryRepository.getByContractorId(contractorId);
	}

}
