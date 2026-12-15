package com.biac.vehicle.fleet.model;

public class ParameterValues {

	private String parameterParentName;
	
	private int inspectionParameterId;
	
	private String inspectionParameterName;
	
	private int paramaterParentId;
	
	private String description;
	
	private Boolean isActive;

	public String getParameterParentName() {
		return parameterParentName;
	}

	public void setParameterParentName(String parameterParentName) {
		this.parameterParentName = parameterParentName;
	}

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
	
	
}
