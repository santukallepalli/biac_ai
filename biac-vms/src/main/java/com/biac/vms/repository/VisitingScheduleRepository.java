package com.biac.vms.repository;

import java.math.BigInteger;
import java.util.Date;
import java.util.List;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.biac.vms.entity.VisitingSchedule;

public interface VisitingScheduleRepository extends JpaRepository<VisitingSchedule, BigInteger> {

	@Query("from VisitingSchedule v where v.visitingScheduleId=?1")
	VisitingSchedule findById(Long visitingScheduleId);

	@Query(value = "from VisitingSchedule t where startDate BETWEEN :startDate AND :endDate")
	List<VisitingSchedule> findByStartdateAndEnddate(@Param("startDate") Date startDate,@Param("endDate")Date endDate);

	@Query("from VisitingSchedule v where v.otp=?1")
	VisitingSchedule findVisitingScheduleByOtp(Integer otp);
	
	
	 @Modifying
	 @Transactional
	@Query("update VisitingSchedule v set v.startDate=:startDate where v.visitingScheduleId=:visitingScheduleId")
	
	void visitingScheduleStartDateUpdate(@Param("visitingScheduleId") Long visitingScheduleId,@Param("startDate") Date startDate);


	 @Modifying
	 @Transactional
	@Query("update VisitingSchedule v set v.endDate=:endDate where v.visitingScheduleId=:visitingScheduleId")
	
	void visitingScheduleEndDateUpdate(@Param("visitingScheduleId") Long visitingScheduleId,@Param("endDate") Date endDate);

	
	 @Modifying
	 @Transactional
	@Query("update VisitingSchedule v set v.unitCheckIn=:unitCheckIn,v.remarks=:remarks  where v.visitingScheduleId=:visitingScheduleId")
	
	void visitorUnitCheckInUpdate(@Param("visitingScheduleId") Long visitingScheduleId,@Param("unitCheckIn") String unitCheckIn,@Param("remarks") String remarks);
 
	 @Modifying
	 @Transactional
	@Query("update VisitingSchedule v set v.unitCheckOut=:unitCheckOut  where v.visitingScheduleId=:visitingScheduleId")
	
	void visitorUnitCheckOutUpdate(@Param("visitingScheduleId") Long visitingScheduleId,@Param("unitCheckOut") String unitCheckOut);


	 @Modifying
	 @Transactional
	@Query("update VisitingSchedule v set v.unitStatus=:unitStatus  where v.visitingScheduleId=:visitingScheduleId")
	
	void visitorUnitStatusUpdate(@Param("visitingScheduleId") Long visitingScheduleId,@Param("unitStatus") String unitStatus);

	 
	 @Modifying
	 @Transactional
	@Query("update VisitingSchedule v set v.mainGateStatus=:mainGateStatus  where v.visitingScheduleId=:visitingScheduleId")
	
	void visitorMainGateStatusUpdate(@Param("visitingScheduleId") Long visitingScheduleId,@Param("mainGateStatus") String mainGateStatus);

	 @Modifying
	 @Transactional
	@Query("update VisitingSchedule v set v.fromTime=:fromTime  where v.visitingScheduleId=:visitingScheduleId")
	 
   void visitorMainGateCheckIn(@Param("visitingScheduleId") Long visitingScheduleId,@Param("fromTime") String fromTime); 
	 

	 @Modifying
	 @Transactional
	@Query("update VisitingSchedule v set v.toTime=:toTime  where v.visitingScheduleId=:visitingScheduleId")
	 
   void visitorMainGateCheckOut(@Param("visitingScheduleId") Long visitingScheduleId,@Param("toTime") String toTime); 

	 
	 
	 @Modifying
	 @Transactional
	@Query(value = "update visiting_schedule_tbl v set v.unit_status=:unitStatus  where v.visiting_schedule_id=:visitingScheduleId",nativeQuery = true)
	
	void visitorUnitStatusUpdation(@Param("unitStatus") String unitStatus,@Param("visitingScheduleId")Long visitingScheduleId);

	 
	 
	 
	 @Modifying
	 @Transactional
	@Query("update VisitingSchedule v set v.fromTime=:fromTime  where v.visitingScheduleId=:visitingScheduleId")
	 
   void visitorFromTimeUpdate(@Param("visitingScheduleId") Long visitingScheduleId,@Param("fromTime") String fromTime); 
	
	 
	 @Modifying
	 @Transactional
	@Query("update VisitingSchedule v set v.toTime=:toTime  where v.visitingScheduleId=:visitingScheduleId")
	 
   void visitorToTimeUpdate(@Param("visitingScheduleId") Long visitingScheduleId,@Param("toTime") String toTime); 

	 
	 
	 @Modifying
	 @Transactional
	@Query("update VisitingSchedule v set v.unitCheckIn=:unitCheckIn  where v.visitingScheduleId=:visitingScheduleId")
	
	void unitCheckInTimeUpdate(@Param("visitingScheduleId") Long visitingScheduleId,@Param("unitCheckIn") String unitCheckIn);
 
	 @Modifying
	 @Transactional
	@Query("update VisitingSchedule v set v.unitCheckOut=:unitCheckOut  where v.visitingScheduleId=:visitingScheduleId")
	
	void unitCheckOutTimeUpdate(@Param("visitingScheduleId") Long visitingScheduleId,@Param("unitCheckOut") String unitCheckOut);

	 
	 
	 
	 
//	 @Modifying
//	 @Transactional
//	 @Query(value="update visiting_schedule_tbl v set v.unit_status=:unitStatus where v.visitor_id=:visitorId ",nativeQuery = true)
//		void visitorUnitStatusUpdate(@Param("status")String status,@Param("visitorId")int visitorId);

	 
	 
//	@Query("from VisitingSchedule v where v.startDate=?1 and v.endDate=?2")
//	List<VisitingSchedule> findByStartdateAndEnddate(@Param("startDate")@DateTimeFormat(iso = ISO.DATE) Date startDate,
//			@Param("endDate") @DateTimeFormat(iso = ISO.DATE)  Date endDate);

}
