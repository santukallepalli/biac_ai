package com.biac.vehicle.fleet.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.validation.constraints.Digits;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;

@Entity
@Table(name="VEHICLE_INSPECTION_MASTER_TBL")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "inspectionMasterId")
public class VehicleInspectionMaster implements Serializable{
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "INSPECTION_MASTER_ID")
	private int inspectionMasterId;
	
	@Column(name = "PARAMETER_PARENT_ID")
	private int paramaterParentId;
	
	@Column(name = "PARAMETER_PARENT_NAME")
	private String parameterParentName;

	@Digits(integer=10, fraction=2)
	@Column(name = "MAX_MARKS")
	private BigDecimal maxMarks;
	
	@Column(name = "IS_ACTIVE")
	private Boolean isActive;
	
	@JsonFormat(pattern = "yyyy-MM-dd")
	@Temporal(TemporalType.DATE)
	@Column(name = "EFFECTIVE_DATE")
	private Date effectiveDate;
	
	@JsonFormat(pattern = "yyyy-MM-dd")
	@Temporal(TemporalType.DATE)
	@Column(name = "EFFECTIVE_TO_DATE")
	private Date effectiveToDate;
	
	
	@Column(name="REMARKS")
	private String remarks;
	
	@Column(name="SNO")
	private Integer sno;
	
	@Column(name = "INSPECTION_PARAMETER_ID")
	private int inspectionParameterId;

	public int getInspectionMasterId() {
		return inspectionMasterId;
	}

	public void setInspectionMasterId(int inspectionMasterId) {
		this.inspectionMasterId = inspectionMasterId;
	}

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

	public BigDecimal getMaxMarks() {
		return maxMarks;
	}

	public void setMaxMarks(BigDecimal maxMarks) {
		this.maxMarks = maxMarks;
	}

	public Boolean getIsActive() {
		return isActive;
	}

	public void setIsActive(Boolean isActive) {
		this.isActive = isActive;
	}

	public Date getEffectiveDate() {
		return effectiveDate;
	}

	public void setEffectiveDate(Date effectiveDate) {
		this.effectiveDate = effectiveDate;
	}

	public Date getEffectiveToDate() {
		return effectiveToDate;
	}

	public void setEffectiveToDate(Date effectiveToDate) {
		this.effectiveToDate = effectiveToDate;
	}

	public String getRemarks() {
		return remarks;
	}

	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}

	public Integer getSno() {
		return sno;
	}

	public void setSno(Integer sno) {
		this.sno = sno;
	}

	public int getInspectionParameterId() {
		return inspectionParameterId;
	}

	public void setInspectionParameterId(int inspectionParameterId) {
		this.inspectionParameterId = inspectionParameterId;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((effectiveDate == null) ? 0 : effectiveDate.hashCode());
		result = prime * result + ((effectiveToDate == null) ? 0 : effectiveToDate.hashCode());
		result = prime * result + inspectionMasterId;
		result = prime * result + inspectionParameterId;
		result = prime * result + ((isActive == null) ? 0 : isActive.hashCode());
		result = prime * result + ((maxMarks == null) ? 0 : maxMarks.hashCode());
		result = prime * result + paramaterParentId;
		result = prime * result + ((parameterParentName == null) ? 0 : parameterParentName.hashCode());
		result = prime * result + ((remarks == null) ? 0 : remarks.hashCode());
		result = prime * result + ((sno == null) ? 0 : sno.hashCode());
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
		VehicleInspectionMaster other = (VehicleInspectionMaster) obj;
		if (effectiveDate == null) {
			if (other.effectiveDate != null)
				return false;
		} else if (!effectiveDate.equals(other.effectiveDate))
			return false;
		if (effectiveToDate == null) {
			if (other.effectiveToDate != null)
				return false;
		} else if (!effectiveToDate.equals(other.effectiveToDate))
			return false;
		if (inspectionMasterId != other.inspectionMasterId)
			return false;
		if (inspectionParameterId != other.inspectionParameterId)
			return false;
		if (isActive == null) {
			if (other.isActive != null)
				return false;
		} else if (!isActive.equals(other.isActive))
			return false;
		if (maxMarks == null) {
			if (other.maxMarks != null)
				return false;
		} else if (!maxMarks.equals(other.maxMarks))
			return false;
		if (paramaterParentId != other.paramaterParentId)
			return false;
		if (parameterParentName == null) {
			if (other.parameterParentName != null)
				return false;
		} else if (!parameterParentName.equals(other.parameterParentName))
			return false;
		if (remarks == null) {
			if (other.remarks != null)
				return false;
		} else if (!remarks.equals(other.remarks))
			return false;
		if (sno == null) {
			if (other.sno != null)
				return false;
		} else if (!sno.equals(other.sno))
			return false;
		return true;
	}

	@Override
	public String toString() {
		return "VehicleInspectionMaster [inspectionMasterId=" + inspectionMasterId + ", paramaterParentId="
				+ paramaterParentId + ", parameterParentName=" + parameterParentName + ", maxMarks=" + maxMarks
				+ ", isActive=" + isActive + ", effectiveDate=" + effectiveDate + ", effectiveToDate=" + effectiveToDate
				+ ", remarks=" + remarks + ", sno=" + sno + ", inspectionParameterId=" + inspectionParameterId + "]";
	}

	
	
	
	
	
		

	
	
}
