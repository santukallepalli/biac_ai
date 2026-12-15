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
import com.biac.vehicle.fleet.entity.RouteTrans;
import com.biac.vehicle.fleet.model.MRouteListDetails;
import com.biac.vehicle.fleet.model.MRouteMasterDetails;
import com.biac.vehicle.fleet.service.RouteService;
import com.biac.vehicle.fleet.service.RouteTransService;


@CrossOrigin(origins ="*", allowedHeaders = "*",maxAge = 3600)
@RestController
@RequestMapping("api/routetrans")
public class RouteTransController {

	@Autowired
	private RouteTransService  service;
	
	@PostMapping("")
	public RouteTrans saveRouteTrans(@RequestBody RouteTrans routeTrans) {
		return service.save(routeTrans);
	}
	
	
	@GetMapping("/all")
	public List<RouteTrans> getAllRouteTrans() {
		return service.getAll();
	}
	
	@GetMapping("/{routetransID}")
	public RouteTrans getRouteTrans(@PathVariable("routetransID")Long routeTransID) {
		return service.getById(routeTransID);
	}

	@GetMapping("/GetRouteMasterDetails")
	public List<MRouteMasterDetails> GetRouteMasterDetails(@RequestParam("fromDate") String fromDate,@RequestParam String FromTime,@RequestParam String ToTime,@RequestParam int entry,@RequestParam int Shift)
	{
		return service.GetRouteMasterDetails(fromDate, FromTime, ToTime, entry, Shift);
	}
	
	@GetMapping("/GetRouteMasterbyUnit")
	public  List<MRouteListDetails> GetRouteMasterbyUnit(@RequestParam("fromDate") String fromDate,@RequestParam int UnitID,@RequestParam int Shift)
	{
		return service.GetRouteMasterbyUnit(fromDate, UnitID, Shift);
	}
}
