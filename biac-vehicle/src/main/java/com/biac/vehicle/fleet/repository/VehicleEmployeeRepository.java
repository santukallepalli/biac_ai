package com.biac.vehicle.fleet.repository;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.biac.vehicle.fleet.entity.VehicleEmployee;

public interface VehicleEmployeeRepository extends JpaRepository<VehicleEmployee, Integer> {
	
	 @Modifying
	 @Transactional
	@Query("update VehicleEmployee e set e.tLastName= :tLastName where e.iEmployeeNum = :iEmployeeNum") 
	void updatetLastNameById(@Param("tLastName") String tLastName,@Param ("iEmployeeNum") int iEmployeeNum);
	 
	
	 @Modifying
	 @Transactional
	@Query("update VehicleEmployee e set e.eVisitorDisable= 1 where e.iEmployeeNum = :iEmployeeNum") 
	void employeeInActive(@Param ("iEmployeeNum") int iEmployeeNum);



}
