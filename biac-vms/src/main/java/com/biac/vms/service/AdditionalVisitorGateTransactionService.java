package com.biac.vms.service;

import java.util.List;

import com.biac.vms.entity.AdditionalVisitorGateTransaction;

public interface AdditionalVisitorGateTransactionService {

	AdditionalVisitorGateTransaction  save(AdditionalVisitorGateTransaction  additionalVisitorGateTransaction);
	
	List<AdditionalVisitorGateTransaction> getAll();
	
	AdditionalVisitorGateTransaction getById(int additionalVisitorGateTransactionId);
}
