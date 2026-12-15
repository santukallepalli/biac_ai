package com.biac.vehicle.fleet.service;

import java.util.List;

import com.biac.vehicle.fleet.entity.PassTransaction;

public interface PassTransactionService {

	PassTransaction save(PassTransaction passTransaction);
	
	List<PassTransaction> getAllPassTransactions();
	
	PassTransaction getBypassTransactionId(int passTransactionId);
}
