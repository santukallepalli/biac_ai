package com.biac.vehicle.fleet.service;


import java.util.List;

import org.springframework.web.bind.annotation.PathVariable;

import com.biac.vehicle.fleet.entity.RouteRevised;

public interface RevisedRouteService {
	RouteRevised save(RouteRevised routeRevised);
	
	void DeleteRevisedRoutes(Long revisedID);
	
	List<RouteRevised> getAll();
	
	RouteRevised getById(Long revisedID);
}
