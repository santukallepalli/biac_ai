


package com.biac.vms.repository;

import java.math.BigInteger;
import java.util.Date;
import java.util.List;
import java.util.Set;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.biac.vms.entity.Visitor;
import com.biac.vms.visitorenum.VisitorEnum;

public interface VisitorRepository extends JpaRepository<Visitor, BigInteger>{
	
	@Query("from Visitor v where v.visitorId=?1")
	Visitor findById(Long id);

	@Query("from Visitor v where v.createdDate=?1 and v.visitorFullName=?2")
	List<Visitor> findVisitor(Date createdDate, String visitorFullName);

	List<Visitor> findByCreatedDateAndVisitorFullName(Date createdDate, String visitorFullName);

	@Query("select visitor from Visitor visitor join visitor.visitingDetails visitingDetails where visitor.status='Blocked'")
	List<Visitor> findBlockedVisitors();

	
	List<Visitor> findByVisitorEnum(VisitorEnum visitorEnum);

	//@Query("from Visitor v where v.status in (?1)")
	@Query("from Visitor visitor join visitor.visitingDetails visitingDetails join visitingDetails.visitingSchedule visitingSchedule where visitor.status in (?1) and visitor.approveStatus='APPROVED' and visitingDetails.isActive='Y' and visitingSchedule.isActive='Y' and (visitingSchedule.endDate >=(?2) and visitingSchedule.startDate <= (?3)) order by visitingSchedule.startDate desc ")
	List<Visitor> findVisitorsByStatus(Set<String> statusList,Date FromDate,Date Todate);
	
	@Query("from Visitor visitor join visitor.visitingDetails visitingDetails join visitingDetails.visitingSchedule visitingSchedule where visitor.status = (?1) and visitor.phoneNo=(?2) and visitor.approveStatus='APPROVED' and visitingDetails.isActive='Y' and visitingSchedule.isActive='Y'  order by visitingSchedule.startDate desc ")
	List<Visitor> findVisitorsByMobile(String statusList,String MobileNumber);
	
	//@Query("from Visitor visitor join visitor.visitingDetails visitingDetails join visitingDetails.visitingSchedule visitingSchedule where visitor.status in (?1) and visitor.approveStatus='APPROVED' and visitingDetails.isActive='Y' and visitingDetails.visitingCompanyId=(?2) and visitingSchedule.isActive='Y'  order by visitingSchedule.startDate desc ")
	@Query("from Visitor visitor join visitor.visitingDetails visitingDetails join visitingDetails.visitingSchedule visitingSchedule where visitor.status in (?1) and visitor.approveStatus='APPROVED' and visitingDetails.isActive='Y' and visitingDetails.visitingCompanyId=(?2) and visitingSchedule.isActive='Y' and (visitingSchedule.endDate >=(?3) and visitingSchedule.startDate <= (?4)) order by visitingSchedule.startDate desc ")
	List<Visitor> findUnitVisitorsByStatus(Set<String> statusList,int UnitID,Date FromDate,Date Todate);


	@Query("from Visitor visitor join visitor.visitingDetails visitingDetails join visitingDetails.visitingSchedule visitingSchedule where visitingSchedule.otp = (?1) and  visitingSchedule.isActive='Y'")
	Visitor findVisitorByOtp(Integer otp);

	@Query("from Visitor visitor join visitor.visitingDetails visitingDetails  where visitingDetails.visitorDetailsId = ?1")
	Visitor findVisitorBySchedule(Long visitingScheduleId);

	@Query("from Visitor visitor join visitor.visitingDetails visitingDetails join visitingDetails.visitingSchedule visitingSchedule where visitingDetails.isActive='Y' and visitingSchedule.isActive='Y' order by visitingSchedule.startDate desc ")
	List<Visitor> findAllVisitors();
	
	@Query("from Visitor visitor join visitor.visitingDetails visitingDetails join visitingDetails.visitingSchedule visitingSchedule where visitingDetails.isActive='Y' and visitingSchedule.isActive='Y' and visitingDetails.visitingCompanyId=(?1) order by visitingSchedule.startDate desc ")
	List<Visitor> findAllVisitorsByUntID(Long UnitID);
	
	//@Query("from Visitor visitor join visitor.visitingDetails visitingDetails join visitingDetails.visitingSchedule visitingSchedule where visitor.visitorId=?1 and visitingDetails.isActive='Y' and visitingSchedule.isActive='Y'")
	//Visitor findById(Long id);
	
	
	 @Modifying
	 @Transactional
	 @Query("update Visitor visitor set visitor.status=:status where visitor.visitorId=:visitorId")
	// @Query("update Visitor visitor set visitor.status=:status ,visitor.VisitingDetails VisitingDetails,VisitingDetails.VisitingSchedule VisitingSchedule  set VisitingSchedule.from_time= current_time() where visitor.visitorId=VisitingDetails.visitorId and VisitingDetails.visitorDetailsId = VisitingSchedule.visitorDetailsId and visitor.visitorId=:visitorId")
	void statusUpdatedByVisitorId(@Param("visitorId") Long visitorId,@Param("status") String status);
	
