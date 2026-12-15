package com.biac.vehicle.fleet.model;

public class PassRequestBarCode {

	private String Name;
	
	private int passId;
	
	private String gatePassStatus;
	
	private int passGenerationId;
	
	private String passValidity;

	private String passValidFromDate;
	
	private String passValidToDate;

	private String VendorName;
	
	private int unitID;
	
	private String status;

	private String contactNo;
	
	private String iDProofNo;
	
	private String vehicleNo;
	
	private String village;
	
	private String UnitName;
	
	private String checkInTime;
	
	private String checkOutTime;
	
	private String photo;
	
	private int PassFor;

	public PassRequestBarCode(String name, int passId, String gatePassStatus, int passGenerationId, String passValidity,
			String passValidFromDate, String passValidToDate, String vendorName, int unitID, String status,
			String contactNo, String iDProofNo, String vehicleNo, String village, String unitName, String checkInTime,
			String checkOutTime, String photo, int passFor) {
		super();
		Name = name;
		this.passId = passId;
		this.gatePassStatus = gatePassStatus;
		this.passGenerationId = passGenerationId;
		this.passValidity = passValidity;
		this.passValidFromDate = passValidFromDate;
		this.passValidToDate = passValidToDate;
		VendorName = vendorName;
		this.unitID = unitID;
		this.status = status;
		this.contactNo = contactNo;
		this.iDProofNo = iDProofNo;
		this.vehicleNo = vehicleNo;
		this.village = village;
		UnitName = unitName;
		this.checkInTime = checkInTime;
		this.checkOutTime = checkOutTime;
		this.photo = photo;
		PassFor= passFor;
	}

	public String getName() {
		return Name;
	}

	public void setName(String name) {
		Name = name;
	}

	public int getPassId() {
		return passId;
	}

	public void setPassId(int passId) {
		this.passId = passId;
	}

	public String getGatePassStatus() {
		return gatePassStatus;
	}

	public void setGatePassStatus(String gatePassStatus) {
		this.gatePassStatus = gatePassStatus;
	}

	public int getPassGenerationId() {
		return passGenerationId;
	}

	public void setPassGenerationId(int passGenerationId) {
		this.passGenerationId = passGenerationId;
	}

	public String getPassValidity() {
		return passValidity;
	}

	public void setPassValidity(String passValidity) {
		this.passValidity = passValidity;
	}

	public String getPassValidFromDate() {
		return passValidFromDate;
	}

	public void setPassValidFromDate(String passValidFromDate) {
		this.passValidFromDate = passValidFromDate;
	}

	public String getPassValidToDate() {
		return passValidToDate;
	}

	public void setPassValidToDate(String passValidToDate) {
		this.passValidToDate = passValidToDate;
	}

	public String getVendorName() {
		return VendorName;
	}

	public void setVendorName(String vendorName) {
		VendorName = vendorName;
	}

	public int getUnitID() {
		return unitID;
	}

	public void setUnitID(int unitID) {
		this.unitID = unitID;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getContactNo() {
		return contactNo;
	}

	public void setContactNo(String contactNo) {
		this.contactNo = contactNo;
	}

	public String getiDProofNo() {
		return iDProofNo;
	}

	public void setiDProofNo(String iDProofNo) {
		this.iDProofNo = iDProofNo;
	}

	public String getVehicleNo() {
		return vehicleNo;
	}

	public void setVehicleNo(String vehicleNo) {
		this.vehicleNo = vehicleNo;
	}

	public String getVillage() {
		return village;
	}

	public void setVillage(String village) {
		this.village = village;
	}

	public String getUnitName() {
		return UnitName;
	}

	public void setUnitName(String unitName) {
		UnitName = unitName;
	}

	public String getCheckInTime() {
		return checkInTime;
	}

	public void setCheckInTime(String checkInTime) {
		this.checkInTime = checkInTime;
	}

	public String getCheckOutTime() {
		return checkOutTime;
	}

	public void setCheckOutTime(String checkOutTime) {
		this.checkOutTime = checkOutTime;
	}

	public String getPhoto() {
		return photo;
	}

	public void setPhoto(String photo) {
		this.photo = photo;
	}
	
	public int getPassFor() {
		return PassFor;
	}

	public void setPhoto(int passFor) {
		PassFor = passFor;
	}

	
			
}
