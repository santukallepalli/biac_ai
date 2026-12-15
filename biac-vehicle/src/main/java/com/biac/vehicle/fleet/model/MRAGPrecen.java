package com.biac.vehicle.fleet.model;

public class MRAGPrecen {
	
	private String VegregID; 

	private Integer Precentage ;
	
	private String VehicleRegNo ;
	
	private String Manfacture ;
	
	private String UnitName ;
	
	private Integer UnitID ;
	
	

	public MRAGPrecen(String vegregID, Integer precentage, String vehicleRegNo, String manfacture, String unitName,
			Integer unitID) {
		super();
		VegregID = vegregID;
		Precentage = precentage;
		VehicleRegNo = vehicleRegNo;
		Manfacture = manfacture;
		UnitName = unitName;
		UnitID = unitID;
	}

	
	public String getVehicleRegNo() {
		return VehicleRegNo;
	}


	public void setVehicleRegNo(String vehicleRegNo) {
		VehicleRegNo = vehicleRegNo;
	}


	public String getManfacture() {
		return Manfacture;
	}


	public void setManfacture(String manfacture) {
		Manfacture = manfacture;
	}


	public String getUnitName() {
		return UnitName;
	}


	public void setUnitName(String unitName) {
		UnitName = unitName;
	}


	public Integer getUnitID() {
		return UnitID;
	}


	public void setUnitID(Integer unitID) {
		UnitID = unitID;
	}


	public String getVegregID() {
		return VegregID;
	}

	public void setVegregID(String vegregID) {
		VegregID = vegregID;
	}

	public Integer getPrecentage() {
		return Precentage;
	}

	public void setPrecentage(Integer precentage) {
		Precentage = precentage;
	}

}
