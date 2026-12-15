package com.biac.vehicle.fleet.model;

public class MDropDown {
	
	private String vehicleID;
	
	private String VehicleType;

	public MDropDown(String vehicleID, String vehicleType) {
		super();
		this.vehicleID = vehicleID;
		VehicleType = vehicleType;
	}

	public String getVehicleID() {
		return vehicleID;
	}

	public void setVehicleID(String vehicleID) {
		this.vehicleID = vehicleID;
	}

	public String getVehicleType() {
		return VehicleType;
	}

	public void setVehicleType(String vehicleType) {
		VehicleType = vehicleType;
	}
	
	

}
