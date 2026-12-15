package com.biac.vehicle.fleet.model;

public class MShiftAVehicleStatusReportModel {

	private String UnitName;
	
	private int TotalVehicles;
	
	private int InAndOut;
	
	private float InAndOutPercentage;

	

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

	public int getInAndOut() {
		return InAndOut;
	}

	public void setInAndOut(int inAndOut) {
		InAndOut = inAndOut;
	}

	public float getInAndOutPercentage() {
		return InAndOutPercentage;
	}

	public void setInAndOutPercentage(float inAndOutPercentage) {
		InAndOutPercentage = inAndOutPercentage;
	}

			
	
	
}
