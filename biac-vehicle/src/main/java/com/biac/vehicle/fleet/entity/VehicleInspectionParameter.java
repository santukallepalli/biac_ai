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
@Table(name="VEHICLE_INSPECTION_PARAMETER_TBL")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "inspectionParameterId")
public class VehicleInspectionParameter implements Serializable {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "INSPECTION_PARAMETER_ID")
	private int inspectionParameterId;
	
	@Column(name="INSPECTION_PARAMETER_NAME")
	private String inspectionParameterName;
	
	@Column(name = "PARAMETER_PARENT_ID")
	private int paramaterParentId;
	
	@Column(name = "DESCRIPTION")
	private String description;
	
	@Column(name = "IS_ACTIVE")
	private Boolean isActive;
	
	@Column(name = "IS_MANDATORY")
	private Boolean isMandatory;

	public int getInspectionParameterId() {
		return inspectionParameterId;
	}

	public void setInspectionParameterId(int inspectionParameterId) {
		this.inspectionParameterId = inspectionParameterId;
	}

	public String getInspectionParameterName() {
		return inspectionParameterName;
	}

	public void setInspectionParameterName(String inspectionParameterName) {
		this.inspectionParameterName = inspectionParameterName;
	}

	public int getParamaterParentId() {
		return paramaterParentId;
	}

	public void setParamaterParentId(int paramaterParentId) {
		this.paramaterParentId = paramaterParentId;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public Boolean getIsActive() {
		return isActive;
	}

	public void setIsActive(Boolean isActive) {
		this.isActive = isActive;
	}

	public Boolean getIsMandatory() {
		return isMandatory;
	}

	public void setIsMandatory(Boolean isMandatory) {
		this.isMandatory = isMandatory;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((description == null) ? 0 : description.hashCode());
		result = prime * result + inspectionParameterId;
		result = prime * result + ((inspectionParameterName == null) ? 0 : inspectionParameterName.hashCode());
		result = prime * result + ((isActive == null) ? 0 : isActive.hashCode());
		result = prime * result + ((isMandatory == null) ? 0 : isMandatory.hashCode());
		result = prime * result + paramaterParentId;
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
		VehicleInspectionParameter other = (VehicleInspectionParameter) obj;
		if (description == null) {
			if (other.description != null)
				return false;
		} else if (!description.equals(other.description))
			return false;
		if (inspectionParameterId != other.inspectionParameterId)
			return false;
		if (inspectionParameterName == null) {
			if (other.inspectionParameterName != null)
				return false;
		} else if (!inspectionParameterName.equals(other.inspectionParameterName))
			return false;
		if (isActive == null) {
			if (other.isActive != null)
				return false;
		} else if (!isActive.equals(other.isActive))
			return false;
		if (isMandatory == null) {
			if (other.isMandatory != null)
				return false;
		} else if (!isMandatory.equals(other.isMandatory))
			return false;
		if (paramaterParentId != other.paramaterParentId)
			return false;
		return true;
	}

	@Override
	public String toString() {
		return "VehicleInspectionParameter [inspectionParameterId=" + inspectionParameterId
				+ ", inspectionParameterName=" + inspectionParameterName + ", paramaterParentId=" + paramaterParentId
				+ ", description=" + description + ", isActive=" + isActive + ", isMandatory=" + isMandatory + "]";
	}
	
//	@Column(name = "PARAMETER_PARENT_NAME")
//	private String parameterParentName;
	

	
	

}
