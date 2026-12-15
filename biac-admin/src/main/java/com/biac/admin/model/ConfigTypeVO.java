package com.biac.admin.model;

public class ConfigTypeVO {
	
	private Long configTypeId;
	private String configTypeName;
	private String configTypeDesc;
	private Boolean status;
	
	public ConfigTypeVO(Long configTypeId, String configTypeName, Boolean status) {
		
		this.configTypeId = configTypeId;
		this.configTypeName = configTypeName;
		this.status = status;
	}
	
	public Long getConfigTypeId() {
		return configTypeId;
	}
	public void setConfigTypeId(Long configTypeId) {
		this.configTypeId = configTypeId;
	}
	public String getConfigTypeName() {
		return configTypeName;
	}
	public void setConfigTypeName(String configTypeName) {
		this.configTypeName = configTypeName;
	}
	public String getConfigTypeDesc() {
		return configTypeDesc;
	}
	public void setConfigTypeDesc(String configTypeDesc) {
		this.configTypeDesc = configTypeDesc;
	}
	public Boolean getStatus() {
		return status;
	}
	public void setStatus(Boolean status) {
		this.status = status;
	}
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((configTypeDesc == null) ? 0 : configTypeDesc.hashCode());
		result = prime * result + ((configTypeId == null) ? 0 : configTypeId.hashCode());
		result = prime * result + ((configTypeName == null) ? 0 : configTypeName.hashCode());
		result = prime * result + ((status == null) ? 0 : status.hashCode());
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
		ConfigTypeVO other = (ConfigTypeVO) obj;
		if (configTypeDesc == null) {
			if (other.configTypeDesc != null)
				return false;
		} else if (!configTypeDesc.equals(other.configTypeDesc))
			return false;
		if (configTypeId == null) {
			if (other.configTypeId != null)
				return false;
		} else if (!configTypeId.equals(other.configTypeId))
			return false;
		if (configTypeName == null) {
			if (other.configTypeName != null)
				return false;
		} else if (!configTypeName.equals(other.configTypeName))
			return false;
		if (status == null) {
			if (other.status != null)
				return false;
		} else if (!status.equals(other.status))
			return false;
		return true;
	}
	
	

}
