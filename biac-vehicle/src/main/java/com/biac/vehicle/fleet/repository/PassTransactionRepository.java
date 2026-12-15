package com.biac.vehicle.fleet.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.biac.vehicle.fleet.entity.PassTransaction;

public interface PassTransactionRepository extends JpaRepository<PassTransaction, Integer> {

}
