package com.biac.vehicle.fleet.model;

import java.util.Date;

public class ParameterDetails {

	private int paramaterParentId;

	private String parameterParentName;

	private Boolean isActive;

	private Date createDate;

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

	
}
