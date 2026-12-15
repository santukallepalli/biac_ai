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
@Table(name = "VISITOR_UNIT_TRANSACTION_TBL")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "visitorUnitTransactionId")
public class VisitorUnitTransaction implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "VISITOR_UNIT_TRANSACTION_ID")
	private int visitorUnitTransactionId;
	
	@Column(name = "VISITOR_ID")
	private int visitorId;
		
	@Column(name = "DATE")
	@JsonFormat(pattern = "yyyy-MM-dd")
	@Temporal(TemporalType.DATE)
	private Date date;
	
	@Column(name = "UNIT_ID")
	private int unitID;

	@Column(name = "UNITS_STATUS")
	private String unitSStatus;
	
	@Column(name = "UNIT_CHECKIN_AND_CHECKOUT")
	private String unitCheckInAndCheckOut;

	@Column(name="VISITING_SCHEDULE_ID")
	private Long visitingScheduleId;

	public int getVisitorUnitTransactionId() {
		return visitorUnitTransactionId;
	}

	public void setVisitorUnitTransactionId(int visitorUnitTransactionId) {
		this.visitorUnitTransactionId = visitorUnitTransactionId;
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

	public int getUnitID() {
		return unitID;
	}

	public void setUnitID(int unitID) {
		this.unitID = unitID;
	}

	public String getUnitSStatus() {
		return unitSStatus;
	}

	public void setUnitSStatus(String unitSStatus) {
		this.unitSStatus = unitSStatus;
	}

	public String getUnitCheckInAndCheckOut() {
		return unitCheckInAndCheckOut;
	}

	public void setUnitCheckInAndCheckOut(String unitCheckInAndCheckOut) {
		this.unitCheckInAndCheckOut = unitCheckInAndCheckOut;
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
		result = prime * result + ((unitCheckInAndCheckOut == null) ? 0 : unitCheckInAndCheckOut.hashCode());
		result = prime * result + unitID;
		result = prime * result + ((unitSStatus == null) ? 0 : unitSStatus.hashCode());
		result = prime * result + ((visitingScheduleId == null) ? 0 : visitingScheduleId.hashCode());
		result = prime * result + visitorId;
		result = prime * result + visitorUnitTransactionId;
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
		VisitorUnitTransaction other = (VisitorUnitTransaction) obj;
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
		if (unitSStatus == null) {
			if (other.unitSStatus != null)
				return false;
		} else if (!unitSStatus.equals(other.unitSStatus))
			return false;
		if (visitingScheduleId == null) {
			if (other.visitingScheduleId != null)
				return false;
		} else if (!visitingScheduleId.equals(other.visitingScheduleId))
			return false;
		if (visitorId != other.visitorId)
			return false;
		if (visitorUnitTransactionId != other.visitorUnitTransactionId)
			return false;
		return true;
	}

	@Override
	public String toString() {
		return "VisitorUnitTransaction [visitorUnitTransactionId=" + visitorUnitTransactionId + ", visitorId="
				+ visitorId + ", date=" + date + ", unitID=" + unitID + ", unitSStatus=" + unitSStatus
				+ ", unitCheckInAndCheckOut=" + unitCheckInAndCheckOut + ", visitingScheduleId=" + visitingScheduleId
				+ "]";
	}

	
	
	
}
