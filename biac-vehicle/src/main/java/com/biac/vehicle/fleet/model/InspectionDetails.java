package com.biac.vehicle.fleet.model;

import java.math.BigDecimal;

public class InspectionDetails {

	private int inspectionId;

	private int inspectionMasterId;
	
	private BigDecimal obtained;

	private String remarks;

	private String parameterParentName;
	
	private BigDecimal maxMarks;
	
	private Integer sno;
	
	private Boolean notapplicable;

	public Boolean getNotapplicable() {
		return notapplicable;
	}

	public void setNotapplicable(Boolean notapplicable) {
		this.notapplicable = notapplicable;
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

	public String getRemarks() {
		return remarks;
	}

	public void setRemarks(String remarks) {
		this.remarks = remarks;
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

	public Integer getSno() {
		return sno;
	}

	public void setSno(Integer sno) {
		this.sno = sno;
	}


	
}
