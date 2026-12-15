package com.biac.vehicle.fleet.model;

import java.util.Date;

public class MValidatieIdProof {
	
	public String Worker;
	
	
	public String Supervisior;
	
	public String Driver;
	
	public MValidatieIdProof(String worker, String supervisior, String driver) {
		super();
		this.Worker = worker;
		this.Supervisior = supervisior;
		this.Driver = driver;
		
	}
	
	
	public String getWorker() {
		return Worker;
	}

	public void setWorker(String worker) {
		Worker = worker;
	}

	public String getSupervisior() {
		return Supervisior;
	}

	public void setSupervisior(String supervisior) {
		Supervisior = supervisior;
	}

	public String getDriver() {
		return Driver;
	}

	public void setDriver(String driver) {
		Driver = driver;
	}

	

}
