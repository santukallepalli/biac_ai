package com.biac.vms.service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.biac.vms.entity.AdditionalVisitor;
import com.biac.vms.entity.AdditionalVisitorGateTransaction;
import com.biac.vms.entity.VisitingDetails;
import com.biac.vms.entity.VisitingSchedule;
import com.biac.vms.entity.Visitor;
import com.biac.vms.entity.VisitorGateTransaction;
import com.biac.vms.entity.VisitorRequest;
import com.biac.vms.model.AditionalVisitorDetails;
import com.biac.vms.model.MVisitorTransaction;
import com.biac.vms.model.MVisitors;
import com.biac.vms.model.VisitorDetailsApi;
import com.biac.vms.model.VisitorDetailsVO;
import com.biac.vms.repository.AdditionalVisitorGateTransactionRepository;
import com.biac.vms.repository.AdditionalVisitorRepository;
import com.biac.vms.repository.VisitingDetailsRepository;
import com.biac.vms.repository.VisitingScheduleRepository;
import com.biac.vms.repository.VisitorGateTransactionRepository;
import com.biac.vms.repository.VisitorRepository;
import com.biac.vms.util.SMSUtil;
import com.biac.vms.visitorenum.VisitorEnum;
@Service
public class VisitorServiceImpl implements VisitorService {

	@PersistenceContext
    private EntityManager em;
	
	@Autowired
	private VisitorRepository visitorRepository;
	
	@Autowired
	private VisitingScheduleRepository scheduleRepository;

	@Autowired
	private VisitingDetailsRepository detailsRepository;
	
	@Autowired
	private AdditionalVisitorRepository additionalVisitorRepository;
	
	@Autowired
	private AdditionalVisitorGateTransactionRepository additionalVisitorGateTransactionRepository;
	
	@Autowired
	 private VisitorGateTransactionRepository visitorGateTransactionRepository;
	
//	@Autowired
//	VisitingDetailsRepository drepos;
	
	@Autowired
	private SMSUtil smsUtil;
	
	private final Path root = Paths.get("documents");
	
	@Override
	@Transactional
	public Visitor saveVisitor(VisitorRequest visitorReq) {

		Visitor visitor = visitorReq.getVisitor();
		visitor.setCreatedDate(new Date());
		visitor.setStatus("REGISTERED");
		visitor.setVisitorEnum(VisitorEnum.REGISTERED);
		
//		List<AdditionalVisitor> additionalVisitor = visitorReq.getAdditionalVisitor();
		
		List<AdditionalVisitor> additionalVisitor = visitorReq.getAdditionalVisitor();
		for (AdditionalVisitor additionalVisitor2 : additionalVisitor) {
			if(additionalVisitor2.getPersonName()!="" &&additionalVisitor2.getPersonName()!=null) {
			additionalVisitor2.setActualCheckIn(additionalVisitor2.getActualCheckIn());
			additionalVisitor2.setActualCheckOut(additionalVisitor2.getActualCheckOut());
			additionalVisitor2.setPersonName(additionalVisitor2.getPersonName());
			additionalVisitor2.setStatus("REGISTERED");
			additionalVisitor2.setMainGateStatus("REGISTERED");
			additionalVisitor2.setVisitor(visitor);
			additionalVisitorRepository.save(additionalVisitor2);}
		}
		
		VisitingDetails visitorDetails = visitorReq.getVisitingDetails();
		visitorDetails.setBlockStatus("N");
		visitorDetails.setIsActive("Y");
		visitorDetails.setVisitor(visitor);
	//	visitorDetails.setAdditionalVisitor(additionalVisitor);
		
		VisitingSchedule visitSchedule = visitorReq.getVisitingSchedule();
		visitSchedule.setIsActive("Y");
		visitSchedule.setVisitingDetails(visitorDetails);
		
		VisitingSchedule visitorSc = scheduleRepository.save(visitSchedule);
		
//		if(visitorSc.getVisitingScheduleId() != null) {
//			if(visitor.getPhoneNo() != null && visitor.getPhoneNo().length() == 10 ) {
//			int  RandNumber=smsUtil.getRandomNumber();
//			  visitorSc.setOtp(RandNumber);
//				smsUtil.sendMessage(visitor.getPhoneNo(),RandNumber);
//				
//				
//			}
//		}

		return visitorSc.getVisitingDetails().getVisitor();
	}
	
