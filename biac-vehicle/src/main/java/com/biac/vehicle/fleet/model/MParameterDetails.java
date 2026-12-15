package com.biac.vehicle.fleet.model;

public class MParameterDetails {

	private int ParameterId;
	
	

	private String ParameterName;
	
	
	private String TotalPoints;
	
	private String ObtainedPoints;
	
	private String RagPresentage;

	public MParameterDetails(int parameterId, String parameterName, String totalPoints, String obtainedPoints,
			String ragPresentage) {
		super();
		ParameterId = parameterId;
		ParameterName = parameterName;
		TotalPoints = totalPoints;
		ObtainedPoints = obtainedPoints;
		RagPresentage = ragPresentage;
	}
	public int getParameterId() {
		return ParameterId;
	}

	public void setParameterId(int parameterId) {
		ParameterId = parameterId;
	}

	public String getParameterName() {
		return ParameterName;
	}

	public void setParameterName(String parameterName) {
		ParameterName = parameterName;
	}
	
	public String getTotalPoints() {
		return TotalPoints;
	}

	public void setTotalPoints(String totalPoints) {
		TotalPoints = totalPoints;
	}

	public String getObtainedPoints() {
		return ObtainedPoints;
	}

	public void setObtainedPoints(String obtainedPoints) {
		ObtainedPoints = obtainedPoints;
	}

	public String getRagPresentage() {
		return RagPresentage;
	}

	public void setRagPresentage(String ragPresentage) {
		RagPresentage = ragPresentage;
	}
}
