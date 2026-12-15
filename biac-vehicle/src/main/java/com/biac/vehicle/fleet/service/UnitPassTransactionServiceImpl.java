package com.biac.vehicle.fleet.service;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.biac.vehicle.fleet.entity.PassTransaction;
import com.biac.vehicle.fleet.entity.UnitPassTransaction;
import com.biac.vehicle.fleet.model.MUnitPassTransaction;
import com.biac.vehicle.fleet.repository.UnitPassTransactionRepository;

@Service
public class UnitPassTransactionServiceImpl implements UnitPassTransactionService {

	@Autowired
	private UnitPassTransactionRepository  repos;
	
	@Override
	public UnitPassTransaction save(UnitPassTransaction passTransaction) {
		
	LocalTime time = LocalTime.now(ZoneId.of("GMT+05:30"));
		passTransaction.setDate(new Date());
	   passTransaction.setUnitGateCheckInAndCheckOut(time.toString());
		//passTransaction.setUnitCheckInAndCheckOut(time.toString());
	
		return repos.save(passTransaction);
	}

	
	@Override
	public void saveUnitPassTransaction(MUnitPassTransaction unitpassTransaction) {
		UnitPassTransaction passTra =new UnitPassTransaction();
	LocalTime time = LocalTime.now(ZoneId.of("GMT+05:30"));
	   passTra.setpassFor((unitpassTransaction.getPassFor()));
	   DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd");
	   LocalDateTime now = LocalDateTime.now();
	   
  	//passTra.setDate(dateFormat);
	passTra.setUnitGateCheckInAndCheckOut(time.toString());
		//passTransaction.setUnitCheckInAndCheckOut(time.toString());
	passTra.setPassId(unitpassTransaction.getPassId());
	passTra.setUnitGateStatus(unitpassTransaction.getUnitgateStatus());
	passTra.setUnitID(unitpassTransaction.getUnitID());
	
		repos.insertUnitGatePassStatus(dtf.format(now).toString(),passTra.getpassFor(),passTra.getPassId(),passTra.getUnitID(),passTra.getUnitGateCheckInAndCheckOut(),passTra.getUnitGateStatus());
	}

	@Override
	public List<UnitPassTransaction> getAllUnitPassTransactions() {
		
		return repos.findAll();
	}

	@Override
	public UnitPassTransaction getByunitpassTransactionId(int passTransactionId) {
		
		return repos.findById(passTransactionId).orElse(null);
	}

}
