package com.biac.vehicle.fleet.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.biac.vehicle.fleet.entity.VehicleTransaction;
import com.biac.vehicle.fleet.repository.VehicleTransactionRepository;

@Service
public class VehicleTransactionServiceImpl implements VehicleTransactionService {

	@Autowired
	private VehicleTransactionRepository vTRepos;
	
//	@Autowired
//	private VehicleInspectionRepository vIRepos;
	
	@Override
	public VehicleTransaction saveTrans(VehicleTransaction vehicleTransaction) {
		
		return vTRepos.save(vehicleTransaction);
	}

	@Override
	public List<VehicleTransaction> getAllTransactions() {
		
		return vTRepos.findAll();
	}

	@Override
	public VehicleTransaction getTrans(int transactionId) {
		
		return vTRepos.findById(transactionId).orElse(null);
	}

	@Override
	public VehicleTransaction editTrans(VehicleTransaction vehicleTransaction) {
		
		return vTRepos.save(vehicleTransaction);
	}

//	@Override
//	public List<VehicleTransaction> findByRootAndShift() {
//		
//		return null;
//	}

}
