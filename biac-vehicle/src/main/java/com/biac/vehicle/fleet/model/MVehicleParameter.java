package com.biac.vehicle.fleet.model;

public class MVehicleParameter {

	private String ParameterName;
	
	private int MaxScore;
	
	private int Obtained;
	
	private String Remarks;
	
	private Boolean notapplicable;
	//private int TotalPoints;
	
	//private int ObtainedPoints;
	
	//private int RagPercentage;

	public MVehicleParameter(String parameterName, int maxScore, int obtained, String remarks,boolean notApplicable)
			//int totalPoints,
			//int obtainedPoints, //int ragPercentage) 
	{
		super();
		ParameterName = parameterName;
		MaxScore = maxScore;
		Obtained = obtained;
		Remarks = remarks;
		notapplicable=notApplicable;
		//TotalPoints = totalPoints;
		//ObtainedPoints = obtainedPoints;
		//RagPercentage = ragPercentage;
	}

	public String getParameterName() {
		return ParameterName;
	}

	public void setParameterName(String parameterName) {
		ParameterName = parameterName;
	}

	public int getMaxScore() {
		return MaxScore;
	}

	public void setMaxScore(int maxScore) {
		MaxScore = maxScore;
	}

	public int getObtained() {
		return Obtained;
	}

	public void setObtained(int obtained) {
		Obtained = obtained;
	}

	public String getRemarks() {
		return Remarks;
	}

	public void setRemarks(String remarks) {
		Remarks = remarks;
	}
	public void setnotApplicable(boolean notApplicable) {
		notapplicable = notApplicable;
	}
	public boolean getnotApplicable() {
		return notapplicable;
	}

	//public int getTotalPoints() {
		//return TotalPoints;
	//}

	//public void setTotalPoints(int totalPoints) {
		//TotalPoints = totalPoints;
	//}

	//public int getObtainedPoints() {
		//return ObtainedPoints;
	//}

	//public void setObtainedPoints(int obtainedPoints) {
		//ObtainedPoints = obtainedPoints;
	//}

	//public int getRagPercentage() {
		//return RagPercentage;
	//}

	//public void setRagPercentage(int ragPercentage) {
		//RagPercentage = ragPercentage;
	//}
	
	
}
