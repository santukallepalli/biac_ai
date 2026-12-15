package com.biac.vms.service;

import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.biac.vms.entity.VisitorGateTransaction;
import com.biac.vms.repository.VisitingScheduleRepository;
import com.biac.vms.repository.VisitorGateTransactionRepository;
import com.biac.vms.repository.VisitorRepository;

@Service
public class VisitorGateTransactionServiceImpl implements VisitorGateTransactionService {

	@Autowired
	private VisitorGateTransactionRepository  repos;
	
	@Autowired
	private VisitorRepository vRepos;
	
	@Autowired
	private VisitingScheduleRepository  vsRepos;
	
	@Override
	public VisitorGateTransaction save(VisitorGateTransaction visitorGateTransaction) {
		
		LocalTime time = LocalTime.now(ZoneId.of("GMT+05:30"));				
		visitorGateTransaction.setDate(new Date());
		visitorGateTransaction.setGateCheckInAndCheckOut(time.toString());
		
		
		vRepos.visitorStatusUpdate(visitorGateTransaction.getGateStatus(),visitorGateTransaction.getVisitorId());	
		
		if(visitorGateTransaction.getGateStatus().equals("IN")) {
			
			System.out.println(1);
			 String fromTime=time.toString();
			vsRepos.visitorFromTimeUpdate(visitorGateTransaction.getVisitingScheduleId(),fromTime.toString());
			
		}
		
		else {
			
			System.out.println(2);
			String toTime=time.toString();
			
			vsRepos.visitorToTimeUpdate(visitorGateTransaction.getVisitingScheduleId(), toTime.toString());
		}
		
		return repos.save(visitorGateTransaction);
		
	
	}

	@Override
	public List<VisitorGateTransaction> getAll() {
		
		return repos.findAll();
	}

	@Override
	public VisitorGateTransaction getById(int visitorGateTransactionId) {
		
		return repos.findById(visitorGateTransactionId).orElse(null);
	}

}
