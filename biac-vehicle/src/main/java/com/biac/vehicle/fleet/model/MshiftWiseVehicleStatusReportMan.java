package com.biac.vehicle.fleet.model;

import java.util.Date;

public class MshiftWiseVehicleStatusReportMan {

	private int UnitID;
	
	private String Unitname;
	
	private int TotalVehicles;
	
	

	public int getUnitID() {
		return UnitID;
	}

	public void setUnitID(int unitID) {
		UnitID = unitID;
	}

	

	public String getUnitname() {
		return Unitname;
	}

	public void setUnitname(String unitname) {
		Unitname = unitname;
	}

	public int getTotalVehicles() {
		return TotalVehicles;
	}

	public void setTotalVehicles(int totalVehicles) {
		TotalVehicles = totalVehicles;
	}

	public MshiftWiseVehicleStatusReportMan(int unitID, String unitname, int totalVehicles) {
		super();
		UnitID = unitID;
		Unitname = unitname;
		TotalVehicles = totalVehicles;
	}

	
	
		
	
	
}
