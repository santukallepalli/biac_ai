package com.biac.vehicle.fleet.model;

public class MUnitRouteRequest {

	private String UnitName;
	
	private String RouteNumbers;
	
	private String INCount;
	
	private String InPrecentage;

	public MUnitRouteRequest(String unitName, String routeNumbers, String iNCount, String inPrecentage) {
		super();
		UnitName = unitName;
		RouteNumbers = routeNumbers;
		INCount = iNCount;
		InPrecentage = inPrecentage;
	}

	public String getUnitName() {
		return UnitName;
	}

	public void setUnitName(String unitName) {
		UnitName = unitName;
	}

	public String getRouteNumbers() {
		return RouteNumbers;
	}

	public void setRouteNumbers(String routeNumbers) {
		RouteNumbers = routeNumbers;
	}

	public String getINCount() {
		return INCount;
	}

	public void setINCount(String iNCount) {
		INCount = iNCount;
	}

	public String getInPrecentage() {
		return InPrecentage;
	}

	public void setInPrecentage(String inPrecentage) {
		InPrecentage = inPrecentage;
	}
	
	

		
	
}
