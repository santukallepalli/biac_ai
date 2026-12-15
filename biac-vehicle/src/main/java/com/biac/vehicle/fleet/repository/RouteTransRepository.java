package com.biac.vehicle.fleet.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.biac.vehicle.fleet.entity.RouteMaster;
import com.biac.vehicle.fleet.entity.RouteTrans;
import com.biac.vehicle.fleet.model.MPassEntryDt;
import com.biac.vehicle.fleet.model.MRouteMasterDetails;


public interface RouteTransRepository  extends JpaRepository<RouteTrans, Long> {

	@Query("select v from RouteTrans v where v.routetransID= :routetransID")
	RouteTrans getByrouteransID(@Param("routetransID")Long routetransID);
	
	
	@Query(value="SELECT organization_id as Unit_ID, org_code as Unit_Name  FROM biac.organization_tbl where org_status=1;", nativeQuery = true)
	List<Object> GetAllUnitDetails();

}
