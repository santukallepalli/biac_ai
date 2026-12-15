package com.biac.admin.model;

public class OrgVO {
	
	private Long orgId;
	private String orgName;
	
	
		
	public OrgVO(Long orgId, String orgName) {
		super();
		this.orgId = orgId;
		this.orgName = orgName;
	}
	public Long getOrgId() {
		return orgId;
	}
	public void setOrgId(Long orgId) {
		this.orgId = orgId;
	}
	public String getOrgName() {
		return orgName;
	}
	public void setOrgName(String orgName) {
		this.orgName = orgName;
	}
	
	

}
