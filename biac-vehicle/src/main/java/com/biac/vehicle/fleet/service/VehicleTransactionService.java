package com.biac.vehicle.fleet.service;

import java.util.List;

import com.biac.vehicle.fleet.entity.VehicleTransaction;

public interface VehicleTransactionService {
	
	VehicleTransaction saveTrans(VehicleTransaction  vehicleTransaction);
	
	List<VehicleTransaction> getAllTransactions();
	
	VehicleTransaction getTrans(int transactionId);
	
	VehicleTransaction editTrans(VehicleTransaction  vehicleTransaction);
	
	//List<VehicleTransaction> findByRootAndShift();

}
