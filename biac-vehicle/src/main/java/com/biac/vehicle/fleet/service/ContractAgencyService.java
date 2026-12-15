package com.biac.vehicle.fleet.service;

import java.util.List;

import com.biac.vehicle.fleet.entity.ContractAgency;
import com.biac.vehicle.fleet.model.ContractRequest;
import com.biac.vehicle.fleet.model.MContractDrivers;
import com.biac.vehicle.fleet.model.MContractRequest;
import com.biac.vehicle.fleet.model.MValidatieIdProof;
import com.biac.vehicle.fleet.model.VendorDropDown;

public interface ContractAgencyService {

	ContractAgency saveContractAgency(ContractAgency contractAgency);
	
//	public ContractAgency saveContractAgency(MContractRequest request);
	
	
	
	List<ContractAgency> getallContractAgency();
	
	ContractAgency getContract(int contractorId);
	
	ContractAgency editContract(ContractAgency contractAgency);
	
	List<ContractRequest> getAllDetails();
	
	public void updateStatus(int contractorId,String status);
	
	public void updateStatusAndRemakrs(int contractorId,String status,String rejectedRemarks);
	
	public void updateSubmission(int contractorId,String submission);
	
	public void updateRemarks(int contractorId,String status,String remarks);
	
	List<ContractAgency> getListByStatus(String status);
	
	List<ContractAgency> getListBySubmission(String submission);
	
	List<ContractAgency> getListByUnitID(Integer unitID);
	
	 public List<MContractDrivers> getContractDrivers(int unitID,int RoleID);
	 
	 public void updatesecuritySubmission(int contractorId,String securitySubmission);
	 
	 public void updateclearanceSubmission(int contractorId,String clearanceSubmission);
	 
	 public void updatehodAdminApprovalSubmission(int contractorId,String hodAdminApprovalSubmission);
	 
	 List<ContractAgency> getListBysecuritySubmission(String securitySubmission);
	 
	 List<ContractAgency> getListByclearanceSubmission(String clearanceSubmission);
	 
	 List<ContractAgency> getListByhodAdminApprovalSubmission(String hodAdminApprovalSubmission);
	 
	 List<VendorDropDown> vendorDropDownDetails();
	 
	 Object GetValidateIDProof(String idnumber);
}
