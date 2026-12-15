package com.biac.vehicle.fleet.model;

public class MDocNotifications {
	private String DocType;
	

	private String VendorName;
	private String VehicleRegId;
	private String VehicleRegNo;
	private String Remarks;
	private String ExpiresOn;
	
	public MDocNotifications(String docType, String vendorName, String vehicleRegId, String vehicleRegNo,
			String remarks, String expiresOn) {
		super();
		DocType = docType;
		VendorName = vendorName;
		VehicleRegId = vehicleRegId;
		VehicleRegNo = vehicleRegNo;
		Remarks = remarks;
		ExpiresOn = expiresOn;
	}
	
	public String getDocType() {
		return DocType;
	}

	public void setDocType(String docType) {
		DocType = docType;
	}

	public String getVendorName() {
		return VendorName;
	}

	public void setVendorName(String vendorName) {
		VendorName = vendorName;
	}

	public String getVehicleRegId() {
		return VehicleRegId;
	}

	public void setVehicleRegId(String vehicleRegId) {
		VehicleRegId = vehicleRegId;
	}

	public String getVehicleRegNo() {
		return VehicleRegNo;
	}

	public void setVehicleRegNo(String vehicleRegNo) {
		VehicleRegNo = vehicleRegNo;
	}

	public String getRemarks() {
		return Remarks;
	}

	public void setRemarks(String remarks) {
		Remarks = remarks;
	}

	public String getExpiresOn() {
		return ExpiresOn;
	}

	public void setExpiresOn(String expiresOn) {
		ExpiresOn = expiresOn;
	}

}