	@Override
	@Transactional
	public Visitor saveOtherUnitVisitor(VisitorRequest visitorReq) {

		Visitor visitor = visitorReq.getVisitor();
		visitor.setCreatedDate(new Date());
		visitor.setStatus("IN");
		visitor.setVisitorEnum(VisitorEnum.IN);
		
//		List<AdditionalVisitor> additionalVisitor = visitorReq.getAdditionalVisitor();
		
		List<AdditionalVisitor> additionalVisitor = visitorReq.getAdditionalVisitor();
		for (AdditionalVisitor additionalVisitor2 : additionalVisitor) {
			if(additionalVisitor2.getPersonName()!="" &&additionalVisitor2.getPersonName()!=null) {
			additionalVisitor2.setActualCheckIn(additionalVisitor2.getActualCheckIn());
			additionalVisitor2.setActualCheckOut(additionalVisitor2.getActualCheckOut());
			additionalVisitor2.setPersonName(additionalVisitor2.getPersonName());
			additionalVisitor2.setStatus("IN");
			additionalVisitor2.setMainGateStatus("IN");
			additionalVisitor2.setVisitor(visitor);
			additionalVisitorRepository.save(additionalVisitor2);}
		}
		
		VisitingDetails visitorDetails = visitorReq.getVisitingDetails();
		visitorDetails.setBlockStatus("N");
		visitorDetails.setIsActive("Y");
		visitorDetails.setVisitor(visitor);
	//	visitorDetails.setAdditionalVisitor(additionalVisitor);
		
		VisitingSchedule visitSchedule = visitorReq.getVisitingSchedule();
		visitSchedule.setIsActive("Y");
		visitSchedule.setVisitingDetails(visitorDetails);
		visitSchedule.setOtp(visitSchedule.getOtp());
		
		
		VisitingSchedule visitorSc = scheduleRepository.save(visitSchedule);
		
//		if(visitorSc.getVisitingScheduleId() != null) {
//			if(visitor.getPhoneNo() != null && visitor.getPhoneNo().length() == 10 ) {
//			int  RandNumber=smsUtil.getRandomNumber();
//			  visitorSc.setOtp(RandNumber);
//				smsUtil.sendMessage(visitor.getPhoneNo(),RandNumber);
//				
//				
//			}
//		}

		return visitorSc.getVisitingDetails().getVisitor();
	}

	@Override
	public List<Visitor> getAllVisitors() {

		return visitorRepository.findAllVisitors();
	}
	
	@Override
	public List<Visitor> getAllVisitorsByUntID(Long UnitID) {

		return visitorRepository.findAllVisitorsByUntID(UnitID);
	}


	@Override
	public List<Visitor> getAllVisitorsByStatus(Visitor visitor) {
		Set<String> statusSet = new HashSet<>();
		if(visitor != null && visitor.getStatus() != null) {
			String statusList = visitor.getStatus();
			for(String status:statusList.split(",")) {
				statusSet.add(status);
			}
		}else {
			statusSet.add("REGISTERED");
		}
		return visitorRepository.findVisitorsByStatus(statusSet,new Date(),new Date());
	}
	
	@Override
	public List<Visitor> getAllUnitVisitorsByStatus(VisitorDetailsVO visitorDt) {
		Set<String> statusSet = new HashSet<>();
		if(visitorDt != null && visitorDt.getStatus() != null) {
			String statusList = visitorDt.getStatus();
			for(String status:statusList.split(",")) {
				statusSet.add(status);
			}
		}else {
			statusSet.add("REGISTERED");
		}
		//Date fromDate = ne);
		//Date toDate = visitorDt.getToDate();
		
		return visitorRepository.findUnitVisitorsByStatus(statusSet,visitorDt.getVisitingcompanyid(),new Date(),new Date());
	}
	
	@Override
	public Visitor updateVisitorStatus(Long VisitorId, String VStatus,Long VisitingScheduleID) {
		//System.out.println( VisitorId +  " -- " + VisitingScheduleID );
		Visitor dbVisitor = visitorRepository.findById(VisitorId);
		//System.out.println(dbVisitor);
		//VisitingDetails Dbvisiting= detailsRepository.findById(visitorDetailsId);
		//System.out.println(Dbvisiting);
		VisitingSchedule dbVisitingSchedule= scheduleRepository.findById(VisitingScheduleID);
		//System.out.println("Test");
		//System.out.println(dbVisitingSchedule);
		if(dbVisitor != null && VStatus != null) {
			dbVisitor.setStatus(VStatus);
			LocalTime time = LocalTime.now(ZoneId.of("GMT+05:30"));				
		
			if(VStatus.equals("IN"))
			{
				//System.out.println(VStatus);
				//System.out.println("IN");
			dbVisitingSchedule.setFromTime(time.toString());
			dbVisitingSchedule.setMainGateStatus(VStatus);
			}
			else
			{
				//System.out.println("OUT");
				dbVisitingSchedule.setToTime(time.toString());
				dbVisitingSchedule.setMainGateStatus(VStatus);
			}
			
							
		
		}
		scheduleRepository.save(dbVisitingSchedule);
		Visitor updatedVisitorDetails= visitorRepository.save(dbVisitor);
		return updatedVisitorDetails;
	}
	
