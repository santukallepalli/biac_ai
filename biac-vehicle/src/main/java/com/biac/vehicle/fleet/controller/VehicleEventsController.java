package com.biac.vehicle.fleet.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.biac.vehicle.fleet.entity.VehicleEvents;
import com.biac.vehicle.fleet.service.VehicleEventsService;

@CrossOrigin(origins = "*", allowedHeaders = "*", maxAge = 3600)
@RestController
@RequestMapping("api/vehicleEvents")
public class VehicleEventsController {

	@Autowired
	private VehicleEventsService vEventsService;

	@PostMapping("")
	public VehicleEvents saveEvents(@RequestBody VehicleEvents vehicleEvents) {

		return vEventsService.saveEvents(vehicleEvents);
	}

	@GetMapping("/all")
	public List<VehicleEvents> getallEvents() {

		return vEventsService.getallEvents();
	}

	@GetMapping("/{autoEventsId}")
	public VehicleEvents getEvents(@PathVariable(name="autoEventsId")Integer  autoEventsId) {

		return vEventsService.getEvents(autoEventsId);
	}

	@PutMapping(value="/{autoEventsId}")
	public VehicleEvents editEvents(@RequestBody VehicleEvents vehicleEvents) {

		return vEventsService.editEvents(vehicleEvents);
	}

}
