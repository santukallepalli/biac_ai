package com.biac.admin.entity;


import java.util.Date;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.ColumnResult;
import javax.persistence.ConstructorResult;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;
import javax.persistence.SqlResultSetMapping;
import javax.persistence.SqlResultSetMappings;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import com.biac.admin.model.EmployeeVo;
import com.biac.admin.model.OrgVO;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;


@Entity
@SqlResultSetMappings({
   
	 @SqlResultSetMapping(
	            name = "Unitsmapping",
	            classes = @ConstructorResult(
	                    targetClass = OrgVO.class,
	                    columns = {
	                        @ColumnResult(name = "UnitId",type = Long.class),
	                        @ColumnResult(name = "UnitName",type = String.class),
	                                       
	                       }))    
})


@Table(name="organization_tbl")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})

public class Organization {
	
	private Long orgId;
	
	//@NotNull(message="Organization name is required")
	private String orgName;
	private String orgDisplayName;
	
	//@NotNull(message="Description is required")
	private String orgDescription;
	private Boolean orgStatus;
	
	//@NotNull(message="Organization code is required")
	private String orgCode;
	private String orgLocation;
	private String orgDivision;
	private String orgRemarks;
	private Boolean isParentOrg;
	
	//@NotBlank(message="Parent Organization is required")
	private Long parentOrgId;
	private String orgWebsite;
	private String orgEmail;
	
	//@NotNull(message="Phone number is required")
	private String orgPhoneNo;
	private String orgLogo;
	private String createdBy;
	private String updatedBy;
	private Date createdDate;
	private Date updatedDate;
	
	private Contact contact;
	private Address address;
	
	

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
    @Column(name = "ORGANIZATION_ID")
	public Long getOrgId() {
		return orgId;
	}
	
	public void setOrgId(Long orgId) {
		this.orgId = orgId;
	}
	
	@Column(name = "ORGANIZATION_NAME")
	public String getOrgName() {
		return orgName;
	}
	
	public void setOrgName(String orgName) {
		this.orgName = orgName;
	}
	
	@Column(name = "ORG_DISPLAY_NAME")
	public String getOrgDisplayName() {
		return orgDisplayName;
	}
	
	public void setOrgDisplayName(String orgDisplayName) {
		this.orgDisplayName = orgDisplayName;
	}
	
	@Column(name = "ORG_DESC")
	public String getOrgDescription() {
		return orgDescription;
	}
	
	public void setOrgDescription(String orgDescription) {
		this.orgDescription = orgDescription;
	}
	
	@Column(name = "ORG_STATUS")
	public Boolean getOrgStatus() {
		return orgStatus;
	}
	
	public void setOrgStatus(Boolean orgStatus) {
		this.orgStatus = orgStatus;
	}
	
	@Column(name = "ORG_CODE")
	public String getOrgCode() {
		return orgCode;
	}
	
	public void setOrgCode(String orgCode) {
		this.orgCode = orgCode;
	}
	
	@Column(name = "ORG_LOCATION")
	public String getOrgLocation() {
		return orgLocation;
	}
	
	public void setOrgLocation(String orgLocation) {
		this.orgLocation = orgLocation;
	}
	
	@Column(name = "ORG_DIVISION")
	public String getOrgDivision() {
		return orgDivision;
	}
	
	public void setOrgDivision(String orgDivision) {
		this.orgDivision = orgDivision;
	}
	
	@Column(name = "ORG_REMARKS")
	public String getOrgRemarks() {
		return orgRemarks;
	}
	
	public void setOrgRemarks(String orgRemarks) {
		this.orgRemarks = orgRemarks;
	}
	
	@Column(name = "IS_PARENT_ORG")
	public Boolean getIsParentOrg() {
		return isParentOrg;
	}
	
	public void setIsParentOrg(Boolean isParentOrg) {
		this.isParentOrg = isParentOrg;
	}
	
	@Column(name = "PARENT_ORG_ID")
	public Long getParentOrgId() {
		return parentOrgId;
	}
	
	public void setParentOrgId(Long parentOrgId) {
		this.parentOrgId = parentOrgId;
	}
	
