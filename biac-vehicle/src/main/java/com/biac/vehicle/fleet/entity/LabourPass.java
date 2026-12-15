package com.biac.vehicle.fleet.entity;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;

@Entity
@Table(name="LABOUR_PASS_TBL")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "labourPassId")
public class LabourPass implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "LABOURPASS_ID")
	private Long labourPassId;
	
	@Column(name = "REQUESTUNIT_ID")
	private int requestUnitId;
	
	@Column(name = "CONTRACTOR_ID")
	private int contractorId;
	
	@Column(name = "REQUEST_DATE")
	private Date requestDate;
	
	@Column(name = "PURPOSE")
	private String purpose;
	
	@Column(name = "WORKUNIT_ID")
	private int workUnitId;
	
	@Column(name = "LETTER_NO")
	private String letterNo;
	
	@Column(name = "PASS_FOR")
	private String passFor;
	
	@Column(name = "TYPE_OF_PASS")
	private String typeOfPass;
	
	@Column(name = "PASS_VALIDITY_MONTHS")
	private String passValidityMonths;
	
	@Column(name = "NAME")
	private String name;
	
	@Column(name = "VILLAGE")
	private String village;
	
	@Column(name = "VEHICLE_NO")
	private String vehicleNo;
	
	@Column(name = "AADHAR_NUMBER")
	private String aadharNumber;
	
	@Column(name = "MOBILE_NO")
	private String mobileNo;
	
	@Column(name = "PHOTO")
	private String photo;
	
	@Column(name = "REMARKS")
	private String remarks;
	
	@Column(name = "STATUS")
	private String status;
	
	@Column(name="REJECTED_REMARKS")
	private String rejectedRemarks;

	@Column(name="SUBMISSION")
	private String submission;
	
	@Column(name = "IS_ACTIVE")
	private Boolean isActive;

	public Long getLabourPassId() {
		return labourPassId;
	}

	public void setLabourPassId(Long labourPassId) {
		this.labourPassId = labourPassId;
	}

	public int getRequestUnitId() {
		return requestUnitId;
	}

	public void setRequestUnitId(int requestUnitId) {
		this.requestUnitId = requestUnitId;
	}

	public int getContractorId() {
		return contractorId;
	}

	public void setContractorId(int contractorId) {
		this.contractorId = contractorId;
	}

	public Date getRequestDate() {
		return requestDate;
	}

	public void setRequestDate(Date requestDate) {
		this.requestDate = requestDate;
	}

	public String getPurpose() {
		return purpose;
	}

	public void setPurpose(String purpose) {
		this.purpose = purpose;
	}

	public int getWorkUnitId() {
		return workUnitId;
	}

	public void setWorkUnitId(int workUnitId) {
		this.workUnitId = workUnitId;
	}

	public String getLetterNo() {
		return letterNo;
	}

	public void setLetterNo(String letterNo) {
		this.letterNo = letterNo;
	}

	public String getPassFor() {
		return passFor;
	}

	public void setPassFor(String passFor) {
		this.passFor = passFor;
	}

	public String getTypeOfPass() {
		return typeOfPass;
	}

	public void setTypeOfPass(String typeOfPass) {
		this.typeOfPass = typeOfPass;
	}

	public String getPassValidityMonths() {
		return passValidityMonths;
	}

	public void setPassValidityMonths(String passValidityMonths) {
		this.passValidityMonths = passValidityMonths;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getVillage() {
		return village;
	}

	public void setVillage(String village) {
		this.village = village;
	}

	public String getVehicleNo() {
		return vehicleNo;
	}

	public void setVehicleNo(String vehicleNo) {
		this.vehicleNo = vehicleNo;
	}

	public String getAadharNumber() {
		return aadharNumber;
	}

	public void setAadharNumber(String aadharNumber) {
		this.aadharNumber = aadharNumber;
	}

	public String getMobileNo() {
		return mobileNo;
	}

	public void setMobileNo(String mobileNo) {
		this.mobileNo = mobileNo;
	}

	public String getPhoto() {
		return photo;
	}

	public void setPhoto(String photo) {
		this.photo = photo;
	}

	public String getRemarks() {
		return remarks;
	}

	public void setRemarks(String remarks) {
		this.remarks = remarks;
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

	public String getSubmission() {
		return submission;
	}

	public void setSubmission(String submission) {
		this.submission = submission;
	}

	public Boolean getIsActive() {
		return isActive;
	}

	public void setIsActive(Boolean isActive) {
		this.isActive = isActive;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((aadharNumber == null) ? 0 : aadharNumber.hashCode());
		result = prime * result + contractorId;
		result = prime * result + ((isActive == null) ? 0 : isActive.hashCode());
		result = prime * result + ((labourPassId == null) ? 0 : labourPassId.hashCode());
		result = prime * result + ((letterNo == null) ? 0 : letterNo.hashCode());
		result = prime * result + ((mobileNo == null) ? 0 : mobileNo.hashCode());
		result = prime * result + ((name == null) ? 0 : name.hashCode());
		result = prime * result + ((passFor == null) ? 0 : passFor.hashCode());
		result = prime * result + ((passValidityMonths == null) ? 0 : passValidityMonths.hashCode());
		result = prime * result + ((photo == null) ? 0 : photo.hashCode());
		result = prime * result + ((purpose == null) ? 0 : purpose.hashCode());
		result = prime * result + ((rejectedRemarks == null) ? 0 : rejectedRemarks.hashCode());
		result = prime * result + ((remarks == null) ? 0 : remarks.hashCode());
		result = prime * result + ((requestDate == null) ? 0 : requestDate.hashCode());
		result = prime * result + requestUnitId;
		result = prime * result + ((status == null) ? 0 : status.hashCode());
		result = prime * result + ((submission == null) ? 0 : submission.hashCode());
		result = prime * result + ((typeOfPass == null) ? 0 : typeOfPass.hashCode());
		result = prime * result + ((vehicleNo == null) ? 0 : vehicleNo.hashCode());
		result = prime * result + ((village == null) ? 0 : village.hashCode());
		result = prime * result + workUnitId;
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
		LabourPass other = (LabourPass) obj;
		if (aadharNumber == null) {
			if (other.aadharNumber != null)
				return false;
		} else if (!aadharNumber.equals(other.aadharNumber))
			return false;
		if (contractorId != other.contractorId)
			return false;
		if (isActive == null) {
			if (other.isActive != null)
				return false;
		} else if (!isActive.equals(other.isActive))
			return false;
		if (labourPassId == null) {
			if (other.labourPassId != null)
				return false;
		} else if (!labourPassId.equals(other.labourPassId))
			return false;
		if (letterNo == null) {
			if (other.letterNo != null)
				return false;
		} else if (!letterNo.equals(other.letterNo))
			return false;
		if (mobileNo == null) {
			if (other.mobileNo != null)
				return false;
		} else if (!mobileNo.equals(other.mobileNo))
			return false;
		if (name == null) {
			if (other.name != null)
				return false;
		} else if (!name.equals(other.name))
			return false;
		if (passFor == null) {
			if (other.passFor != null)
				return false;
		} else if (!passFor.equals(other.passFor))
			return false;
		if (passValidityMonths == null) {
			if (other.passValidityMonths != null)
				return false;
		} else if (!passValidityMonths.equals(other.passValidityMonths))
			return false;
		if (photo == null) {
			if (other.photo != null)
				return false;
		} else if (!photo.equals(other.photo))
			return false;
		if (purpose == null) {
			if (other.purpose != null)
				return false;
		} else if (!purpose.equals(other.purpose))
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
		if (requestDate == null) {
			if (other.requestDate != null)
				return false;
		} else if (!requestDate.equals(other.requestDate))
			return false;
		if (requestUnitId != other.requestUnitId)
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
		if (typeOfPass == null) {
			if (other.typeOfPass != null)
				return false;
		} else if (!typeOfPass.equals(other.typeOfPass))
			return false;
		if (vehicleNo == null) {
			if (other.vehicleNo != null)
				return false;
		} else if (!vehicleNo.equals(other.vehicleNo))
			return false;
		if (village == null) {
			if (other.village != null)
				return false;
		} else if (!village.equals(other.village))
			return false;
		if (workUnitId != other.workUnitId)
			return false;
		return true;
	}

	@Override
	public String toString() {
		return "LabourPass [labourPassId=" + labourPassId + ", requestUnitId=" + requestUnitId + ", contractorId="
				+ contractorId + ", requestDate=" + requestDate + ", purpose=" + purpose + ", workUnitId=" + workUnitId
				+ ", letterNo=" + letterNo + ", passFor=" + passFor + ", typeOfPass=" + typeOfPass
				+ ", passValidityMonths=" + passValidityMonths + ", name=" + name + ", village=" + village
				+ ", vehicleNo=" + vehicleNo + ", aadharNumber=" + aadharNumber + ", mobileNo=" + mobileNo + ", photo="
				+ photo + ", remarks=" + remarks + ", status=" + status + ", rejectedRemarks=" + rejectedRemarks
				+ ", submission=" + submission + ", isActive=" + isActive + "]";
	}
	
	
	
	
}