	@Override
	@Transactional
	public VisitorRequest getVisitorByOTP(Integer otp) {
		boolean visitorExist = false;
		VisitorRequest visitorRequest = new VisitorRequest();
		try {
			VisitingSchedule visitingSchedule = scheduleRepository.findVisitingScheduleByOtp(otp);	
			if(visitingSchedule != null) {
				Long currentTime = new Date().getTime();
				String startDateTime = visitingSchedule.getStartDate() + " "+ visitingSchedule.getStartTimeOfDay();
				String endDateTime = visitingSchedule.getEndDate() + " "+ visitingSchedule.getEndTimeOfDay();
				//System.out.println( startDateTime +  " -- " + endDateTime );
				
				SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
				Date startDate  = format.parse(startDateTime);
				Date endDate = format.parse(endDateTime);
				if((startDate.getTime() <= currentTime) && (currentTime  <= endDate.getTime())) {
					visitorExist = true;
				}
				
				if(visitorExist) {
					if(visitingSchedule.getVisitingScheduleId() != null) {
						visitorRequest.setVisitingDetails(visitingSchedule.getVisitingDetails());
					}
				}
			}
		}catch (Exception e) {
			System.out.println(e);
		}
		
		return visitorRequest;
	}

	
	@Override
	public Visitor getVisitor(Long visitorid) {
		    
		Visitor visitor =  visitorRepository.findById(visitorid);
		Iterator<VisitingDetails> iterator = visitor.getVisitingDetails().iterator();
		while (iterator.hasNext()) {
			VisitingDetails vd = iterator.next();
		    if (vd.getIsActive() == null || vd.getIsActive().equalsIgnoreCase("N")) {
		        iterator.remove();
		    }
		}
		return visitor;
	}

	/*@Override
	public void delete(Long visitorid) {
		visitorRepository.deleteById(visitorid);

	}
*/
	@Override
	@Transactional
	public Visitor reAssignVisitor(VisitorRequest visitorReq) {

		Visitor visitor = visitorReq.getVisitor();
		 //System.out.println(visitor.getVisitorId());

		Visitor visitorEntity = visitorRepository.findById(visitor.getVisitorId());
		
		  //System.out.println(visitor.getVisitorId());
		
		for(VisitingDetails vd : visitorEntity.getVisitingDetails()) {
			
			vd.setIsActive("Y");
			
			for(VisitingSchedule vs : vd.getVisitingSchedule()) {
				vs.setIsActive("Y");
			}
		}
		
		visitorRepository.save(visitorEntity);
		
		
		VisitingSchedule visitingScedule = new VisitingSchedule();
		
		Set<VisitingDetails> visitingDetails = new HashSet<>();
		visitorReq.getVisitingDetails().setVisitor(visitor);
		visitorReq.getVisitingDetails().setBlockStatus("N");
		visitorReq.getVisitingDetails().setIsActive("Y");
				
		visitingDetails.add(visitorReq.getVisitingDetails());
		
		visitor.setVisitingDetails(visitingDetails);
		visitor.setStatus("REGISTERED");
		
		Visitor ve =  visitorRepository.save(visitor);
		
		for(VisitingDetails vde : ve.getVisitingDetails()) {
			
			if(vde.getVisitingSchedule().size() == 0) {
				visitorReq.getVisitingSchedule().setVisitingDetails(vde);
				visitorReq.getVisitingSchedule().setIsActive("Y");

				visitingScedule = scheduleRepository.save(visitorReq.getVisitingSchedule());
				Set<VisitingSchedule> vs = new HashSet<>();
				vs.add(visitingScedule);
				vde.setVisitingSchedule(vs);
				break;
			}
		}
		
		return ve;
		
	}


	@Override
	public List<Visitor> findByDateName(Date createdDate, String visitorFullName) {
		
		List<Visitor> visitors= visitorRepository.findByCreatedDateAndVisitorFullName(createdDate, visitorFullName);
		
		List<Visitor> visitorList = new ArrayList<>();
		
		for(Visitor v : visitors) {
			visitorList.add(v);
		}
		
		return visitorList;
	}

	@Override
	public List<Visitor> getBlockedVisitorList() {
		
		List<Visitor> visitors= visitorRepository.findBlockedVisitors();
		
		List<Visitor> visitorList = new ArrayList<>();
		
		for(Visitor v : visitors) {
			visitorList.add(v);
		}
		return visitorList;
	}

	@Override
	public Visitor updateVisitor(Visitor visitor, Long visitorId) {

		Visitor visitors = visitorRepository.findById(visitorId);
				
		visitors.setVisitorFullName(visitor.getVisitorFullName());
		visitors.setGender(visitor.getGender());
		visitors.setDob(visitor.getDob());
		visitors.setEmail(visitor.getEmail());
		visitors.setPhoneNo(visitor.getPhoneNo());
		visitors.setAlternatePhoneNo(visitor.getAlternatePhoneNo());
		visitors.setComingFrom(visitor.getComingFrom());
		visitors.setVisitorAddress(visitor.getVisitorAddress());
		visitors.setCreatedBy(visitor.getCreatedBy());
		visitors.setCreatedDate(visitor.getCreatedDate());
		visitors.setUpdatedBy(visitor.getUpdatedBy());
		visitors.setUpdatedDate(visitor.getUpdatedDate());
		visitors.setIdentityType(visitor.getIdentityType());
		visitors.setIdentityNo(visitor.getIdentityNo());
		visitors.setUpload(visitor.getUpload());
		visitors.setNationality(visitor.getNationality());
		visitors.setPassportNumber(visitor.getPassportNumber());
		visitors.setVisaType(visitor.getVisaType());
		visitors.setVisaNumber(visitor.getVisaNumber());
		visitors.setAadharNumber(visitor.getAadharNumber());
		visitors.setIsVIP(visitor.getIsVIP());
		visitors.setStatus(visitor.getStatus());
		
		Visitor updatedVisitor = visitorRepository.save(visitors);
		
		return updatedVisitor;
		
	}

