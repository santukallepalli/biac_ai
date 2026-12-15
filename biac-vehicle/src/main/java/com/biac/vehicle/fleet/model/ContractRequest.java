package com.biac.vehicle.fleet.model;

import java.util.Date;

import javax.persistence.Column;

public class ContractRequest {

	private int contractorId;
	
	private String firmName;
	
	private String nameOfOwner;
	
	private String contactNo;
	
	private String whetherFirmIs;
	
	private String contractLicenseNo;
	
	private Date contractLicenseExpiryDate;
	
	private String shiftTimings;
	
	private int noOfWorkers;
	
	private String shortName;
	
	private Long vendorTypeMasterId;

	public int getContractorId() {
		return contractorId;
	}

	public void setContractorId(int contractorId) {
		this.contractorId = contractorId;
	}

	public String getFirmName() {
		return firmName;
	}

	public void setFirmName(String firmName) {
		this.firmName = firmName;
	}

	public String getNameOfOwner() {
		return nameOfOwner;
	}

	public void setNameOfOwner(String nameOfOwner) {
		this.nameOfOwner = nameOfOwner;
	}

	public String getContactNo() {
		return contactNo;
	}

	public void setContactNo(String contactNo) {
		this.contactNo = contactNo;
	}

	public String getWhetherFirmIs() {
		return whetherFirmIs;
	}

	public void setWhetherFirmIs(String whetherFirmIs) {
		this.whetherFirmIs = whetherFirmIs;
	}

	public String getContractLicenseNo() {
		return contractLicenseNo;
	}

	public void setContractLicenseNo(String contractLicenseNo) {
		this.contractLicenseNo = contractLicenseNo;
	}

	public Date getContractLicenseExpiryDate() {
		return contractLicenseExpiryDate;
	}

	public void setContractLicenseExpiryDate(Date contractLicenseExpiryDate) {
		this.contractLicenseExpiryDate = contractLicenseExpiryDate;
	}

	public String getShiftTimings() {
		return shiftTimings;
	}

	public void setShiftTimings(String shiftTimings) {
		this.shiftTimings = shiftTimings;
	}

	public int getNoOfWorkers() {
		return noOfWorkers;
	}

	public void setNoOfWorkers(int noOfWorkers) {
		this.noOfWorkers = noOfWorkers;
	}

	public String getShortName() {
		return shortName;
	}

	public void setShortName(String shortName) {
		this.shortName = shortName;
	}

	public Long getVendorTypeMasterId() {
		return vendorTypeMasterId;
	}

	public void setVendorTypeMasterId(Long vendorTypeMasterId) {
		this.vendorTypeMasterId = vendorTypeMasterId;
	}

			
	
}
