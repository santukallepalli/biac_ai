package com.biac.vehicle.fleet.model;

public class MVehicleStatusReportDaily {

	private String VehicleNo;
	
	private String RouteNo;
	
	private String MorningShiftIn;
	
	private String MorningShiftInTime;
	
	private String MorningShiftOut;
	
	private String MorningShiftOutTime;
	
	private String AfternoonShiftIn;
	
	private String AfternoonShiftInTime;
	
	private String AfternoonShiftOut;
	
	private String AfternoonShiftOutTime;
	
	private String EveningShiftIn;
	
	private String EveningShiftInTime;
	
	private String EveningShiftOut;
	
	private String EveningShiftOutTime;
	
	private String Remarks;
	
	private int VehicleRegId;
	
	private int UnitID;
	
	private String shiftDate;

	public MVehicleStatusReportDaily(String vehicleNo, String routeNo, String morningShiftIn, String morningShiftInTime,
			String morningShiftOut, String morningShiftOutTime, String afternoonShiftIn, String afternoonShiftInTime,
			String afternoonShiftOut, String afternoonShiftOutTime, String eveningShiftIn, String eveningShiftInTime,
			String eveningShiftOut, String eveningShiftOutTime, String remarks, int vehicleRegId, int unitID,
			String shiftDate) {
		super();
		VehicleNo = vehicleNo;
		RouteNo = routeNo;
		MorningShiftIn = morningShiftIn;
		MorningShiftInTime = morningShiftInTime;
		MorningShiftOut = morningShiftOut;
		MorningShiftOutTime = morningShiftOutTime;
		AfternoonShiftIn = afternoonShiftIn;
		AfternoonShiftInTime = afternoonShiftInTime;
		AfternoonShiftOut = afternoonShiftOut;
		AfternoonShiftOutTime = afternoonShiftOutTime;
		EveningShiftIn = eveningShiftIn;
		EveningShiftInTime = eveningShiftInTime;
		EveningShiftOut = eveningShiftOut;
		EveningShiftOutTime = eveningShiftOutTime;
		Remarks = remarks;
		VehicleRegId = vehicleRegId;
		UnitID = unitID;
		this.shiftDate = shiftDate;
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

	public String getMorningShiftIn() {
		return MorningShiftIn;
	}

	public void setMorningShiftIn(String morningShiftIn) {
		MorningShiftIn = morningShiftIn;
	}

	public String getMorningShiftInTime() {
		return MorningShiftInTime;
	}

	public void setMorningShiftInTime(String morningShiftInTime) {
		MorningShiftInTime = morningShiftInTime;
	}

	public String getMorningShiftOut() {
		return MorningShiftOut;
	}

	public void setMorningShiftOut(String morningShiftOut) {
		MorningShiftOut = morningShiftOut;
	}

	public String getMorningShiftOutTime() {
		return MorningShiftOutTime;
	}

	public void setMorningShiftOutTime(String morningShiftOutTime) {
		MorningShiftOutTime = morningShiftOutTime;
	}

	public String getAfternoonShiftIn() {
		return AfternoonShiftIn;
	}

	public void setAfternoonShiftIn(String afternoonShiftIn) {
		AfternoonShiftIn = afternoonShiftIn;
	}

	public String getAfternoonShiftInTime() {
		return AfternoonShiftInTime;
	}

	public void setAfternoonShiftInTime(String afternoonShiftInTime) {
		AfternoonShiftInTime = afternoonShiftInTime;
	}

	public String getAfternoonShiftOut() {
		return AfternoonShiftOut;
	}

	public void setAfternoonShiftOut(String afternoonShiftOut) {
		AfternoonShiftOut = afternoonShiftOut;
	}

	public String getAfternoonShiftOutTime() {
		return AfternoonShiftOutTime;
	}

	public void setAfternoonShiftOutTime(String afternoonShiftOutTime) {
		AfternoonShiftOutTime = afternoonShiftOutTime;
	}

	public String getEveningShiftIn() {
		return EveningShiftIn;
	}

	public void setEveningShiftIn(String eveningShiftIn) {
		EveningShiftIn = eveningShiftIn;
	}

	public String getEveningShiftInTime() {
		return EveningShiftInTime;
	}

	public void setEveningShiftInTime(String eveningShiftInTime) {
		EveningShiftInTime = eveningShiftInTime;
	}

	public String getEveningShiftOut() {
		return EveningShiftOut;
	}

	public void setEveningShiftOut(String eveningShiftOut) {
		EveningShiftOut = eveningShiftOut;
	}

	public String getEveningShiftOutTime() {
		return EveningShiftOutTime;
	}

	public void setEveningShiftOutTime(String eveningShiftOutTime) {
		EveningShiftOutTime = eveningShiftOutTime;
	}

	public String getRemarks() {
		return Remarks;
	}

	public void setRemarks(String remarks) {
		Remarks = remarks;
	}

	public int getVehicleRegId() {
		return VehicleRegId;
	}

	public void setVehicleRegId(int vehicleRegId) {
		VehicleRegId = vehicleRegId;
	}

	public int getUnitID() {
		return UnitID;
	}

	public void setUnitID(int unitID) {
		UnitID = unitID;
	}

	public String getShiftDate() {
		return shiftDate;
	}

	public void setShiftDate(String shiftDate) {
		this.shiftDate = shiftDate;
	}


	
	
	
}
