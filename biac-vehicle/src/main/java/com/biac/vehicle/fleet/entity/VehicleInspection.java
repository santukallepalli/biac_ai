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
@Table(name="VEHICLE_INSPECTION_TBL")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "inspectionId")
public class VehicleInspection implements Serializable{
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "INSPECTION_ID")
	private int inspectionId;
	
	@Column(name = "INSPECTION_MASTER_ID")
	private int inspectionMasterId;

	@Digits(integer=10, fraction=2)
	@Column(name = "OBTAINED")
	private BigDecimal obtained;
	
	@JsonFormat(pattern = "yyyy-MM-dd")
	@Temporal(TemporalType.DATE)
	@Column(name = "EFFECTIVE_DATE")
	private Date effectiveDate;
	
	@Column(name = "IS_ACTIVE")
	private Boolean isActive;
	
	@Column(name = "VEHICLEREG_ID")
	private int vehicleRegId;
	
	@Column(name = "ROOT_ID")
	private int rootId;
	
	@Column(name="REMARKS")
	private String remarks;

	@Column(name="YEAR")
	private String year;
	
	public String getYear() {
		return year;
	}

	public void setYear(String year) {
		this.year = year;
	}

	public String getPeriod() {
		return period;
	}

	public void setPeriod(String period) {
		this.period = period;
	}

	public Boolean getNotapplicable() {
		return notapplicable;
	}

	public void setNotapplicable(Boolean notapplicable) {
		this.notapplicable = notapplicable;
	}

	public static long getSerialversionuid() {
		return serialVersionUID;
	}

	@Column(name="PERIOD")
	private String period;
	
	@Column(name="NOT_APPLICABLE")
	private Boolean notapplicable;
	
	
	public String getRemarks() {
		return remarks;
	}

	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}

	public int getInspectionId() {
		return inspectionId;
	}

	public void setInspectionId(int inspectionId) {
		this.inspectionId = inspectionId;
	}

	public int getInspectionMasterId() {
		return inspectionMasterId;
	}

	public void setInspectionMasterId(int inspectionMasterId) {
		this.inspectionMasterId = inspectionMasterId;
	}

	public BigDecimal getObtained() {
		return obtained;
	}

	public void setObtained(BigDecimal obtained) {
		this.obtained = obtained;
	}

	public Date getEffectiveDate() {
		return effectiveDate;
	}

	public void setEffectiveDate(Date effectiveDate) {
		this.effectiveDate = effectiveDate;
	}

	public Boolean getIsActive() {
		return isActive;
	}

	public void setIsActive(Boolean isActive) {
		this.isActive = isActive;
	}

	public int getVehicleRegId() {
		return vehicleRegId;
	}

	public void setVehicleRegId(int vehicleRegId) {
		this.vehicleRegId = vehicleRegId;
	}

	public int getRootId() {
		return rootId;
	}

	public void setRootId(int rootId) {
		this.rootId = rootId;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((effectiveDate == null) ? 0 : effectiveDate.hashCode());
		result = prime * result + inspectionId;
		result = prime * result + inspectionMasterId;
		result = prime * result + ((isActive == null) ? 0 : isActive.hashCode());
		result = prime * result + ((obtained == null) ? 0 : obtained.hashCode());
		result = prime * result + ((remarks == null) ? 0 : remarks.hashCode());
		result = prime * result + rootId;
		result = prime * result + vehicleRegId;
		result = prime * result + ((year == null) ? 0 : year.hashCode());
		result = prime * result + ((period == null) ? 0 : period.hashCode());
		result = prime * result + ((notapplicable == null) ? 0 : notapplicable.hashCode());
		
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
		VehicleInspection other = (VehicleInspection) obj;
		if (effectiveDate == null) {
			if (other.effectiveDate != null)
				return false;
		} else if (!effectiveDate.equals(other.effectiveDate))
			return false;
		if (inspectionId != other.inspectionId)
			return false;
		if (inspectionMasterId != other.inspectionMasterId)
			return false;
		if (isActive == null) {
			if (other.isActive != null)
				return false;
		} else if (!isActive.equals(other.isActive))
			return false;
		if (obtained == null) {
			if (other.obtained != null)
				return false;
		} else if (!obtained.equals(other.obtained))
			return false;
		if (remarks == null) {
			if (other.remarks != null)
				return false;
		} else if (!remarks.equals(other.remarks))
			return false;
		if (rootId != other.rootId)
			return false;
		if (vehicleRegId != other.vehicleRegId)
			return false;
		if (year != other.year)
			return false;
		if (period != other.period)
			return false;
		if (notapplicable != other.notapplicable)
			return false;
		return true;
	}

	@Override
	public String toString() {
		return "VehicleInspection [inspectionId=" + inspectionId + ", inspectionMasterId=" + inspectionMasterId
				+ ", obtained=" + obtained + ", effectiveDate=" + effectiveDate + ", isActive=" + isActive
				+ ", vehicleRegId=" + vehicleRegId + ", rootId=" + rootId + ", remarks=" + remarks + ",year=" + year + ",period=" + period + ",notapplicable=" + notapplicable + "]";
	}

		
	
	
		
	

	
}
