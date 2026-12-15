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
@Table(name="PASS_GENERATION_SCHEDULE_TBL")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "passGenerationScheduleId")

public class PassGenerationSchedule implements Serializable{
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "PASS_GENERATION_SCHEDULE_ID")
	private int passGenerationScheduleId;
	
	@Column(name = "PASS_GENERATION_ID")
	private int passGenerationId;
	
	@Column(name = "CHECKIN_TIME")
	private String checkInTime;
	
	@Column(name = "CHECKOUT_TIME")
	private String checkOutTime;
	
	@JsonFormat(pattern="yyyy-MM-dd")
	@Temporal(TemporalType.DATE)
	@Column(name="FROM_DATE")
	private Date fromDate;
	
	@JsonFormat(pattern="yyyy-MM-dd")
	@Temporal(TemporalType.DATE)
	@Column(name="TO_DATE")
	private Date toDate;
	
	@Column(name="UNIT_ID")
	private int unitID;
	
	@Column(name = "GATEPASS_CHECKIN")
	private String gatePassCheckIn;
	
	@Column(name = "GATEPASS_CHECKOUT")
	private String gatePassCheckOut;
	
	@Column(name = "GATEPASS_STATUS")
	private String gatePassStatus;
	
	@Column(name = "UNIT_CHECKIN")
	private String unitCheckIn;
	
	@Column(name = "UNIT_CHECKOUT")
	private String unitCheckOut;
	
	@Column(name = "UNIT_STATUS")
	private String unitStatus;

	public int getPassGenerationScheduleId() {
		return passGenerationScheduleId;
	}

	public void setPassGenerationScheduleId(int passGenerationScheduleId) {
		this.passGenerationScheduleId = passGenerationScheduleId;
	}

	public int getPassGenerationId() {
		return passGenerationId;
	}

	public void setPassGenerationId(int passGenerationId) {
		this.passGenerationId = passGenerationId;
	}

	public String getCheckInTime() {
		return checkInTime;
	}

	public void setCheckInTime(String checkInTime) {
		this.checkInTime = checkInTime;
	}

	public String getCheckOutTime() {
		return checkOutTime;
	}

	public void setCheckOutTime(String checkOutTime) {
		this.checkOutTime = checkOutTime;
	}

	public int getUnitID() {
		return unitID;
	}

	public void setUnitID(int unitID) {
		this.unitID = unitID;
	}

	public String getGatePassCheckIn() {
		return gatePassCheckIn;
	}

	public void setGatePassCheckIn(String gatePassCheckIn) {
		this.gatePassCheckIn = gatePassCheckIn;
	}

	public String getGatePassCheckOut() {
		return gatePassCheckOut;
	}

	public void setGatePassCheckOut(String gatePassCheckOut) {
		this.gatePassCheckOut = gatePassCheckOut;
	}

	public String getGatePassStatus() {
		return gatePassStatus;
	}

	public void setGatePassStatus(String gatePassStatus) {
		this.gatePassStatus = gatePassStatus;
	}

	public String getUnitCheckIn() {
		return unitCheckIn;
	}

	public void setUnitCheckIn(String unitCheckIn) {
		this.unitCheckIn = unitCheckIn;
	}

	public String getUnitCheckOut() {
		return unitCheckOut;
	}

	public void setUnitCheckOut(String unitCheckOut) {
		this.unitCheckOut = unitCheckOut;
	}

	public String getUnitStatus() {
		return unitStatus;
	}

	public void setUnitStatus(String unitStatus) {
		this.unitStatus = unitStatus;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((checkInTime == null) ? 0 : checkInTime.hashCode());
		result = prime * result + ((checkOutTime == null) ? 0 : checkOutTime.hashCode());
		result = prime * result + ((gatePassCheckIn == null) ? 0 : gatePassCheckIn.hashCode());
		result = prime * result + ((gatePassCheckOut == null) ? 0 : gatePassCheckOut.hashCode());
		result = prime * result + ((gatePassStatus == null) ? 0 : gatePassStatus.hashCode());
		result = prime * result + passGenerationId;
		result = prime * result + passGenerationScheduleId;
		result = prime * result + ((unitCheckIn == null) ? 0 : unitCheckIn.hashCode());
		result = prime * result + ((unitCheckOut == null) ? 0 : unitCheckOut.hashCode());
		result = prime * result + unitID;
		result = prime * result + ((unitStatus == null) ? 0 : unitStatus.hashCode());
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
		PassGenerationSchedule other = (PassGenerationSchedule) obj;
		if (checkInTime == null) {
			if (other.checkInTime != null)
				return false;
		} else if (!checkInTime.equals(other.checkInTime))
			return false;
		if (checkOutTime == null) {
			if (other.checkOutTime != null)
				return false;
		} else if (!checkOutTime.equals(other.checkOutTime))
			return false;
		if (gatePassCheckIn == null) {
			if (other.gatePassCheckIn != null)
				return false;
		} else if (!gatePassCheckIn.equals(other.gatePassCheckIn))
			return false;
		if (gatePassCheckOut == null) {
			if (other.gatePassCheckOut != null)
				return false;
		} else if (!gatePassCheckOut.equals(other.gatePassCheckOut))
			return false;
		if (gatePassStatus == null) {
			if (other.gatePassStatus != null)
				return false;
		} else if (!gatePassStatus.equals(other.gatePassStatus))
			return false;
		if (passGenerationId != other.passGenerationId)
			return false;
		if (passGenerationScheduleId != other.passGenerationScheduleId)
			return false;
		if (unitCheckIn == null) {
			if (other.unitCheckIn != null)
				return false;
		} else if (!unitCheckIn.equals(other.unitCheckIn))
			return false;
		if (unitCheckOut == null) {
			if (other.unitCheckOut != null)
				return false;
		} else if (!unitCheckOut.equals(other.unitCheckOut))
			return false;
		if (unitID != other.unitID)
			return false;
		if (unitStatus == null) {
			if (other.unitStatus != null)
				return false;
		} else if (!unitStatus.equals(other.unitStatus))
			return false;
		return true;
	}

	@Override
	public String toString() {
		return "PassGenerationSchedule [passGenerationScheduleId=" + passGenerationScheduleId + ", passGenerationId="
				+ passGenerationId + ", checkInTime=" + checkInTime + ", checkOutTime=" + checkOutTime + ", unitID="
				+ unitID + ", gatePassCheckIn=" + gatePassCheckIn + ", gatePassCheckOut=" + gatePassCheckOut
				+ ", gatePassStatus=" + gatePassStatus + ", unitCheckIn=" + unitCheckIn + ", unitCheckOut="
				+ unitCheckOut + ", unitStatus=" + unitStatus + "]";
	}
	
	
}
