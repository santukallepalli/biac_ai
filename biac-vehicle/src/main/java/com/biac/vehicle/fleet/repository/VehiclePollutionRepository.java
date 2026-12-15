package com.biac.vehicle.fleet.repository;

import java.util.List;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.biac.vehicle.fleet.entity.VehiclePollution;

public interface VehiclePollutionRepository extends JpaRepository<VehiclePollution, Integer> {

	@Modifying
	 @Transactional
	@Query("update VehiclePollution poll set poll.isActive=:isActive where poll.vehiclepollutionId=:vehiclepollutionId")
	void isActiveUpdationById(@Param("vehiclepollutionId") int vehiclepollutionId,@Param("isActive") Boolean  isActive);

	
	
	@Query("select u from VehiclePollution u where u.unitID=:unitID")
	List<VehiclePollution> getByUnitID(@Param("unitID") int unitID);
	
//	List<PollutionRequest> getById(@Param("vehicleRegId") int vehicleRegId);
	
	
	@Query("select u from VehiclePollution u where u.vehicleRegId=:vehicleRegId")
	VehiclePollution getByVehicleRegId(@Param("vehicleRegId") int vehicleRegId);
	
	
	 @Modifying
	 @Transactional
	 @Query("update VehiclePollution v set v.documentUpload = :documentUploadUrl where v.vehiclepollutionId=:vehiclepollutionId")

	 void uploadDocument(@Param("vehiclepollutionId") int vehiclepollutionId,@Param("documentUploadUrl") String documentUploadUrl);

	 
	 @Query("select u from VehiclePollution u where u.vendorId=:vendorId")
		List<VehiclePollution> getByVendorId(@Param("vendorId") int vendorId);

	 
}

