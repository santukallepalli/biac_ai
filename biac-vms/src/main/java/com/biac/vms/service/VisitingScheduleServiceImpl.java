package com.biac.vms.service;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import com.biac.vms.entity.VisitingSchedule;
import com.biac.vms.repository.VisitingScheduleRepository;

@Component("visitingScheduleService")
@Service
public class VisitingScheduleServiceImpl implements VisitingScheduleService {
	
	@Autowired
	VisitingScheduleRepository visitingScheduleRepository;
	
	@Override
	public VisitingSchedule approveVisitor(VisitingSchedule visitingSchedule) {
		VisitingSchedule dbVisitingSchedule = visitingScheduleRepository.findById(visitingSchedule.getVisitingScheduleId());
		dbVisitingSchedule.setReason(visitingSchedule.getReason());
		if(dbVisitingSchedule.getIsApproved()!= null && dbVisitingSchedule.getIsApproved().equalsIgnoreCase("Y")){
			dbVisitingSchedule.setIsApproved("N");
		}else{
			dbVisitingSchedule.setIsApproved("Y");
		}
		VisitingSchedule updatedVisitingSchedule = visitingScheduleRepository.save(dbVisitingSchedule);
		return updatedVisitingSchedule ;
	}
	
	
	@Override
	public boolean isOtpExist(Integer otp) {
		boolean otpExist = false;
		try {
			VisitingSchedule visitingSchedule = visitingScheduleRepository.findVisitingScheduleByOtp(otp);	
			if(visitingSchedule != null) {
				System.out.println(visitingSchedule);
				System.out.println(visitingSchedule.getVisitingDetails());
				System.out.println(visitingSchedule.getVisitingDetails().getVisitor());
				
				Long currentTime = new Date().getTime();
				String startDateTime = visitingSchedule.getStartDate() + " "+ visitingSchedule.getStartTimeOfDay();
				String endDateTime = visitingSchedule.getEndDate() + " "+ visitingSchedule.getEndTimeOfDay();
				System.out.println( startDateTime +  " -- " + endDateTime );
				
				SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
				Date startDate  = format.parse(startDateTime);
				Date endDate = format.parse(endDateTime);
				
				if((startDate.getTime() <= currentTime) && (currentTime  <= endDate.getTime())) {
					otpExist = true;
				}
			}
		}catch (Exception e) {
			// TODO: handle exception
		}
		
		return otpExist;
	}

	
	
	
	@Override
	public List<VisitingSchedule> findByDate(Date startDate, Date endDate) {
		
		List<VisitingSchedule> vs = visitingScheduleRepository.findByStartdateAndEnddate(startDate, endDate);
		List<VisitingSchedule> vList = new ArrayList<VisitingSchedule>();
		for (VisitingSchedule v : vs) {
			vList.add(v);
		}
		return vList;
	}


	@Override
	public void VisitingScheduleStartDate(Date startDate, Long visitingScheduleId) {
		visitingScheduleRepository.visitingScheduleStartDateUpdate(visitingScheduleId, startDate);		
	}


	@Override
	public void VisitingScheduleEndDate(Date endDate, Long visitingScheduleId) {
		visitingScheduleRepository.visitingScheduleEndDateUpdate(visitingScheduleId, endDate);		
	}
	
	@Override
	public void visitorUnitCheckInUpdation(String unitCheckIn,Long visitingScheduleId,String remarks) {
		visitingScheduleRepository.visitorUnitCheckInUpdate(visitingScheduleId, unitCheckIn,remarks);
		
	}


	@Override
	public void visitorUnitCheckOutUpdation(String unitCheckOut, Long visitingScheduleId) {
		visitingScheduleRepository.visitorUnitCheckOutUpdate(visitingScheduleId, unitCheckOut);		
	}


	@Override
	public void visitorUnitStatusUpdation(String unitStatus, Long visitingScheduleId) {
		visitingScheduleRepository.visitorUnitStatusUpdate(visitingScheduleId, unitStatus);		
	}


	@Override
	public void visitorMainGateStatusUpdation(String mainGateStatus, Long visitingScheduleId) {
		visitingScheduleRepository.visitorMainGateStatusUpdate(visitingScheduleId, mainGateStatus);		
	}


	@Override
	public void visitorMainGateCheckInUpdation(String fromTime, Long visitingScheduleId) {
		visitingScheduleRepository.visitorMainGateCheckIn(visitingScheduleId, fromTime);		
	}


	@Override
	public void visitorMainGateCheckOutUpdation(String toTime, Long visitingScheduleId) {
		visitingScheduleRepository.visitorMainGateCheckOut(visitingScheduleId, toTime);		
	}


	
	
}
