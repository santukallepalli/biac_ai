package com.biac.vehicle.fleet.model;

public class PassTabRequest {

	private String Name;
	
	private int passId;
	
	private String gatePassStatus;
	
	private int passGenerationId;

	private String passValidity;
	
	private String VendorName;
	
	private int unitID;
	
	private String status;
	
	private String UnitName;
	
	

	public PassTabRequest(String name, int passId, String gatePassStatus, int passGenerationId, String passValidity,
			String vendorName, int unitID, String status, String unitName) {
		super();
		Name = name;
		this.passId = passId;
		this.gatePassStatus = gatePassStatus;
		this.passGenerationId = passGenerationId;
		this.passValidity = passValidity;
		VendorName = vendorName;
		this.unitID = unitID;
		this.status = status;
		UnitName = unitName;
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

	public String getUnitName() {
		return UnitName;
	}

	public void setUnitName(String unitName) {
		UnitName = unitName;
	}

	
	
}
