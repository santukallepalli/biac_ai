package com.biac.vehicle.fleet.model;

import java.util.Date;

public class PermitRequest {
	
	private int vehiclepermitId;
	
	private int vendorId;
	
	private int vehicleRegId;
	
	private Date permitValidity;
	
	private Boolean isPermitSubmitted;
	
	private Boolean isPermitValid;
	
	private String Description;
	
	private Boolean isActive;
	
	private Date createDate;

	private String vendorName;

	private String vehicleRegNo;

	public int getVehiclepermitId() {
		return vehiclepermitId;
	}

	public void setVehiclepermitId(int vehiclepermitId) {
		this.vehiclepermitId = vehiclepermitId;
	}

	public int getVendorId() {
		return vendorId;
	}

	public void setVendorId(int vendorId) {
		this.vendorId = vendorId;
	}

	public int getVehicleRegId() {
		return vehicleRegId;
	}

	public void setVehicleRegId(int vehicleRegId) {
		this.vehicleRegId = vehicleRegId;
	}

	public Date getPermitValidity() {
		return permitValidity;
	}

	public void setPermitValidity(Date permitValidity) {
		this.permitValidity = permitValidity;
	}

	public Boolean getIsPermitSubmitted() {
		return isPermitSubmitted;
	}

	public void setIsPermitSubmitted(Boolean isPermitSubmitted) {
		this.isPermitSubmitted = isPermitSubmitted;
	}

	public Boolean getIsPermitValid() {
		return isPermitValid;
	}

	public void setIsPermitValid(Boolean isPermitValid) {
		this.isPermitValid = isPermitValid;
	}

	public String getDescription() {
		return Description;
	}

	public void setDescription(String description) {
		Description = description;
	}

	public Boolean getIsActive() {
		return isActive;
	}

	public void setIsActive(Boolean isActive) {
		this.isActive = isActive;
	}

	public Date getCreateDate() {
		return createDate;
	}

	public void setCreateDate(Date createDate) {
		this.createDate = createDate;
	}

	public String getVendorName() {
		return vendorName;
	}

	public void setVendorName(String vendorName) {
		this.vendorName = vendorName;
	}

	public String getVehicleRegNo() {
		return vehicleRegNo;
	}

	public void setVehicleRegNo(String vehicleRegNo) {
		this.vehicleRegNo = vehicleRegNo;
	}

	

}
