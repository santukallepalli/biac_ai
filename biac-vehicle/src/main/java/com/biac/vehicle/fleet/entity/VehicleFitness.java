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
@Table(name="VEHICLE_FITNESS_TBL")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "vehiclefitnessId")
public class VehicleFitness implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "VEHICLE_FITNESS_ID")
	private int vehiclefitnessId;
	
	@Column(name = "VENDOR_ID")
	private int vendorId;
	
	@Column(name = "VEHICLEREG_ID")
	private int vehicleRegId;
	
	@JsonFormat(pattern = "yyyy-MM-dd")
	@Temporal(TemporalType.DATE)
	@Column(name = "FITNESS_VALIDITY")
	private Date fitnessValidity;
	
	@Column(name = "IS_FITNESS_SUBMITTED")
	private Boolean isFitnessSubmitted;
	
	@Column(name = "IS_FITNESS_VALID")
	private Boolean isFitnessValid;
	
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

	public int getVehiclefitnessId() {
		return vehiclefitnessId;
	}

	public void setVehiclefitnessId(int vehiclefitnessId) {
		this.vehiclefitnessId = vehiclefitnessId;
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
		result = prime * result + ((fitnessValidity == null) ? 0 : fitnessValidity.hashCode());
		result = prime * result + ((isActive == null) ? 0 : isActive.hashCode());
		result = prime * result + ((isFitnessSubmitted == null) ? 0 : isFitnessSubmitted.hashCode());
		result = prime * result + ((isFitnessValid == null) ? 0 : isFitnessValid.hashCode());
		result = prime * result + unitID;
		result = prime * result + vehicleRegId;
		result = prime * result + vehiclefitnessId;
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
		VehicleFitness other = (VehicleFitness) obj;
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
		if (fitnessValidity == null) {
			if (other.fitnessValidity != null)
				return false;
		} else if (!fitnessValidity.equals(other.fitnessValidity))
			return false;
		if (isActive == null) {
			if (other.isActive != null)
				return false;
		} else if (!isActive.equals(other.isActive))
			return false;
		if (isFitnessSubmitted == null) {
			if (other.isFitnessSubmitted != null)
				return false;
		} else if (!isFitnessSubmitted.equals(other.isFitnessSubmitted))
			return false;
		if (isFitnessValid == null) {
			if (other.isFitnessValid != null)
				return false;
		} else if (!isFitnessValid.equals(other.isFitnessValid))
			return false;
		if (unitID != other.unitID)
			return false;
		if (vehicleRegId != other.vehicleRegId)
			return false;
		if (vehiclefitnessId != other.vehiclefitnessId)
			return false;
		if (vendorId != other.vendorId)
			return false;
		return true;
	}

	@Override
	public String toString() {
		return "VehicleFitness [vehiclefitnessId=" + vehiclefitnessId + ", vendorId=" + vendorId + ", vehicleRegId="
				+ vehicleRegId + ", fitnessValidity=" + fitnessValidity + ", isFitnessSubmitted=" + isFitnessSubmitted
				+ ", isFitnessValid=" + isFitnessValid + ", Description=" + Description + ", isActive=" + isActive
				+ ", createDate=" + createDate + ", unitID=" + unitID + ", documentUpload=" + documentUpload + "]";
	}

	
	
	
	
}
