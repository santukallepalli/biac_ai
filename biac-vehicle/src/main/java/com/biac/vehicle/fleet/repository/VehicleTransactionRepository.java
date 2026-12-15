package com.biac.vehicle.fleet.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.biac.vehicle.fleet.entity.VehicleTransaction;

public interface VehicleTransactionRepository extends JpaRepository<VehicleTransaction, Integer> {

//	@Query
//	List<VehicleTransaction> findByRootAndShift();
}