	 @Modifying
	 @Transactional
	@Query("update Visitor visitor set visitor.profilePicture=:imageUrl where visitor.visitorId=:visitorId")
	
	void visitorImageUpload(@Param("visitorId") Long visitorId,@Param("imageUrl") String imageUrl);
	
	 
	 
	 @Modifying
	 @Transactional
	@Query("update Visitor visitor set  visitor.visaFile=:visaUrl,visitor.passportFile =:passportUrl,visitor.cForm = :cFormUrl where visitor.visitorId=:visitorId")
	 
  void visitorDocument(@Param("visitorId") Long visitorId,@Param("visaUrl") String visaUrl,@Param("passportUrl") String passportUrl,@Param("cFormUrl") String cFormUrl);
	 
	 @Modifying
	 @Transactional
	@Query("update VisitingSchedule visitingSchedule set visitingSchedule.fromTime=:fromtime,visitingSchedule.mainGateStatus=:status where visitingSchedule.visitingScheduleId=:visitingscheduleid")
	
	void visitorCheckInUpdate(@Param("visitingscheduleid") Long visitingscheduleid,@Param("fromtime") String fromtime,@Param("status") String status);

	 	 
	 @Modifying
	 @Transactional
	 @Query("update Visitor visitor set visitor.approveStatus=:approveStatus,visitor.rejectedRemarks=:rejectedRemarks where visitor.visitorId=:visitorId")
	
	void approveStatusRemarksUpdatedByVisitorId(@Param("visitorId") Long visitorId,@Param("approveStatus") String approveStatus,@Param("rejectedRemarks") String rejectedRemarks);

	 
	 
	 @Query("select v from Visitor v where v.approveStatus=:approveStatus")
		List<Visitor> getAllDetailsByapproveStatus(@Param("approveStatus") String approveStatus);

	 
	 
	 @Modifying
	 @Transactional
	 @Query(value ="UPDATE visitor_tbl v SET  status  = CASE When (select count(*)  from additional_visitor_tbl a where  a.maingate_status in ('IN','REGISTERED') and a.visitor_id=:visitorId ) = 0 \r\n" + 
		 		"then 'OUT' else 'IN'	END  where v.visitor_id= :visitorId",nativeQuery = true)
		 void checkOutStatusByVisitorId1(@Param("visitorId") Long visitorId);
		 
	 @Modifying
	 @Transactional
	 @Query(value ="UPDATE visitor_tbl v SET  status  = CASE When (select count(*)  from visiting_schedule_tbl s where  s.maingate_status in ('IN','REGISTERED') and s.visiting_schedule_id=:visitingScheduleId ) = 0 \r\n" + 
		 		"then 'OUT' else 'IN'	END  where v.visitor_id= :visitorId",nativeQuery = true)
		 void checkOutStatusByVisitorId2(@Param("visitingScheduleId") Long visitingScheduleId,@Param("visitorId") Long visitorId);
				 
	 
	 @Modifying
	 @Transactional
	 @Query("select visitor from Visitor visitor join visitor.visitingDetails visitingDetails join visitingDetails.visitingSchedule visitingSchedule  where visitingDetails.visitingCompanyId = :unitId and visitor.approveStatus is null or visitor.approveStatus = ''")
	 List<Visitor> getAllNullVisitorByApproveStatus(@Param("unitId") int unitId);

	 
	 
	 
	 
//	 @Modifying
//	 @Transactional
//	 @Query("SELECT vs FROM Visitor vs  join VisitingDetails vd \r\n" + 
//		 		" on vd.visitorId=vs.visitorId  join  VisitingSchedule vst on\r\n" + 
//		 		" vst.visitorDetailsId= vd.visitorDetailsId join Organization ot on\r\n" + 
//		 		" ot.orgId=vd.visitingCompanyId join  Employee et on et.employeeId=vd.whomToMeet \r\n" + 
//		 		" where vd.visitingCompanyId = :unitId and approveStatus is null or approveStatus = ''")
//	 List<Visitor> getAllNullVisitorByApproveStatus(@Param("unitId") int unitId);
	 
	 
	 
	 
//	 @Modifying
//	 @Transactional
//	 @Query("update Visitor visitor set visitor.approveStatus=:approveStatus,visitor.rejectedRemarks=:rejectedRemarks where visitor.visitorId=:visitorId")
//	
//	void remarksUpdatedByVisitorId(@Param("visitorId") Long visitorId,@Param("rejectedRemarks") String rejectedRemarks,@Param("approveStatus") String approveStatus);

	 
//	 @Query("select v from Visitor v where v.approveStatus=:approveStatus and v.")
//		List<Visitor> getAllDetailsByUnitIdapproveStatus(@Param("approveStatus") String approveStatus);
//
	 
//	 @Modifying
//	 @Transactional
//	@Query("update VisitingSchedule v set v.unitCheckIn=:unitCheckIn  where v.visitingScheduleId=:visitingscheduleid")
//	
//	void visitorUnitCheckInUpdate(@Param("visitingscheduleid") Long visitingscheduleid,@Param("unitCheckIn") String unitCheckIn);
 
	 
	 
//	 @Modifying
//	 @Transactional
//	@Query("update Visitor visitor set visitor.unitCheckIn=:unitCheckIn where visitor.visitorId=:visitorId")
//	
//	void visitorUnitCheckIn(@Param("visitorId") Long visitorId,@Param("unitCheckIn") String unitCheckIn);
//
//	
//	 @Modifying
//	 @Transactional
//	@Query("update Visitor visitor set visitor.unitCheckOut=:unitCheckOut where visitor.visitorId=:visitorId")
//	
//	void visitorUnitCheckOut(@Param("visitorId") Long visitorId,@Param("unitCheckOut") String unitCheckOut);
//
//	 
//	 @Modifying
//	 @Transactional
//	@Query("update Visitor visitor set visitor.unitStatus=:unitStatus where visitor.visitorId=:visitorId")
//	
//	void visitorUnitStatus(@Param("visitorId") Long visitorId,@Param("unitStatus") String unitStatus);
// 
//
//	 @Modifying
//	 @Transactional
//	@Query("update Visitor visitor set visitor.mainGateStatus=:mainGateStatus where visitor.visitorId=:visitorId")
//	
//	void visitorMainGateStatus(@Param("visitorId") Long visitorId,@Param("mainGateStatus") String mainGateStatus);
//


//		@Modifying
//		 @Transactional
//		 @Query("update AdditionalVisitor additionalVisitor set additionalVisitor.unitCheckIn=:unitCheckIn where additionalVisitor.additionalVisitorId=:additionalVisitorId ") 
//		void unitCheckInUpdateByAdditionalVisitorId(@Param("additionalVisitorId") Long additionalVisitorId,@Param("unitCheckIn") String unitCheckIn);	

	 
	 
	 
	 
	 
	 
	 
	//void deleteById(Long visitorid);

