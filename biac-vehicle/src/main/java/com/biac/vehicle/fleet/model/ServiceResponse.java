package com.biac.vehicle.fleet.model;

public class ServiceResponse {
	
	public ServiceResponse() {
		super();
	}
	
	public ServiceResponse(String status, String message) {
		super();
		this.status = status;
		this.message = message;
	}
	
	private String status;
	private String message;
	
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public String getMessage() {
		return message;
	}
	public void setMessage(String message) {
		this.message = message;
	}

}
