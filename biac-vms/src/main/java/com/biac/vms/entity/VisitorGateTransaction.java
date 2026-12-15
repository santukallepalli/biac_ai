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
@Table(name = "VISITOR_GATE_TRANSACTION_TBL")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "visitorGateTransactionId")
public class VisitorGateTransaction implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "VISITOR_GATE_TRANSACTION_ID")
	private int visitorGateTransactionId;
	
	@Column(name = "VISITOR_ID")
	private int visitorId;
	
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
	
	@Column(name="VISITING_SCHEDULE_ID")
	private Long visitingScheduleId;

	public int getVisitorGateTransactionId() {
		return visitorGateTransactionId;
	}

	public void setVisitorGateTransactionId(int visitorGateTransactionId) {
		this.visitorGateTransactionId = visitorGateTransactionId;
	}

	public int getVisitorId() {
		return visitorId;
	}

	public void setVisitorId(int visitorId) {
		this.visitorId = visitorId;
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

	public Long getVisitingScheduleId() {
		return visitingScheduleId;
	}

	public void setVisitingScheduleId(Long visitingScheduleId) {
		this.visitingScheduleId = visitingScheduleId;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((date == null) ? 0 : date.hashCode());
		result = prime * result + ((gateCheckInAndCheckOut == null) ? 0 : gateCheckInAndCheckOut.hashCode());
		result = prime * result + ((gateStatus == null) ? 0 : gateStatus.hashCode());
		result = prime * result + unitID;
		result = prime * result + ((visitingScheduleId == null) ? 0 : visitingScheduleId.hashCode());
		result = prime * result + visitorGateTransactionId;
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
		VisitorGateTransaction other = (VisitorGateTransaction) obj;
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
		if (visitingScheduleId == null) {
			if (other.visitingScheduleId != null)
				return false;
		} else if (!visitingScheduleId.equals(other.visitingScheduleId))
			return false;
		if (visitorGateTransactionId != other.visitorGateTransactionId)
			return false;
		if (visitorId != other.visitorId)
			return false;
		return true;
	}

	@Override
	public String toString() {
		return "VisitorGateTransaction [visitorGateTransactionId=" + visitorGateTransactionId + ", visitorId="
				+ visitorId + ", date=" + date + ", gateStatus=" + gateStatus + ", gateCheckInAndCheckOut="
				+ gateCheckInAndCheckOut + ", unitID=" + unitID + ", visitingScheduleId=" + visitingScheduleId + "]";
	}
	

	
	
}