	//@Query("select visitor from Visitor visitor join visitor.visitingDetails visitingDetails visitingDetails join visitingDetails.visitingSchedule visitingSchedule where visitingSchedule.isApproved in 'Y'")
	//List<Visitor> findApprovedVisitors();
	
//	@Query(value = "SELECT * FROM Visitor u WHERE u.status = 1", nativeQuery = true)
//	Collection<Visitor> findAllActiveVisitorNative();

//	@Query("FROM Visitor u WHERE u.visitorfullname = ?1 and u.createdate = ?2 and u.update = ?3")
//	Visitor findVisitor(String visitorfullname, LocalDateTime createdate, LocalDateTime updatedate);

	
//	 public List<AdditionalVisitor> findByAdditionalVisitorByVisitorId(Long visitorId);
		
	 @Modifying
	 @Transactional
	 @Query(value ="SELECT vs.visitor_full_name as visitorFullName, vs.phone as phoneNo,vs.visitor_id as visitorId ,vd.visting_company_id as visitingCompanyId,approve_status as approveStatus,vs.email,vs.visitor_address as visitorAddress,vs.profile_picture as profilePicture,vd.vech_no as vehicleNo,vd.visiting_purpose as visitingPurpose,vst.start_time_of_day as startTimeOfDay,vst.end_time_of_day as endTimeOfDay,vst.start_date as startDate,vd.whom_to_meet as whomToMeet,vs.status , ot.organization_name as UnitName,CONCAT(et.first_name,' ',et.last_name) as EmpName , vst.visiting_schedule_id as visitingScheduleId ,vs.coming_from as visitorCompanyName FROM visitor_tbl vs  join visiting_details vd  on vd.visitor_id=vs.visitor_id  join  visiting_schedule_tbl vst on vst.visiting_details_id= vd.visiting_details_id join organization_tbl ot on ot.organization_id=vd.visting_company_id join  employee_tbl et on et.employee_id=vd.whom_to_meet",nativeQuery = true)
	 List<Object> getvisitorDetailsApi();
	 
	 @Modifying
	 @Transactional
	 @Query("update Visitor v set v.interviewDoc = :documentUploadUrl where v.visitorId=:visitorId")

	 void uploadInterViewDocument(@Param("visitorId") Long visitorId,@Param("documentUploadUrl") String documentUploadUrl);
	 
	 @Modifying
	 @Transactional
	 @Query(value="update visitor_tbl v set v.status=:status where v.visitor_id=:visitorId ",nativeQuery = true)
		void visitorStatusUpdate(@Param("status")String status,@Param("visitorId")int visitorId);
	 
	 
}
