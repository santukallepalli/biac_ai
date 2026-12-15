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

import com.biac.vehicle.fleet.entity.RouteMaster;

import com.biac.vehicle.fleet.service.RouteService;


@CrossOrigin(origins ="*", allowedHeaders = "*",maxAge = 3600)
@RestController
@RequestMapping("api/routemster")
public class RouteController {

	@Autowired
	private RouteService  service;
	
	@PostMapping("")
	public RouteMaster saveRouteMaster(@RequestBody RouteMaster routeMaster) {
		return service.save(routeMaster);
	}
	
	
	@GetMapping("/all")
	public List<RouteMaster> getAllRouteMaster() {
		return service.getAll();
	}
	
	@GetMapping("/{routeID}")
	public RouteMaster getRouteMaster(@PathVariable("routeID")Long routeID) {
		return service.getById(routeID);
	}

}