	@Override
	public List<Visitor> visitorSearch(VisitorRequest visitoreRequest) {
		
		List<Visitor> visitorList = new ArrayList<>();
		if(visitoreRequest != null) {
			Set<String> statusSet = null;
			if(visitoreRequest.getStatus() != null) {
				String statusList = visitoreRequest.getStatus();
				statusSet = new HashSet<String>();
				for(String status:statusList.split(",")) {
					statusSet.add(status);
				}
			}
			
			Date fromDate = visitoreRequest.getFromDate();
			Date toDate = visitoreRequest.getToDate();
			//System.out.println( fromDate +  " -- " + toDate + "ALL" );
			List<Visitor>  visitorListByStatus = visitorRepository.findVisitorsByStatus(statusSet, fromDate,toDate);
			
			
			
			if(!visitorListByStatus.isEmpty()) {
				for (Visitor visitor : visitorListByStatus) {
					for (VisitingDetails visitingDetails : visitor.getVisitingDetails()) {
						for (VisitingSchedule visitingSchedule : visitingDetails.getVisitingSchedule()) {
							Date scheduleStartDate = visitingSchedule.getStartDate();
							if(fromDate != null && toDate != null && scheduleStartDate != null) {
								//if((fromDate.getTime() <= scheduleStartDate.getTime()) && (scheduleStartDate.getTime()  <= toDate.getTime())) {
									visitorList.add(visitor);
								//}
							}
						}
					}
				}
			}
			
		}
		return visitorList;
	}
	
	@Override
	public List<Visitor> visitorSearchbymob(String MobileNumber) {
		
		List<Visitor> visitorList = new ArrayList<>();
		
			
		
			//System.out.println( fromDate +  " -- " + toDate + "ALL" );
			List<Visitor>  visitorListByStatus = visitorRepository.findVisitorsByMobile("IN", MobileNumber);
			
			
			
			if(!visitorListByStatus.isEmpty()) {
				for (Visitor visitor : visitorListByStatus) {
					for (VisitingDetails visitingDetails : visitor.getVisitingDetails()) {
						for (VisitingSchedule visitingSchedule : visitingDetails.getVisitingSchedule()) {
							
								//if((fromDate.getTime() <= scheduleStartDate.getTime()) && (scheduleStartDate.getTime()  <= toDate.getTime())) {
									visitorList.add(visitor);
								//}
							
						}
					}
				}
			}
			
		
		return visitorList;
	}
	
	@Override
	public List<Visitor> unitvisitorSearch(VisitorRequest visitoreRequest) {
		
		List<Visitor> visitorList = new ArrayList<>();
		if(visitoreRequest != null) {
			Set<String> statusSet = null;
			if(visitoreRequest.getStatus() != null) {
				String statusList = visitoreRequest.getStatus();
				statusSet = new HashSet<String>();
				for(String status:statusList.split(",")) {
					statusSet.add(status);
				}
			}
			
			Date fromDate = visitoreRequest.getFromDate();
			Date toDate = visitoreRequest.getToDate();
			//System.out.println( fromDate +  " -- " + toDate + "1" );
			List<Visitor>  visitorListByStatus = visitorRepository.findUnitVisitorsByStatus(statusSet, visitoreRequest.getUnitID(),fromDate,toDate);
			
			
			//Date CurrentDate= new Date();
			if(!visitorListByStatus.isEmpty()) {
				for (Visitor visitor : visitorListByStatus) {
					for (VisitingDetails visitingDetails : visitor.getVisitingDetails()) {
						for (VisitingSchedule visitingSchedule : visitingDetails.getVisitingSchedule()) {
							Date scheduleStartDate = visitingSchedule.getStartDate();
							Date scheduleEndDate = visitingSchedule.getEndDate();
							if(fromDate != null && toDate != null && scheduleStartDate != null) {
								//System.out.println( scheduleStartDate.getDate() +  " -- " + scheduleEndDate.getDate() + "--" + CurrentDate.getDate() );
								//if((CurrentDate.after(fromDate) && (CurrentDate.before(toDate))))
								//if((CurrentDate.getDate()>=scheduleStartDate.getDate()) && (CurrentDate.getDate()<=scheduleEndDate.getDate()))
								//if((fromDate.getTime() <= scheduleStartDate.getTime()) && (scheduleStartDate.getTime()  <= toDate.getTime()))
									//{
									visitorList.add(visitor);
								//}
							}
						}
					}
				}
			}
			
		}
		return visitorList;
	}
	
	

