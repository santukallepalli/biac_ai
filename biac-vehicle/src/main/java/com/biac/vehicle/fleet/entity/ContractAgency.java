package com.biac.vehicle.fleet.entity;

import java.io.Serializable;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.ColumnResult;
import javax.persistence.ConstructorResult;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.SqlResultSetMapping;
import javax.persistence.SqlResultSetMappings;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import com.biac.vehicle.fleet.model.MContractDrivers;
import com.biac.vehicle.fleet.model.MValidatieIdProof;
import com.biac.vehicle.fleet.model.VendorDropDown;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;

@Entity
@SqlResultSetMappings({
	   
	 @SqlResultSetMapping(
	            name = "MContractDriversmapping",
	            classes = @ConstructorResult(
	                    targetClass = MContractDrivers.class,
	                    columns = {
	                        @ColumnResult(name = "TypeOfVehicle",type = String.class),
	                        @ColumnResult(name = "VehicleRegNo",type = String.class),
	                        @ColumnResult(name = "RegValidityUpto",type = String.class),
	                        @ColumnResult(name = "InsuranceValidity",type = String.class),
	                        @ColumnResult(name = "PollutionValidity",type = String.class),
	                        @ColumnResult(name = "VehicleFitnessValidity",type = String.class),
	                        @ColumnResult(name = "RoadTaxValidity",type = String.class),
	                        @ColumnResult(name = "VehiclePermitValidity",type = String.class),
	                        @ColumnResult(name = "Status",type = String.class),
	                        @ColumnResult(name = "Remarks",type = String.class),
	                        @ColumnResult(name = "VehicleRegId",type = String.class),
	                        @ColumnResult(name = "VendorName",type = String.class),
	                        @ColumnResult(name = "UnitName",type = String.class)
	                       
	                        })),
	 
	 
	 @SqlResultSetMapping(
	            name = "VendorDropDownmapping",
	            classes = @ConstructorResult(
	                    targetClass = VendorDropDown.class,
	                    columns = {
	                        @ColumnResult(name = "VendorID",type = Integer.class),
	                        @ColumnResult(name = "VendorName",type = String.class)
	                       
	                        })),
	 @SqlResultSetMapping(
	            name = "ValidateIdProof",
	            classes = @ConstructorResult(
	                    targetClass = MValidatieIdProof.class,
	                    columns = {
	                        @ColumnResult(name = "Worker",type = String.class),
	                        @ColumnResult(name = "Supervisior",type = String.class),
	                        @ColumnResult(name = "Driver",type = String.class)
	                       
	                        }))

})


@Table(name="CONTRACT_AGENCY_TBL")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "contractorId")

public class ContractAgency implements Serializable{

	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "CONTRACTOR_ID")
	private int contractorId;
	
	@Column(name="FIRMNAME")
	private String firmName;
	
	@Column(name="SHORT_NAME")
	private String shortName;
	
	
	
	@Column(name="PRESENT_ADDRESS")
	private String presentAddress;
	
	@Column(name="PERMANENT_ADDRESS")
	private String permanentAddress;
	
	@Column(name="CONTACT_NO")
	private String contactNo;
	
	@Column(name="EMAIL")
	private String email;
	
	@Column(name="WHETHER_fIRM_IS")
	private String whetherFirmIs;
	
	@Column(name="NAME_OF_OWNER")
	private String nameOfOwner;
	
	@Column(name="CONTRACT_LICENSE_NO")
	private String contractLicenseNo;
	
	@JsonFormat(pattern="yyyy-MM-dd")
	@Temporal(TemporalType.DATE)
	@Column(name="CONTRACT_LICENSE")
	private Date contractLicense;
	
	@JsonFormat(pattern="yyyy-MM-dd")
	@Temporal(TemporalType.DATE)
	@Column(name="CONTRACT_LICENSE_EXPIRYDATE")
	private Date contractLicenseExpiryDate;
	
	@Column(name="NATURE_OF_CONTRACTWORK")
	private String natureOfContractWork;
	
	@Column(name="PERIOD_OF_WORK")
	private String periodOfWork;
	
	@JsonFormat(pattern="yyyy-MM-dd")
	@Temporal(TemporalType.DATE)
	@Column(name="FROM_DATE")
	private Date fromDate;
	
	@JsonFormat(pattern="yyyy-MM-dd")
	@Temporal(TemporalType.DATE)
	@Column(name="TO_DATE")
	private Date toDate;
	
	@Column(name="SHIFT_TIMINGS")
	private String shiftTimings;
	
