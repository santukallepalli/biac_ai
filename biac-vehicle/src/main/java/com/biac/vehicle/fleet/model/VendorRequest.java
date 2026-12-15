package com.biac.vehicle.fleet.model;

import java.util.Date;

public class VendorRequest {

	private int vendorId;
	
	private String vendorName;
	
	private String Description;
	
	private Date createDate;
	
	private Boolean isActive;
	
	private Integer noOfBuses;

	
	
	
//	public VendorRequest(int vendorId, String vendorName, String description, Date createDate, Boolean isActive,
//			Integer noOfBuses) {
//		super();
//		this.vendorId = vendorId;
//		this.vendorName = vendorName;
//		Description = description;
//		this.createDate = createDate;
//		this.isActive = isActive;
//		this.noOfBuses = noOfBuses;
//	}

	public int getVendorId() {
		return vendorId;
	}

	public void setVendorId(int vendorId) {
		this.vendorId = vendorId;
	}

	public String getVendorName() {
		return vendorName;
	}

	public void setVendorName(String vendorName) {
		this.vendorName = vendorName;
	}

	public String getDescription() {
		return Description;
	}

	public void setDescription(String description) {
		Description = description;
	}

	public Date getCreateDate() {
		return createDate;
	}

	public void setCreateDate(Date createDate) {
		this.createDate = createDate;
	}

	public Boolean getIsActive() {
		return isActive;
	}

	public void setIsActive(Boolean isActive) {
		this.isActive = isActive;
	}

	public Integer getNoOfBuses() {
		return noOfBuses;
	}

	public void setNoOfBuses(Integer noOfBuses) {
		this.noOfBuses = noOfBuses;
	}
	
	
}
