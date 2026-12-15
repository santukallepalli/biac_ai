package com.biac.vehicle.fleet.service;

import java.util.List;

import com.biac.vehicle.fleet.entity.ContractorDriver;

public interface ContractorDriverService {

	ContractorDriver saveContractorDriver(ContractorDriver contractorDriver);
	
	List<ContractorDriver> getAllContractorDriver();
	
	ContractorDriver getById(int contractorDriverId);
	
	public void updateStatus(int contractorDriverId,String status);
	
	public List<ContractorDriver> getByUnitContractorId(int unitID,int contractorId);
	
	void photoUpload(int contractorDriverId,String photourl);
	
	public List<ContractorDriver> getByContractorId(int contractorId);
	
}