//	@Column(name="NO_OF_SUPERVISINGSTAFF")
//	private int noOfSupervisingStaff;
//	
//	@Column(name="NO_OF_WORKERS")
//	private int noOfWorkers;
//	
//	@Column(name="NO_OF_CONTRACTDRIVERS")
//	private int noOfContractDrivers;
//	
//	@Column(name="NO_OF_CONTRACTVEHICLES")
//	private int noOfContractVehicles;
//	
//	@Column(name="NO_OF_TEMPORARYPASSES_OBTAINEDFROM_UNIT")
//	private int noOfTemporaryPassesObtainedFromUnit;
	
	@Column(name="REMARKS")
	private String remarks;
	
	@Column(name="ISAPPROVED")
	private Boolean isApproved;
	
	@Column(name="STATUS")
	private String status;
	
	@Column(name="REJECTED_REMARKS")
	private String rejectedRemarks;

	@Column(name="DATE_OF_ESTABLISHMENT")
	private String dateOfEstablishment;
	
	@Column(name="SUBMISSION")
	private String submission;
	
	@Column(name="UNIT_ID")
	private Integer unitID;
	
	@Column(name="PANNUMBER")
	private String panNumber;
	
	@Column(name="SECURITY_SUBMISSION")
	private String securitySubmission;
	
	@Column(name="CLEARANCE_SUBMISSION")
	private String clearanceSubmission;
	
	@Column(name="HOD_ADMIN_APPROVAL_SUBMISSION")
	private String hodAdminApprovalSubmission;

	@Column(name="VENDOR_TYPE")
	private String vendorType;
	
	@Column(name = "VENDOR_TYPEMASTER_ID")
	private Long vendorTypeMasterId;

	public int getContractorId() {
		return contractorId;
	}

	public void setContractorId(int contractorId) {
		this.contractorId = contractorId;
	}

	public String getFirmName() {
		return firmName;
	}

	public void setFirmName(String firmName) {
		this.firmName = firmName;
	}

	public String getShortName() {
		return shortName;
	}

	public void setShortName(String shortName) {
		this.shortName = shortName;
	}

	public String getPresentAddress() {
		return presentAddress;
	}

	public void setPresentAddress(String presentAddress) {
		this.presentAddress = presentAddress;
	}

	public String getPermanentAddress() {
		return permanentAddress;
	}

	public void setPermanentAddress(String permanentAddress) {
		this.permanentAddress = permanentAddress;
	}

	public String getContactNo() {
		return contactNo;
	}

	public void setContactNo(String contactNo) {
		this.contactNo = contactNo;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getWhetherFirmIs() {
		return whetherFirmIs;
	}

	public void setWhetherFirmIs(String whetherFirmIs) {
		this.whetherFirmIs = whetherFirmIs;
	}

	public String getNameOfOwner() {
		return nameOfOwner;
	}

	public void setNameOfOwner(String nameOfOwner) {
		this.nameOfOwner = nameOfOwner;
	}

	public String getContractLicenseNo() {
		return contractLicenseNo;
	}

	public void setContractLicenseNo(String contractLicenseNo) {
		this.contractLicenseNo = contractLicenseNo;
	}

	public Date getContractLicense() {
		return contractLicense;
	}

	public void setContractLicense(Date contractLicense) {
		this.contractLicense = contractLicense;
	}

	public Date getContractLicenseExpiryDate() {
		return contractLicenseExpiryDate;
	}

	public void setContractLicenseExpiryDate(Date contractLicenseExpiryDate) {
		this.contractLicenseExpiryDate = contractLicenseExpiryDate;
	}

	public String getNatureOfContractWork() {
		return natureOfContractWork;
	}

	public void setNatureOfContractWork(String natureOfContractWork) {
		this.natureOfContractWork = natureOfContractWork;
	}

	public String getPeriodOfWork() {
		return periodOfWork;
	}

	public void setPeriodOfWork(String periodOfWork) {
		this.periodOfWork = periodOfWork;
	}

	public Date getFromDate() {
		return fromDate;
	}

	public void setFromDate(Date fromDate) {
		this.fromDate = fromDate;
	}

	public Date getToDate() {
		return toDate;
	}

	public void setToDate(Date toDate) {
		this.toDate = toDate;
	}

	public String getShiftTimings() {
		return shiftTimings;
	}

	public void setShiftTimings(String shiftTimings) {
		this.shiftTimings = shiftTimings;
	}

	public String getRemarks() {
		return remarks;
	}

	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}

	public Boolean getIsApproved() {
		return isApproved;
	}

	public void setIsApproved(Boolean isApproved) {
		this.isApproved = isApproved;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getRejectedRemarks() {
		return rejectedRemarks;
	}

	public void setRejectedRemarks(String rejectedRemarks) {
		this.rejectedRemarks = rejectedRemarks;
	}

	public String getDateOfEstablishment() {
		return dateOfEstablishment;
	}

	public void setDateOfEstablishment(String dateOfEstablishment) {
		this.dateOfEstablishment = dateOfEstablishment;
	}

	public String getSubmission() {
		return submission;
	}

	public void setSubmission(String submission) {
		this.submission = submission;
	}

	public Integer getUnitID() {
		return unitID;
	}

	public void setUnitID(Integer unitID) {
		this.unitID = unitID;
	}

	public String getPanNumber() {
		return panNumber;
	}

	public void setPanNumber(String panNumber) {
		this.panNumber = panNumber;
	}

	public String getSecuritySubmission() {
		return securitySubmission;
	}

	public void setSecuritySubmission(String securitySubmission) {
		this.securitySubmission = securitySubmission;
	}

	public String getClearanceSubmission() {
		return clearanceSubmission;
	}

	public void setClearanceSubmission(String clearanceSubmission) {
		this.clearanceSubmission = clearanceSubmission;
	}

	public String getHodAdminApprovalSubmission() {
		return hodAdminApprovalSubmission;
	}

	public void setHodAdminApprovalSubmission(String hodAdminApprovalSubmission) {
		this.hodAdminApprovalSubmission = hodAdminApprovalSubmission;
	}

	public String getVendorType() {
		return vendorType;
	}

	public void setVendorType(String vendorType) {
		this.vendorType = vendorType;
	}

	public Long getVendorTypeMasterId() {
		return vendorTypeMasterId;
	}

	public void setVendorTypeMasterId(Long vendorTypeMasterId) {
		this.vendorTypeMasterId = vendorTypeMasterId;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((clearanceSubmission == null) ? 0 : clearanceSubmission.hashCode());
		result = prime * result + ((contactNo == null) ? 0 : contactNo.hashCode());
		result = prime * result + ((contractLicense == null) ? 0 : contractLicense.hashCode());
		result = prime * result + ((contractLicenseExpiryDate == null) ? 0 : contractLicenseExpiryDate.hashCode());
		result = prime * result + ((contractLicenseNo == null) ? 0 : contractLicenseNo.hashCode());
		result = prime * result + contractorId;
		result = prime * result + ((dateOfEstablishment == null) ? 0 : dateOfEstablishment.hashCode());
		result = prime * result + ((email == null) ? 0 : email.hashCode());
		result = prime * result + ((firmName == null) ? 0 : firmName.hashCode());
		result = prime * result + ((fromDate == null) ? 0 : fromDate.hashCode());
		result = prime * result + ((hodAdminApprovalSubmission == null) ? 0 : hodAdminApprovalSubmission.hashCode());
		result = prime * result + ((isApproved == null) ? 0 : isApproved.hashCode());
		result = prime * result + ((nameOfOwner == null) ? 0 : nameOfOwner.hashCode());
		result = prime * result + ((natureOfContractWork == null) ? 0 : natureOfContractWork.hashCode());
		result = prime * result + ((panNumber == null) ? 0 : panNumber.hashCode());
		result = prime * result + ((periodOfWork == null) ? 0 : periodOfWork.hashCode());
		result = prime * result + ((permanentAddress == null) ? 0 : permanentAddress.hashCode());
		result = prime * result + ((presentAddress == null) ? 0 : presentAddress.hashCode());
		result = prime * result + ((rejectedRemarks == null) ? 0 : rejectedRemarks.hashCode());
		result = prime * result + ((remarks == null) ? 0 : remarks.hashCode());
		result = prime * result + ((securitySubmission == null) ? 0 : securitySubmission.hashCode());
		result = prime * result + ((shiftTimings == null) ? 0 : shiftTimings.hashCode());
		result = prime * result + ((shortName == null) ? 0 : shortName.hashCode());
		result = prime * result + ((status == null) ? 0 : status.hashCode());
		result = prime * result + ((submission == null) ? 0 : submission.hashCode());
		result = prime * result + ((toDate == null) ? 0 : toDate.hashCode());
		result = prime * result + ((unitID == null) ? 0 : unitID.hashCode());
		result = prime * result + ((vendorType == null) ? 0 : vendorType.hashCode());
		result = prime * result + ((vendorTypeMasterId == null) ? 0 : vendorTypeMasterId.hashCode());
		result = prime * result + ((whetherFirmIs == null) ? 0 : whetherFirmIs.hashCode());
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
		ContractAgency other = (ContractAgency) obj;
		if (clearanceSubmission == null) {
			if (other.clearanceSubmission != null)
				return false;
		} else if (!clearanceSubmission.equals(other.clearanceSubmission))
			return false;
		if (contactNo == null) {
			if (other.contactNo != null)
				return false;
		} else if (!contactNo.equals(other.contactNo))
			return false;
		if (contractLicense == null) {
			if (other.contractLicense != null)
				return false;
		} else if (!contractLicense.equals(other.contractLicense))
			return false;
		if (contractLicenseExpiryDate == null) {
			if (other.contractLicenseExpiryDate != null)
				return false;
		} else if (!contractLicenseExpiryDate.equals(other.contractLicenseExpiryDate))
			return false;
		if (contractLicenseNo == null) {
			if (other.contractLicenseNo != null)
				return false;
		} else if (!contractLicenseNo.equals(other.contractLicenseNo))
			return false;
		if (contractorId != other.contractorId)
			return false;
		if (dateOfEstablishment == null) {
			if (other.dateOfEstablishment != null)
				return false;
		} else if (!dateOfEstablishment.equals(other.dateOfEstablishment))
			return false;
		if (email == null) {
			if (other.email != null)
				return false;
		} else if (!email.equals(other.email))
			return false;
		if (firmName == null) {
			if (other.firmName != null)
				return false;
		} else if (!firmName.equals(other.firmName))
			return false;
		if (fromDate == null) {
			if (other.fromDate != null)
				return false;
		} else if (!fromDate.equals(other.fromDate))
			return false;
		if (hodAdminApprovalSubmission == null) {
			if (other.hodAdminApprovalSubmission != null)
				return false;
		} else if (!hodAdminApprovalSubmission.equals(other.hodAdminApprovalSubmission))
			return false;
		if (isApproved == null) {
			if (other.isApproved != null)
				return false;
		} else if (!isApproved.equals(other.isApproved))
			return false;
		if (nameOfOwner == null) {
			if (other.nameOfOwner != null)
				return false;
		} else if (!nameOfOwner.equals(other.nameOfOwner))
			return false;
		if (natureOfContractWork == null) {
			if (other.natureOfContractWork != null)
				return false;
		} else if (!natureOfContractWork.equals(other.natureOfContractWork))
			return false;
		if (panNumber == null) {
			if (other.panNumber != null)
				return false;
		} else if (!panNumber.equals(other.panNumber))
			return false;
		if (periodOfWork == null) {
			if (other.periodOfWork != null)
				return false;
		} else if (!periodOfWork.equals(other.periodOfWork))
			return false;
		if (permanentAddress == null) {
			if (other.permanentAddress != null)
				return false;
		} else if (!permanentAddress.equals(other.permanentAddress))
			return false;
		if (presentAddress == null) {
			if (other.presentAddress != null)
				return false;
		} else if (!presentAddress.equals(other.presentAddress))
			return false;
		if (rejectedRemarks == null) {
			if (other.rejectedRemarks != null)
				return false;
		} else if (!rejectedRemarks.equals(other.rejectedRemarks))
			return false;
		if (remarks == null) {
			if (other.remarks != null)
				return false;
		} else if (!remarks.equals(other.remarks))
			return false;
		if (securitySubmission == null) {
			if (other.securitySubmission != null)
				return false;
		} else if (!securitySubmission.equals(other.securitySubmission))
			return false;
		if (shiftTimings == null) {
			if (other.shiftTimings != null)
				return false;
		} else if (!shiftTimings.equals(other.shiftTimings))
			return false;
		if (shortName == null) {
			if (other.shortName != null)
				return false;
		} else if (!shortName.equals(other.shortName))
			return false;
		if (status == null) {
			if (other.status != null)
				return false;
		} else if (!status.equals(other.status))
			return false;
		if (submission == null) {
			if (other.submission != null)
				return false;
		} else if (!submission.equals(other.submission))
			return false;
		if (toDate == null) {
			if (other.toDate != null)
				return false;
		} else if (!toDate.equals(other.toDate))
			return false;
		if (unitID == null) {
			if (other.unitID != null)
				return false;
		} else if (!unitID.equals(other.unitID))
			return false;
		if (vendorType == null) {
			if (other.vendorType != null)
				return false;
		} else if (!vendorType.equals(other.vendorType))
			return false;
		if (vendorTypeMasterId == null) {
			if (other.vendorTypeMasterId != null)
				return false;
		} else if (!vendorTypeMasterId.equals(other.vendorTypeMasterId))
			return false;
		if (whetherFirmIs == null) {
			if (other.whetherFirmIs != null)
				return false;
		} else if (!whetherFirmIs.equals(other.whetherFirmIs))
			return false;
		return true;
	}

	@Override
	public String toString() {
		return "ContractAgency [contractorId=" + contractorId + ", firmName=" + firmName + ", shortName=" + shortName
				+ ", presentAddress=" + presentAddress + ", permanentAddress=" + permanentAddress + ", contactNo="
				+ contactNo + ", email=" + email + ", whetherFirmIs=" + whetherFirmIs + ", nameOfOwner=" + nameOfOwner
				+ ", contractLicenseNo=" + contractLicenseNo + ", contractLicense=" + contractLicense
				+ ", contractLicenseExpiryDate=" + contractLicenseExpiryDate + ", natureOfContractWork="
				+ natureOfContractWork + ", periodOfWork=" + periodOfWork + ", fromDate=" + fromDate + ", toDate="
				+ toDate + ", shiftTimings=" + shiftTimings + ", remarks=" + remarks + ", isApproved=" + isApproved
				+ ", status=" + status + ", rejectedRemarks=" + rejectedRemarks + ", dateOfEstablishment="
				+ dateOfEstablishment + ", submission=" + submission + ", unitID=" + unitID + ", panNumber=" + panNumber
				+ ", securitySubmission=" + securitySubmission + ", clearanceSubmission=" + clearanceSubmission
				+ ", hodAdminApprovalSubmission=" + hodAdminApprovalSubmission + ", vendorType=" + vendorType
				+ ", vendorTypeMasterId=" + vendorTypeMasterId + "]";
	}

		
	


}

					
	
		
	
//	@OneToMany(mappedBy = "contractAgency", cascade = CascadeType.ALL, fetch=FetchType.LAZY)
//	@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
//	private Set<ContractAgencyStaff> contractAgencyStaff = new HashSet<>();

	
	
	
	


