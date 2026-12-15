package com.biac.vehicle.fleet.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;

@Entity
@Table(name="MULTI_UNITPASS_TBL")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "multiUnitPassId")

public class MultiUnitPass {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "MULTI_UNITPASS_ID")
	private int multiUnitPassId;
	
	@Column(name = "PASSFOR")
	private String passFor;
	
	@Column(name="UNIT_ID")
	private int unitID;

	@Column(name="PASS_ID")
	private int passId;

	public int getMultiUnitPassId() {
		return multiUnitPassId;
	}

	public void setMultiUnitPassId(int multiUnitPassId) {
		this.multiUnitPassId = multiUnitPassId;
	}

	public String getPassFor() {
		return passFor;
	}

	public void setPassFor(String passFor) {
		this.passFor = passFor;
	}

	public int getUnitID() {
		return unitID;
	}

	public void setUnitID(int unitID) {
		this.unitID = unitID;
	}

	public int getPassId() {
		return passId;
	}

	public void setPassId(int passId) {
		this.passId = passId;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + multiUnitPassId;
		result = prime * result + ((passFor == null) ? 0 : passFor.hashCode());
		result = prime * result + passId;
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
		MultiUnitPass other = (MultiUnitPass) obj;
		if (multiUnitPassId != other.multiUnitPassId)
			return false;
		if (passFor == null) {
			if (other.passFor != null)
				return false;
		} else if (!passFor.equals(other.passFor))
			return false;
		if (passId != other.passId)
			return false;
		if (unitID != other.unitID)
			return false;
		return true;
	}

	@Override
	public String toString() {
		return "MultiUnitPass [multiUnitPassId=" + multiUnitPassId + ", passFor=" + passFor + ", unitID=" + unitID
				+ ", passId=" + passId + "]";
	}
	
	

}
