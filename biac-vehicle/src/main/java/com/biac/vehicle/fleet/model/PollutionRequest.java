package com.biac.vehicle.fleet.model;

import java.util.Date;

public class PollutionRequest {

	private int vehiclepollutionId;
	
	private int vendorId;
	
	private int vehicleRegId;
	
	private Date pollutionValidity;
	
	private Boolean isPollutionSubmitted;
	
	private Boolean isPollutionValid;
	
	private String Description;
	
	private Boolean isActive;
	
	private Date createDate;
	
	private String vendorName;
	
	private String vehicleRegNo;

	public int getVehiclepollutionId() {
		return vehiclepollutionId;
	}

	public void setVehiclepollutionId(int vehiclepollutionId) {
		this.vehiclepollutionId = vehiclepollutionId;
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

	public Date getPollutionValidity() {
		return pollutionValidity;
	}

	public void setPollutionValidity(Date pollutionValidity) {
		this.pollutionValidity = pollutionValidity;
	}

	public Boolean getIsPollutionSubmitted() {
		return isPollutionSubmitted;
	}

	public void setIsPollutionSubmitted(Boolean isPollutionSubmitted) {
		this.isPollutionSubmitted = isPollutionSubmitted;
	}

	public Boolean getIsPollutionValid() {
		return isPollutionValid;
	}

	public void setIsPollutionValid(Boolean isPollutionValid) {
		this.isPollutionValid = isPollutionValid;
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
