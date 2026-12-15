package com.biac.vehicle.fleet.entity;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name="VEHICLE_TRANSACTION_TBL")
public class VehicleTransaction implements Serializable {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name="TRANSACTION_ID")
	private int transactionId;
	
	@Column(name="GATE_ID")
	private int gateId;
	
	@Column(name="DATE")
	private String date;
	
	@Column(name="SHIFT_STARTTIME")
	private String shiftStartTime;
	
	@Column(name="SHIFT_ENDTIME")
	private String shiftEndTime;
	
	@Column(name="UNIT_ID")
	private int unitId;

	
	
	public int getTransactionId() {
		return transactionId;
	}

	public void setTransactionId(int transactionId) {
		this.transactionId = transactionId;
	}

	public int getGateId() {
		return gateId;
	}

	public void setGateId(int gateId) {
		this.gateId = gateId;
	}

	public String getDate() {
		return date;
	}

	public void setDate(String date) {
		this.date = date;
	}

	public String getShiftStartTime() {
		return shiftStartTime;
	}

	public void setShiftStartTime(String shiftStartTime) {
		this.shiftStartTime = shiftStartTime;
	}

	public String getShiftEndTime() {
		return shiftEndTime;
	}

	public void setShiftEndTime(String shiftEndTime) {
		this.shiftEndTime = shiftEndTime;
	}

	public int getUnitId() {
		return unitId;
	}

	public void setUnitId(int unitId) {
		this.unitId = unitId;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((date == null) ? 0 : date.hashCode());
		result = prime * result + gateId;
		result = prime * result + ((shiftEndTime == null) ? 0 : shiftEndTime.hashCode());
		result = prime * result + ((shiftStartTime == null) ? 0 : shiftStartTime.hashCode());
		result = prime * result + transactionId;
		result = prime * result + unitId;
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
		VehicleTransaction other = (VehicleTransaction) obj;
		if (date == null) {
			if (other.date != null)
				return false;
		} else if (!date.equals(other.date))
			return false;
		if (gateId != other.gateId)
			return false;
		if (shiftEndTime == null) {
			if (other.shiftEndTime != null)
				return false;
		} else if (!shiftEndTime.equals(other.shiftEndTime))
			return false;
		if (shiftStartTime == null) {
			if (other.shiftStartTime != null)
				return false;
		} else if (!shiftStartTime.equals(other.shiftStartTime))
			return false;
		if (transactionId != other.transactionId)
			return false;
		if (unitId != other.unitId)
			return false;
		return true;
	}

	@Override
	public String toString() {
		return "VehicleTransaction [transactionId=" + transactionId + ", gateId=" + gateId + ", date=" + date
				+ ", shiftStartTime=" + shiftStartTime + ", shiftEndTime=" + shiftEndTime + ", unitId=" + unitId + "]";
	}

	
	

}
