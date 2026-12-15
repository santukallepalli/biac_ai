package com.biac.admin.model;

public class ConfigVO {
	
	private Long configId;
	private String configVal;
	private String configVal2;
	private String configVal3;
	private String configValDesc; 
	private Boolean status;
	private ConfigTypeVO configType;
	
	
	public ConfigVO(Long configId, String configVal, String configVal2, Boolean status) {
        super();
        this.configId = configId;
        this.configVal = configVal;
        this.configVal2 = configVal2;
        this.status = status;
       
    }

	
	public ConfigVO(Long configId, String configVal, Boolean status) {
		super();
		this.configId = configId;
		this.configVal = configVal;
		this.status = status;
	}
	public Long getConfigId() {
		return configId;
	}
	public void setConfigId(Long configId) {
		this.configId = configId;
	}
	
	
	public String getConfigVal() {
		return configVal;
	}
	public void setConfigVal(String configVal) {
		this.configVal = configVal;
	}
	public String getConfigVal2() {
		return configVal2;
	}
	public void setConfigVal2(String configVal2) {
		this.configVal2 = configVal2;
	}
	public String getConfigVal3() {
		return configVal3;
	}
	public void setConfigVal3(String configVal3) {
		this.configVal3 = configVal3;
	}
	public String getConfigValDesc() {
		return configValDesc;
	}
	public void setConfigValDesc(String configValDesc) {
		this.configValDesc = configValDesc;
	}
	public Boolean getStatus() {
		return status;
	}
	public void setStatus(Boolean status) {
		this.status = status;
	}
	public ConfigTypeVO getConfigType() {
		return configType;
	}
	public void setConfigType(ConfigTypeVO configType) {
		this.configType = configType;
	}

}
