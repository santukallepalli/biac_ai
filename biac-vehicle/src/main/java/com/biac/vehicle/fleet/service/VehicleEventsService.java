package com.biac.vehicle.fleet.service;

import java.util.List;

import com.biac.vehicle.fleet.entity.VehicleEvents;

public interface VehicleEventsService {

    VehicleEvents saveEvents(VehicleEvents vehicleEvents);
	
	List<VehicleEvents> getallEvents();
	
	VehicleEvents getEvents(int autoEventsId);
	
	VehicleEvents editEvents(VehicleEvents vehicleEvents);

}
