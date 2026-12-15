package com.biac.admin.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table
public class AccessPrivilege {

	@Id
    @GeneratedValue
    @Column(name = "ACCESS_PRIVILEGE_ID")
	private Integer accessId;
	@Column
	private Integer moduleId;
	@Column
	private Integer subModuleId;
	@Column
	private Integer activityId;
	@Column
	private Integer roleId;
	@Column
	private Boolean access;
	
	
	public Integer getAccessId() {
		return accessId;
	}
	public void setAccessId(Integer accessId) {
		this.accessId = accessId;
	}
	public Integer getModuleId() {
		return moduleId;
	}
	public void setModuleId(Integer moduleId) {
		this.moduleId = moduleId;
	}
	public Integer getSubModuleId() {
		return subModuleId;
	}
	public void setSubModuleId(Integer subModuleId) {
		this.subModuleId = subModuleId;
	}
	public Integer getActivityId() {
		return activityId;
	}
	public void setActivityId(Integer activityId) {
		this.activityId = activityId;
	}
	public Integer getRoleId() {
		return roleId;
	}
	public void setRoleId(Integer roleId) {
		this.roleId = roleId;
	}
	public Boolean getAccess() {
		return access;
	}
	public void setAccess(Boolean access) {
		this.access = access;
	}
	
	
	
	
	
}
