package com.biac.vehicle.fleet.model;

import java.util.Date;

public class FitnessRequest {

	

	private int vendorId;

	private int vehicleRegId;

	private Date fitnessValidity;
	
	private Boolean isFitnessSubmitted;
	
	private Boolean isFitnessValid;
	
	private String Description;

	private Boolean isActive;

	private Date createDate;

	private String vendorName;

	private String vehicleRegNo;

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

	public Date getFitnessValidity() {
		return fitnessValidity;
	}

	public void setFitnessValidity(Date fitnessValidity) {
		this.fitnessValidity = fitnessValidity;
	}

	public Boolean getIsFitnessSubmitted() {
		return isFitnessSubmitted;
	}

	public void setIsFitnessSubmitted(Boolean isFitnessSubmitted) {
		this.isFitnessSubmitted = isFitnessSubmitted;
	}

	public Boolean getIsFitnessValid() {
		return isFitnessValid;
	}

	public void setIsFitnessValid(Boolean isFitnessValid) {
		this.isFitnessValid = isFitnessValid;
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
