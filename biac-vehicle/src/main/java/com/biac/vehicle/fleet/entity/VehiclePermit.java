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
@Table(name="VEHICLE_PERMIT_TBL")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "vehiclepermitId")
public class VehiclePermit implements Serializable {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "VEHICLE_PERMIT_ID")
	private int vehiclepermitId;
	
	@Column(name = "VENDOR_ID")
	private int vendorId;
	
	@Column(name = "VEHICLEREG_ID")
	private int vehicleRegId;
	
	@JsonFormat(pattern = "yyyy-MM-dd")
	@Temporal(TemporalType.DATE)
	@Column(name = "PERMIT_VALIDITY")
	private Date permitValidity;
	
	@Column(name = "IS_PERMIT_SUBMITTED")
	private Boolean isPermitSubmitted;
	
	@Column(name = "IS_PERMIT_VALID")
	private Boolean isPermitValid;
	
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
		result = prime * result + ((isPermitSubmitted == null) ? 0 : isPermitSubmitted.hashCode());
		result = prime * result + ((isPermitValid == null) ? 0 : isPermitValid.hashCode());
		result = prime * result + ((permitValidity == null) ? 0 : permitValidity.hashCode());
		result = prime * result + unitID;
		result = prime * result + vehicleRegId;
		result = prime * result + vehiclepermitId;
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
		VehiclePermit other = (VehiclePermit) obj;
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
		if (isPermitSubmitted == null) {
			if (other.isPermitSubmitted != null)
				return false;
		} else if (!isPermitSubmitted.equals(other.isPermitSubmitted))
			return false;
		if (isPermitValid == null) {
			if (other.isPermitValid != null)
				return false;
		} else if (!isPermitValid.equals(other.isPermitValid))
			return false;
		if (permitValidity == null) {
			if (other.permitValidity != null)
				return false;
		} else if (!permitValidity.equals(other.permitValidity))
			return false;
		if (unitID != other.unitID)
			return false;
		if (vehicleRegId != other.vehicleRegId)
			return false;
		if (vehiclepermitId != other.vehiclepermitId)
			return false;
		if (vendorId != other.vendorId)
			return false;
		return true;
	}

	@Override
	public String toString() {
		return "VehiclePermit [vehiclepermitId=" + vehiclepermitId + ", vendorId=" + vendorId + ", vehicleRegId="
				+ vehicleRegId + ", permitValidity=" + permitValidity + ", isPermitSubmitted=" + isPermitSubmitted
				+ ", isPermitValid=" + isPermitValid + ", Description=" + Description + ", isActive=" + isActive
				+ ", createDate=" + createDate + ", unitID=" + unitID + ", documentUpload=" + documentUpload + "]";
	}


	
	
	
}
