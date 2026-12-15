package com.biac.vehicle.fleet.model;

public class MEmployeeRequest {

	private String ID;
	
	private String RouteNo;
	
	private String VehicleNo;

	public MEmployeeRequest(String iD, String routeNo,String vehicleNo) {
		super();
		ID = iD;
		RouteNo = routeNo;
		VehicleNo=vehicleNo;
	}

	public String getID() {
		return ID;
	}

	public void setID(String iD) {
		ID = iD;
	}

	public String getRouteNo() {
		return RouteNo;
	}

	public void setRouteNo(String routeNo) {
		RouteNo = routeNo;
	}
	
	public String getVehicleNo() {
		return VehicleNo;
	}

	public void setVehicleNo(String vehicleNo) {
		VehicleNo = vehicleNo;
	}
	
	
}
