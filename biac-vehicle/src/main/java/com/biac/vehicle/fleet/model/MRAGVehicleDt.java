package com.biac.vehicle.fleet.model;

public class MRAGVehicleDt {

	
	 private int RouteID; 

	 public MRAGVehicleDt(int routeID, String routeNo, String unitName, int unitID, String registrationNumber,
			String model) {
		super();
		RouteID = routeID;
		RouteNo = routeNo;
		UnitName = unitName;
		UnitID = unitID;
		RegistrationNumber = registrationNumber;
		Model = model;
	}

	private String RouteNo; 

	 private String UnitName; 

	 private int UnitID ;

	 private String  RegistrationNumber;

	 private String Model ;

	public int getRouteID() {
		return RouteID;
	}

	public void setRouteID(int routeID) {
		this.RouteID = routeID;
	}

	public String getRouteNo() {
		return RouteNo;
	}

	public void setRouteNo(String routeNo) {
		this.RouteNo = routeNo;
	}

	public String getUnitName() {
		return UnitName;
	}

	public void setUnitName(String unitName) {
		this.UnitName = unitName;
	}

	public int getUnitID() {
		return UnitID;
	}

	public void setUnitID(int unitID) {
		this.UnitID = unitID;
	}

	public String getRegistrationNumber() {
		return RegistrationNumber;
	}

	public void setRegistrationNumber(String registrationNumber) {
		this.RegistrationNumber = registrationNumber;
	}

	public String getModel() {
		return Model;
	}

	public void setModel(String model) {
		this.Model = model;
	}
     
     
}
