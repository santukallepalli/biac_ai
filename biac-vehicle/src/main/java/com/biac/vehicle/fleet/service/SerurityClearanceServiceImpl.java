package com.biac.vehicle.fleet.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.biac.vehicle.fleet.entity.SecurityClearance;
import com.biac.vehicle.fleet.repository.SecurityClearanceRepository;

@Service
public class SerurityClearanceServiceImpl implements SecurityClearanceService {

	
	@Autowired
	private SecurityClearanceRepository securityRepos;

	@Override
	public SecurityClearance saveSecurity(SecurityClearance clearance) {

		return securityRepos.save(clearance);
	}


	@Override
	public List<SecurityClearance> getAllSecurity() {
		
		return securityRepos.findAll();
	}


//	@Override
//	public void documentUpload(int contractorId, String cOfCertificate, String companysProfile,
//			String cOfValidContract, String pfAndEsi, String otherSecurity) {
//		 securityRepos.document(contractorId, cOfCertificate, companysProfile, cOfValidContract, pfAndEsi, otherSecurity);
//		
//	}

	
	
	@Override
	public void documentUpload(int contractorId, String cOfCertificate, String companysProfile,
	String cOfValidContract, String pfAndEsi, String otherSecurity) {
		if(cOfCertificate!="" )
		{
		securityRepos.document1(contractorId, cOfCertificate);
		}
		if(companysProfile!="" )
		{
		securityRepos.document2(contractorId, companysProfile);
		}
		if(cOfValidContract!="" )
		{
		securityRepos.document3(contractorId, cOfValidContract);
		}
		if( pfAndEsi!="" )
		{
		securityRepos.document4(contractorId, pfAndEsi);
		}
		if(otherSecurity!="")
		{
		securityRepos.document5(contractorId, otherSecurity);

		}





	}
	
	
	

	@Override
	public SecurityClearance getById(int contractorId) {
	
		return securityRepos.getSecurityClearnceByContractorID(contractorId);
	}




//	@Override
//	public List<SecurityRequest> getByContractorId(int contractorId) {
//	//	List<SecurityClearance> clearance = securityRepos.findAll(); 
//		
//		List<SecurityRequest> req = new ArrayList<SecurityRequest>();
//		
//		for (SecurityRequest securityRequest : req) {
//			SecurityRequest sreq = new SecurityRequest();
//			sreq.setAnyOtherSecurityClearance(securityRequest.getAnyOtherSecurityClearance());
//			sreq.setCompanysProfile(securityRequest.getCompanysProfile());
//			sreq.setContractorId(securityRequest.getContractorId());
//			sreq.setCopyOfCertificate(securityRequest.getCopyOfCertificate());
//			sreq.setCopyOfValidContract(securityRequest.getCopyOfValidContract());
//			sreq.setDate(securityRequest.getDate());
//			sreq.setLetterRefferenceNo(securityRequest.getLetterRefferenceNo());
//			sreq.setPfAndESIpaying(securityRequest.getPfAndESIpaying());
//			sreq.setAnyOtherSecurityClearance(securityRequest.getAnyOtherSecurityClearance());
//			
//			
//			req.add(sreq);
//		}
//			
//		return req;
//	}

}
