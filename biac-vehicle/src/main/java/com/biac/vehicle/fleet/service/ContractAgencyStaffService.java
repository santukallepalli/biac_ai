package com.biac.vehicle.fleet.service;

import java.util.List;

import com.biac.vehicle.fleet.entity.ContractAgencyStaff;
import com.biac.vehicle.fleet.model.MContractStaff;

public interface ContractAgencyStaffService {
	
	List<MContractStaff> getContractById(int contractorId,int unitID);

	ContractAgencyStaff saveContractAgencyStaff(ContractAgencyStaff contractAgencyStaff);
	
	List<ContractAgencyStaff> getallContractAgencyStaff();
}
