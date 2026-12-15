package com.biac.vehicle.fleet.service;

import java.time.LocalTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.biac.vehicle.fleet.entity.PassGenerationSchedule;
import com.biac.vehicle.fleet.repository.PassGenerationScheduleRepository;

@Service
public class PassGenerationScheduleServiceImpl implements PassGenerationScheduleService {

	@Autowired
	private PassGenerationScheduleRepository  passRepos;
	
	
	@Override
	public PassGenerationSchedule saveSchedule(PassGenerationSchedule passGenerationSchedule) {
		
		return passRepos.save(passGenerationSchedule);
	}

	@Override
	public List<PassGenerationSchedule> getList() {
		
		return passRepos.findAll();
	}

	@Override
	public PassGenerationSchedule getById(int passGenerationScheduleId) {
		
		return passRepos.findById(passGenerationScheduleId).orElse(null);
	}

	@Override
	public void passGenerationScheduleGatePassStatus(int passGenerationScheduleId, String gatePassStatus) {
		LocalTime time = LocalTime.now();
		String CheckIn;
		String CheckOut;
		if(gatePassStatus.equals("IN"))
		{
			System.out.println(1);
			CheckIn=time.toString();
			passRepos.CheckINGateStatusUpdateByPassScheduleId(passGenerationScheduleId, gatePassStatus, CheckIn);
		}
		else
		{
			System.out.println(2);
			
			CheckOut=time.toString();
			passRepos.CheckOutGateStatusUpdateByPassScheduleId(passGenerationScheduleId, gatePassStatus, CheckOut);
		}

		
	}

	@Override
	public void unitCheckInUpdate(int passGenerationScheduleId, String unitCheckIn) {
		passRepos.unitCheckUpdateByPassScheduleId(passGenerationScheduleId, unitCheckIn);
		
	}

	@Override
	public void unitCheckOutUpdate(int passGenerationScheduleId, String unitCheckOut) {
		passRepos.unitCheckOutUpdateByPassScheduleId(passGenerationScheduleId, unitCheckOut);		
	}

	@Override
	public void unitStatusUpdate(int passGenerationScheduleId, String unitStatus) {
		passRepos.unitStatusUpdateByPassScheduleId(passGenerationScheduleId, unitStatus);		
	}

	@Override
	public List<PassGenerationSchedule> getBypassGenerationId(int passGenerationId) {
		
		return passRepos.getById(passGenerationId);
	}

}
