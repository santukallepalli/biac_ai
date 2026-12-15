package com.biac.vehicle.fleet.service;

import java.util.List;

import com.biac.vehicle.fleet.entity.SecurityClearance;

public interface SecurityClearanceService {

	SecurityClearance  saveSecurity(SecurityClearance clearance);
	 
	List<SecurityClearance> getAllSecurity();
	
	SecurityClearance getById(int contractorId);

//	List<SecurityRequest> getByContractorId(int contractorId);
	
	void documentUpload(int contractorId,String cOfCertificate,String companysProfile,String cOfValidContract,String pfAndEsi,String otherSecurity);
}
