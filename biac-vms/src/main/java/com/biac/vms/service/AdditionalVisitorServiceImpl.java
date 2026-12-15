package com.biac.vms.service;

import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.biac.vms.model.AditionalVisitorDetails;
import com.biac.vms.repository.AdditionalVisitorRepository;
import com.biac.vms.repository.VisitorRepository;

@Service
public class AdditionalVisitorServiceImpl implements AdditionalVisitorService {

	@PersistenceContext
    private EntityManager em;
	
	@Autowired
	private AdditionalVisitorRepository additionalVisitorRepository;

	@Autowired
	private VisitorRepository visitorRepository;
	
	
//	@Override
//	public void additionalVisitorStatusUpdation(Long visitorId, Long additionalVisitorId, String status) {
//		additionalVisitorRepository.statusUpdateByVisitorIdAndAdditionalVisitorId(visitorId, additionalVisitorId, status);
//
//	}

	
	
//	@Override
//	public AdditionalVisitor updateAdditionalVisitorStatus(Long VisitorId, String VStatus, Long additionalVisitorId) {
//		
//		Optional<AdditionalVisitor> dbAdditionalVisitor = additionalVisitorRepository.findById(additionalVisitorId);
//		
//		Visitor dbVisitor = visitorRepository.findById(VisitorId);
//		if(dbAdditionalVisitor != null && VStatus != null) {
//			dbAdditionalVisitor.isPresent();
//							
//			
//		}		
//			visitorRepository.save(dbVisitor);
//			AdditionalVisitor update = 	additionalVisitorRepository.save(dbAdditionalVisitor);
//		return update;
//	}
	
	@Override
	public void additionalVisitorStatusUpdation(Long additionalVisitorId, String status) {
		LocalTime time = LocalTime.now(ZoneId.of("GMT+05:30"));	
		String CheckIn;
		String CheckOut;
		
		if(status.equals("IN"))
		{
			System.out.println(1);
			CheckIn=time.toString();
			additionalVisitorRepository.CheckINstatusUpdateByAdditionalVisitorId(additionalVisitorId, status, CheckIn);
		}
		else
		{
			System.out.println(2);
			
			CheckOut=time.toString();
			additionalVisitorRepository.CheckOutstatusUpdateByAdditionalVisitorId(additionalVisitorId, status, CheckOut);
		}
		

	}
	
	@Override
	public List<AditionalVisitorDetails> getAllAdditionalVisitor(Long visitorId) {
		
		 List<AditionalVisitorDetails>  results = this.em.createNativeQuery("SELECT additional_visitor_id as AdditionalVisitorID, actual_checkin as CheckIN,actual_checkout\r\n" + 
		 		" as CheckOut,person_name as PersonName,maingate_status as status,visitor_id as visitorId,\r\n" + 
		 		" unit_checkin as unitCheckIn,unit_checkout as unitCheckOut,unit_status as unitStatus,\r\n" + 
		 		" maingate_status as mainGateStatus FROM additional_visitor_tbl where visitor_id="+visitorId+"", "AditionalVisitorDetailsmapping").getResultList();
			return results;
	}

	@Override
	public void additionalVisitorUnitCheckInUpdation(Long additionalVisitorId, String unitCheckIn,String remarks) {
		additionalVisitorRepository.unitCheckInUpdateByAdditionalVisitorId(additionalVisitorId, unitCheckIn,remarks);		
	}

	@Override
	public void additionalVisitorUnitCheckOutUpdation(Long additionalVisitorId, String unitCheckOut) {
		additionalVisitorRepository.unitCheckOutUpdateByAdditionalVisitorId(additionalVisitorId, unitCheckOut);		
	}

	@Override
	public void additionalVisitorUnitStatusUpdation(Long additionalVisitorId, String unitStatus) {
		additionalVisitorRepository.unitStatusUpdateByAdditionalVisitorId(additionalVisitorId, unitStatus);		
	}

	@Override
	public void additionalVisitorMainGateStatusUpdation(Long additionalVisitorId, String mainGateStatus) {
		LocalTime time = LocalTime.now(ZoneId.of("GMT+05:30"));	
		String CheckIn;
		String CheckOut;
		if(mainGateStatus.equals("IN"))
		{
			System.out.println(1);
			CheckIn=time.toString();
			additionalVisitorRepository.CheckINmainGateStatusUpdateByAdditionalVisitorId(additionalVisitorId, mainGateStatus, CheckIn);
		}
		else
		{
			System.out.println(2);
			
			CheckOut=time.toString();
			additionalVisitorRepository.CheckOutmainGateStatusUpdateByAdditionalVisitorId(additionalVisitorId, mainGateStatus, CheckOut);
		}
		//additionalVisitorRepository.mainGateStatusUpdateByAdditionalVisitorId(additionalVisitorId, mainGateStatus);		
	}

//	@Override
//	public void additionalVisitorUnitCheckInUpdation(Long additionalVisitorId, String unitCheckIn, Long visitorId) {
//		additionalVisitorRepository.unitCheckInUpdateByAdditionalVisitorId(additionalVisitorId, unitCheckIn, visitorId);		
//	}
	
}
