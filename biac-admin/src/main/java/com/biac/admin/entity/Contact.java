package com.biac.admin.entity;


import java.util.HashSet;
import java.util.Set;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Entity
@Table(name="contact_tbl")
public class Contact {
	
	private Long contactId;
	
	//@NotNull(message="Contact person name is required")
	private String contactPersonName;
	
	//@NotNull(message="department is required")
	private Integer department;
	private Integer designation;
	
	//@NotNull(message="Email is required")
	private String email;
	private String work;
	
	//@NotNull(message="Mobile is required")
	private String mobile;
	private String fax;
	private Boolean isPrimaryContact;
	private String createdBy;
	private String updatedBy;
	private String createdDate;
	private String updatedDate;

	//@NotNull(message="Office number is required")
	private String officeNumber;
	
	@Id
    @GeneratedValue
    @Column(name = "CONTACT_ID")
	public Long getContactId() {
		return contactId;
	}
	
	public void setContactId(Long contactId) {
		this.contactId = contactId;
	}
	
	@Column(name = "CONTACT_PERSON_NAME")
	public String getContactPersonName() {
		return contactPersonName;
	}
	
	public void setContactPersonName(String contactPersonName) {
		this.contactPersonName = contactPersonName;
	}
	
	@Column(name = "DEPARTMENT")
	public Integer getDepartment() {
		return department;
	}
	
	public void setDepartment(Integer department) {
		this.department = department;
	}
	
	@Column(name = "DESIGNATION")
	public Integer getDesignation() {
		return designation;
	}
	
	public void setDesignation(Integer designation) {
		this.designation = designation;
	}
	
	@Column(name = "EMAILID")
	public String getEmail() {
		return email;
	}
	
	public void setEmail(String email) {
		this.email = email;
	}
	
	@Column(name = "WORK")
	public String getWork() {
		return work;
	}
	
	public void setWork(String work) {
		this.work = work;
	}
	
	@Column(name = "MOBILE")
	public String getMobile() {
		return mobile;
	}
	
	public void setMobile(String mobile) {
		this.mobile = mobile;
	}
	
	@Column(name = "FAX")
	public String getFax() {
		return fax;
	}
	
	public void setFax(String fax) {
		this.fax = fax;
	}
	
	@Column(name = "IS_PRIMARY_CONTACT")
	public Boolean getIsPrimaryContact() {
		return isPrimaryContact;
	}
	
	public void setIsPrimaryContact(Boolean isPrimaryContact) {
		this.isPrimaryContact = isPrimaryContact;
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
	
	@Column(name = "CREATE_DATE")
	public String getCreatedDate() {
		return createdDate;
	}
	
	public void setCreatedDate(String createdDate) {
		this.createdDate = createdDate;
	}
	
	@Column(name = "UPDATED_DATE")
	public String getUpdatedDate() {
		return updatedDate;
	}
	
	public void setUpdatedDate(String updatedDate) {
		this.updatedDate = updatedDate;
	}
	
	
	@Column(name="OFFICE_NUMBER")
	public String getOfficeNumber() {
		return officeNumber;
	}

	public void setOfficeNumber(String officeNumber) {
		this.officeNumber = officeNumber;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result
				+ ((contactId == null) ? 0 : contactId.hashCode());
		result = prime
				* result
				+ ((contactPersonName == null) ? 0 : contactPersonName
						.hashCode());
		result = prime * result
				+ ((createdBy == null) ? 0 : createdBy.hashCode());
		result = prime * result
				+ ((createdDate == null) ? 0 : createdDate.hashCode());
		result = prime * result
				+ ((department == null) ? 0 : department.hashCode());
		result = prime * result
				+ ((designation == null) ? 0 : designation.hashCode());
		result = prime * result + ((email == null) ? 0 : email.hashCode());
		result = prime * result + ((fax == null) ? 0 : fax.hashCode());
		result = prime
				* result
				+ ((isPrimaryContact == null) ? 0 : isPrimaryContact.hashCode());
		result = prime * result + ((mobile == null) ? 0 : mobile.hashCode());
		result = prime * result + ((officeNumber == null) ? 0 : officeNumber.hashCode());
		
		result = prime * result
				+ ((updatedBy == null) ? 0 : updatedBy.hashCode());
		result = prime * result
				+ ((updatedDate == null) ? 0 : updatedDate.hashCode());
		result = prime * result + ((work == null) ? 0 : work.hashCode());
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
		Contact other = (Contact) obj;
		if (contactId == null) {
			if (other.contactId != null)
				return false;
		} else if (!contactId.equals(other.contactId))
			return false;
		if (contactPersonName == null) {
			if (other.contactPersonName != null)
				return false;
		} else if (!contactPersonName.equals(other.contactPersonName))
			return false;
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
		if (department == null) {
			if (other.department != null)
				return false;
		} else if (!department.equals(other.department))
			return false;
		if (designation == null) {
			if (other.designation != null)
				return false;
		} else if (!designation.equals(other.designation))
			return false;
		if (email == null) {
			if (other.email != null)
				return false;
		} else if (!email.equals(other.email))
			return false;
		if (fax == null) {
			if (other.fax != null)
				return false;
		} else if (!fax.equals(other.fax))
			return false;
		if (isPrimaryContact == null) {
			if (other.isPrimaryContact != null)
				return false;
		} else if (!isPrimaryContact.equals(other.isPrimaryContact))
			return false;
		if (mobile == null) {
			if (other.mobile != null)
				return false;
		} else if (!mobile.equals(other.mobile))
			return false;
		
		
		if (officeNumber == null) {
			if (other.officeNumber != null)
				return false;
		} else if (!officeNumber.equals(other.officeNumber))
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
		if (work == null) {
			if (other.work != null)
				return false;
		} else if (!work.equals(other.work))
			return false;
		return true;
	}

	@Override
	public String toString() {
		return "Contact [contactId=" + contactId + ", contactPersonName="
				+ contactPersonName + ", department=" + department
				+ ", designation=" + designation + ", email=" + email
				+ ", work=" + work + ", mobile=" + mobile + ", officeNumber=" + officeNumber + ", fax=" + fax
				+ ", isPrimaryContact=" + isPrimaryContact + ", createdBy="
				+ createdBy + ", updatedBy=" + updatedBy + ", createdDate="
				+ createdDate + ", updatedDate=" + updatedDate
				+  "]";
	}
	
}
