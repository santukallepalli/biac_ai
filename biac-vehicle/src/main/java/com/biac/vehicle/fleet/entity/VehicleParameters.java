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
@Table(name="VEHICLE_PARAMETERS_TBL")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "paramaterParentId")
public class VehicleParameters implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "PARAMETER_PARENT_ID")
	private int paramaterParentId;
	
	@Column(name = "PARAMETER_PARENT_NAME")
	private String parameterParentName;

	@Column(name = "IS_ACTIVE")
	private Boolean isActive;
	
	@JsonFormat(pattern = "yyyy-MM-dd")
	@Temporal(TemporalType.DATE)
	@Column(name = "CREATE_DATE")
	private Date createDate;

	@Column(name = "DESCRIPTION")
	private String description;

	public int getParamaterParentId() {
		return paramaterParentId;
	}

	public void setParamaterParentId(int paramaterParentId) {
		this.paramaterParentId = paramaterParentId;
	}

	public String getParameterParentName() {
		return parameterParentName;
	}

	public void setParameterParentName(String parameterParentName) {
		this.parameterParentName = parameterParentName;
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

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((createDate == null) ? 0 : createDate.hashCode());
		result = prime * result + ((description == null) ? 0 : description.hashCode());
		result = prime * result + ((isActive == null) ? 0 : isActive.hashCode());
		result = prime * result + paramaterParentId;
		result = prime * result + ((parameterParentName == null) ? 0 : parameterParentName.hashCode());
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
		VehicleParameters other = (VehicleParameters) obj;
		if (createDate == null) {
			if (other.createDate != null)
				return false;
		} else if (!createDate.equals(other.createDate))
			return false;
		if (description == null) {
			if (other.description != null)
				return false;
		} else if (!description.equals(other.description))
			return false;
		if (isActive == null) {
			if (other.isActive != null)
				return false;
		} else if (!isActive.equals(other.isActive))
			return false;
		if (paramaterParentId != other.paramaterParentId)
			return false;
		if (parameterParentName == null) {
			if (other.parameterParentName != null)
				return false;
		} else if (!parameterParentName.equals(other.parameterParentName))
			return false;
		return true;
	}

	@Override
	public String toString() {
		return "VehicleParameters [paramaterParentId=" + paramaterParentId + ", parameterParentName="
				+ parameterParentName + ", isActive=" + isActive + ", createDate=" + createDate + ", description="
				+ description + "]";
	}
	
	
		
	
	
}