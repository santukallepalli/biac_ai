package com.biac.vehicle.fleet.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.biac.vehicle.fleet.entity.VehicleEvents;
import com.biac.vehicle.fleet.repository.VehicleEventsRepository;

@Service
public class VehicleEventsServiceImpl implements VehicleEventsService {

	@Autowired
	private VehicleEventsRepository vERepos;
	
	@Override
	public VehicleEvents saveEvents(VehicleEvents vehicleEvents) {
		vehicleEvents.setCameraId(0);
		vehicleEvents.setIdCardSlot(0);
		vehicleEvents.setIdDoor(0);
		vehicleEvents.setIdInput(0);
		vehicleEvents.setIdOutput(0);
		vehicleEvents.setIdPanel(2);
		vehicleEvents.setIdReader(3);
		vehicleEvents.settDesc("MG1 IN");
		
		return vERepos.save(vehicleEvents);
	}

	@Override
	public List<VehicleEvents> getallEvents() {
		
		return vERepos.findAll();
	}

	@Override
	public VehicleEvents getEvents(int autoEventsId) {
		
		return vERepos.findById(autoEventsId).orElse(null);
	}

	@Override
	public VehicleEvents editEvents(VehicleEvents vehicleEvents) {
		
		return vERepos.save(vehicleEvents);
	}

}
