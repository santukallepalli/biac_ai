package com.biac.vehicle.fleet.service;

import java.util.List;

import com.biac.vehicle.fleet.entity.ContractorSupervisory;

public interface ContractorSupervisorService {
	
	ContractorSupervisory saveContractorSupervisor(ContractorSupervisory contractorSupervisor);
	
	List<ContractorSupervisory> getallContractorSupervisor();
	
	ContractorSupervisory getContract(int contractorSupervisoryId);
	
	public void updateStatus(int contractorSupervisoryId,String status);
	
	public List<ContractorSupervisory> getByUnitContractorId(int unitID,int contractorId);
	
	void photoUpload(int contractorSupervisoryId,String photourl);
	
	public List<ContractorSupervisory> getByContractorId(int contractorId);
	
}
