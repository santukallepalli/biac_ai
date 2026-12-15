package com.biac.vehicle.fleet.model;

public class MParameterValidityDates {
	
	private String PollutionValidityDate;
	
	private String InsureanceValidityDate;
	
	private String FitnessValidityDate;
	
	private String PermitValidityDate;
	
	private String RoadValidityDate;

	public MParameterValidityDates(String pollutionValidityDate, String insureanceValidityDate,
			String fitnessValidityDate, String permitValidityDate, String roadValidityDate) {
		super();
		PollutionValidityDate = pollutionValidityDate;
		InsureanceValidityDate = insureanceValidityDate;
		FitnessValidityDate = fitnessValidityDate;
		PermitValidityDate = permitValidityDate;
		RoadValidityDate = roadValidityDate;
	}

	public String getPollutionValidityDate() {
		return PollutionValidityDate;
	}

	public void setPollutionValidityDate(String pollutionValidityDate) {
		PollutionValidityDate = pollutionValidityDate;
	}

	public String getInsureanceValidityDate() {
		return InsureanceValidityDate;
	}

	public void setInsureanceValidityDate(String insureanceValidityDate) {
		InsureanceValidityDate = insureanceValidityDate;
	}

	public String getFitnessValidityDate() {
		return FitnessValidityDate;
	}

	public void setFitnessValidityDate(String fitnessValidityDate) {
		FitnessValidityDate = fitnessValidityDate;
	}

	public String getPermitValidityDate() {
		return PermitValidityDate;
	}

	public void setPermitValidityDate(String permitValidityDate) {
		PermitValidityDate = permitValidityDate;
	}

	public String getRoadValidityDate() {
		return RoadValidityDate;
	}

	public void setRoadValidityDate(String roadValidityDate) {
		RoadValidityDate = roadValidityDate;
	}
	
	

}