	@Override
	public List<VisitorDetailsApi> getvisitorDetailsApi() {
		
		 List<VisitorDetailsApi>  results = this.em.createNativeQuery("SELECT vs.visitor_full_name as visitorFullName, vs.phone as phoneNo,vs.visitor_id as visitorId ,vd.visting_company_id as visitingCompanyId,'' as containerNumber,approve_status as approveStatus,vs.email,vs.visitor_address as visitorAddress,vs.profile_picture as profilePicture,vd.vech_no as vehicleNo,vd.visiting_purpose as visitingPurpose, TIME_FORMAT( vst.start_time_of_day,\"%H:%i\") as startTimeOfDay, TIME_FORMAT( vst.end_time_of_day,\"%H:%i\") as endTimeOfDay,vst.start_date as startDate,vd.whom_to_meet as whomToMeet,vs.status , ot.org_code as UnitName,CONCAT(et.first_name,' ',et.last_name) as EmpName , vst.visiting_schedule_id as visitingScheduleId ,vs.coming_from as visitorCompanyName ,vs.idproof_number as idProofNumber, vst.otp as PassCode, TIME_FORMAT( vst.from_time,\"%H:%i\") as CheckIN, TIME_FORMAT( vst.to_time,\"%H:%i\") as CheckOUT, if(vs.night_permission!=\"true\",\"NO\",\"YES\") as nightPermission, if(vst.is_multiple_times!=\"Y\",\"NO\",\"YES\") as Multientry   FROM visitor_tbl vs  join visiting_details vd  on vd.visitor_id=vs.visitor_id  join  visiting_schedule_tbl vst on vst.visiting_details_id= vd.visiting_details_id join organization_tbl ot on ot.organization_id=vd.visting_company_id join  employee_tbl et on et.employee_id=vd.whom_to_meet and CURDATE() between vst.start_date and vst.end_date order by vst.start_date desc","VisitorDetailsmapping").getResultList();
		return results;
	}
	
	@Override
	public List<VisitorDetailsApi> getApprovalvisitorDetailsApi(int UnitID) {
		 List<VisitorDetailsApi>  results = this.em.createNativeQuery("SELECT vs.visitor_full_name as visitorFullName, vs.phone as phoneNo,vs.visitor_id as visitorId ,vd.visting_company_id as visitingCompanyId,'' as containerNumber,approve_status as approveStatus,vs.email,vs.visitor_address as visitorAddress,vs.profile_picture as profilePicture,vd.vech_no as vehicleNo,vd.visiting_purpose as visitingPurpose, TIME_FORMAT( vst.start_time_of_day,\"%H:%i\") as startTimeOfDay, TIME_FORMAT( vst.end_time_of_day,\"%H:%i\") as endTimeOfDay,vst.start_date as startDate,vd.whom_to_meet as whomToMeet,vs.status , ot.org_code as UnitName,CONCAT(et.first_name,' ',et.last_name) as EmpName , vst.visiting_schedule_id as visitingScheduleId ,vs.coming_from as visitorCompanyName ,vs.idproof_number as idProofNumber, vst.otp as PassCode, TIME_FORMAT( vst.from_time,\"%H:%i\") as CheckIN, TIME_FORMAT( vst.to_time,\"%H:%i\") as CheckOUT, if(vs.night_permission!=\"true\",\"NO\",\"YES\") as nightPermission, if(vst.is_multiple_times!=\"Y\",\"NO\",\"YES\") as Multientry   FROM visitor_tbl vs  join visiting_details vd  on vd.visitor_id=vs.visitor_id  join  visiting_schedule_tbl vst on vst.visiting_details_id= vd.visiting_details_id join organization_tbl ot on ot.organization_id=vd.visting_company_id join  employee_tbl et on et.employee_id=vd.whom_to_meet and NULLIF(vs.approve_status, ' ') IS NULL and vd.visting_company_id='"+UnitID+"'","VisitorDetailsmapping").getResultList();
		return results;
	}


	@Override
	public Object getVisitorDetailsApiByOtp(Integer otp) {
		 Object result = this.em.createNativeQuery("SELECT vs.visitor_full_name as visitorFullName, vs.container_no as containerNumber,vs.phone as phoneNo,vs.visitor_id as visitorId ,vd.visting_company_id as visitingCompanyId,approve_status as approveStatus , if(vs.email!=\" \",vs.email,\"NO\") as email ,vs.visitor_address as visitorAddress,vs.profile_picture as profilePicture, if(vd.vech_no!=\" \",vd.vech_no,\"NO\") as vehicleNo,vd.visiting_purpose as visitingPurpose,vst.start_time_of_day as startTimeOfDay,vst.end_time_of_day as endTimeOfDay,vst.start_date as startDate,vd.whom_to_meet as whomToMeet,vs.status , ot.organization_name as UnitName,CONCAT(et.first_name,' ',et.last_name) as EmpName,vst.visiting_schedule_id as visitingScheduleId ,vs.coming_from as visitorCompanyName,vs.idproof_number as idProofNumber, vst.otp as PassCode, vst.from_time as CheckIN,vst.to_time as CheckOUT, if(vs.night_permission!=\"true\",\"NO\",\"YES\") as nightPermission, if(vst.is_multiple_times!=\"Y\",\"NO\",\"YES\") as Multientry  FROM visitor_tbl vs  join visiting_details vd  on vd.visitor_id=vs.visitor_id  join  visiting_schedule_tbl vst on vst.visiting_details_id= vd.visiting_details_id join organization_tbl ot on ot.organization_id=vd.visting_company_id join  employee_tbl et on et.employee_id=vd.whom_to_meet and CURDATE() between vst.start_date and vst.end_date  and vst.otp='"+otp+"' and  vs.status!=\"CANCEL\" ","VisitorDetailsmapping").getSingleResult();
			return result;
	}

