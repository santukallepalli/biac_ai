package com.biac.admin.entity;

import java.io.Serializable;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;

@Entity
@Table(name="config_tbl")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "configId")

public class Config implements Serializable{

	private static final long serialVersionUID = 8212343215793652783L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "CONFIG_ID")
	private Long configId;

	@Column(name = "CONFIG_VAL")
	private String configVal;
	
	@Column(name = "CONFIG_VAL2")
	private String configVal2;
	
	@Column(name = "CONFIG_VAL3")
	private String configVal3;
	
	@Column(name = "CONFIG_VALUE_DESC")
	private String configValDesc;
	
	@Column(name = "ACTIVE_STATUS")
	private Boolean status;
	
	@Column(name = "IS_PARENT", length=1)
	private String isParent;

	@Column(name = "IS_PARENT_MODULEID")
	private Long isParentModuleID;
	
	@Column(name = "IS_PARENT_ID")
	private Long isParentID;

	
	public String getIsParent() {
		return isParent;
	}

	public void setIsParent(String isParent) {
		this.isParent = isParent;
	}

	@ManyToOne(cascade = CascadeType.MERGE,fetch = FetchType.LAZY)
	@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
	@JoinColumn(name="CONFIG_TYPE_ID")
	private ConfigType configType;
	
	
	public Config() {
		super();
	}
	
	public Config(Long configId , String configVal, Boolean status, ConfigType configType,String configValDesc) {
		super();
		this.configVal = configVal;
		this.status = status;
		this.configType = configType;
		this.configId = configId;
		this.configValDesc=configValDesc;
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

	public Long getIsParentModuleID() {
		return isParentModuleID;
	}

	public void setIsParentModuleID(Long isParentModuleID) {
		this.isParentModuleID = isParentModuleID;
	}	
	
	public Long getIsParentID() {
		return isParentModuleID;
	}

	public void setIsParentID(Long isParentID) {
		this.isParentID = isParentID;
	}	


	public Long getConfigId() {
		return configId;
	}

	public void setConfigId(Long configId) {
		this.configId = configId;
	}	
	
	public Boolean getStatus() {
		return status;
	}

	public void setStatus(Boolean status) {
		this.status = status;
	}

	public ConfigType getConfigType() {
		return configType;
	}

	public void setConfigType(ConfigType configType) {
		this.configType = configType;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((configId == null) ? 0 : configId.hashCode());
		result = prime * result + ((isParentModuleID  == null) ? 0 : isParentModuleID.hashCode());
		result = prime * result + ((isParentID  == null) ? 0 : isParentID.hashCode());
		result = prime * result + ((configType == null) ? 0 : configType.hashCode());
		result = prime * result + ((configVal == null) ? 0 : configVal.hashCode());
		result = prime * result + ((configVal2 == null) ? 0 : configVal2.hashCode());
		result = prime * result + ((configVal3 == null) ? 0 : configVal3.hashCode());
		result = prime * result + ((configValDesc == null) ? 0 : configValDesc.hashCode());
		result = prime * result + ((status == null) ? 0 : status.hashCode());
		result = prime * result + ((isParent == null) ? 0 : isParent.hashCode());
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
		Config other = (Config) obj;
		if (configId == null) {
			if (other.configId != null)
				return false;
		} else if (!configId.equals(other.configId))
			return false;
		if (isParentModuleID == null) {
			if (other.isParentModuleID != null)
				return false;
		} else if (!isParentModuleID.equals(other.isParentModuleID))
			return false;
		if (isParentID == null) {
			if (other.isParentID != null)
				return false;
		} else if (!isParentID.equals(other.isParentID))
			return false;
		if (configType == null) {
			if (other.configType != null)
				return false;
		} else if (!configType.equals(other.configType))
			return false;
		if (configVal == null) {
			if (other.configVal != null)
				return false;
		} else if (!configVal.equals(other.configVal))
			return false;
		if (configVal2 == null) {
			if (other.configVal2 != null)
				return false;
		} else if (!configVal2.equals(other.configVal2))
			return false;
		if (configVal3 == null) {
			if (other.configVal3 != null)
				return false;
		} else if (!configVal3.equals(other.configVal3))
			return false;
		if (configValDesc == null) {
			if (other.configValDesc != null)
				return false;
		} else if (!configValDesc.equals(other.configValDesc))
			return false;
		if (status == null) {
			if (other.status != null)
				return false;
		} else if (!status.equals(other.status))
			return false;
		if (isParent == null) {
			if (other.isParent != null)
				return false;
		} else if (!isParent.equals(other.isParent))
			return false;
		return true;
	}

	@Override
	public String toString() {
		return "Config [configId=" + configId + ",isParentModuleID=" + isParentModuleID + ",isParentID=" + isParentID + ", configVal=" + configVal + ", configVal2=" + configVal2
				+ ", configVal3=" + configVal3 + ", configValDesc=" + configValDesc + ", status=" + status
				+ ", configType=" + configType + ", isParent=" + isParent + "]";
	}

	

	
}