	@Column(name = "ORG_WEBSITE")
	public String getOrgWebsite() {
		return orgWebsite;
	}
	
	public void setOrgWebsite(String orgWebsite) {
		this.orgWebsite = orgWebsite;
	}
	
	@Column(name = "ORG_EMAIL")
	public String getOrgEmail() {
		return orgEmail;
	}
	
	public void setOrgEmail(String orgEmail) {
		this.orgEmail = orgEmail;
	}
	
	@Column(name = "ORG_PHONE_NO")
	public String getOrgPhoneNo() {
		return orgPhoneNo;
	}
	
	public void setOrgPhoneNo(String orgPhoneNo) {
		this.orgPhoneNo = orgPhoneNo;
	}
	
	@Column(name = "ORG_LOGO")
	public String getOrgLogo() {
		return orgLogo;
	}
	
	public void setOrgLogo(String orgLogo) {
		this.orgLogo = orgLogo;
	}
	
	@Column(name = "CREATE_BY")
	public String getCreatedBy() {
		return createdBy;
	}
	
	public void setCreatedBy(String createdBy) {
		this.createdBy = createdBy;
	}
	
	@Column(name = "UPDATED_BY")
	public String getUpdatedBy() {
		return updatedBy;
	}
	
	public void setUpdatedBy(String updatedBy) {
		this.updatedBy = updatedBy;
	}
	
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "CREATE_DATE")
	public Date getCreatedDate() {
		return createdDate;
	}
	
	public void setCreatedDate(Date createdDate) {
		this.createdDate = createdDate;
	}
	
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "UPDATED_DATE")
	public Date getUpdatedDate() {
		return updatedDate;
	}
	
	public void setUpdatedDate(Date updatedDate) {
		this.updatedDate = updatedDate;
	}
	
	@OneToOne(cascade = CascadeType.ALL)
	@JoinColumn(name = "CONTACT_ID")

	public Contact getContact() {
		return contact;
	}
	
	public void setContact(Contact contact) {
		this.contact = contact;
	}
	
	@OneToOne(cascade = CascadeType.ALL)
	@JoinColumn(name = "ADDRESS_ID")

	public Address getAddress() {
		return address;
	}
	
	public void setAddress(Address address) {
		this.address = address;
	}
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result
				+ ((createdBy == null) ? 0 : createdBy.hashCode());
		result = prime * result
				+ ((createdDate == null) ? 0 : createdDate.hashCode());
		result = prime * result
				+ ((isParentOrg == null) ? 0 : isParentOrg.hashCode());
		result = prime * result + ((orgCode == null) ? 0 : orgCode.hashCode());
		result = prime * result
				+ ((orgDescription == null) ? 0 : orgDescription.hashCode());
		result = prime * result
				+ ((orgDisplayName == null) ? 0 : orgDisplayName.hashCode());
		result = prime * result
				+ ((orgDivision == null) ? 0 : orgDivision.hashCode());
		result = prime * result
				+ ((orgEmail == null) ? 0 : orgEmail.hashCode());
		result = prime * result + ((orgId == null) ? 0 : orgId.hashCode());
		result = prime * result
				+ ((orgLocation == null) ? 0 : orgLocation.hashCode());
		result = prime * result + ((orgLogo == null) ? 0 : orgLogo.hashCode());
		result = prime * result + ((orgName == null) ? 0 : orgName.hashCode());
		result = prime * result
				+ ((orgPhoneNo == null) ? 0 : orgPhoneNo.hashCode());
		result = prime * result
				+ ((orgRemarks == null) ? 0 : orgRemarks.hashCode());
		result = prime * result
				+ ((orgStatus == null) ? 0 : orgStatus.hashCode());
		result = prime * result
				+ ((orgWebsite == null) ? 0 : orgWebsite.hashCode());
		result = prime * result
				+ ((parentOrgId == null) ? 0 : parentOrgId.hashCode());
		result = prime * result
				+ ((updatedBy == null) ? 0 : updatedBy.hashCode());
		result = prime * result
				+ ((updatedDate == null) ? 0 : updatedDate.hashCode());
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
		Organization other = (Organization) obj;
		if (createdBy == null) {
			if (other.createdBy != null)
				return false;
		} else if (!createdBy.equals(other.createdBy))
			return false;
		if (createdDate == null) {
			if (other.createdDate != null)
				return false;
		} else if (!createdDate.equals(other.createdDate))
			return false;
		if (isParentOrg == null) {
			if (other.isParentOrg != null)
				return false;
		} else if (!isParentOrg.equals(other.isParentOrg))
			return false;
		if (orgCode == null) {
			if (other.orgCode != null)
				return false;
		} else if (!orgCode.equals(other.orgCode))
			return false;
		if (orgDescription == null) {
			if (other.orgDescription != null)
				return false;
		} else if (!orgDescription.equals(other.orgDescription))
			return false;
		if (orgDisplayName == null) {
			if (other.orgDisplayName != null)
				return false;
		} else if (!orgDisplayName.equals(other.orgDisplayName))
			return false;
		if (orgDivision == null) {
			if (other.orgDivision != null)
				return false;
		} else if (!orgDivision.equals(other.orgDivision))
			return false;
		if (orgEmail == null) {
			if (other.orgEmail != null)
				return false;
		} else if (!orgEmail.equals(other.orgEmail))
			return false;
		if (orgId == null) {
			if (other.orgId != null)
				return false;
		} else if (!orgId.equals(other.orgId))
			return false;
		if (orgLocation == null) {
			if (other.orgLocation != null)
				return false;
		} else if (!orgLocation.equals(other.orgLocation))
			return false;
		if (orgLogo == null) {
			if (other.orgLogo != null)
				return false;
		} else if (!orgLogo.equals(other.orgLogo))
			return false;
		if (orgName == null) {
			if (other.orgName != null)
				return false;
		} else if (!orgName.equals(other.orgName))
			return false;
		if (orgPhoneNo == null) {
			if (other.orgPhoneNo != null)
				return false;
		} else if (!orgPhoneNo.equals(other.orgPhoneNo))
			return false;
		if (orgRemarks == null) {
			if (other.orgRemarks != null)
				return false;
		} else if (!orgRemarks.equals(other.orgRemarks))
			return false;
		if (orgStatus == null) {
			if (other.orgStatus != null)
				return false;
		} else if (!orgStatus.equals(other.orgStatus))
			return false;
		if (orgWebsite == null) {
			if (other.orgWebsite != null)
				return false;
		} else if (!orgWebsite.equals(other.orgWebsite))
			return false;
		
		if (parentOrgId == null) {
			if (other.parentOrgId != null)
				return false;
		} else if (!parentOrgId.equals(other.parentOrgId))
			return false;
		if (updatedBy == null) {
			if (other.updatedBy != null)
				return false;
		} else if (!updatedBy.equals(other.updatedBy))
			return false;
		if (updatedDate == null) {
			if (other.updatedDate != null)
				return false;
		} else if (!updatedDate.equals(other.updatedDate))
			return false;
		return true;
	}
	
	@Override
	public String toString() {
		return "Organization [orgId=" + orgId + ", orgName=" + orgName
				+ ", orgDisplayName=" + orgDisplayName + ", orgDescription="
				+ orgDescription + ", orgStatus=" + orgStatus + ", orgCode="
				+ orgCode + ", orgLocation=" + orgLocation + ", orgDivision="
				+ orgDivision + ", orgRemarks=" + orgRemarks + ", isParentOrg="
				+ isParentOrg + ", parentOrgId=" + parentOrgId
				+ ", orgWebsite=" + orgWebsite + ", orgEmail=" + orgEmail
				+ ", orgPhoneNo=" + orgPhoneNo + ", orgLogo=" + orgLogo
				+ ", createdBy=" + createdBy + ", updatedBy=" + updatedBy
				+ ", createdDate=" + createdDate + ", updatedDate="
				+ updatedDate + ", organizationContact=" + contact
				+ ", organizationAddress=" + address + "]";
	}
	
}
