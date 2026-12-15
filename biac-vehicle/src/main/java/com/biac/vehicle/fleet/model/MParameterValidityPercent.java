package com.biac.vehicle.fleet.model;

public class MParameterValidityPercent {
	
	private String TotalVehicles;
	
	private String RoadTaxValidity;
	
	private String fitnessValidity;
	
	private String InsuranceValidity;
	
	private String PermitValidity;
	
	private String PollutionValidity;

	public MParameterValidityPercent(String totalVehicles, String roadTaxValidity, String fitnessValidity,
			String insuranceValidity, String permitValidity, String pollutionValidity) {
		super();
		TotalVehicles = totalVehicles;
		RoadTaxValidity = roadTaxValidity;
		this.fitnessValidity = fitnessValidity;
		InsuranceValidity = insuranceValidity;
		PermitValidity = permitValidity;
		PollutionValidity = pollutionValidity;
	}

	public String getTotalVehicles() {
		return TotalVehicles;
	}

	public void setTotalVehicles(String totalVehicles) {
		TotalVehicles = totalVehicles;
	}

	public String getRoadTaxValidity() {
		return RoadTaxValidity;
	}

	public void setRoadTaxValidity(String roadTaxValidity) {
		RoadTaxValidity = roadTaxValidity;
	}

	public String getFitnessValidity() {
		return fitnessValidity;
	}

	public void setFitnessValidity(String fitnessValidity) {
		this.fitnessValidity = fitnessValidity;
	}

	public String getInsuranceValidity() {
		return InsuranceValidity;
	}

	public void setInsuranceValidity(String insuranceValidity) {
		InsuranceValidity = insuranceValidity;
	}

	public String getPermitValidity() {
		return PermitValidity;
	}

	public void setPermitValidity(String permitValidity) {
		PermitValidity = permitValidity;
	}

	public String getPollutionValidity() {
		return PollutionValidity;
	}

	public void setPollutionValidity(String pollutionValidity) {
		PollutionValidity = pollutionValidity;
	}
	
	

}
