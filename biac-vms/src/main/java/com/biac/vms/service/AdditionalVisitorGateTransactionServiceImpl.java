package com.biac.vms.service;

import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.biac.vms.entity.AdditionalVisitorGateTransaction;
import com.biac.vms.repository.AdditionalVisitorGateTransactionRepository;
import com.biac.vms.repository.AdditionalVisitorRepository;

@Service
public class AdditionalVisitorGateTransactionServiceImpl implements AdditionalVisitorGateTransactionService {

	@Autowired
	private AdditionalVisitorGateTransactionRepository  repos;
	
	@Autowired
	private AdditionalVisitorRepository aRepos;
	
	@Override
	public AdditionalVisitorGateTransaction save(AdditionalVisitorGateTransaction additionalVisitorGateTransaction) {
		
		LocalTime time = LocalTime.now(ZoneId.of("GMT+05:30"));
		additionalVisitorGateTransaction.setDate(new Date());
		additionalVisitorGateTransaction.setGateCheckInAndCheckOut(time.toString());
		
		aRepos.additionalVisitorStatusUpdate(additionalVisitorGateTransaction.getAdditionalVisitorId(), additionalVisitorGateTransaction.getGateStatus());
		
        if(additionalVisitorGateTransaction.getGateStatus().equals("IN")) {
			
			System.out.println(1);
			 String fromTime=time.toString();
			 aRepos.additionalVisitorCheckInTimeUpdate(additionalVisitorGateTransaction.getAdditionalVisitorId(),fromTime.toString());
			
		}
		
		else {
			
			System.out.println(2);
			String toTime=time.toString();
			
			aRepos.additionalVisitorCheckOutTimeUpdate(additionalVisitorGateTransaction.getAdditionalVisitorId(), toTime.toString());
		}
		
		return repos.save(additionalVisitorGateTransaction);
	}

	@Override
	public List<AdditionalVisitorGateTransaction> getAll() {
		
		return repos.findAll();
	}

	@Override
	public AdditionalVisitorGateTransaction getById(int additionalVisitorGateTransactionId) {
		
		return repos.findById(additionalVisitorGateTransactionId).orElse(null);
	}

}
