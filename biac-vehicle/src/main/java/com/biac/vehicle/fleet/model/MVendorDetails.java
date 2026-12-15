package com.biac.vehicle.fleet.model;



public class MVendorDetails {

     private int VendorID ;
	
	private String VendorName ;
	
	

	

	public MVendorDetails(int vendorID, String vendorName) {
		super();
		this.VendorID = vendorID;
		this.VendorName = vendorName;
	}

	public int getVendorID() {
		return VendorID;
	}

	public void setVendorID(int vendorID) {
		this.VendorID = vendorID;
	}

	public String getVendorName() {
		return VendorName;
	}

	public void setVendorName(String vendorName) {
		this.VendorName = vendorName;
	}
	
	
}
