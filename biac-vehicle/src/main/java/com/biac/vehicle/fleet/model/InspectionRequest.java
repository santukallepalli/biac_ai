package com.biac.vehicle.fleet.model;

import java.math.BigDecimal;

public class InspectionRequest {
	
	private int inspectionMasterId;
	
	private String parameterParentName;
	
	private BigDecimal maxMarks;
	
	private Integer sno;

	public int getInspectionMasterId() {
		return inspectionMasterId;
	}

	public void setInspectionMasterId(int inspectionMasterId) {
		this.inspectionMasterId = inspectionMasterId;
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