	@Override
	public void visitorStatusUpdation(Long visitorId, String status) {
		visitorRepository.statusUpdatedByVisitorId(visitorId, status);
		
	}
	
	@Override
	public void visitorCancel(Long visitorId, String Mobile,String Otp) {
		
		
	     smsUtil.sendCancelMessagenew(Mobile, Otp);
			
		visitorRepository.statusUpdatedByVisitorId(visitorId, "CANCEL");
		
		
	}

	@Override
	public void visitorImageUpload(Long visitorId, String status, String imageUrl,Long VisitingScheduleID) {
		visitorRepository.visitorImageUpload(visitorId, imageUrl);
		//LocalTime time = LocalTime.now(ZoneId.of("GMT+05:30"));	
		//visitorRepository.visitorCheckInUpdate(VisitingScheduleID, time.toString(), status);
		
	}
	
	
//	@Override
//	public void visitorUnitCheckInUpdation(Long visitorId, String unitCheckIn,Long visitingscheduleid) {
//		visitorRepository.visitorUnitCheckInUpdate(visitingscheduleid, unitCheckIn);
//		
//	}

	
	
//	@Override
//	public void visitorCheckIN(Long visitorId, String unitCheckIn, Long AdditionalVisitorId) {
//		visitorRepository.visitorUnitCheckIn(visitorId, unitCheckIn);
//		LocalTime time = LocalTime.now();
//		visitorRepository.unitCheckInUpdateByAdditionalVisitorId(AdditionalVisitorId, time.toString());
//		
//	}

	
	
	
	
	
	@Override
	public void foreignVisitorDocumentsUpload(Long visitorId, String visaUrl, String passportUrl, String cFormUrl) {
		visitorRepository.visitorDocument(visitorId, visaUrl, passportUrl, cFormUrl);
		
	}

	

	
	

	@Override
	public List<VisitorDetailsApi> getGreyList() {
		 List<VisitorDetailsApi>  results = this.em.createNativeQuery("SELECT vs.visitor_full_name as visitorFullName,'' as containerNumber, vs.phone as phoneNo,vs.visitor_id as visitorId ,vd.visting_company_id as visitingCompanyId,\r\n" + 
		 		"		 		vs.email,vs.visitor_address as visitorAddress,vs.profile_picture as profilePicture,vd.vech_no as vehicleNo,\r\n" + 
		 		"		 		vd.visiting_purpose as visitingPurpose,vst.start_time_of_day as startTimeOfDay,vst.end_time_of_day as endTimeOfDay,vst.start_date as startDate,\r\n" + 
		 		"		 		vd.whom_to_meet as whomToMeet,vs.status , ot.organization_name as UnitName,CONCAT(et.first_name,' ',et.last_name) as EmpName   FROM visitor_tbl vs  join visiting_details vd  on vd.visitor_id=vs.visitor_id  join  visiting_schedule_tbl vst on vst.visiting_details_id= vd.visiting_details_id\r\n" + 
		 		"		 		join organization_tbl ot on ot.organization_id=vd.visting_company_id join  employee_tbl et on et.employee_id=vd.whom_to_meet where vs.status='Blocked'"
			 		, "VisitorDetailsmapping").getResultList();
			return results;
	}

	@Override
	public void visitorApprove(Long visitorId, String approveStatus, String rejectedRemarks,Long VisitingScheduleID) {
		Visitor visitor = visitorRepository.findById(visitorId);
		visitor.setApproveStatus("APPROVED");
		
		VisitingSchedule visitorSc = scheduleRepository.findById(VisitingScheduleID);
		
		if(visitorSc.getVisitingScheduleId() != null) {
			if(visitor.getPhoneNo() != null && visitor.getPhoneNo().length() == 10 && visitor.getApproveStatus() == "APPROVED") {
			int  RandNumber=smsUtil.getRandomNumber();
			
			SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");  
			String strToDate= formatter.format(visitorSc.getEndDate());  
			//if(visitorSc.getOtp()!=null)
			//{
			  visitorSc.setOtp(RandNumber);
			int i=	smsUtil.sendMessage(visitor.getPhoneNo(),RandNumber,strToDate);
			//int i=	smsUtil.sendMessagenew(visitor.getPhoneNo(),RandNumber,strToDate);
			System.out.println( i+ "check");
			//}
			//else
			//{
				  //visitorSc.setOtp(visitorSc.getOtp());
			//}
			}
				
			
		}
		visitorRepository.approveStatusRemarksUpdatedByVisitorId(visitorId, approveStatus, rejectedRemarks);
		
	}

	@Override
	public List<Visitor> getListByApproveStatus(String approveStatus) {
		
		return visitorRepository.getAllDetailsByapproveStatus(approveStatus);
	}

