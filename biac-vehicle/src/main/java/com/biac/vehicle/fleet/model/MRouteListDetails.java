package com.biac.vehicle.fleet.model;

public class MRouteListDetails {

	private long Route_ID;
	
	
	private String Route_Name;
	
	private int IsIn;
	
	private int Disb;
	
	private String RevisedID;






	public String getRevisedID() {
		return RevisedID;
	}






	public void setRevisedID(String revisedID) {
		RevisedID = revisedID;
	}






	public int getDisb() {
		return Disb;
	}






	public void setDisb(int disb) {
		Disb = disb;
	}






	public long getRoute_ID() {
		return Route_ID;
	}



	


	public void setRoute_ID(long route_ID) {
		Route_ID = route_ID;
	}



	public String getRoute_Name() {
		return Route_Name;
	}



	public void setRoute_Name(String route_Name) {
		Route_Name = route_Name;
	}



	public int getIsIn() {
		return IsIn;
	}



	public void setIsIn(int isIn) {
		IsIn = isIn;
	}


	

	





	public MRouteListDetails(long route_ID, String route_Name, int isIn, int disb, String revisedID) {
		super();
		Route_ID = route_ID;
		Route_Name = route_Name;
		IsIn = isIn;
		Disb = disb;
		RevisedID = revisedID;
	}

}
