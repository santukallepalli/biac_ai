package com.biac.vehicle.fleet.model;

import java.math.BigDecimal;
import java.util.Date;

public class ParameterRequest {
	
	private int inspectionMasterId;
	
	private int inspectionParameterId;
	
	private Date effectiveDate;
	
	private Date effectiveToDate;
	
	private Boolean isActive;
	
	private int paramaterParentId;
	
	private String remarks;
	
	private String inspectionParameterName;
	
	private BigDecimal maxMarks;

	public int getInspectionMasterId() {
		return inspectionMasterId;
	}

	public void setInspectionMasterId(int inspectionMasterId) {
		this.inspectionMasterId = inspectionMasterId;
	}

	public int getInspectionParameterId() {
		return inspectionParameterId;
	}

	public void setInspectionParameterId(int inspectionParameterId) {
		this.inspectionParameterId = inspectionParameterId;
	}

	public Date getEffectiveDate() {
		return effectiveDate;
	}
	public Date getEffectiveToDate() {
		return effectiveToDate;
	}

	public void setmaxMarks(BigDecimal maxMarks) {
		this.maxMarks = maxMarks;
	}

	public BigDecimal getmaxMarks() {
		return maxMarks;
	}
	public void setEffectiveDate(Date effectiveDate) {
		this.effectiveDate = effectiveDate;
	}
	public void setEffectiveToDate(Date effectiveToDate) {
		this.effectiveToDate = effectiveToDate;
	}

	public Boolean getIsActive() {
		return isActive;
	}

	public void setIsActive(Boolean isActive) {
		this.isActive = isActive;
	}

	public int getParamaterParentId() {
		return paramaterParentId;
	}

	public void setParamaterParentId(int paramaterParentId) {
		this.paramaterParentId = paramaterParentId;
	}

	public String getRemarks() {
		return remarks;
	}

	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}

	public String getInspectionParameterName() {
		return inspectionParameterName;
	}

	public void setInspectionParameterName(String inspectionParameterName) {
		this.inspectionParameterName = inspectionParameterName;
	}
	
	

}
