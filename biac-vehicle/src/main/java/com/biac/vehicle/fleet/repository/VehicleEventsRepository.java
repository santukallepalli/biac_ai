package com.biac.vehicle.fleet.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.biac.vehicle.fleet.entity.VehicleEvents;

public interface VehicleEventsRepository extends JpaRepository<VehicleEvents, Integer> {

}
