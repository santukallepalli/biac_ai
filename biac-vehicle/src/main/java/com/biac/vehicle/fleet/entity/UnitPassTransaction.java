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
@Table(name="UNIT_PASS_TRANSACTION_TBL")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "unitpassTransactionId")
public class UnitPassTransaction implements Serializable {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "UNIT_PASS_TRANSACTION_ID")
	private int unitpassTransactionId;
	
	@Column(name="PASS_ID")
	private int passId;
	
	@Column(name = "DATE")
	@JsonFormat(pattern = "yyyy-MM-dd")
	@Temporal(TemporalType.DATE)
	private Date date;
	
	@Column(name = "UNIT_GATE_STATUS")
	private String unitgateStatus;
	
	@Column(name = "UNIT_GATE_CHECKIN_AND_CHECKOUT")
	private String unitgateCheckInAndCheckOut;
	
//	@Column(name = "GATE_CHECKOUT")
//	private String gateCheckOut;
//	
	@Column(name = "UNIT_ID")
	private int unitID;

		
//	@Column(name = "UNIT_CHECKOUT")
//	private String unitCheckOut;

	@Column(name = "PASS_GENERATION_SCHEDULE_ID")
	private int passGenerationScheduleId;
	
	@Column(name = "PASS_FOR")
	private int passFor;

	public int getUnitPassTransactionId() {
		return unitpassTransactionId;
	}

	public void setUnitPassTransactionId(int unitpassTransactionId) {
		this.unitpassTransactionId = unitpassTransactionId;
	}
	public int getpassFor() {
		return passFor;
	}

	public void setpassFor(int passFor) {
		this.passFor = passFor;
	}

	public int getPassId() {
		return passId;
	}

	public void setPassId(int passId) {
		this.passId = passId;
	}

	public Date getDate() {
		return date;
	}

	public void setDate(Date date) {
		this.date = date;
	}

	public String getUnitGateStatus() {
		return unitgateStatus;
	}

	public void setUnitGateStatus(String unitgateStatus) {
		this.unitgateStatus = unitgateStatus;
	}

	public String getUnitGateCheckInAndCheckOut() {
		return unitgateCheckInAndCheckOut;
	}

	public void setUnitGateCheckInAndCheckOut(String unitgateCheckInAndCheckOut) {
		this.unitgateCheckInAndCheckOut = unitgateCheckInAndCheckOut;
	}

	public int getUnitID() {
		return unitID;
	}

	public void setUnitID(int unitID) {
		this.unitID = unitID;
	}

	public int getPassGenerationScheduleId() {
		return passGenerationScheduleId;
	}

	public void setPassGenerationScheduleId(int passGenerationScheduleId) {
		this.passGenerationScheduleId = passGenerationScheduleId;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((date == null) ? 0 : date.hashCode());
		result = prime * result + ((unitgateCheckInAndCheckOut == null) ? 0 : unitgateCheckInAndCheckOut.hashCode());
		result = prime * result + ((unitgateStatus == null) ? 0 : unitgateStatus.hashCode());
		result = prime * result + passGenerationScheduleId;
		result = prime * result + passId;
		result = prime * result + unitpassTransactionId;
		result = prime * result + unitID;
	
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
		UnitPassTransaction other = (UnitPassTransaction) obj;
		if (date == null) {
			if (other.date != null)
				return false;
		} else if (!date.equals(other.date))
			return false;
		if (unitgateCheckInAndCheckOut == null) {
			if (other.unitgateCheckInAndCheckOut != null)
				return false;
		} else if (!unitgateCheckInAndCheckOut.equals(other.unitgateCheckInAndCheckOut))
			return false;
		if (unitgateStatus == null) {
			if (other.unitgateStatus != null)
				return false;
		} else if (!unitgateStatus.equals(other.unitgateStatus))
			return false;
		
		if (passGenerationScheduleId != other.passGenerationScheduleId)
			return false;
		if (passId != other.passId)
			return false;
		if (passFor != other.passFor)
			return false;
		if (unitpassTransactionId != other.unitpassTransactionId)
			return false;
		if (unitID != other.unitID)
			return false;
		
		return true;
	}

	@Override
	public String toString() {
		return "UnitPassTransaction [unitpassTransactionId=" + unitpassTransactionId + ",passFor=" + passFor + ", passId=" + passId + ", date=" + date
				+ ", unitgateStatus=" + unitgateStatus + ", unitgateCheckInAndCheckOut=" + unitgateCheckInAndCheckOut + ", unitID="
				+ unitID + ", passGenerationScheduleId=" + passGenerationScheduleId + "]";
	}

	
}
