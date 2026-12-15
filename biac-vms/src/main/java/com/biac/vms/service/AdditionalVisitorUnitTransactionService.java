package com.biac.vms.service;

import java.util.List;

import com.biac.vms.entity.AdditionalVisitorUnitTransaction;

public interface AdditionalVisitorUnitTransactionService {

	
	AdditionalVisitorUnitTransaction  save(AdditionalVisitorUnitTransaction additionalVisitorUnitTransaction);
	
	List<AdditionalVisitorUnitTransaction> getAll();
	
	AdditionalVisitorUnitTransaction getById(int additionalVisitorUnitTransactionId);
}
