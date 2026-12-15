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
@Table(name = "ADDITIONAL_VISITOR_GATE_TRANSACTION_TBL")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "additionalVisitorGateTransactionId")
public class AdditionalVisitorGateTransaction implements Serializable {

	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ADDITIONAL_VISITOR_GATE_TRANSACTION_ID")
	private int additionalVisitorGateTransactionId;
	
	@Column(name = "VISITOR_ID")
	private int visitorId;
	
	@Column(name="ADDITIONAL_VISITOR_ID")
	private Long additionalVisitorId;
	
	@Column(name = "DATE")
	@JsonFormat(pattern = "yyyy-MM-dd")
	@Temporal(TemporalType.DATE)
	private Date date;
	
	@Column(name = "GATE_STATUS")
	private String gateStatus;
	
	@Column(name = "GATE_CHECKIN_AND_CHECKOUT")
	private String gateCheckInAndCheckOut;
	
	@Column(name = "UNIT_ID")
	private int unitID;

	public int getAdditionalVisitorGateTransactionId() {
		return additionalVisitorGateTransactionId;
	}

	public void setAdditionalVisitorGateTransactionId(int additionalVisitorGateTransactionId) {
		this.additionalVisitorGateTransactionId = additionalVisitorGateTransactionId;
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

	public String getGateStatus() {
		return gateStatus;
	}

	public void setGateStatus(String gateStatus) {
		this.gateStatus = gateStatus;
	}

	public String getGateCheckInAndCheckOut() {
		return gateCheckInAndCheckOut;
	}

	public void setGateCheckInAndCheckOut(String gateCheckInAndCheckOut) {
		this.gateCheckInAndCheckOut = gateCheckInAndCheckOut;
	}

	public int getUnitID() {
		return unitID;
	}

	public void setUnitID(int unitID) {
		this.unitID = unitID;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + additionalVisitorGateTransactionId;
		result = prime * result + ((additionalVisitorId == null) ? 0 : additionalVisitorId.hashCode());
		result = prime * result + ((date == null) ? 0 : date.hashCode());
		result = prime * result + ((gateCheckInAndCheckOut == null) ? 0 : gateCheckInAndCheckOut.hashCode());
		result = prime * result + ((gateStatus == null) ? 0 : gateStatus.hashCode());
		result = prime * result + unitID;
		result = prime * result + visitorId;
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
		AdditionalVisitorGateTransaction other = (AdditionalVisitorGateTransaction) obj;
		if (additionalVisitorGateTransactionId != other.additionalVisitorGateTransactionId)
			return false;
		if (additionalVisitorId == null) {
			if (other.additionalVisitorId != null)
				return false;
		} else if (!additionalVisitorId.equals(other.additionalVisitorId))
			return false;
		if (date == null) {
			if (other.date != null)
				return false;
		} else if (!date.equals(other.date))
			return false;
		if (gateCheckInAndCheckOut == null) {
			if (other.gateCheckInAndCheckOut != null)
				return false;
		} else if (!gateCheckInAndCheckOut.equals(other.gateCheckInAndCheckOut))
			return false;
		if (gateStatus == null) {
			if (other.gateStatus != null)
				return false;
		} else if (!gateStatus.equals(other.gateStatus))
			return false;
		if (unitID != other.unitID)
			return false;
		if (visitorId != other.visitorId)
			return false;
		return true;
	}

	@Override
	public String toString() {
		return "AdditionalVisitorGateTransaction [additionalVisitorGateTransactionId="
				+ additionalVisitorGateTransactionId + ", visitorId=" + visitorId + ", additionalVisitorId="
				+ additionalVisitorId + ", date=" + date + ", gateStatus=" + gateStatus + ", gateCheckInAndCheckOut="
				+ gateCheckInAndCheckOut + ", unitID=" + unitID + "]";
	}

	
	
	
}
