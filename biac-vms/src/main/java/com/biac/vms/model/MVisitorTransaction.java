package com.biac.vms.model;

public class MVisitorTransaction {
	
	
	private String Name;
	

	private String Date;

	private String Status;

	private String InOutTime;

	public MVisitorTransaction(String name, String date, String status, String inOutTime) {
		super();
		Name = name;
		Date = date;
		Status = status;
		InOutTime = inOutTime;
	}

	public String getName() {
		return Name;
	}

	public void setName(String name) {
		Name = name;
	}

	public String getDate() {
		return Date;
	}

	public void setDate(String date) {
		Date = date;
	}

	public String getStatus() {
		return Status;
	}

	public void setStatus(String status) {
		Status = status;
	}

	public String getInOutTime() {
		return InOutTime;
	}

	public void setInOutTime(String inOutTime) {
		InOutTime = inOutTime;
	}

	


}
