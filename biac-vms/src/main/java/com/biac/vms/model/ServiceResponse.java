package com.biac.vms.model;

public class ServiceResponse {
	
	public ServiceResponse() {
		super();
	}
	
	public ServiceResponse(String status, String message,String type) {
		super();
		this.status = status;
		this.message = message;
		this.type = type;
	}
	
	private String status;
	private String message;
	private String type;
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
	public String getType() {
		return type;
	}
	public void setType(String res) {
		this.type = res;
	}

}
