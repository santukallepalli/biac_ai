package com.biac.vehicle.fleet.model;

import java.util.Date;

public class RoadTaxRequest {

	private int vendorId;

	private int vehicleRegId;

	private String vendorName;

	private String vehicleRegNo;

	private int vehicleroadtaxId;
	
	private Date roadTaxValidity;
	
	private Boolean isRoadTaxSubmitted;
	
	private Boolean isRoadTaxValid;
	
	private String Description;
	
	private Boolean isActive;
	
	private Date createDate;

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

	public int getVehicleroadtaxId() {
		return vehicleroadtaxId;
	}

	public void setVehicleroadtaxId(int vehicleroadtaxId) {
		this.vehicleroadtaxId = vehicleroadtaxId;
	}

	public Date getRoadTaxValidity() {
		return roadTaxValidity;
	}

	public void setRoadTaxValidity(Date roadTaxValidity) {
		this.roadTaxValidity = roadTaxValidity;
	}

	public Boolean getIsRoadTaxSubmitted() {
		return isRoadTaxSubmitted;
	}

	public void setIsRoadTaxSubmitted(Boolean isRoadTaxSubmitted) {
		this.isRoadTaxSubmitted = isRoadTaxSubmitted;
	}

	public Boolean getIsRoadTaxValid() {
		return isRoadTaxValid;
	}

	public void setIsRoadTaxValid(Boolean isRoadTaxValid) {
		this.isRoadTaxValid = isRoadTaxValid;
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

	
}
