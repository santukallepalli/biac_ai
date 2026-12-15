package com.biac.vehicle.fleet.model;

public class MUnitPassTransaction {

	
	private int passFor; 

	
	private int passId;

	private int UnitID ;

	private String unitgateStatus;

	public MUnitPassTransaction(int passFor, int passId, int unitID, String unitgateStatus) {
		super();
		this.passFor = passFor;
		this.passId = passId;
		UnitID = unitID;
		this.unitgateStatus = unitgateStatus;
	}
	
	public int getPassFor() {
		return passFor;
	}

	public void setPassFor(int passFor) {
		this.passFor = passFor;
	}

	public int getPassId() {
		return passId;
	}

	public void setPassId(int passId) {
		this.passId = passId;
	}

	public int getUnitID() {
		return UnitID;
	}

	public void setUnitID(int unitID) {
		UnitID = unitID;
	}

	public String getUnitgateStatus() {
		return unitgateStatus;
	}

	public void setUnitgateStatus(String unitgateStatus) {
		this.unitgateStatus = unitgateStatus;
	}

}
