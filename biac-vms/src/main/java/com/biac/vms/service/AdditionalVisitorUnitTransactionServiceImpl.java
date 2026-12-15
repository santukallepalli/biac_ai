package com.biac.vms.service;

import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.biac.vms.entity.AdditionalVisitorUnitTransaction;
import com.biac.vms.repository.AdditionalVisitorRepository;
import com.biac.vms.repository.AdditionalVisitorUnitTransactionRepository;

@Service
public class AdditionalVisitorUnitTransactionServiceImpl implements AdditionalVisitorUnitTransactionService {

	@Autowired
	private AdditionalVisitorUnitTransactionRepository  repos;
	
	@Autowired
	private AdditionalVisitorRepository aRepos;
	
	@Override
	public AdditionalVisitorUnitTransaction save(AdditionalVisitorUnitTransaction additionalVisitorUnitTransaction) {
		
		LocalTime time = LocalTime.now(ZoneId.of("GMT+05:30"));
		additionalVisitorUnitTransaction.setDate(new Date());
		additionalVisitorUnitTransaction.setUnitCheckInAndCheckOut(time.toString());
		
		aRepos.additionalVisitorUnitStatusUpdate(additionalVisitorUnitTransaction.getAdditionalVisitorId(), additionalVisitorUnitTransaction.getUnitStatus());
		
       if(additionalVisitorUnitTransaction.getUnitStatus().equals("IN")) {
			
			//System.out.println(1);
			 String fromTime=time.toString();
			 aRepos.additionalVisitorCheckInTimeUpdate(additionalVisitorUnitTransaction.getAdditionalVisitorId(),fromTime.toString());
			
		}
		
		else {
			
			//System.out.println(2);
			String toTime=time.toString();
			
			aRepos.additionalVisitorCheckOutTimeUpdate(additionalVisitorUnitTransaction.getAdditionalVisitorId(), toTime.toString());
		}
		
		return repos.save(additionalVisitorUnitTransaction);
	}

	@Override
	public List<AdditionalVisitorUnitTransaction> getAll() {
		
		return repos.findAll();
	}

	@Override
	public AdditionalVisitorUnitTransaction getById(int additionalVisitorUnitTransactionId) {
		
		return repos.findById(additionalVisitorUnitTransactionId).orElse(null);
	}

}
