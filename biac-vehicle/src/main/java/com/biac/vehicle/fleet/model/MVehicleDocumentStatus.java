package com.biac.vehicle.fleet.model;

public class MVehicleDocumentStatus {
	
	private int VendorID ;
	
	private int vehicleRegId;
	
	private String vehicleRegNo;
	
	private String Remarks;
	
	private String ExpiresOn ;

	public MVehicleDocumentStatus(int vendorID, int vehicleRegId, String vehicleRegNo, String remarks,
			String expiresOn) {
		super();
		this.VendorID = vendorID;
		this.vehicleRegId = vehicleRegId;
		this.vehicleRegNo = vehicleRegNo;
		this.Remarks = remarks;
		this.ExpiresOn = expiresOn;
	}

	public int getVendorID() {
		return VendorID;
	}

	public void setVendorID(int vendorID) {
		this.VendorID = vendorID;
	}

	public int getVehicleRegId() {
		return vehicleRegId;
	}

	public void setVehicleRegId(int vehicleRegId) {
		this.vehicleRegId = vehicleRegId;
	}

	public String getVehicleRegNo() {
		return vehicleRegNo;
	}

	public void setVehicleRegNo(String vehicleRegNo) {
		this.vehicleRegNo = vehicleRegNo;
	}

	public String getRemarks() {
		return Remarks;
	}

	public void setRemarks(String remarks) {
		this.Remarks = remarks;
	}

	public String getExpiresOn() {
		return ExpiresOn;
	}

	public void setExpiresOn(String expiresOn) {
		this.ExpiresOn = expiresOn;
	}
	
	

}
