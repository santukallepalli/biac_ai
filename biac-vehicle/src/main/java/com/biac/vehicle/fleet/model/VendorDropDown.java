package com.biac.vehicle.fleet.model;

public class VendorDropDown {

	private int VendorID;
	
	private String VendorName;

	public VendorDropDown(int vendorID, String vendorName) {
		super();
		VendorID = vendorID;
		VendorName = vendorName;
	}

	public int getVendorID() {
		return VendorID;
	}

	public void setVendorID(int vendorID) {
		VendorID = vendorID;
	}

	public String getVendorName() {
		return VendorName;
	}

	public void setVendorName(String vendorName) {
		VendorName = vendorName;
	}
	
	
	
	
}
