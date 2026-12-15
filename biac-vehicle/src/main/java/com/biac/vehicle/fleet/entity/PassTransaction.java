package com.biac.vehicle.fleet.entity;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.ColumnResult;
import javax.persistence.ConstructorResult;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SqlResultSetMapping;
import javax.persistence.SqlResultSetMappings;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import com.biac.vehicle.fleet.model.MPassEntryDt;
import com.biac.vehicle.fleet.model.MUnitMaster;
import com.biac.vehicle.fleet.model.PassRequestBarCode;
import com.biac.vehicle.fleet.model.PassTabRequest;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;


@Entity

@Table(name="PASS_TRANSACTION_TBL")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "passTransactionId")
public class PassTransaction implements Serializable {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "PASS_TRANSACTION_ID")
	private int passTransactionId;
	
	@Column(name="PASS_ID")
	private int passId;
	
	@Column(name = "DATE")
	@JsonFormat(pattern = "yyyy-MM-dd")
	@Temporal(TemporalType.DATE)
	private Date date;
	
	@Column(name = "GATE_STATUS")
	private String gateStatus;
	
	@Column(name = "GATE_CHECKIN_AND_CHECKOUT")
	private String gateCheckInAndCheckOut;
	
//	@Column(name = "GATE_CHECKOUT")
//	private String gateCheckOut;
//	
	@Column(name = "UNIT_ID")
	private int unitID;

	@Column(name = "UNIT_STATUS")
	private String unitStatus;
	
	@Column(name = "UNIT_CHECKIN_AND_CHECKOUT")
	private String unitCheckInAndCheckOut;
	
//	@Column(name = "UNIT_CHECKOUT")
//	private String unitCheckOut;

	@Column(name = "PASS_GENERATION_SCHEDULE_ID")
	private int passGenerationScheduleId;
	
	@Column(name = "PASS_FOR")
	private int passFor;

	public int getPassTransactionId() {
		return passTransactionId;
	}

	public void setPassTransactionId(int passTransactionId) {
		this.passTransactionId = passTransactionId;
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
		result = prime * result + ((gateCheckInAndCheckOut == null) ? 0 : gateCheckInAndCheckOut.hashCode());
		result = prime * result + ((gateStatus == null) ? 0 : gateStatus.hashCode());
		result = prime * result + passGenerationScheduleId;
		result = prime * result + passId;
		result = prime * result + passTransactionId;
		result = prime * result + ((unitCheckInAndCheckOut == null) ? 0 : unitCheckInAndCheckOut.hashCode());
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
		PassTransaction other = (PassTransaction) obj;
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
		
		if (passGenerationScheduleId != other.passGenerationScheduleId)
			return false;
		if (passId != other.passId)
			return false;
		if (passFor != other.passFor)
			return false;
		if (passTransactionId != other.passTransactionId)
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
		return true;
	}

	@Override
	public String toString() {
		return "PassTransaction [passTransactionId=" + passTransactionId + ",passFor=" + passFor + ", passId=" + passId + ", date=" + date
				+ ", gateStatus=" + gateStatus + ", gateCheckInAndCheckOut=" + gateCheckInAndCheckOut + ", unitID="
				+ unitID + ", unitStatus=" + unitStatus + ", unitCheckInAndCheckOut=" + unitCheckInAndCheckOut
				+ ", passGenerationScheduleId=" + passGenerationScheduleId + "]";
	}

	
}
