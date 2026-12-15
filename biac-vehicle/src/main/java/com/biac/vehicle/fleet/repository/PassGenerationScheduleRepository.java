package com.biac.vehicle.fleet.repository;

import java.util.List;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.biac.vehicle.fleet.entity.PassGeneration;
import com.biac.vehicle.fleet.entity.PassGenerationSchedule;

public interface PassGenerationScheduleRepository extends JpaRepository<PassGenerationSchedule, Integer> {

	
	@Modifying
	 @Transactional
	 @Query("update PassGenerationSchedule v set v.gatePassStatus=:gatePassStatus , v.gatePassCheckIn=:CheckIn where v.passGenerationScheduleId=:passGenerationScheduleId") 
	void CheckINGateStatusUpdateByPassScheduleId(@Param("passGenerationScheduleId") int passGenerationScheduleId,@Param("gatePassStatus") String gatePassStatus,@Param("CheckIn") String CheckIn);	
	

	@Modifying
	 @Transactional
	 @Query("update PassGenerationSchedule v set v.gatePassStatus=:gatePassStatus , v.gatePassCheckOut=:CheckOut where v.passGenerationScheduleId=:passGenerationScheduleId") 
	void CheckOutGateStatusUpdateByPassScheduleId(@Param("passGenerationScheduleId") int passGenerationScheduleId,@Param("gatePassStatus") String gatePassStatus,@Param("CheckOut")String CheckOut);	

	
	@Modifying
	 @Transactional
	 @Query("update PassGenerationSchedule v set v.unitCheckIn=:unitCheckIn  where v.passGenerationScheduleId=:passGenerationScheduleId") 
	void unitCheckUpdateByPassScheduleId(@Param("passGenerationScheduleId") int passGenerationScheduleId,@Param("unitCheckIn") String unitCheckIn);	

	
	@Modifying
	 @Transactional
	 @Query("update PassGenerationSchedule v set v.unitCheckOut=:unitCheckOut  where v.passGenerationScheduleId=:passGenerationScheduleId") 
	void unitCheckOutUpdateByPassScheduleId(@Param("passGenerationScheduleId") int passGenerationScheduleId,@Param("unitCheckOut") String unitCheckOut);	


	@Modifying
	 @Transactional
	 @Query("update PassGenerationSchedule v set v.unitStatus=:unitStatus  where v.passGenerationScheduleId=:passGenerationScheduleId") 
	void unitStatusUpdateByPassScheduleId(@Param("passGenerationScheduleId") int passGenerationScheduleId,@Param("unitStatus") String unitStatus);	

	
	@Query("select p from PassGenerationSchedule p where  p.passGenerationId=:passGenerationId")
	List<PassGenerationSchedule>  getById(@Param("passGenerationId") int passGenerationId);

	
	
	
}
