package com.biac.vehicle.fleet.service;

import java.util.List;

import com.biac.vehicle.fleet.entity.PassGenerationSchedule;

public interface PassGenerationScheduleService {
	
	PassGenerationSchedule  saveSchedule(PassGenerationSchedule passGenerationSchedule);
	
	List<PassGenerationSchedule> getList();
	
	PassGenerationSchedule getById(int passGenerationScheduleId);

	void passGenerationScheduleGatePassStatus(int passGenerationScheduleId,String gatePassStatus);

	void unitCheckInUpdate(int passGenerationScheduleId,String unitCheckIn);
	
	void unitCheckOutUpdate(int passGenerationScheduleId,String unitCheckOut);

	void unitStatusUpdate(int passGenerationScheduleId,String unitStatus);
	
	List<PassGenerationSchedule> getBypassGenerationId(int passGenerationId);

}
