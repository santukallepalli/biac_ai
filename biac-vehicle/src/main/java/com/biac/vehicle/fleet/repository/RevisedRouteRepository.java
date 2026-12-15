package com.biac.vehicle.fleet.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.biac.vehicle.fleet.entity.RouteRevised;


public interface RevisedRouteRepository  extends JpaRepository<RouteRevised, Long> {

	@Query("select v from RouteRevised v where v.revisedID= :revisedID")
	RouteRevised getByrevisedID(@Param("revisedID")Long revisedID);
	
	@Modifying
	@Transactional
	@Query(value = "delete FROM biac.revised_routes_tbl where revised_id=?1", nativeQuery = true)
	void DeleteRevisedRoutes(@Param("revisedID")Long revisedID);

}
