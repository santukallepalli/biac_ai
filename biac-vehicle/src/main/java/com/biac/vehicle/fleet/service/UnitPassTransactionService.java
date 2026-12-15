package com.biac.vehicle.fleet.service;

import java.util.List;


import com.biac.vehicle.fleet.entity.UnitPassTransaction;
import com.biac.vehicle.fleet.model.MUnitPassTransaction;

public interface UnitPassTransactionService {

	UnitPassTransaction save(UnitPassTransaction passTransaction);
	
	//void save(MUnitPassTransaction passTransaction);
	
	void saveUnitPassTransaction(MUnitPassTransaction unitpassTransaction);
	
	List<UnitPassTransaction> getAllUnitPassTransactions();
	
	UnitPassTransaction getByunitpassTransactionId(int passTransactionId);
}
