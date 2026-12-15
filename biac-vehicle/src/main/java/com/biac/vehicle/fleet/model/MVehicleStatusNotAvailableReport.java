package com.biac.vehicle.fleet.model;

public class MVehicleStatusNotAvailableReport {

    private String VehicleNo;
	
	private String RouteNo;
	
	private String VehicleID;
	
	private String	DeptID;

	public MVehicleStatusNotAvailableReport(String vehicleNo, String routeNo, String vehicleID, String deptID) {
		super();
		VehicleNo = vehicleNo;
		RouteNo = routeNo;
		VehicleID = vehicleID;
		DeptID = deptID;
	}

	public String getVehicleNo() {
		return VehicleNo;
	}

	public void setVehicleNo(String vehicleNo) {
		VehicleNo = vehicleNo;
	}

	public String getRouteNo() {
		return RouteNo;
	}

	public void setRouteNo(String routeNo) {
		RouteNo = routeNo;
	}

	public String getVehicleID() {
		return VehicleID;
	}

	public void setVehicleID(String vehicleID) {
		VehicleID = vehicleID;
	}

	public String getDeptID() {
		return DeptID;
	}

	public void setDeptID(String deptID) {
		DeptID = deptID;
	}

		
	
}
