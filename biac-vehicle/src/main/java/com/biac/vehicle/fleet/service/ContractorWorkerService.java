package com.biac.vehicle.fleet.service;

import java.util.List;

import com.biac.vehicle.fleet.entity.ContractorWorker;

public interface ContractorWorkerService {

	ContractorWorker saveContractorWorker(ContractorWorker contractorWorker);
	
	List<ContractorWorker> getAllContractorWorkers();
	
	ContractorWorker getById(int contractorWorkerId);
	
	public void updateStatus(int contractorWorkerId,String status);
	
	public List<ContractorWorker> getByUnitContractorId(int unitID,int contractorId);
	
	void photoUpload(int contractorWorkerId,String photourl);
	
	public List<ContractorWorker> getByContractorId(int contractorId);
	
}
