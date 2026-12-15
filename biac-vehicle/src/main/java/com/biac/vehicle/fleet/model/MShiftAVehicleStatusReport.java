package com.biac.vehicle.fleet.model;

public class MShiftAVehicleStatusReport {

	
	private String TotalVehicles;
	
	private String InAndOut;
	
	private String InAndOutPercentage;

	public MShiftAVehicleStatusReport(String totalVehicles, String inAndOut, String inAndOutPercentage) {
		super();
		TotalVehicles = totalVehicles;
		InAndOut = inAndOut;
		InAndOutPercentage = inAndOutPercentage;
	}

	public String getTotalVehicles() {
		return TotalVehicles;
	}

	public void setTotalVehicles(String totalVehicles) {
		TotalVehicles = totalVehicles;
	}

	public String getInAndOut() {
		return InAndOut;
	}

	public void setInAndOut(String inAndOut) {
		InAndOut = inAndOut;
	}

	public String getInAndOutPercentage() {
		return InAndOutPercentage;
	}

	public void setInAndOutPercentage(String inAndOutPercentage) {
		InAndOutPercentage = inAndOutPercentage;
	}

			
	
	
}
