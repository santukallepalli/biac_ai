package com.biac.vehicle.fleet.controller;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


import com.biac.vehicle.fleet.entity.RouteRevised;
import com.biac.vehicle.fleet.service.RevisedRouteService;


@CrossOrigin(origins ="*", allowedHeaders = "*",maxAge = 3600)
@RestController
@RequestMapping("api/Revisedroutes")
public class RevisedRouteController {

	@Autowired
	private RevisedRouteService  service;
	
	@PostMapping("")
	public RouteRevised saveRevisedRoutes(@RequestBody RouteRevised routeRevised) {
		return service.save(routeRevised);
	}
	
	@GetMapping("Delete")
	public void DeleteRevisedRoutes(@RequestParam("revisedID")Long revisedID) {
		 service.DeleteRevisedRoutes(revisedID);
	}
	
	@GetMapping("/all")
	public List<RouteRevised> getAllRevisedRoutes() {
		return service.getAll();
	}
	
	@GetMapping("/{revisedID}")
	public RouteRevised getRouteMaster(@PathVariable("revisedID")Long revisedID) {
		return service.getById(revisedID);
	}

}
