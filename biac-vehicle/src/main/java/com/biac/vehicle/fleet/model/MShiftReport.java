package com.biac.vehicle.fleet.model;

public class MShiftReport {

	private String UnitName;
	
	private String TotalVehicles;
	
	private String INTransit;
	
	private String INCount;

	private String InPercentage;

	public MShiftReport(String unitName, String totalVehicles, String iNTransit, String iNCount, String inPercentage) {
		super();
		UnitName = unitName;
		TotalVehicles = totalVehicles;
		INTransit = iNTransit;
		INCount = iNCount;
		InPercentage = inPercentage;
	}

	public String getUnitName() {
		return UnitName;
	}

	public void setUnitName(String unitName) {
		UnitName = unitName;
	}

	public String getTotalVehicles() {
		return TotalVehicles;
	}

	public void setTotalVehicles(String totalVehicles) {
		TotalVehicles = totalVehicles;
	}

	public String getINTransit() {
		return INTransit;
	}

	public void setINTransit(String iNTransit) {
		INTransit = iNTransit;
	}

	public String getINCount() {
		return INCount;
	}

	public void setINCount(String iNCount) {
		INCount = iNCount;
	}

	public String getInPercentage() {
		return InPercentage;
	}

	public void setInPercentage(String inPercentage) {
		InPercentage = inPercentage;
	}
	
}
