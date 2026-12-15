package com.biac.vehicle.fleet.model;

import java.util.Date;

public class InsuranceRequest {

	private int vehicleInsuranceId;
	
	private int vendorId;

	private int vehicleRegId;

	private String vendorName;

	private String vehicleRegNo;

	private String insuranceCompanyName;
	
	private String basicPremium;
	
	private  String taxes;
	
	private String totalAmount;
	
	private String insuranceValidUpto;
	
	private Boolean isInsuranceSubmitted;
	
	private Boolean isInsuranceValid;
	
	private String remarks;

	private Boolean isActive;
	
	private Date createDate;

	public int getVehicleInsuranceId() {
		return vehicleInsuranceId;
	}

	public void setVehicleInsuranceId(int vehicleInsuranceId) {
		this.vehicleInsuranceId = vehicleInsuranceId;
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

	public String getInsuranceCompanyName() {
		return insuranceCompanyName;
	}

	public void setInsuranceCompanyName(String insuranceCompanyName) {
		this.insuranceCompanyName = insuranceCompanyName;
	}

	public String getBasicPremium() {
		return basicPremium;
	}

	public void setBasicPremium(String basicPremium) {
		this.basicPremium = basicPremium;
	}

	public String getTaxes() {
		return taxes;
	}

	public void setTaxes(String taxes) {
		this.taxes = taxes;
	}

	public String getTotalAmount() {
		return totalAmount;
	}

	public void setTotalAmount(String totalAmount) {
		this.totalAmount = totalAmount;
	}

	public String getInsuranceValidUpto() {
		return insuranceValidUpto;
	}

	public void setInsuranceValidUpto(String insuranceValidUpto) {
		this.insuranceValidUpto = insuranceValidUpto;
	}

	public Boolean getIsInsuranceSubmitted() {
		return isInsuranceSubmitted;
	}

	public void setIsInsuranceSubmitted(Boolean isInsuranceSubmitted) {
		this.isInsuranceSubmitted = isInsuranceSubmitted;
	}

	public Boolean getIsInsuranceValid() {
		return isInsuranceValid;
	}

	public void setIsInsuranceValid(Boolean isInsuranceValid) {
		this.isInsuranceValid = isInsuranceValid;
	}

	public String getRemarks() {
		return remarks;
	}

	public void setRemarks(String remarks) {
		this.remarks = remarks;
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
