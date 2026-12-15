package com.biac.vehicle.fleet.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.biac.vehicle.fleet.entity.RouteMaster;


public interface RouteMasterRepository  extends JpaRepository<RouteMaster, Long> {

	@Query("select v from RouteMaster v where v.routeID= :routeID")
	RouteMaster getByrouteID(@Param("routeID")Long routeID);

}
