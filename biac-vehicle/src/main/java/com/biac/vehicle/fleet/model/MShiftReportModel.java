package com.biac.vehicle.fleet.model;

public class MShiftReportModel {

	private String UnitName;
	
	private int TotalVehicles;
	
	private int INTransit;
	
	private int INCount;

	private float InPercentage;

	public String getUnitName() {
		return UnitName;
	}

	public void setUnitName(String unitName) {
		UnitName = unitName;
	}

	public int getTotalVehicles() {
		return TotalVehicles;
	}

	public void setTotalVehicles(int totalVehicles) {
		TotalVehicles = totalVehicles;
	}

	public int getINTransit() {
		return INTransit;
	}

	public void setINTransit(int iNTransit) {
		INTransit = iNTransit;
	}

	public int getINCount() {
		return INCount;
	}

	public void setINCount(int iNCount) {
		INCount = iNCount;
	}

	public float getInPercentage() {
		return InPercentage;
	}

	public void setInPercentage(float inPercentage) {
		InPercentage = inPercentage;
	}

	

	
	
}
