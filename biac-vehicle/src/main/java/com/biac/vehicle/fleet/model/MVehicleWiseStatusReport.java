package com.biac.vehicle.fleet.model;

import java.util.Date;

public class MVehicleWiseStatusReport {

	private String RouteNo;
	
	private String Date;
	
	private String RegistrationNo;
	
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
	
	private int VehicleRegId;
	
	private int UnitID;
	
	private String fromDate;
	
	private String toDate;

	public MVehicleWiseStatusReport(String routeNo, String date, String registrationNo, String morningShiftIn,
			String morningShiftInTime, String morningShiftOut, String morningShiftOutTime, String afternoonShiftIn,
			String afternoonShiftInTime, String afternoonShiftOut, String afternoonShiftOutTime, String eveningShiftIn,
			String eveningShiftInTime, String eveningShiftOut, String eveningShiftOutTime, int vehicleRegId, int unitID,
			String fromDate, String toDate) {
		super();
		RouteNo = routeNo;
		Date = date;
		RegistrationNo = registrationNo;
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
		VehicleRegId = vehicleRegId;
		UnitID = unitID;
		this.fromDate = fromDate;
		this.toDate = toDate;
	}

	public String getRouteNo() {
		return RouteNo;
	}

	public void setRouteNo(String routeNo) {
		RouteNo = routeNo;
	}

	public String getDate() {
		return Date;
	}

	public void setDate(String date) {
		Date = date;
	}

	public String getRegistrationNo() {
		return RegistrationNo;
	}

	public void setRegistrationNo(String registrationNo) {
		RegistrationNo = registrationNo;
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

	public String getFromDate() {
		return fromDate;
	}

	public void setFromDate(String fromDate) {
		this.fromDate = fromDate;
	}

	public String getToDate() {
		return toDate;
	}

	public void setToDate(String toDate) {
		this.toDate = toDate;
	}
	



	
	
}
