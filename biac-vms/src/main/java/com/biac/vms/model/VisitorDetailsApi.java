package com.biac.vms.model;

import java.util.Date;

public class VisitorDetailsApi {
	
	
	
	private String status;
	
	private String visitorFullName;
	
	private String phoneNo;
	
	private Integer whomToMeet;
	
	private Integer visitingCompanyId;
	
	private Long visitorId;
		
	private String UnitName;
	
	private String EmpName;
	
	private String vehicleNo;
	
	private String visitingPurpose;
	
	private String startTimeOfDay;
	
	private String endTimeOfDay;
	
	private String profilePicture;
	
	private Date startDate;
	
	private String email;
	
	private String visitorAddress;
	
	private Integer visitingScheduleId;
	
	private String approveStatus;
	
	private String visitorCompanyName;
	
	private String idProofNumber;

	private String PassCode;		
	
	private String CheckIN;
	
	private String CheckOUT;
	
	private String nightPermission;
	
	private String Multientry;
	
	private String ContainerNumber;

	public VisitorDetailsApi(String status, String visitorFullName, String phoneNo, Integer whomToMeet,
			Integer visitingCompanyId, Long visitorId, String unitName, String empName, String vehicleNo,
			String visitingPurpose, String startTimeOfDay, String endTimeOfDay, String profilePicture, Date startDate,
			String email, String visitorAddress, Integer visitingScheduleId, String approveStatus,
			String visitorCompanyName, String idProofNumber, String passCode, String checkIN, String checkOUT,
			String nightPermission, String multientry,String containerNumber) {
		super();
		this.status = status;
		this.visitorFullName = visitorFullName;
		this.phoneNo = phoneNo;
		this.whomToMeet = whomToMeet;
		this.visitingCompanyId = visitingCompanyId;
		this.visitorId = visitorId;
		this.UnitName = unitName;
		this.EmpName = empName;
		this.vehicleNo = vehicleNo;
		this.visitingPurpose = visitingPurpose;
		this.startTimeOfDay = startTimeOfDay;
		this.endTimeOfDay = endTimeOfDay;
		this.profilePicture = profilePicture;
		this.startDate = startDate;
		this.email = email;
		this.visitorAddress = visitorAddress;
		this.visitingScheduleId = visitingScheduleId;
		this.approveStatus = approveStatus;
		this.visitorCompanyName= visitorCompanyName;
		this.idProofNumber = idProofNumber;
		this.PassCode = passCode;
		this.CheckIN = checkIN;
		this.CheckOUT = checkOUT;
		this.nightPermission = nightPermission;
		this.Multientry = multientry;
		this.ContainerNumber=containerNumber;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getVisitorFullName() {
		return visitorFullName;
	}

	public void setVisitorFullName(String visitorFullName) {
		this.visitorFullName = visitorFullName;
	}

	public String getPhoneNo() {
		return phoneNo;
	}

	public void setPhoneNo(String phoneNo) {
		this.phoneNo = phoneNo;
	}

	public Integer getWhomToMeet() {
		return whomToMeet;
	}

	public void setWhomToMeet(Integer whomToMeet) {
		this.whomToMeet = whomToMeet;
	}

	public Integer getVisitingCompanyId() {
		return visitingCompanyId;
	}

	public void setVisitingCompanyId(Integer visitingCompanyId) {
		this.visitingCompanyId = visitingCompanyId;
	}

	public Long getVisitorId() {
		return visitorId;
	}

	public void setVisitorId(Long visitorId) {
		this.visitorId = visitorId;
	}

	public String getUnitName() {
		return UnitName;
	}

	public void setUnitName(String unitName) {
		UnitName = unitName;
	}

	public String getEmpName() {
		return EmpName;
	}

	public void setEmpName(String empName) {
		EmpName = empName;
	}

	public String getVehicleNo() {
		return vehicleNo;
	}

	public void setVehicleNo(String vehicleNo) {
		this.vehicleNo = vehicleNo;
	}

	public String getVisitingPurpose() {
		return visitingPurpose;
	}

	public void setVisitingPurpose(String visitingPurpose) {
		this.visitingPurpose = visitingPurpose;
	}

	public String getStartTimeOfDay() {
		return startTimeOfDay;
	}

	public void setStartTimeOfDay(String startTimeOfDay) {
		this.startTimeOfDay = startTimeOfDay;
	}

	public String getEndTimeOfDay() {
		return endTimeOfDay;
	}

	public void setEndTimeOfDay(String endTimeOfDay) {
		this.endTimeOfDay = endTimeOfDay;
	}

	public String getProfilePicture() {
		return profilePicture;
	}

	public void setProfilePicture(String profilePicture) {
		this.profilePicture = profilePicture;
	}

	public Date getStartDate() {
		return startDate;
	}

	public void setStartDate(Date startDate) {
		this.startDate = startDate;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getVisitorAddress() {
		return visitorAddress;
	}

	public void setVisitorAddress(String visitorAddress) {
		this.visitorAddress = visitorAddress;
	}

	public Integer getVisitingScheduleId() {
		return visitingScheduleId;
	}

	public void setVisitingScheduleId(Integer visitingScheduleId) {
		this.visitingScheduleId = visitingScheduleId;
	}

	public String getApproveStatus() {
		return approveStatus;
	}

	public void setApproveStatus(String approveStatus) {
		this.approveStatus = approveStatus;
	}

	public String getvisitorCompanyName() {
		return visitorCompanyName;
	}

	public void setvisitorCompanyName(String visitorCompanyName) {
		this.visitorCompanyName = visitorCompanyName;
	}
	public String getIdProofNumber() {
		return idProofNumber;
	}

	public void setIdProofNumber(String idProofNumber) {
		this.idProofNumber = idProofNumber;
	}

	public String getPassCode() {
		return PassCode;
	}

	public void setPassCode(String passCode) {
		PassCode = passCode;
	}

	public String getCheckIN() {
		return CheckIN;
	}

	public void setCheckIN(String checkIN) {
		CheckIN = checkIN;
	}

	public String getCheckOUT() {
		return CheckOUT;
	}

	public void setCheckOUT(String checkOUT) {
		CheckOUT = checkOUT;
	}

	public String getNightPermission() {
		return nightPermission;
	}

	public void setNightPermission(String nightPermission) {
		this.nightPermission = nightPermission;
	}

	public String getMultientry() {
		return Multientry;
	}

	public void setMultientry(String multientry) {
		Multientry = multientry;
	}
	
	public String getcontainerNumber() {
		return ContainerNumber;
	}

	public void setcontainerNumber(String containerNumber) {
		ContainerNumber = containerNumber;
	}
	
		
}
