package com.biac.vms.model;

public class AditionalVisitorDetails {
	
    private String status;
	
	private Long AdditionalVisitorID;
	
	private String CheckIN;
	
	private String CheckOut;
	
	private String PersonName;
	
	private Long visitorId;
	
	private String unitCheckIn;
	
	private String unitCheckOut;
	
	private String unitStatus;
	
	private String mainGateStatus;

	public AditionalVisitorDetails(String status, Long additionalVisitorID, String checkIN, String checkOut,
			String personName, Long visitorId, String unitCheckIn, String unitCheckOut, String unitStatus,
			String mainGateStatus) {
		super();
		this.status = status;
		AdditionalVisitorID = additionalVisitorID;
		CheckIN = checkIN;
		CheckOut = checkOut;
		PersonName = personName;
		this.visitorId = visitorId;
		this.unitCheckIn = unitCheckIn;
		this.unitCheckOut = unitCheckOut;
		this.unitStatus = unitStatus;
		this.mainGateStatus = mainGateStatus;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public Long getAdditionalVisitorID() {
		return AdditionalVisitorID;
	}

	public void setAdditionalVisitorID(Long additionalVisitorID) {
		AdditionalVisitorID = additionalVisitorID;
	}

	public String getCheckIN() {
		return CheckIN;
	}

	public void setCheckIN(String checkIN) {
		CheckIN = checkIN;
	}

	public String getCheckOut() {
		return CheckOut;
	}

	public void setCheckOut(String checkOut) {
		CheckOut = checkOut;
	}

	public String getPersonName() {
		return PersonName;
	}

	public void setPersonName(String personName) {
		PersonName = personName;
	}

	public Long getVisitorId() {
		return visitorId;
	}

	public void setVisitorId(Long visitorId) {
		this.visitorId = visitorId;
	}

	public String getUnitCheckIn() {
		return unitCheckIn;
	}

	public void setUnitCheckIn(String unitCheckIn) {
		this.unitCheckIn = unitCheckIn;
	}

	public String getUnitCheckOut() {
		return unitCheckOut;
	}

	public void setUnitCheckOut(String unitCheckOut) {
		this.unitCheckOut = unitCheckOut;
	}

	public String getUnitStatus() {
		return unitStatus;
	}

	public void setUnitStatus(String unitStatus) {
		this.unitStatus = unitStatus;
	}

	public String getMainGateStatus() {
		return mainGateStatus;
	}

	public void setMainGateStatus(String mainGateStatus) {
		this.mainGateStatus = mainGateStatus;
	}



}
