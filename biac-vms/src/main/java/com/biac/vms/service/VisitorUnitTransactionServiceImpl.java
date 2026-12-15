package com.biac.vms.service;

import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.biac.vms.entity.VisitorUnitTransaction;
import com.biac.vms.repository.VisitingScheduleRepository;
import com.biac.vms.repository.VisitorUnitTransactionRepository;

@Service
public class VisitorUnitTransactionServiceImpl implements VisitorUnitTransactionService {

	@Autowired
	private VisitorUnitTransactionRepository  repos;
	
	
	@Autowired
	private VisitingScheduleRepository  vsRepos;
	
	@Override
	public VisitorUnitTransaction save(VisitorUnitTransaction visitorUnitTransaction) {
		
		LocalTime time = LocalTime.now(ZoneId.of("GMT+05:30"));
		visitorUnitTransaction.setDate(new Date());
		visitorUnitTransaction.setUnitCheckInAndCheckOut(time.toString());
		
		vsRepos.visitorUnitStatusUpdation(visitorUnitTransaction.getUnitSStatus(), visitorUnitTransaction.getVisitingScheduleId());

		if(visitorUnitTransaction.getUnitSStatus().equals("IN")) {
			
			System.out.println(1);
			String unitCheckIn = time.toString();
			vsRepos.unitCheckInTimeUpdate(visitorUnitTransaction.getVisitingScheduleId(), unitCheckIn);
		}
		
		else {
			
			System.out.println(2);
			String unitCheckOut = time.toString();
			vsRepos.unitCheckOutTimeUpdate(visitorUnitTransaction.getVisitingScheduleId(), unitCheckOut);
		}
		
		return repos.save(visitorUnitTransaction);
	}

	@Override
	public List<VisitorUnitTransaction> getAll() {
		
		return repos.findAll();
	}

	@Override
	public VisitorUnitTransaction getById(int visitorUnitTransactionId) {
		
		return repos.findById(visitorUnitTransactionId).orElse(null);
	}

}
