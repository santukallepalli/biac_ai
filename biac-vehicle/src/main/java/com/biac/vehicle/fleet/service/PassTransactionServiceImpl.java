package com.biac.vehicle.fleet.service;

import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.biac.vehicle.fleet.entity.PassTransaction;
import com.biac.vehicle.fleet.repository.PassTransactionRepository;

@Service
public class PassTransactionServiceImpl implements PassTransactionService {

	@Autowired
	private PassTransactionRepository  repos;
	
	@Override
	public PassTransaction save(PassTransaction passTransaction) {
		
	LocalTime time = LocalTime.now(ZoneId.of("GMT+05:30"));
		passTransaction.setDate(new Date());
	   passTransaction.setGateCheckInAndCheckOut(time.toString());
		passTransaction.setUnitCheckInAndCheckOut(time.toString());
	
		return repos.save(passTransaction);
	}

	@Override
	public List<PassTransaction> getAllPassTransactions() {
		
		return repos.findAll();
	}

	@Override
	public PassTransaction getBypassTransactionId(int passTransactionId) {
		
		return repos.findById(passTransactionId).orElse(null);
	}
	
	

}
