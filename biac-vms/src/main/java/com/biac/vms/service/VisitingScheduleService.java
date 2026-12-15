package com.biac.vms.service;

import java.util.Date;
import java.util.List;

import com.biac.vms.entity.VisitingSchedule;


public interface VisitingScheduleService {

	VisitingSchedule approveVisitor(VisitingSchedule visitingSchedule);

	List<VisitingSchedule> findByDate(Date startDate, Date endDate);

	boolean isOtpExist(Integer otp);
	
	public void VisitingScheduleStartDate(Date startDate,Long visitingScheduleId);

	public void VisitingScheduleEndDate(Date endDate,Long visitingScheduleId);

	void visitorUnitCheckInUpdation(String unitCheckIn,Long visitingScheduleId,String remarks);

	void visitorUnitCheckOutUpdation(String unitCheckOut,Long visitingScheduleId);

	void visitorUnitStatusUpdation(String unitStatus,Long visitingScheduleId);

	void visitorMainGateStatusUpdation(String mainGateStatus,Long visitingScheduleId);
	
	void visitorMainGateCheckInUpdation(String fromTime,Long visitingScheduleId);

	void visitorMainGateCheckOutUpdation(String toTime,Long visitingScheduleId);

	
}
