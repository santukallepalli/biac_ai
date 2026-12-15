package com.biac.vehicle.fleet.entity;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;

@Entity
@Table(name="DRIVER_PASS_TBL")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "driverPassId")
public class DriverPass implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "DRIVERPASS_ID")
	private Long driverPassId;
	
	@Column(name = "DRIVER_NAME")
	private String driverName;
	
	@Column(name = "DRIVER_AADHAR_NUMBER")
	private String driverAadharNumber;
	
	@Column(name = "DRIVER_MOBILE")
	private String driverMobile;
	
	@Column(name = "CONTRACTOR_ID")
	private int contractorId;
	
	@Column(name = "NATURE_OF_WORK")
	private String natureOfWork;
	
	@JsonFormat(pattern = "yyyy-MM-dd")
	@Temporal(TemporalType.DATE)
	@Column(name = "ISSUE_DATE")
	private Date issueDate;
	
	@Column(name = "STATUS")
	private String status;
	
	@Column(name = "REMARKS")
	private String remarks;

	public Long getDriverPassId() {
		return driverPassId;
	}

	public void setDriverPassId(Long driverPassId) {
		this.driverPassId = driverPassId;
	}

	public String getDriverName() {
		return driverName;
	}

	public void setDriverName(String driverName) {
		this.driverName = driverName;
	}

	public String getDriverAadharNumber() {
		return driverAadharNumber;
	}

	public void setDriverAadharNumber(String driverAadharNumber) {
		this.driverAadharNumber = driverAadharNumber;
	}

	public String getDriverMobile() {
		return driverMobile;
	}

	public void setDriverMobile(String driverMobile) {
		this.driverMobile = driverMobile;
	}

	public int getContractorId() {
		return contractorId;
	}

	public void setContractorId(int contractorId) {
		this.contractorId = contractorId;
	}

	public String getNatureOfWork() {
		return natureOfWork;
	}

	public void setNatureOfWork(String natureOfWork) {
		this.natureOfWork = natureOfWork;
	}

	public Date getIssueDate() {
		return issueDate;
	}

	public void setIssueDate(Date issueDate) {
		this.issueDate = issueDate;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getRemarks() {
		return remarks;
	}

	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + contractorId;
		result = prime * result + ((driverAadharNumber == null) ? 0 : driverAadharNumber.hashCode());
		result = prime * result + ((driverMobile == null) ? 0 : driverMobile.hashCode());
		result = prime * result + ((driverName == null) ? 0 : driverName.hashCode());
		result = prime * result + ((driverPassId == null) ? 0 : driverPassId.hashCode());
		result = prime * result + ((issueDate == null) ? 0 : issueDate.hashCode());
		result = prime * result + ((natureOfWork == null) ? 0 : natureOfWork.hashCode());
		result = prime * result + ((remarks == null) ? 0 : remarks.hashCode());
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
		DriverPass other = (DriverPass) obj;
		if (contractorId != other.contractorId)
			return false;
		if (driverAadharNumber == null) {
			if (other.driverAadharNumber != null)
				return false;
		} else if (!driverAadharNumber.equals(other.driverAadharNumber))
			return false;
		if (driverMobile == null) {
			if (other.driverMobile != null)
				return false;
		} else if (!driverMobile.equals(other.driverMobile))
			return false;
		if (driverName == null) {
			if (other.driverName != null)
				return false;
		} else if (!driverName.equals(other.driverName))
			return false;
		if (driverPassId == null) {
			if (other.driverPassId != null)
				return false;
		} else if (!driverPassId.equals(other.driverPassId))
			return false;
		if (issueDate == null) {
			if (other.issueDate != null)
				return false;
		} else if (!issueDate.equals(other.issueDate))
			return false;
		if (natureOfWork == null) {
			if (other.natureOfWork != null)
				return false;
		} else if (!natureOfWork.equals(other.natureOfWork))
			return false;
		if (remarks == null) {
			if (other.remarks != null)
				return false;
		} else if (!remarks.equals(other.remarks))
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
		return "DriverPass [driverPassId=" + driverPassId + ", driverName=" + driverName + ", driverAadharNumber="
				+ driverAadharNumber + ", driverMobile=" + driverMobile + ", contractorId=" + contractorId
				+ ", natureOfWork=" + natureOfWork + ", issueDate=" + issueDate + ", status=" + status + ", remarks="
				+ remarks + "]";
	}
	
	
	
}
