package com.biac.vehicle.fleet.model;

import com.biac.vehicle.fleet.entity.ContractAgency;
import com.biac.vehicle.fleet.entity.ContractAgencyStaff;

public class MContractRequest {

	private ContractAgency contractAgency;
	
	private ContractAgencyStaff  contractAgencyStaff;

	public ContractAgency getContractAgency() {
		return contractAgency;
	}

	public void setContractAgency(ContractAgency contractAgency) {
		this.contractAgency = contractAgency;
	}

	public ContractAgencyStaff getContractAgencyStaff() {
		return contractAgencyStaff;
	}

	public void setContractAgencyStaff(ContractAgencyStaff contractAgencyStaff) {
		this.contractAgencyStaff = contractAgencyStaff;
	} 

		
}
