package com.biac.vms.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import com.biac.vms.entity.VisitingDetails;
import com.biac.vms.repository.VisitingDetailsRepository;

@Component("visitingDetailsService")
@Service
public class VisitingDetailsServiceImpl implements VisitingDetailsService {

	@Autowired
	VisitingDetailsRepository visitingDetailsRepository;
	
	@Override
	public VisitingDetails saveVisitingDetails(VisitingDetails visitingdetails) {
		return visitingDetailsRepository.save(visitingdetails);
	}

	@Override
	public VisitingDetails updateVisitorDetails(VisitingDetails visitingDetails) {
		VisitingDetails dbVisitingDetails = visitingDetailsRepository.findById(visitingDetails.getVisitorDetailsId());
		dbVisitingDetails.setReason(visitingDetails.getReason());
		if(dbVisitingDetails.getBlockStatus().equalsIgnoreCase("Y")){
			dbVisitingDetails.setBlockStatus("N");
		}else{
			dbVisitingDetails.setBlockStatus("Y");
		}
		VisitingDetails updatedVisitingDetails= visitingDetailsRepository.save(dbVisitingDetails);
		return updatedVisitingDetails;
	}
}


 