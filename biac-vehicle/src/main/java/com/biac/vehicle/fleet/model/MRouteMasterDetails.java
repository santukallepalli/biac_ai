package com.biac.vehicle.fleet.model;

import java.util.List;
public class MRouteMasterDetails {

   

	private long Unit_ID;
	
	

	private String Unit_Name;
	
     private int InRoutes;
	
	private int PendingRoutes;
	
	private List<MRouteListDetails> RouteList;	
	
	public long getUnit_ID() {
		return Unit_ID;
	}

	public void setUnit_ID(long unit_ID) {
		Unit_ID = unit_ID;
	}

	public String getUnit_Name() {
		return Unit_Name;
	}

	public void setUnit_Name(String unit_Name) {
		Unit_Name = unit_Name;
	}

	public List<MRouteListDetails> getRouteList() {
		return RouteList;
	}

	public int getInRoutes() {
		return InRoutes;
	}

	public void setInRoutes(int inRoutes) {
		InRoutes = inRoutes;
	}

	public int getPendingRoutes() {
		return PendingRoutes;
	}

	public void setPendingRoutes(int pendingRoutes) {
		PendingRoutes = pendingRoutes;
	}

	public void setRouteList(List<MRouteListDetails> routeList) {
		RouteList = routeList;
	}
		
}
