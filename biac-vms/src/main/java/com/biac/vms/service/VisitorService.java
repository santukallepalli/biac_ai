package com.biac.vms.service;

import java.util.Date;
import java.util.List;

import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.biac.vms.entity.Visitor;
import com.biac.vms.entity.VisitorRequest;
import com.biac.vms.model.MVisitorTransaction;
import com.biac.vms.model.MVisitors;
import com.biac.vms.model.VisitorDetailsApi;
import com.biac.vms.model.VisitorDetailsVO;

public interface VisitorService {

	Visitor saveVisitor(VisitorRequest visitor);
	
	Visitor saveOtherUnitVisitor(VisitorRequest visitor);

	List<Visitor> getAllVisitors();
	
	List<Visitor> getAllVisitorsByUntID(Long UnitID);

	Visitor getVisitor(Long visitorId);

	//public void delete(Long visitorid);

//	List<Visitor> getVisitors(Visitor visitor);

	Visitor updateVisitor(Visitor visitor, Long visitorId);
	
	List<Visitor> findByDateName(Date createdDate,String visitorFullName);

	List<Visitor> getBlockedVisitorList();

	Visitor reAssignVisitor(VisitorRequest visitor);

	List<Visitor> getAllVisitorsByStatus(Visitor visitor);
	
	List<Visitor> getAllUnitVisitorsByStatus(VisitorDetailsVO visitor);

	Visitor updateVisitorStatus(Long VisitorId, String VStatus,Long VisitingScheduleID);

	VisitorRequest getVisitorByOTP(Integer otp);

	List<Visitor> visitorSearch(VisitorRequest visitoreRequest);
	
	List<Visitor> visitorSearchbymob(String MobileNumber);
	
	
	
	List<Visitor> unitvisitorSearch(VisitorRequest visitoreRequest);

	List<VisitorDetailsApi> getvisitorDetailsApi();
	
	List<VisitorDetailsApi> getApprovalvisitorDetailsApi(int UnitID);
	
	Object getVisitorDetailsApiByOtp(Integer otp);
	
	List<Visitor> getVisitorByUnitIdAndApproveStatus(int unitId);
	
	void visitorStatusUpdation(Long visitorId,String status);
	
	void visitorCancel(Long visitorId, String Mobile,String Otp);
	
	void visitorImageUpload(Long visitorId,String status,String  imageUrl,Long VisitingScheduleID);
	
//	void visitorCheckIN(Long visitorId,String unitCheckIn,Long AdditionalVisitorId);
	
	void foreignVisitorDocumentsUpload(Long visitorId,String  visaUrl,String passportUrl,String cFormUrl);
	
	//void foreignVisitorDocumentsUpload(Long visitorId,MultipartFile file);
	
	List<VisitorDetailsApi> getGreyList();
	
	void visitorApprove(Long visitorId,String approveStatus,String rejectedRemarks,Long VisitingScheduleID);
	
//	void visitorReject(Long visitorId,String rejectedRemarks,String approveStatus);
	
	
	List<Visitor> getListByApproveStatus(String approveStatus);
	
	void visitorStatusUpdate(Long visitorId,Long visitingScheduleId);
	
	
//	void visitorUnitCheckInUpdation(Long visitorId,String unitCheckIn,Long visitingscheduleid);
//	
//	void visitorUnitCheckOutUpdation(Long visitorId,String unitCheckOut);
//	
//	void visitorunitStatusUpdation(Long visitorId,String unitStatus);
//
//	void visitorMainGateStatusUpdation(Long visitorId,String mainGateStatus);

	
	//List<VisitingSchedule> findByDate(Date startDate, Date endDate);

	
	
	//List<Visitor> getVisitorApproveList();
	
//	VisitingDetails saveVisitingDetails(VisitingDetails visitingdetails);
	
	
//	List<AdditionalVisitor> getAllAdditionalVisitor(Long visitorId);
	
	void uploadInterViewDoc(Long visitorId,String documentUploadUrl);
	
	List<MVisitors> GetVisitorsbyUnit(int UnitId,String Status,String FromDate,String Todate);
	
	 List<MVisitorTransaction> GetVisitorTransactions(int VisitorId,int TrType);
	
}
