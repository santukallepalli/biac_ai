package com.biac.vehicle.fleet.model;

import java.util.Date;

public class MshiftWiseVehicleStatusReport {

	private String Unitname;
	
	private int TotalVehicles;
	
	private int InAndOut;
	
	private int InAndOutPercentage;

	public MshiftWiseVehicleStatusReport(String unitname, int totalVehicles, int inAndOut, int inAndOutPercentage) {
		super();
		Unitname = unitname;
		TotalVehicles = totalVehicles;
		InAndOut = inAndOut;
		InAndOutPercentage = inAndOutPercentage;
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

	public int getInAndOut() {
		return InAndOut;
	}

	public void setInAndOut(int inAndOut) {
		InAndOut = inAndOut;
	}

	public int getInAndOutPercentage() {
		return InAndOutPercentage;
	}

	public void setInAndOutPercentage(int inAndOutPercentage) {
		InAndOutPercentage = inAndOutPercentage;
	}
		
	
		
	
	
}
