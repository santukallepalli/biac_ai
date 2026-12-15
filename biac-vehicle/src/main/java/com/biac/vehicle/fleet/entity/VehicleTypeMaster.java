package com.biac.vehicle.fleet.entity;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;

@Entity
@Table(name="VEHICLE_TYPE_MASTER_TBL")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "vehicleTypeID")

public class VehicleTypeMaster implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "VEHICLE_TYPE_ID")
	private Long vehicleTypeID;
	
	@Column(name = "VEHICLE_TYPE")
	private String vehicleType;
	
	@Column(name = "IS_REGISTRATION")
	private Boolean isRegistration; 
	
	@Column(name = "IS_POLLUTION")
	private Boolean isPollution;
	
	@Column(name = "IS_INSURANCE")
	private Boolean isInsurance;
	
	@Column(name = "IS_FITNESS")
	private Boolean isFitness;
	
	@Column(name = "IS_PERMIT")
	private Boolean isPermit;
	
	@Column(name = "IS_ROADTAX")
	private Boolean isRoadTax;
	
	@Column(name = "STATUS")
	private Boolean status;

	@Column(name="UNIT_ID")
	private int unitID;

	public Long getVehicleTypeID() {
		return vehicleTypeID;
	}

	public void setVehicleTypeID(Long vehicleTypeID) {
		this.vehicleTypeID = vehicleTypeID;
	}

	public String getVehicleType() {
		return vehicleType;
	}

	public void setVehicleType(String vehicleType) {
		this.vehicleType = vehicleType;
	}

	public Boolean getIsRegistration() {
		return isRegistration;
	}

	public void setIsRegistration(Boolean isRegistration) {
		this.isRegistration = isRegistration;
	}

	public Boolean getIsPollution() {
		return isPollution;
	}

	public void setIsPollution(Boolean isPollution) {
		this.isPollution = isPollution;
	}

	public Boolean getIsInsurance() {
		return isInsurance;
	}

	public void setIsInsurance(Boolean isInsurance) {
		this.isInsurance = isInsurance;
	}

	public Boolean getIsFitness() {
		return isFitness;
	}

	public void setIsFitness(Boolean isFitness) {
		this.isFitness = isFitness;
	}

	public Boolean getIsPermit() {
		return isPermit;
	}

	public void setIsPermit(Boolean isPermit) {
		this.isPermit = isPermit;
	}

	public Boolean getIsRoadTax() {
		return isRoadTax;
	}

	public void setIsRoadTax(Boolean isRoadTax) {
		this.isRoadTax = isRoadTax;
	}

	public Boolean getStatus() {
		return status;
	}

	public void setStatus(Boolean status) {
		this.status = status;
	}

	public int getUnitID() {
		return unitID;
	}

	public void setUnitID(int unitID) {
		this.unitID = unitID;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((isFitness == null) ? 0 : isFitness.hashCode());
		result = prime * result + ((isInsurance == null) ? 0 : isInsurance.hashCode());
		result = prime * result + ((isPermit == null) ? 0 : isPermit.hashCode());
		result = prime * result + ((isPollution == null) ? 0 : isPollution.hashCode());
		result = prime * result + ((isRegistration == null) ? 0 : isRegistration.hashCode());
		result = prime * result + ((isRoadTax == null) ? 0 : isRoadTax.hashCode());
		result = prime * result + ((status == null) ? 0 : status.hashCode());
		result = prime * result + unitID;
		result = prime * result + ((vehicleType == null) ? 0 : vehicleType.hashCode());
		result = prime * result + ((vehicleTypeID == null) ? 0 : vehicleTypeID.hashCode());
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
		VehicleTypeMaster other = (VehicleTypeMaster) obj;
		if (isFitness == null) {
			if (other.isFitness != null)
				return false;
		} else if (!isFitness.equals(other.isFitness))
			return false;
		if (isInsurance == null) {
			if (other.isInsurance != null)
				return false;
		} else if (!isInsurance.equals(other.isInsurance))
			return false;
		if (isPermit == null) {
			if (other.isPermit != null)
				return false;
		} else if (!isPermit.equals(other.isPermit))
			return false;
		if (isPollution == null) {
			if (other.isPollution != null)
				return false;
		} else if (!isPollution.equals(other.isPollution))
			return false;
		if (isRegistration == null) {
			if (other.isRegistration != null)
				return false;
		} else if (!isRegistration.equals(other.isRegistration))
			return false;
		if (isRoadTax == null) {
			if (other.isRoadTax != null)
				return false;
		} else if (!isRoadTax.equals(other.isRoadTax))
			return false;
		if (status == null) {
			if (other.status != null)
				return false;
		} else if (!status.equals(other.status))
			return false;
		if (unitID != other.unitID)
			return false;
		if (vehicleType == null) {
			if (other.vehicleType != null)
				return false;
		} else if (!vehicleType.equals(other.vehicleType))
			return false;
		if (vehicleTypeID == null) {
			if (other.vehicleTypeID != null)
				return false;
		} else if (!vehicleTypeID.equals(other.vehicleTypeID))
			return false;
		return true;
	}

	@Override
	public String toString() {
		return "VehicleTypeMaster [vehicleTypeID=" + vehicleTypeID + ", vehicleType=" + vehicleType
				+ ", isRegistration=" + isRegistration + ", isPollution=" + isPollution + ", isInsurance=" + isInsurance
				+ ", isFitness=" + isFitness + ", isPermit=" + isPermit + ", isRoadTax=" + isRoadTax + ", status="
				+ status + ", unitID=" + unitID + "]";
	}
	
	
}
