package com.biac.vms.repository;

import java.util.Optional;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.biac.vms.entity.AdditionalVisitor;

public interface AdditionalVisitorRepository extends JpaRepository<AdditionalVisitor, Long> {

	AdditionalVisitor save(Optional<AdditionalVisitor> dbAdditionalVisitor);

	
//	 @Modifying
//	 @Transactional
//	 @Query("update AdditionalVisitor additionalVisitor set additionalVisitor.status=:status where additionalVisitor.additionalVisitorId=:additionalVisitorId") 
//	void statusUpdateByAdditionalVisitorId(@Param("additionalVisitorId") Long additionalVisitorId,@Param("status") String status);	


	
	
	@Modifying
	 @Transactional
	 @Query("update AdditionalVisitor additionalVisitor set additionalVisitor.status=:status, additionalVisitor.actualCheckIn =:CheckIn where additionalVisitor.additionalVisitorId=:additionalVisitorId") 
	void CheckINstatusUpdateByAdditionalVisitorId(@Param("additionalVisitorId") Long additionalVisitorId,@Param("status") String status,@Param("CheckIn") String CheckIn);	
	
	@Modifying
	 @Transactional
	 @Query("update AdditionalVisitor additionalVisitor set additionalVisitor.status=:status, additionalVisitor.actualCheckOut=:CheckOut where additionalVisitor.additionalVisitorId=:additionalVisitorId") 
	void CheckOutstatusUpdateByAdditionalVisitorId(@Param("additionalVisitorId") Long additionalVisitorId,@Param("status") String status,@Param("CheckOut") String CheckOut);	
	
	

	
	
	@Modifying
	 @Transactional
	 @Query("update AdditionalVisitor v set v.unitCheckIn=:unitCheckIn,v.remarks=:remarks  where v.additionalVisitorId=:additionalVisitorId") 
	void unitCheckInUpdateByAdditionalVisitorId(@Param("additionalVisitorId") Long additionalVisitorId,@Param("unitCheckIn") String unitCheckIn,@Param("remarks") String remarks);	


	@Modifying
	 @Transactional
	 @Query("update AdditionalVisitor v set v.unitCheckOut=:unitCheckOut where v.additionalVisitorId=:additionalVisitorId") 
	void unitCheckOutUpdateByAdditionalVisitorId(@Param("additionalVisitorId") Long additionalVisitorId,@Param("unitCheckOut") String unitCheckOut);	


	@Modifying
	 @Transactional
	 @Query("update AdditionalVisitor v set v.unitStatus=:unitStatus where v.additionalVisitorId=:additionalVisitorId") 
	void unitStatusUpdateByAdditionalVisitorId(@Param("additionalVisitorId") Long additionalVisitorId,@Param("unitStatus") String unitStatus);	

	
	@Modifying
	 @Transactional
	 @Query("update AdditionalVisitor v set v.mainGateStatus=:mainGateStatus , v.actualCheckIn=:CheckIn where v.additionalVisitorId=:additionalVisitorId") 
	void CheckINmainGateStatusUpdateByAdditionalVisitorId(@Param("additionalVisitorId") Long additionalVisitorId,@Param("mainGateStatus") String mainGateStatus,String CheckIn);	
	
	@Modifying
	 @Transactional
	 @Query("update AdditionalVisitor v set v.mainGateStatus=:mainGateStatus,v.actualCheckOut=:CheckOut where v.additionalVisitorId=:additionalVisitorId") 
	void CheckOutmainGateStatusUpdateByAdditionalVisitorId(@Param("additionalVisitorId") Long additionalVisitorId,@Param("mainGateStatus") String mainGateStatus, String CheckOut);	

	
	@Modifying
	 @Transactional
	 @Query("update AdditionalVisitor v set v.status=:status where v.additionalVisitorId=:additionalVisitorId") 
	void additionalVisitorStatusUpdate(@Param("additionalVisitorId") Long additionalVisitorId,@Param("status") String status);	

	@Modifying
	 @Transactional
	 @Query("update AdditionalVisitor v set v.unitStatus=:unitStatus where v.additionalVisitorId=:additionalVisitorId") 
	void additionalVisitorUnitStatusUpdate(@Param("additionalVisitorId") Long additionalVisitorId,@Param("unitStatus") String unitStatus);	

	
	 @Modifying
	 @Transactional
	@Query("update AdditionalVisitor v set v.actualCheckIn=:unitCheckIn  where v.additionalVisitorId=:additionalVisitorId")
	
	void additionalVisitorCheckInTimeUpdate(@Param("additionalVisitorId") Long additionalVisitorId,@Param("unitCheckIn") String unitCheckIn);
 
	 @Modifying
	 @Transactional
	@Query("update AdditionalVisitor v set v.actualCheckOut=:unitCheckOut  where v.additionalVisitorId=:additionalVisitorId")
	
	void additionalVisitorCheckOutTimeUpdate(@Param("additionalVisitorId") Long additionalVisitorId,@Param("unitCheckOut") String unitCheckOut);
	
	 
	 @Modifying
	 @Transactional
	@Query("update AdditionalVisitor v set v.unitCheckIn=:unitCheckIn  where v.additionalVisitorId=:additionalVisitorId")
	
	void additionalVisitorUnitCheckInTimeUpdate(@Param("additionalVisitorId") Long additionalVisitorId,@Param("unitCheckIn") String unitCheckIn);
 
	 @Modifying
	 @Transactional
	@Query("update AdditionalVisitor v set v.unitCheckOut=:unitCheckOut  where v.additionalVisitorId=:additionalVisitorId")
	
	void additionalVisitorUnitCheckOutTimeUpdate(@Param("additionalVisitorId") Long additionalVisitorId,@Param("unitCheckOut") String unitCheckOut);
	
//	 @Query("from AdditionalVisitor av where av.visitorId =:visitorId")
//	 public List<AdditionalVisitor> findByAdditionalVisitorByVisitorId(Long visitorId);
	 
	 
	 
}


