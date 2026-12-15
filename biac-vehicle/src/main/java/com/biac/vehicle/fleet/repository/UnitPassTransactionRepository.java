package com.biac.vehicle.fleet.repository;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.biac.vehicle.fleet.entity.UnitPassTransaction;


public interface UnitPassTransactionRepository extends JpaRepository<UnitPassTransaction, Integer> {
	
	 @Modifying
	 @Transactional
	 @Query(value = "insert into unit_pass_transaction_tbl (date,pass_for,pass_id,unit_id,unit_gate_checkin_and_checkout,unit_gate_status) VALUES (:date,:pass_for,:pass_id,:unit_id,:unit_gate_checkin_and_checkout,:unit_gate_status)",nativeQuery = true)
	
	void insertUnitGatePassStatus(@Param("date") String date,@Param("pass_for") int pass_for,@Param("pass_id") int pass_id,@Param("unit_id") int unit_id,@Param("unit_gate_checkin_and_checkout") String unit_gate_checkin_and_checkout,@Param("unit_gate_status") String unit_gate_status);

}
