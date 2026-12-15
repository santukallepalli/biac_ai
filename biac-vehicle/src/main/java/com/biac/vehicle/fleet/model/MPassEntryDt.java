package com.biac.vehicle.fleet.model;

public class MPassEntryDt {
	
	private int PassTransactionID; 

	private int PassID; 

	private int DeptID;

	private int UnitID ;

	private String PassFor;

	private String WorkLocation;

	private String Time;

	private String PStatus;

	private String PassType;
	
	private int VendorID;
	
	private int PassGenerationId;
	
	private String Name;
	
	private String date;

	public MPassEntryDt(int passTransactionID, int passID, int deptID, int unitID, String passFor, String workLocation,
			String time, String pStatus, String passType, int vendorID, int passGenerationId, String name, String date) {
		super();
		PassTransactionID = passTransactionID;
		PassID = passID;
		DeptID = deptID;
		UnitID = unitID;
		PassFor = passFor;
		WorkLocation = workLocation;
		Time = time;
		PStatus = pStatus;
		PassType = passType;
		VendorID = vendorID;
		PassGenerationId = passGenerationId;
		Name = name;
		this.date=date;
	}

	public int getPassTransactionID() {
		return PassTransactionID;
	}

	public void setPassTransactionID(int passTransactionID) {
		PassTransactionID = passTransactionID;
	}

	public int getPassID() {
		return PassID;
	}

	public void setPassID(int passID) {
		PassID = passID;
	}

	public int getDeptID() {
		return DeptID;
	}

	public void setDeptID(int deptID) {
		DeptID = deptID;
	}

	public int getUnitID() {
		return UnitID;
	}

	public void setUnitID(int unitID) {
		UnitID = unitID;
	}

	public String getPassFor() {
		return PassFor;
	}

	public void setPassFor(String passFor) {
		PassFor = passFor;
	}

	public String getWorkLocation() {
		return WorkLocation;
	}

	public void setWorkLocation(String workLocation) {
		WorkLocation = workLocation;
	}

	public String getTime() {
		return Time;
	}

	public void setTime(String time) {
		Time = time;
	}

	public String getPStatus() {
		return PStatus;
	}

	public void setPStatus(String pStatus) {
		PStatus = pStatus;
	}

	public String getPassType() {
		return PassType;
	}

	public void setPassType(String passType) {
		PassType = passType;
	}

	public int getVendorID() {
		return VendorID;
	}

	public void setVendorID(int vendorID) {
		VendorID = vendorID;
	}

	public int getPassGenerationId() {
		return PassGenerationId;
	}

	public void setPassGenerationId(int passGenerationId) {
		PassGenerationId = passGenerationId;
	}

	public String getName() {
		return Name;
	}

	public void setName(String name) {
		Name = name;
	}

	public String getdate() {
		return date;
	}

	public void setdate(String date) {
		this.date = date;
	}

	
	

	

	
	

}
