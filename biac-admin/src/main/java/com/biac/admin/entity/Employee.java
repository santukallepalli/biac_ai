package com.biac.admin.entity;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.ColumnResult;
import javax.persistence.ConstructorResult;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.SqlResultSetMapping;
import javax.persistence.SqlResultSetMappings;
import javax.persistence.Table;
import javax.persistence.Transient;

import com.biac.admin.model.EmployeeVo;

import com.biac.admin.model.EVO;



@Entity
@SqlResultSetMappings({
	   
	 @SqlResultSetMapping(
	            name = "Employeemapping",
	            classes = @ConstructorResult(
	                    targetClass = EVO.class,
	                    columns = {	                       
	                        @ColumnResult(name = "EmpId",type = Long.class),
	                        @ColumnResult(name = "EmpName",type = String.class)
	                      
	                       })),
	 
	 @SqlResultSetMapping(
	            name = "Employeemappingunit",
	            classes = @ConstructorResult(
	                    targetClass = EVO.class,
	                    columns = {	                       
	                        @ColumnResult(name = "EmpId",type = Long.class),
	                        @ColumnResult(name = "EmpName",type = String.class),
	                        @ColumnResult(name = "unitId",type = Long.class)
	                       })),
	 @SqlResultSetMapping(
	            name = "VisitorDetailsmapping",
	            classes = @ConstructorResult(
	                    targetClass = VisitorDetailsNewApi.class,
	                    columns = {
	                        @ColumnResult(name = "status",type = String.class),
	                        @ColumnResult(name = "visitorFullName",type = String.class),
	                        @ColumnResult(name = "phoneNo",type = String.class),
	                        @ColumnResult(name = "whomToMeet",type = Integer.class),
	                        @ColumnResult(name = "visitingCompanyId",type = Integer.class),
	                        @ColumnResult(name = "visitorId",type = Long.class),
	                        @ColumnResult(name = "UnitName",type = String.class),
	                        @ColumnResult(name = "EmpName",type = String.class),
	                        @ColumnResult(name = "vehicleNo",type = String.class),
	                        @ColumnResult(name = "visitingPurpose",type = String.class),
	                        @ColumnResult(name = "startTimeOfDay",type = String.class),
	                        @ColumnResult(name = "endTimeOfDay",type = String.class),
	                        @ColumnResult(name = "profilePicture",type = String.class),
	                        @ColumnResult(name = "startDate",type = Date.class),
	                        @ColumnResult(name = "email",type = String.class),
	                        @ColumnResult(name = "visitorAddress",type = String.class),
	                        @ColumnResult(name = "visitingScheduleId",type = Integer.class),
	                        @ColumnResult(name = "approveStatus",type = String.class),
	                        @ColumnResult(name = "visitorCompanyName",type = String.class),
	                        @ColumnResult(name = "idProofNumber",type = String.class),
	                        @ColumnResult(name = "PassCode",type = String.class),
	                        @ColumnResult(name = "CheckIN",type = String.class),
	                        @ColumnResult(name = "CheckOUT",type = String.class),
	                        @ColumnResult(name = "nightPermission",type = String.class),
	                        @ColumnResult(name = "Multientry",type = String.class),
	                        @ColumnResult(name = "ContainerNumber",type = String.class)
	                    
	                    }))
   
})



//@SqlResultSetMappings({
//   
//	 @SqlResultSetMapping(
//	            name = "EmployeeDetailsmapping",
//	            classes = @ConstructorResult(
//	                    targetClass = EmployeeVo.class,
//	                    columns = {
//	                        @ColumnResult(name = "dob",type = Date.class),
//	                        @ColumnResult(name = "email",type = String.class),
//	                        @ColumnResult(name = "employeeCode",type = String.class),
//	                        @ColumnResult(name = "employeeId",type = Long.class),
//	                        @ColumnResult(name = "empName",type = String.class),
//	                        @ColumnResult(name = "gender",type = String.class),
//	                        @ColumnResult(name = "mobile",type = String.class),
//	                        @ColumnResult(name = "addressLine1",type = String.class),
//	                        @ColumnResult(name = "addressLine2",type = String.class),
//	                        @ColumnResult(name = "city",type = String.class),
//	                        @ColumnResult(name = "state",type = String.class),
//	                        @ColumnResult(name = "country",type = String.class),
//	                        @ColumnResult(name = "zipCode",type = String.class),
//	                        @ColumnResult(name = "orgName",type = String.class),
//	                        @ColumnResult(name = "Department",type = String.class),
//	                        @ColumnResult(name = "Designation",type = String.class),
//	                        @ColumnResult(name = "roleName",type = String.class)                  
//	                       }))
//    
//})

@Table(name="employee_tbl")
public class Employee {
	
