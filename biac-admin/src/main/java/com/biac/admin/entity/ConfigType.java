package com.biac.admin.entity;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.ColumnResult;
import javax.persistence.ConstructorResult;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.NamedNativeQuery;
import javax.persistence.SqlResultSetMapping;
import javax.persistence.SqlResultSetMappings;
import javax.persistence.Table;

import com.biac.admin.model.ConfigVO;


@NamedNativeQuery(name = "getModules", resultClass = ConfigType.class,query = "SELECT ctt.config_type_id,ctt.config_type_name, ctt.active_status, ctt.config_type_desc ,ctt.isparent_type_id "
		+ "FROM config_tbl c INNER JOIN config_type_tbl ct on c.config_type_id = ct.config_type_id INNER JOIN config_type_tbl ctt on ctt.config_type_name = c.config_val where ct.config_type_name = :configType and ct.active_status = '1' and ctt.active_status= '1'")

@NamedNativeQuery(name = "getSubModules", resultClass = ConfigType.class,query = "SELECT distinct ct.config_type_id,ct.config_type_name, ct.active_status, ct.config_type_desc, ct.isparent_type_id "
		+ "FROM config_tbl c INNER JOIN config_type_tbl ct on c.config_type_id = ct.config_type_id  where ct.config_type_id = :configTypeId and c.active_status = '1' and ct.active_status= '1'")

@NamedNativeQuery(name = "getSubModulesList", resultSetMapping="subModulesMapping", query = "select c.config_id configId,  c.config_val configVal,c.config_val2 configVal2,c.active_status status "
        + " from config_tbl c right join config_type_tbl ct on c.config_type_id=ct.config_type_id where c.is_parent_moduleid = :configTypeId and c.active_status = '1' and ct.config_type_id=c.is_parent_moduleid")


@NamedNativeQuery(name = "getSubSubModulesList", resultSetMapping="subModulesMapping", query = "select  config_id  configId , config_val configVal, config_val2 configVal2,active_status status "
        + "from config_tbl where is_parent_id = :configTypeId")


@NamedNativeQuery(name = "getMobileModules", resultClass = ConfigType.class,query = "SELECT ctt.config_type_id,ctt.config_type_name, ctt.active_status, ctt.config_type_desc ,ctt.isparent_type_id "
		+ "FROM config_tbl c INNER JOIN config_type_tbl ct on c.config_type_id = ct.config_type_id INNER JOIN config_type_tbl ctt on ctt.config_type_name = c.config_val where ct.config_type_name = :configType and ct.active_status = '1' and ctt.active_status= '1' and c.is_Access= 2")

@NamedNativeQuery(name = "getMobileSubModules", resultClass = ConfigType.class,query = "SELECT distinct ct.config_type_id,ct.config_type_name, ct.active_status, ct.config_type_desc, ct.isparent_type_id "
		+ "FROM config_tbl c INNER JOIN config_type_tbl ct on c.config_type_id = ct.config_type_id  where ct.config_type_id = :configTypeId and c.active_status = '1' and ct.active_status= '1' and c.is_Access= 2")

@NamedNativeQuery(name = "getMobileSubModulesList", resultSetMapping="subModulesMapping", query = "select c.config_id configId,  c.config_val configVal,c.config_val2 configVal2,c.active_status status "
        + " from config_tbl c right join config_type_tbl ct on c.config_type_id=ct.config_type_id where c.is_parent_moduleid = :configTypeId and c.active_status = '1'and c.is_Access= 2 and ct.config_type_id=c.is_parent_moduleid")


@NamedNativeQuery(name = "getMobileSubSubModulesList", resultSetMapping="subModulesMapping", query = "select  config_id  configId , config_val configVal, config_val2 configVal2,active_status status "
        + "from config_tbl where is_parent_id = :configTypeId")


@Entity
@SqlResultSetMappings({
    
    @SqlResultSetMapping(
               name = "subModulesMapping",
               classes = @ConstructorResult(
               targetClass = ConfigVO.class,
               columns = {
                           @ColumnResult(name = "configId", type = Long.class),
                           @ColumnResult(name = "configVal", type = String.class),
                           @ColumnResult(name = "configVal2", type = String.class),
                           @ColumnResult(name = "status", type = Boolean.class)
                                         
                          }))
    
    
  
   })



@Table(name = "config_type_tbl")
public class ConfigType implements Serializable {

	private static final long serialVersionUID = -8803630432616467898L;
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "CONFIG_TYPE_ID")
	private Long configTypeId;

	@Column(name = "CONFIG_TYPE_NAME")
	private String configTypeName;
	
	@Column(name = "CONFIG_TYPE_DESC")
	private String configTypeDesc;
	
	@Column(name = "ACTIVE_STATUS")
	private Boolean status;
	
	@Column(name = "ISPARENT_TYPE_ID")
	private Long isparentTypeId;
	
	public Long getConfigTypeId() {
		return configTypeId;
	}

	public void setConfigTypeId(Long configTypeId) {
		this.configTypeId = configTypeId;
	}
 
	public Long getisparentTypeId() {
		return isparentTypeId;
	}
	
	public void setisparentTypeId(Long isparentTypeId) {
		this.isparentTypeId = isparentTypeId;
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
	
	public  ConfigType(Long configTypeId,String configTypeName, Boolean status,Long isparentTypeId) {
		this.configTypeId = configTypeId;
		this.configTypeName = configTypeName;
		this.status = status;
		this.isparentTypeId=isparentTypeId;
		
	}
	
	public ConfigType() {
		// TODO Auto-generated constructor stub
	}


	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result
				+ ((configTypeDesc == null) ? 0 : configTypeDesc.hashCode());
		result = prime * result
				+ ((configTypeId == null) ? 0 : configTypeId.hashCode());
		result = prime * result
				+ ((configTypeName == null) ? 0 : configTypeName.hashCode());
		result = prime * result
				+ ((isparentTypeId == null) ? 0 : isparentTypeId.hashCode());
		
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
		ConfigType other = (ConfigType) obj;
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
		if (isparentTypeId == null) {
			if (other.isparentTypeId != null)
				return false;
		} else if (!isparentTypeId.equals(other.isparentTypeId))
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

	@Override
	public String toString() {
		return "ConfigType [configTypeId=" + configTypeId + ", configTypeName="
				+ configTypeName + ", configTypeDesc=" + configTypeDesc
				+ ", status=" + status +", isparentTypeId=" + isparentTypeId + "]";
	}

	
}
