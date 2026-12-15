package com.biac.vehicle.fleet.service;


import java.util.List;

import org.springframework.web.bind.annotation.RequestParam;

import com.biac.vehicle.fleet.entity.RouteMaster;
import com.biac.vehicle.fleet.entity.RouteTrans;
import com.biac.vehicle.fleet.model.MRouteListDetails;
import com.biac.vehicle.fleet.model.MRouteMasterDetails;

public interface RouteTransService {
	RouteTrans save(RouteTrans routetrans);
	
	List<RouteTrans> getAll();
	
	RouteTrans getById(Long routetransID);
	
	public List<MRouteMasterDetails> GetRouteMasterDetails(String fromDate,String FromTime,String ToTime,int entry,int Shift);
	
	public List<MRouteListDetails> GetRouteMasterbyUnit(String fromDate,int UnitID,int Shift);
}