	private Long employeeId;
	private String employeeCode;
	private String firstName;
	private String middleName;
	private String lastName;
	private String gender;
	private Date dob;
	private Integer departmentId;
	private Integer designationId;
	private String isInternal;
	private String mobile;
	private String email;
	private Integer companyId;
	private Integer unitId;
	private String isActive;
	private String createdBy;
	private String updatedBy;
	private Date createdDate;
	private Date updatedDate;
	private String password;
	private String aadharNumber;
	
		
	@Column(name = "role_id")
	private Integer roleId;
	
	@Column(name="USER_NAME")
	private String userName;
	
	
	
	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	public Integer getRoleId() {
		return roleId;
	}

	public void setRoleId(Integer roleId) {
		this.roleId = roleId;
	}

	private List<Address> addresses = new ArrayList<>();
	
	@Id
    @GeneratedValue
    @Column(name = "employee_id")
	public Long getEmployeeId() {
		return employeeId;
	}
	
	public void setEmployeeId(Long employeeId) {
		this.employeeId = employeeId;
	}
	
	@Column(name = "employee_code")
	public String getEmployeeCode() {
		return employeeCode;
	}
	
	public void setEmployeeCode(String employeeCode) {
		this.employeeCode = employeeCode;
	}
	
	@Column(name = "FIRST_NAME")
	public String getFirstName() {
		return firstName;
	}
	
	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}
	
	@Column(name = "MIDDLE_NAME")
	public String getMiddleName() {
		return middleName;
	}
	
	public void setMiddleName(String middleName) {
		this.middleName = middleName;
	}
	
	@Column(name = "LAST_NAME")
	public String getLastName() {
		return lastName;
	}
	
	public void setLastName(String lastName) {
		this.lastName = lastName;
	}
	
	@Column(name = "GENDER")
	public String getGender() {
		return gender;
	}
	
	public void setGender(String gender) {
		this.gender = gender;
	}
	
	@Column(name = "DOB")
	public Date getDob() {
		return dob;
	}
	
	public void setDob(Date dob) {
		this.dob = dob;
	}
	
	@Column(name = "DEPARTMENT_ID")
	public Integer getDepartmentId() {
		return departmentId;
	}
	
	public void setDepartmentId(Integer departmentId) {
		this.departmentId = departmentId;
	}
	
	@Column(name = "DESIGNATION_ID")
	public Integer getDesignationId() {
		return designationId;
	}
	
	public void setDesignationId(Integer designationId) {
		this.designationId = designationId;
	}
	
	@Column(name = "IS_INTERNAL")
	public String getIsInternal() {
		return isInternal;
	}
	
	public void setIsInternal(String isInternal) {
		this.isInternal = isInternal;
	}
	
	@Column(name = "COMPANY_ID")
	public Integer getCompanyId() {
		return companyId;
	}
	
	public void setCompanyId(Integer companyId) {
		this.companyId = companyId;
	}
	
	@Column(name = "ACTIVE_STATUS")
	public String getIsActive() {
		return isActive;
	}

	public void setIsActive(String isActive) {
		this.isActive = isActive;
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
	public Date getCreatedDate() {
		return createdDate;
	}
	
	public void setCreatedDate(Date createdDate) {
		this.createdDate = createdDate;
	}
	
	@Column(name = "UPDATED_DATE")
	public Date getUpdatedDate() {
		return updatedDate;
	}
	
	public void setUpdatedDate(Date updatedDate) {
		this.updatedDate = updatedDate;
	}

	@OneToMany(cascade = CascadeType.ALL,fetch = FetchType.LAZY)
	public List<Address> getAddresses() {
		return addresses;
	}

	public void setAddresses(List<Address> addresses) {
		this.addresses = addresses;
	}
	
	public String getMobile() {
		return mobile;
	}

	public void setMobile(String mobile) {
		this.mobile = mobile;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}


	public Integer getUnitId() {
		return unitId;
	}

	public void setUnitId(Integer unitId) {
		this.unitId = unitId;
	}
	
	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}
	
	@Column(name = "AADHAR_NUMBER")
	public String getAadharNumber() {
		return aadharNumber;
	}
	
	public void setAadharNumber(String aadharNumber) {
		this.aadharNumber = aadharNumber;
	}


	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((addresses == null) ? 0 : addresses.hashCode());
		result = prime * result + ((companyId == null) ? 0 : companyId.hashCode());
		result = prime * result + ((createdBy == null) ? 0 : createdBy.hashCode());
		result = prime * result + ((createdDate == null) ? 0 : createdDate.hashCode());
		result = prime * result + ((departmentId == null) ? 0 : departmentId.hashCode());
		result = prime * result + ((designationId == null) ? 0 : designationId.hashCode());
		result = prime * result + ((dob == null) ? 0 : dob.hashCode());
		result = prime * result + ((email == null) ? 0 : email.hashCode());
		result = prime * result + ((employeeCode == null) ? 0 : employeeCode.hashCode());
		result = prime * result + ((employeeId == null) ? 0 : employeeId.hashCode());
		result = prime * result + ((firstName == null) ? 0 : firstName.hashCode());
		result = prime * result + ((gender == null) ? 0 : gender.hashCode());
		result = prime * result + ((isActive == null) ? 0 : isActive.hashCode());
		result = prime * result + ((isInternal == null) ? 0 : isInternal.hashCode());
		result = prime * result + ((lastName == null) ? 0 : lastName.hashCode());
		result = prime * result + ((middleName == null) ? 0 : middleName.hashCode());
		result = prime * result + ((mobile == null) ? 0 : mobile.hashCode());
		result = prime * result + ((password == null) ? 0 : password.hashCode());
		result = prime * result + ((unitId == null) ? 0 : unitId.hashCode());
		result = prime * result + ((updatedBy == null) ? 0 : updatedBy.hashCode());
		result = prime * result + ((updatedDate == null) ? 0 : updatedDate.hashCode());
		result = prime * result + ((roleId == null) ? 0 : roleId.hashCode());
		result = prime * result + ((userName == null) ? 0 : userName.hashCode());
		result = prime * result + ((aadharNumber == null) ? 0 : aadharNumber.hashCode());
		
		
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
		Employee other = (Employee) obj;
		if (addresses == null) {
			if (other.addresses != null)
				return false;
		} else if (!addresses.equals(other.addresses))
			return false;
		if (companyId == null) {
			if (other.companyId != null)
				return false;
		} else if (!companyId.equals(other.companyId))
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
		if (departmentId == null) {
			if (other.departmentId != null)
				return false;
		} else if (!departmentId.equals(other.departmentId))
			return false;
		if (designationId == null) {
			if (other.designationId != null)
				return false;
		} else if (!designationId.equals(other.designationId))
			return false;
		if (dob == null) {
			if (other.dob != null)
				return false;
		} else if (!dob.equals(other.dob))
			return false;
		if (email == null) {
			if (other.email != null)
				return false;
		} else if (!email.equals(other.email))
			return false;
		if (employeeCode == null) {
			if (other.employeeCode != null)
				return false;
		} else if (!employeeCode.equals(other.employeeCode))
			return false;
		if (employeeId == null) {
			if (other.employeeId != null)
				return false;
		} else if (!employeeId.equals(other.employeeId))
			return false;
		if (firstName == null) {
			if (other.firstName != null)
				return false;
		} else if (!firstName.equals(other.firstName))
			return false;
		if (gender == null) {
			if (other.gender != null)
				return false;
		} else if (!gender.equals(other.gender))
			return false;
		if (isActive == null) {
			if (other.isActive != null)
				return false;
		} else if (!isActive.equals(other.isActive))
			return false;
		if (isInternal == null) {
			if (other.isInternal != null)
				return false;
		} else if (!isInternal.equals(other.isInternal))
			return false;
		if (lastName == null) {
			if (other.lastName != null)
				return false;
		} else if (!lastName.equals(other.lastName))
			return false;
		if (middleName == null) {
			if (other.middleName != null)
				return false;
		} else if (!middleName.equals(other.middleName))
			return false;
		if (mobile == null) {
			if (other.mobile != null)
				return false;
		} else if (!mobile.equals(other.mobile))
			return false;
		if (password == null) {
			if (other.password != null)
				return false;
		} else if (!password.equals(other.password))
			return false;
		if (unitId == null) {
			if (other.unitId != null)
				return false;
		} else if (!unitId.equals(other.unitId))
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
		if (roleId == null) {
			if (other.roleId != null)
				return false;
		} else if (!roleId.equals(other.roleId))
			return false;
		
		
		if (userName == null) {
			if (other.userName != null)
				return false;
		} else if (!userName.equals(other.userName))
			return false;
		
		if (aadharNumber == null) {
			if (other.aadharNumber != null)
				return false;
		} else if (!aadharNumber.equals(other.aadharNumber))
			return false;
			
		return true;
	}

	@Override
	public String toString() {
		return "Employee [employeeId=" + employeeId + ", employeeCode=" + employeeCode + ", firstName=" + firstName
				+ ", middleName=" + middleName + ", lastName=" + lastName + ", gender=" + gender + ", dob=" + dob
				+ ", departmentId=" + departmentId + ", designationId=" + designationId + ", isInternal=" + isInternal
				+ ", mobile=" + mobile + ", email=" + email + ", companyId=" + companyId + ", unitId=" + unitId
				+ ", isActive=" + isActive + ", createdBy=" + createdBy + ", updatedBy=" + updatedBy + ", createdDate="
				+ createdDate + ", updatedDate=" + updatedDate + ", password=" + password + ", roleId=" + roleId
				+ ", userName=" + userName + ", addresses=" + addresses + ", aadharNumber=" + aadharNumber + "]";
	}

	
	
}