	@Override
	public List<Visitor> getVisitorByUnitIdAndApproveStatus(int unitId) {
		return visitorRepository.getAllNullVisitorByApproveStatus(unitId);
		
//		 List<Visitor>  results = this.em.createNativeQuery("SELECT vs.* FROM visitor_tbl vs  join visiting_details vd \r\n" + 
//		 		" on vd.visitor_id=vs.visitor_id  join  visiting_schedule_tbl vst on\r\n" + 
//		 		" vst.visiting_details_id= vd.visiting_details_id join organization_tbl ot on\r\n" + 
//		 		" ot.organization_id=vd.visting_company_id join  employee_tbl et on et.employee_id=vd.whom_to_meet \r\n" + 
//		 		" where vd.visting_company_id = '"+unitId+"' and approve_status is null or approve_status = ' '"
//				 		, "VisitorDetailsmapping").getResultList();
//				return results;
	}

	@Override
	public void visitorStatusUpdate(Long visitorId,Long visitingScheduleId) {
		
		visitorRepository.checkOutStatusByVisitorId1(visitorId);
		visitorRepository.checkOutStatusByVisitorId2(visitingScheduleId, visitorId);
		

	}
		
	@Override
	public void uploadInterViewDoc(Long visitorId, String documentUploadUrl) {
		visitorRepository.uploadInterViewDocument(visitorId, documentUploadUrl);
		
	}
	
	
	@Override
	public List<MVisitors> GetVisitorsbyUnit(int UnitId,String Status,String FromDate,String Todate) {
		
		 List<MVisitors>  results = this.em.createNativeQuery("SELECT vs.visitor_full_name as visitorFullName, vd.visitor_type as VisitorType, vs.phone as phoneNo,vs.visitor_id as visitorId ,vd.visting_company_id as visitingCompanyId,approve_status as approveStatus,vs.email,vs.visitor_address as visitorAddress,vs.profile_picture as profilePicture,vd.vech_no as vehicleNo,vd.visiting_purpose as visitingPurpose,TIME_FORMAT( vst.start_time_of_day,\"%H:%i\") as startTimeOfDay,TIME_FORMAT( vst.end_time_of_day,\"%H:%i\") as endTimeOfDay,vst.start_date as startDate,vd.whom_to_meet as whomToMeet,vs.status , ot.org_code as UnitName,CONCAT(et.first_name,' ',et.last_name) as EmpName , vst.visiting_schedule_id as visitingScheduleId ,vs.coming_from as visitorCompanyName ,vs.idproof_number as idProofNumber, vst.otp as PassCode, TIME_FORMAT( vst.from_time,\"%H:%i\") as CheckIN,TIME_FORMAT( vst.to_time,\"%H:%i\") as CheckOUT, if(vs.night_permission!=\"true\",\"NO\",\"YES\") as nightPermission, if(vst.is_multiple_times!=\"Y\",\"NO\",\"YES\") as Multientry   FROM visitor_tbl vs  join visiting_details vd  on vd.visitor_id=vs.visitor_id  join  visiting_schedule_tbl vst on vst.visiting_details_id= vd.visiting_details_id join organization_tbl ot on ot.organization_id=vd.visting_company_id join  employee_tbl et on et.employee_id=vd.whom_to_meet and (vst.end_date >='"+FromDate+"' and vst.start_date <= '"+Todate+"') and vd.visting_company_id="+UnitId+" and  vs.status='"+Status+"' order by vst.start_date desc","VisitorsListmapping").getResultList();
		return results;
	}

	@Override
	public List<MVisitorTransaction> GetVisitorTransactions(int VisitorId,int TrType) {
		
		List<MVisitorTransaction> results= new ArrayList<>();
		if(TrType==1)
		{
		
		  results = this.em.createNativeQuery("SELECT vt.visitor_full_name as Name, vgt.gate_status as Status,DATE_FORMAT(vgt.date ,\"%d-%m-%Y\")  as Date , TIME_FORMAT(vgt.gate_checkin_and_checkout, \"%H:%i:%s\")  as InOutTime FROM visitor_gate_transaction_tbl vgt join visitor_tbl vt on vt.visitor_id=vgt.visitor_id where vt.visitor_id='"+VisitorId+"' ","VisitortransactionMapping").getResultList();
		}
		else if (TrType==2)
		{
			 results = this.em.createNativeQuery("SELECT  av.person_name as Name, DATE_FORMAT(agt.date ,\"%d-%m-%Y\")  as Date , agt.gate_status as Status, TIME_FORMAT( agt.gate_checkin_and_checkout, \"%H:%i:%s\") as InOutTime  from additional_visitor_gate_transaction_tbl agt join additional_visitor_tbl  av on av.additional_visitor_id=agt.additional_visitor_id where av.visitor_id='"+VisitorId+"' ","VisitortransactionMapping").getResultList();
		}
		else if (TrType==3)
		{
			 results = this.em.createNativeQuery("SELECT vt.visitor_full_name as Name, vgt.units_status as Status,DATE_FORMAT(vgt.date ,\"%d-%m-%Y\")  as Date , TIME_FORMAT(vgt.unit_checkin_and_checkout, \"%H:%i:%s\")  as InOutTime FROM visitor_unit_transaction_tbl vgt join visitor_tbl vt on vt.visitor_id=vgt.visitor_id where vt.visitor_id='"+VisitorId+"' ","VisitortransactionMapping").getResultList();
		}
		else
		{
			 results = this.em.createNativeQuery("SELECT  av.person_name as Name,DATE_FORMAT(agt.date ,\"%d-%m-%Y\") as Date, agt.unit_status as Status,TIME_FORMAT( agt.unit_checkin_and_checkout, \"%H:%i:%s\") as InOutTime  from additional_visitor_unit_transaction_tbl agt join additional_visitor_tbl  av on av.additional_visitor_id=agt.additional_visitor_id where av.visitor_id='"+VisitorId+"' ","VisitortransactionMapping").getResultList();
		}
		return results;
	}

	
//	@Override
//	public void visitorUnitCheckOutUpdation(Long visitorId, String unitCheckOut) {
//		visitorRepository.visitorUnitCheckOut(visitorId, unitCheckOut);		
//	}
//
//	@Override
//	public void visitorunitStatusUpdation(Long visitorId, String unitStatus) {
//		visitorRepository.visitorUnitStatus(visitorId, unitStatus);		
//	}
//
//	@Override
//	public void visitorMainGateStatusUpdation(Long visitorId, String mainGateStatus) {
//		visitorRepository.visitorMainGateStatus(visitorId, mainGateStatus);		
//	}
//

	
	
	
	
//	@Override
//	public List<AdditionalVisitor> getAllAdditionalVisitor(Long visitorId) {
//		
//		return visitorRepository.findByAdditionalVisitorByVisitorId(visitorId);
//	}

	
	
	
	
