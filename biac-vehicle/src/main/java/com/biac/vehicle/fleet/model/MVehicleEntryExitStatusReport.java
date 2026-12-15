package com.biac.vehicle.fleet.model;

public class MVehicleEntryExitStatusReport {

	private String UnitName;
	
	private String VehicleNumber;
	
	private String RouteNo;
	
	private String InAndOutTime;
	
	private String EmpID;
	
	private String Id;
	
	private String remarks;
	
   private String status;
	public MVehicleEntryExitStatusReport(String unitName, String vehicleNumber, String routeNo, String inAndOutTime,
			String empID, String id,String Remarks,String Status) {
		super();
		UnitName = unitName;
		VehicleNumber = vehicleNumber;
		RouteNo = routeNo;
		InAndOutTime = inAndOutTime;
		EmpID = empID;
		Id = id;
		remarks=Remarks;
		status=Status;
	}

	public String getUnitName() {
		return UnitName;
	}

	public void setUnitName(String unitName) {
		UnitName = unitName;
	}

	public String getVehicleNumber() {
		return VehicleNumber;
	}

	public void setVehicleNumber(String vehicleNumber) {
		VehicleNumber = vehicleNumber;
	}

	public String getRouteNo() {
		return RouteNo;
	}

	public void setRouteNo(String routeNo) {
		RouteNo = routeNo;
	}

	public String getInAndOutTime() {
		return InAndOutTime;
	}

	public void setInAndOutTime(String inAndOutTime) {
		InAndOutTime = inAndOutTime;
	}

	public String getEmpID() {
		return EmpID;
	}

	public void setEmpID(String empID) {
		EmpID = empID;
	}

	public String getId() {
		return Id;
	}

	public void setId(String id) {
		Id = id;
	}
	public String getremarks() {
		return remarks;
	}

	public void setremarks(String Remarks) {
		remarks = Remarks;
	}
	
	public String getstatus() {
		return status;
	}

	public void setstatus(String Status) {
		status = Status;
	}
	
}
