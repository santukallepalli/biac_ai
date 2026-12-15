package com.biac.vms.service;

import java.util.List;

import com.biac.vms.model.AditionalVisitorDetails;

public interface AdditionalVisitorService {

	
	 //void additionalVisitorStatusUpdation(Long visitorId,Long additionalVisitorId,String status);
	
		//AdditionalVisitor updateAdditionalVisitorStatus(Long VisitorId, String VStatus, Long additionalVisitorId);
		
		void additionalVisitorStatusUpdation(Long additionalVisitorId,String status);

		List<AditionalVisitorDetails> getAllAdditionalVisitor(Long visitorId);

		void additionalVisitorUnitCheckInUpdation(Long additionalVisitorId,String unitCheckIn,String remarks);

		void additionalVisitorUnitCheckOutUpdation(Long additionalVisitorId,String unitCheckOut);

		void additionalVisitorUnitStatusUpdation(Long additionalVisitorId,String unitStatus);

		void additionalVisitorMainGateStatusUpdation(Long additionalVisitorId,String mainGateStatus);

}
