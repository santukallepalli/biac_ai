package com.biac.vehicle.fleet.model;

public class MRAGStatusDt {

	
	 public MRAGStatusDt(int VendorID, String VendorName, String NoofBusses, String RagStatusPresent) {
		super();
		this.VendorID = VendorID;
		this.VendorName = VendorName;
		this.NoofBusses = NoofBusses;
		this.RagStatusPresent = RagStatusPresent;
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

	public String getNoofBusses() {
		return NoofBusses;
	}

	public void setNoofBusses(String noofBusses) {
		this.NoofBusses = noofBusses;
	}

	public String getRagStatusPresent() {
		return RagStatusPresent;
	}

	public void setRagStatusPresent(String ragStatusPresent) {
		this.RagStatusPresent = ragStatusPresent;
	}

	private int VendorID; 

	private String VendorName ; 

	private String NoofBusses ;

	private String RagStatusPresent ;

	
     
     
}
