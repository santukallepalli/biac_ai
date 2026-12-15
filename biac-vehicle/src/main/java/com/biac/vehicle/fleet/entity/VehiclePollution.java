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
@Table(name="VEHICLE_POLLUTION_TBL")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "vehiclepollutionId")
public class VehiclePollution implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "VEHICLE_POLLUTION_ID")
	private int vehiclepollutionId;
	
	@Column(name = "VENDOR_ID")
	private int vendorId;
	
	@Column(name = "VEHICLEREG_ID")
	private int vehicleRegId;
	
	@JsonFormat(pattern = "yyyy-MM-dd")
	@Temporal(TemporalType.DATE)
	@Column(name = "POLLUTION_VALIDITY")
	private Date pollutionValidity;
	
	@Column(name = "IS_POLLUTION_SUBMITTED")
	private Boolean isPollutionSubmitted;
	
	@Column(name = "IS_POLLUTION_VALID")
	private Boolean isPollutionValid;
	
	@Column(name = "DESCRIPTION")
	private String Description;
	
	@Column(name = "IS_ACTIVE")
	private Boolean isActive;
	
	@JsonFormat(pattern = "yyyy-MM-dd")
	@Temporal(TemporalType.DATE)
	@Column(name = "CREATE_DATE")
	private Date createDate;

	@Column(name="UNIT_ID")
	private Integer unitID;
	
	@Column(name="DOCUMENT_UPLOAD")
	private String documentUpload;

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

	public Integer getUnitID() {
		return unitID;
	}

	public void setUnitID(Integer unitID) {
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
		result = prime * result + ((isPollutionSubmitted == null) ? 0 : isPollutionSubmitted.hashCode());
		result = prime * result + ((isPollutionValid == null) ? 0 : isPollutionValid.hashCode());
		result = prime * result + ((pollutionValidity == null) ? 0 : pollutionValidity.hashCode());
		result = prime * result + ((unitID == null) ? 0 : unitID.hashCode());
		result = prime * result + vehicleRegId;
		result = prime * result + vehiclepollutionId;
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
		VehiclePollution other = (VehiclePollution) obj;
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
		if (isPollutionSubmitted == null) {
			if (other.isPollutionSubmitted != null)
				return false;
		} else if (!isPollutionSubmitted.equals(other.isPollutionSubmitted))
			return false;
		if (isPollutionValid == null) {
			if (other.isPollutionValid != null)
				return false;
		} else if (!isPollutionValid.equals(other.isPollutionValid))
			return false;
		if (pollutionValidity == null) {
			if (other.pollutionValidity != null)
				return false;
		} else if (!pollutionValidity.equals(other.pollutionValidity))
			return false;
		if (unitID == null) {
			if (other.unitID != null)
				return false;
		} else if (!unitID.equals(other.unitID))
			return false;
		if (vehicleRegId != other.vehicleRegId)
			return false;
		if (vehiclepollutionId != other.vehiclepollutionId)
			return false;
		if (vendorId != other.vendorId)
			return false;
		return true;
	}

	@Override
	public String toString() {
		return "VehiclePollution [vehiclepollutionId=" + vehiclepollutionId + ", vendorId=" + vendorId
				+ ", vehicleRegId=" + vehicleRegId + ", pollutionValidity=" + pollutionValidity
				+ ", isPollutionSubmitted=" + isPollutionSubmitted + ", isPollutionValid=" + isPollutionValid
				+ ", Description=" + Description + ", isActive=" + isActive + ", createDate=" + createDate + ", unitID="
				+ unitID + ", documentUpload=" + documentUpload + "]";
	}

	
	
	
	
}
