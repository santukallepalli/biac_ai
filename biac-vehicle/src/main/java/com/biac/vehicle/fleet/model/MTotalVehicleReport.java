package com.biac.vehicle.fleet.model;

public class MTotalVehicleReport {
	
	private String vehicleID;
	
	private String Vehicle;
	
	private String INOutCount;

	public MTotalVehicleReport(String vehicleID, String vehicle, String iNOutCount) {
		super();
		this.vehicleID = vehicleID;
		Vehicle = vehicle;
		INOutCount = iNOutCount;
	}

	public String getVehicleID() {
		return vehicleID;
	}

	public void setVehicleID(String vehicleID) {
		this.vehicleID = vehicleID;
	}

	public String getVehicle() {
		return Vehicle;
	}

	public void setVehicle(String vehicle) {
		Vehicle = vehicle;
	}

	public String getINOutCount() {
		return INOutCount;
	}

	public void setINOutCount(String iNOutCount) {
		INOutCount = iNOutCount;
	}
	
	

}
