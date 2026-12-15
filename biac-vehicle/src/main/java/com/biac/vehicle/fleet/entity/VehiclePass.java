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
@Table(name="VEHICLE_PASS_TBL")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "vehiclePassId")
public class VehiclePass implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "VEHICLEPASS_ID")
	private Long vehiclePassId;
	
	@Column(name = "REQUESTUNIT_ID")
	private int requestUnitId;
	
	@JsonFormat(pattern = "yyyy-MM-dd")
	@Temporal(TemporalType.DATE)
	@Column(name = "REQUEST_DATE")
	private Date requestDate;
	
	@Column(name = "VEHICLEREG_ID")
	private int vehicleRegId;
	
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

	public Long getVehiclePassId() {
		return vehiclePassId;
	}

	public void setVehiclePassId(Long vehiclePassId) {
		this.vehiclePassId = vehiclePassId;
	}

	public int getRequestUnitId() {
		return requestUnitId;
	}

	public void setRequestUnitId(int requestUnitId) {
		this.requestUnitId = requestUnitId;
	}

	public Date getRequestDate() {
		return requestDate;
	}

	public void setRequestDate(Date requestDate) {
		this.requestDate = requestDate;
	}

	public int getVehicleRegId() {
		return vehicleRegId;
	}

	public void setVehicleRegId(int vehicleRegId) {
		this.vehicleRegId = vehicleRegId;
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
		result = prime * result + ((issueDate == null) ? 0 : issueDate.hashCode());
		result = prime * result + ((natureOfWork == null) ? 0 : natureOfWork.hashCode());
		result = prime * result + ((remarks == null) ? 0 : remarks.hashCode());
		result = prime * result + ((requestDate == null) ? 0 : requestDate.hashCode());
		result = prime * result + requestUnitId;
		result = prime * result + ((status == null) ? 0 : status.hashCode());
		result = prime * result + ((vehiclePassId == null) ? 0 : vehiclePassId.hashCode());
		result = prime * result + vehicleRegId;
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
		VehiclePass other = (VehiclePass) obj;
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
		if (vehiclePassId == null) {
			if (other.vehiclePassId != null)
				return false;
		} else if (!vehiclePassId.equals(other.vehiclePassId))
			return false;
		if (vehicleRegId != other.vehicleRegId)
			return false;
		return true;
	}

	@Override
	public String toString() {
		return "VehiclePass [vehiclePassId=" + vehiclePassId + ", requestUnitId=" + requestUnitId + ", requestDate="
				+ requestDate + ", vehicleRegId=" + vehicleRegId + ", natureOfWork=" + natureOfWork + ", issueDate="
				+ issueDate + ", status=" + status + ", remarks=" + remarks + "]";
	}

		
}
