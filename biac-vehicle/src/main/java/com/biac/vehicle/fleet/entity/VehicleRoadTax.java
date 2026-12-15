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
@Table(name="VEHICLE_ROADTAX_TBL")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "vehicleroadtaxId")
public class VehicleRoadTax implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "VEHICLE_ROADTAX_ID")
	private int vehicleroadtaxId;
	
	@Column(name = "VENDOR_ID")
	private int vendorId;
	
	@Column(name = "VEHICLEREG_ID")
	private int vehicleRegId;
	
	@JsonFormat(pattern = "yyyy-MM-dd")
	@Temporal(TemporalType.DATE)
	@Column(name = "ROADTAX_VALIDITY")
	private Date roadTaxValidity;
	
	@Column(name = "IS_ROADTAX_SUBMITTED")
	private Boolean isRoadTaxSubmitted;
	
	@Column(name = "IS_ROADTAX_VALID")
	private Boolean isRoadTaxValid;
	
	@Column(name = "DESCRIPTION")
	private String Description;
	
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

	public int getVehicleroadtaxId() {
		return vehicleroadtaxId;
	}

	public void setVehicleroadtaxId(int vehicleroadtaxId) {
		this.vehicleroadtaxId = vehicleroadtaxId;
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
		result = prime * result + ((Description == null) ? 0 : Description.hashCode());
		result = prime * result + ((createDate == null) ? 0 : createDate.hashCode());
		result = prime * result + ((documentUpload == null) ? 0 : documentUpload.hashCode());
		result = prime * result + ((isActive == null) ? 0 : isActive.hashCode());
		result = prime * result + ((isRoadTaxSubmitted == null) ? 0 : isRoadTaxSubmitted.hashCode());
		result = prime * result + ((isRoadTaxValid == null) ? 0 : isRoadTaxValid.hashCode());
		result = prime * result + ((roadTaxValidity == null) ? 0 : roadTaxValidity.hashCode());
		result = prime * result + unitID;
		result = prime * result + vehicleRegId;
		result = prime * result + vehicleroadtaxId;
		result = prime * result + vendorId;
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
		VehicleRoadTax other = (VehicleRoadTax) obj;
		if (Description == null) {
			if (other.Description != null)
				return false;
		} else if (!Description.equals(other.Description))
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
		if (isActive == null) {
			if (other.isActive != null)
				return false;
		} else if (!isActive.equals(other.isActive))
			return false;
		if (isRoadTaxSubmitted == null) {
			if (other.isRoadTaxSubmitted != null)
				return false;
		} else if (!isRoadTaxSubmitted.equals(other.isRoadTaxSubmitted))
			return false;
		if (isRoadTaxValid == null) {
			if (other.isRoadTaxValid != null)
				return false;
		} else if (!isRoadTaxValid.equals(other.isRoadTaxValid))
			return false;
		if (roadTaxValidity == null) {
			if (other.roadTaxValidity != null)
				return false;
		} else if (!roadTaxValidity.equals(other.roadTaxValidity))
			return false;
		if (unitID != other.unitID)
			return false;
		if (vehicleRegId != other.vehicleRegId)
			return false;
		if (vehicleroadtaxId != other.vehicleroadtaxId)
			return false;
		if (vendorId != other.vendorId)
			return false;
		return true;
	}

	@Override
	public String toString() {
		return "VehicleRoadTax [vehicleroadtaxId=" + vehicleroadtaxId + ", vendorId=" + vendorId + ", vehicleRegId="
				+ vehicleRegId + ", roadTaxValidity=" + roadTaxValidity + ", isRoadTaxSubmitted=" + isRoadTaxSubmitted
				+ ", isRoadTaxValid=" + isRoadTaxValid + ", Description=" + Description + ", isActive=" + isActive
				+ ", createDate=" + createDate + ", unitID=" + unitID + ", documentUpload=" + documentUpload + "]";
	}


	
	
	
}