	//@Override
	//public void foreignVisitorDocumentsUpload(Long visitorId,MultipartFile file) {
		//try {
		  //    Files.copy(file.getInputStream(), this.root.resolve(file.getOriginalFilename()));
		    //} catch (Exception e) {
		      //throw new RuntimeException("Could not store the file. Error: " + e.getMessage());
		    //}
	//}

	
	
	

	

	
//	public List<Visitor> getVisitors() {
//		Visitor visitors = new Visitor();
//		
//		visitors.setVisitorEnum(VisitorEnum.REGISTERED);
//		visitors.setVisitorEnum(VisitorEnum.IN);
//		visitors.setVisitorEnum(VisitorEnum.OUT);
//		visitors.setVisitorEnum(VisitorEnum.ACTIVE);
//		visitors.setVisitorEnum(VisitorEnum.INACTIVE);
//		visitors.setVisitorEnum(VisitorEnum.BLOCK);
//		
//		return visitorRepository.findAll();
//	}
	
	
	
	
	
	
	
	
	
	
//	@Test
//    public int testVisitor() throws Exception {
//		
//        Visitor visitor = new Visitor();
//        visitor.setVisitorEnum(VisitorEnum.REGISTERED);
//        visitorRepository.save(visitor);
//        
//
//        visitor = new Visitor();
//        visitor.setVisitorEnum(VisitorEnum.IN);
//        visitorRepository.save(visitor);
//        
//
//        visitor = new Visitor();
//        visitor.setVisitorEnum(VisitorEnum.OUT);
//        visitorRepository.save(visitor);
//        
//
//        visitor = new Visitor();
//        visitor.setVisitorEnum(VisitorEnum.ACTIVE);
//        visitorRepository.save(visitor);
//        
//
//        visitor = new Visitor();
//        visitor.setVisitorEnum(VisitorEnum.INACTIVE);
//        visitorRepository.save(visitor);
//        
//        visitor = new Visitor();
//        visitor.setVisitorEnum(VisitorEnum.BLOCK);
//        visitorRepository.save(visitor);
//       
//        System.out.println(visitorRepository.findAll().size());
//        System.out.println(visitorRepository.findByVisitorEnum(VisitorEnum.REGISTERED).size());
//        
//        return visitorRepository.findAll().size();
//        
//    }
	
	
	
//	@Override
//	public List<VisitingSchedule> findByDate(Date startdate, Date enddate) {
//
//		List<VisitingSchedule> vs = scheduleRepository.findByStartdateAndEnddate(startdate, enddate);
//		List<VisitingSchedule> vList = new ArrayList<VisitingSchedule>();
//		for (VisitingSchedule v : vs) {
//			vList.add(v);
//		}
//		return vList;
//	}
//	
	
	
	
	
	/*@Override
	public List<Visitor> getVisitorApproveList() {
		
		List<Visitor> visitors= visitorRepository.findApprovedVisitors();
		
		List<Visitor> visitorList = new ArrayList<>();
		
		for(Visitor v : visitors) {
			visitorList.add(v);
		}
		return visitorList;
	}*/
	
		
//	@Override
//	public VisitingDetails saveVisitingDetails(VisitingDetails visitingdetails) {
//		
//		return drepos.save(visitingdetails);
//	}
//	
	
//	public VisitorEnum[] visitorValues() {
//	VisitorEnum [] visitorEnums = VisitorEnum.values();
//	for(VisitorEnum v : visitorEnums) {
//		System.out.println(v.name()+ ":"+v.ordinal() );
//	}
//	return visitorEnums;
//}
//

	
	
}


	
	
	


