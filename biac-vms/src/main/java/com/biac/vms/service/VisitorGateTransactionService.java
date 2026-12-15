package com.biac.vms.service;

import java.util.List;

import com.biac.vms.entity.VisitorGateTransaction;

public interface VisitorGateTransactionService {

	VisitorGateTransaction save(VisitorGateTransaction  visitorGateTransaction);
	
	List<VisitorGateTransaction> getAll();
	
	VisitorGateTransaction getById(int visitorGateTransactionId);
}
