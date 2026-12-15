package com.biac.vms.service;

import java.util.List;

import com.biac.vms.entity.VisitorUnitTransaction;

public interface VisitorUnitTransactionService {

	VisitorUnitTransaction save(VisitorUnitTransaction  visitorUnitTransaction);
	
	List<VisitorUnitTransaction> getAll();
	
	VisitorUnitTransaction getById(int visitorUnitTransactionId);
	
}
