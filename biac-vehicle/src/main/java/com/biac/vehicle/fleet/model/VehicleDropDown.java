package com.biac.vehicle.fleet.model;

public class VehicleDropDown {

	private int VehicleId;
	
	private String VehicleNumber;

	public VehicleDropDown(int vehicleId, String vehicleNumber) {
		super();
		VehicleId = vehicleId;
		VehicleNumber = vehicleNumber;
	}

	public int getVehicleId() {
		return VehicleId;
	}

	public void setVehicleId(int vehicleId) {
		VehicleId = vehicleId;
	}

	public String getVehicleNumber() {
		return VehicleNumber;
	}

	public void setVehicleNumber(String vehicleNumber) {
		VehicleNumber = vehicleNumber;
	}
	
	
}
