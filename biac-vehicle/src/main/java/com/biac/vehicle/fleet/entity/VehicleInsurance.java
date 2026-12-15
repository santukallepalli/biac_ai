package com.biac.vehicle.fleet.entity;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;

@Entity
@Table(name="VEHICLE_INSURANCE_TBL")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "vehicleInsuranceId")
public class VehicleInsurance implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "VEHICLE_INSURANCE_ID")
	private int vehicleInsuranceId;
	
	@Column(name = "VENDOR_ID")
	private int vendorId;
	
	@Column(name = "VEHICLEREG_ID")
	private int vehicleRegId;
	
	@Column(name = "VENDOR_NAME")
	private String vendorName;
	
	@Column(name = "VEHICLE_NUMBER")
	private String vehicleNumber;
	
	@Column(name = "INSURANCE_COMPANY_NAME")
	private String insuranceCompanyName;
	
	@Column(name = "BASIC_PREMIUM")
	private String basicPremium;
	
	@Column(name = "TAXES")
	private  String taxes;
	
	@Column(name = "TOTAL_AMOUNT")
	private String totalAmount;
	
	@Column(name = "INSURANCE_VALID_UPTO")
	private String insuranceValidUpto;
	
	@Column(name = "IS_INSURANCE_SUBMITTED")
	private Boolean isInsuranceSubmitted;
	
	@Column(name = "IS_INSURANCE_VALID")
	private Boolean isInsuranceValid;
	
	@Column(name = "REMARKS")
	private String remarks;

	@Column(name = "IS_ACTIVE")
	private Boolean isActive;
	
	@JsonFormat(pattern = "yyyy-MM-dd")
	@Temporal(TemporalType.DATE)
	@Column(name = "CREATE_DATE")
	private Date createDate;
	
	
	@Column(name="UNIT_ID")
	private int unitID;

	@Column(name="DOCUMENT_UPLOAD")
	private String documentUpload;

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

	public String getVehicleNumber() {
		return vehicleNumber;
	}

	public void setVehicleNumber(String vehicleNumber) {
		this.vehicleNumber = vehicleNumber;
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

	public int getUnitID() {
		return unitID;
	}

	public void setUnitID(int unitID) {
		this.unitID = unitID;
	}

	public String getDocumentUpload() {
		return documentUpload;
	}

	public void setDocumentUpload(String documentUpload) {
		this.documentUpload = documentUpload;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((basicPremium == null) ? 0 : basicPremium.hashCode());
		result = prime * result + ((createDate == null) ? 0 : createDate.hashCode());
		result = prime * result + ((documentUpload == null) ? 0 : documentUpload.hashCode());
		result = prime * result + ((insuranceCompanyName == null) ? 0 : insuranceCompanyName.hashCode());
		result = prime * result + ((insuranceValidUpto == null) ? 0 : insuranceValidUpto.hashCode());
		result = prime * result + ((isActive == null) ? 0 : isActive.hashCode());
		result = prime * result + ((isInsuranceSubmitted == null) ? 0 : isInsuranceSubmitted.hashCode());
		result = prime * result + ((isInsuranceValid == null) ? 0 : isInsuranceValid.hashCode());
		result = prime * result + ((remarks == null) ? 0 : remarks.hashCode());
		result = prime * result + ((taxes == null) ? 0 : taxes.hashCode());
		result = prime * result + ((totalAmount == null) ? 0 : totalAmount.hashCode());
		result = prime * result + unitID;
		result = prime * result + vehicleInsuranceId;
		result = prime * result + ((vehicleNumber == null) ? 0 : vehicleNumber.hashCode());
		result = prime * result + vehicleRegId;
		result = prime * result + vendorId;
		result = prime * result + ((vendorName == null) ? 0 : vendorName.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		VehicleInsurance other = (VehicleInsurance) obj;
		if (basicPremium == null) {
			if (other.basicPremium != null)
				return false;
		} else if (!basicPremium.equals(other.basicPremium))
			return false;
		if (createDate == null) {
			if (other.createDate != null)
				return false;
		} else if (!createDate.equals(other.createDate))
			return false;
		if (documentUpload == null) {
			if (other.documentUpload != null)
				return false;
		} else if (!documentUpload.equals(other.documentUpload))
			return false;
		if (insuranceCompanyName == null) {
			if (other.insuranceCompanyName != null)
				return false;
		} else if (!insuranceCompanyName.equals(other.insuranceCompanyName))
			return false;
		if (insuranceValidUpto == null) {
			if (other.insuranceValidUpto != null)
				return false;
		} else if (!insuranceValidUpto.equals(other.insuranceValidUpto))
			return false;
		if (isActive == null) {
			if (other.isActive != null)
				return false;
		} else if (!isActive.equals(other.isActive))
			return false;
		if (isInsuranceSubmitted == null) {
			if (other.isInsuranceSubmitted != null)
				return false;
		} else if (!isInsuranceSubmitted.equals(other.isInsuranceSubmitted))
			return false;
		if (isInsuranceValid == null) {
			if (other.isInsuranceValid != null)
				return false;
		} else if (!isInsuranceValid.equals(other.isInsuranceValid))
			return false;
		if (remarks == null) {
			if (other.remarks != null)
				return false;
		} else if (!remarks.equals(other.remarks))
			return false;
		if (taxes == null) {
			if (other.taxes != null)
				return false;
		} else if (!taxes.equals(other.taxes))
			return false;
		if (totalAmount == null) {
			if (other.totalAmount != null)
				return false;
		} else if (!totalAmount.equals(other.totalAmount))
			return false;
		if (unitID != other.unitID)
			return false;
		if (vehicleInsuranceId != other.vehicleInsuranceId)
			return false;
		if (vehicleNumber == null) {
			if (other.vehicleNumber != null)
				return false;
		} else if (!vehicleNumber.equals(other.vehicleNumber))
			return false;
		if (vehicleRegId != other.vehicleRegId)
			return false;
		if (vendorId != other.vendorId)
			return false;
		if (vendorName == null) {
			if (other.vendorName != null)
				return false;
		} else if (!vendorName.equals(other.vendorName))
			return false;
		return true;
	}

	@Override
	public String toString() {
		return "VehicleInsurance [vehicleInsuranceId=" + vehicleInsuranceId + ", vendorId=" + vendorId
				+ ", vehicleRegId=" + vehicleRegId + ", vendorName=" + vendorName + ", vehicleNumber=" + vehicleNumber
				+ ", insuranceCompanyName=" + insuranceCompanyName + ", basicPremium=" + basicPremium + ", taxes="
				+ taxes + ", totalAmount=" + totalAmount + ", insuranceValidUpto=" + insuranceValidUpto
				+ ", isInsuranceSubmitted=" + isInsuranceSubmitted + ", isInsuranceValid=" + isInsuranceValid
				+ ", remarks=" + remarks + ", isActive=" + isActive + ", createDate=" + createDate + ", unitID="
				+ unitID + ", documentUpload=" + documentUpload + "]";
	}

	
	
	

}
