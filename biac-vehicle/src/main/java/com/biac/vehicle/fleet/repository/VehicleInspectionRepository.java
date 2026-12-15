package com.biac.vehicle.fleet.repository;

import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.biac.vehicle.fleet.entity.VehicleInspection;

public interface VehicleInspectionRepository extends JpaRepository<VehicleInspection,Integer> {

	@Query("select inc.inspectionId,inc.inspectionMasterId,inc.obtained,inc.remarks,imaster.parameterParentName,"
			+ "imaster.maxMarks,imaster.sno, inc.notapplicable from VehicleInspection inc inner join VehicleInspectionMaster imaster"
			+ " on inc.inspectionMasterId=imaster.inspectionMasterId where imaster.paramaterParentId=:paramaterParentId"
			+ " and inc.vehicleRegId=:vehicleRegId  and inc.year=:Year and period=:Period")
	public List<Object[]> findByParameterParentIdAndVehicleRegId(@Param("paramaterParentId") int paramaterParentId,@Param("vehicleRegId") int vehicleRegId,@Param("Year") String Year,@Param("Period") String Period );
	
	
	
	@Query("from VehicleInspection v where v.effectiveDate=?1 and v.vehicleRegId=?2")
	List<VehicleInspection> findByEffectiveDateAndVehicleRegId(Date effectiveDate, int vehicleRegId);

	
	
	
}
