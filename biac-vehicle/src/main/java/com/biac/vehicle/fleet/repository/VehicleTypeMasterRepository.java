package com.biac.vehicle.fleet.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.biac.vehicle.fleet.entity.VehicleTypeMaster;

public interface VehicleTypeMasterRepository extends JpaRepository<VehicleTypeMaster, Long> {

	@Query("select v from VehicleTypeMaster v where v.vehicleTypeID= :vehicleTypeID")
	VehicleTypeMaster getByVehicleTpyeId(@Param("vehicleTypeID")Long vehicleTypeID);
}
