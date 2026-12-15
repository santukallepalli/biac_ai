package com.biac.vehicle.fleet.service;


import java.util.List;

import com.biac.vehicle.fleet.entity.RouteMaster;

public interface RouteService {
	RouteMaster save(RouteMaster routeMaster);
	
	List<RouteMaster> getAll();
	
	RouteMaster getById(Long routeID);
}
