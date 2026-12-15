package com.biac.vehicle.fleet.model;

public class PassRequest {

	private int passGenerationId;
	
	private int passId;

	private String approvedStatus;
	
	private String rejectedRemarks;

	private String letterNo;

	private int unitID;
	
	private String department;
	
	private String passFor;
	
	private String submission;

	private String name;
	
	
	private String iDProofType;
	
	private String iDProofNo;

	public int getPassGenerationId() {
		return passGenerationId;
	}

	public void setPassGenerationId(int passGenerationId) {
		this.passGenerationId = passGenerationId;
	}

	public int getPassId() {
		return passId;
	}

	public void setPassId(int passId) {
		this.passId = passId;
	}

	public String getApprovedStatus() {
		return approvedStatus;
	}

	public void setApprovedStatus(String approvedStatus) {
		this.approvedStatus = approvedStatus;
	}

	public String getRejectedRemarks() {
		return rejectedRemarks;
	}

	public void setRejectedRemarks(String rejectedRemarks) {
		this.rejectedRemarks = rejectedRemarks;
	}

	public String getLetterNo() {
		return letterNo;
	}

	public void setLetterNo(String letterNo) {
		this.letterNo = letterNo;
	}

	public int getUnitID() {
		return unitID;
	}

	public void setUnitID(int unitID) {
		this.unitID = unitID;
	}

	public String getDepartment() {
		return department;
	}

	public void setDepartment(String department) {
		this.department = department;
	}

	public String getPassFor() {
		return passFor;
	}

	public void setPassFor(String passFor) {
		this.passFor = passFor;
	}

	public String getSubmission() {
		return submission;
	}

	public void setSubmission(String submission) {
		this.submission = submission;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getiDProofType() {
		return iDProofType;
	}

	public void setiDProofType(String iDProofType) {
		this.iDProofType = iDProofType;
	}

	public String getiDProofNo() {
		return iDProofNo;
	}

	public void setiDProofNo(String iDProofNo) {
		this.iDProofNo = iDProofNo;
	}

	
	
}
