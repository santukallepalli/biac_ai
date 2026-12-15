package com.biac.vehicle.fleet.model;

public class MOtherVehicleReport {

	private String Vendor;
	
	private String VehicleType;
	
	private String VehicleNumber;
	
	private String InOutTime;
	
	private String UnitName;

	public MOtherVehicleReport(String vendor, String vehicleType, String vehicleNumber, String inOutTime,String unitName) {
		super();
		Vendor = vendor;
		VehicleType = vehicleType;
		VehicleNumber = vehicleNumber;
		InOutTime = inOutTime;
		UnitName=unitName;
	}

	public String getVendor() {
		return Vendor;
	}

	public void setVendor(String vendor) {
		Vendor = vendor;
	}

	public String getVehicleType() {
		return VehicleType;
	}

	public void setVehicleType(String vehicleType) {
		VehicleType = vehicleType;
	}

	public String getVehicleNumber() {
		return VehicleNumber;
	}

	public void setVehicleNumber(String vehicleNumber) {
		VehicleNumber = vehicleNumber;
	}

	public String getInOutTime() {
		return InOutTime;
	}

	public void setInOutTime(String inOutTime) {
		InOutTime = inOutTime;
	}
	
	public String getUnitName() {
		return UnitName;
	}

	public void setUnitName(String unitName) {
		UnitName = unitName;
	}
	
	
}
