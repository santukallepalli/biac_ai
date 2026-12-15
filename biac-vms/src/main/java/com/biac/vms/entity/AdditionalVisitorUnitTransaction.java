package com.biac.vms.entity;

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
@Table(name = "ADDITIONAL_VISITOR_UNIT_TRANSACTION_TBL")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "additionalVisitorUnitTransactionId")
public class AdditionalVisitorUnitTransaction implements Serializable{

	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ADDITIONAL_VISITOR_UNIT_TRANSACTION_ID")
	private int additionalVisitorUnitTransactionId;
	
	@Column(name = "VISITOR_ID")
	private int visitorId;
	
	@Column(name="ADDITIONAL_VISITOR_ID")
	private Long additionalVisitorId;
	
	@Column(name = "DATE")
	@JsonFormat(pattern = "yyyy-MM-dd")
	@Temporal(TemporalType.DATE)
	private Date date;
	
	@Column(name = "UNIT_ID")
	private int unitID;

	@Column(name = "UNIT_STATUS")
	private String unitStatus;
	
	@Column(name = "UNIT_CHECKIN_AND_CHECKOUT")
	private String unitCheckInAndCheckOut;
	
	@Column(name="REMARKS")
	private String remarks;

	public int getAdditionalVisitorUnitTransactionId() {
		return additionalVisitorUnitTransactionId;
	}

	public void setAdditionalVisitorUnitTransactionId(int additionalVisitorUnitTransactionId) {
		this.additionalVisitorUnitTransactionId = additionalVisitorUnitTransactionId;
	}

	public int getVisitorId() {
		return visitorId;
	}

	public void setVisitorId(int visitorId) {
		this.visitorId = visitorId;
	}

	public Long getAdditionalVisitorId() {
		return additionalVisitorId;
	}

	public void setAdditionalVisitorId(Long additionalVisitorId) {
		this.additionalVisitorId = additionalVisitorId;
	}

	public Date getDate() {
		return date;
	}

	public void setDate(Date date) {
		this.date = date;
	}

	public int getUnitID() {
		return unitID;
	}

	public void setUnitID(int unitID) {
		this.unitID = unitID;
	}

	public String getUnitStatus() {
		return unitStatus;
	}

	public void setUnitStatus(String unitStatus) {
		this.unitStatus = unitStatus;
	}

	public String getUnitCheckInAndCheckOut() {
		return unitCheckInAndCheckOut;
	}

	public void setUnitCheckInAndCheckOut(String unitCheckInAndCheckOut) {
		this.unitCheckInAndCheckOut = unitCheckInAndCheckOut;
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
		result = prime * result + ((additionalVisitorId == null) ? 0 : additionalVisitorId.hashCode());
		result = prime * result + additionalVisitorUnitTransactionId;
		result = prime * result + ((date == null) ? 0 : date.hashCode());
		result = prime * result + ((unitCheckInAndCheckOut == null) ? 0 : unitCheckInAndCheckOut.hashCode());
		result = prime * result + unitID;
		result = prime * result + ((unitStatus == null) ? 0 : unitStatus.hashCode());
		result = prime * result + visitorId;
		result = prime * result + ((remarks == null) ? 0 : remarks.hashCode());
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
		AdditionalVisitorUnitTransaction other = (AdditionalVisitorUnitTransaction) obj;
		if (additionalVisitorId == null) {
			if (other.additionalVisitorId != null)
				return false;
		} else if (!additionalVisitorId.equals(other.additionalVisitorId))
			return false;
		if (additionalVisitorUnitTransactionId != other.additionalVisitorUnitTransactionId)
			return false;
		if (date == null) {
			if (other.date != null)
				return false;
		} else if (!date.equals(other.date))
			return false;
		if (unitCheckInAndCheckOut == null) {
			if (other.unitCheckInAndCheckOut != null)
				return false;
		} else if (!unitCheckInAndCheckOut.equals(other.unitCheckInAndCheckOut))
			return false;
		if (unitID != other.unitID)
			return false;
		if (unitStatus == null) {
			if (other.unitStatus != null)
				return false;
		} else if (!unitStatus.equals(other.unitStatus))
			return false;
		if (visitorId != other.visitorId)
			return false;
		if (remarks == null) {
			if (other.remarks != null)
				return false;
		} else if (!remarks.equals(other.remarks))
			return false;
		
		return true;
	}

	@Override
	public String toString() {
		return "AdditionalVisitorUnitTransaction [additionalVisitorUnitTransactionId="
				+ additionalVisitorUnitTransactionId + ", visitorId=" + visitorId + ", additionalVisitorId="
				+ additionalVisitorId + ", date=" + date + ", unitID=" + unitID + ", unitStatus=" + unitStatus
				+ ", unitCheckInAndCheckOut=" + unitCheckInAndCheckOut + ",remarks="+ remarks +"]";
	}

		
	
}
