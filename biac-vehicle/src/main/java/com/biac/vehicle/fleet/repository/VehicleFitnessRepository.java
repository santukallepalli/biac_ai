package com.biac.vehicle.fleet.repository;

import java.util.List;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.biac.vehicle.fleet.entity.VehicleFitness;
import com.biac.vehicle.fleet.entity.VehicleInsurance;

public interface VehicleFitnessRepository extends JpaRepository<VehicleFitness,Integer>{

	@Modifying
	 @Transactional
	@Query("update VehicleFitness fit set fit.isActive=:isActive where fit.vehiclefitnessId=:vehiclefitnessId")
	void isActiveUpdationById(@Param("vehiclefitnessId") int vehiclefitnessId,@Param("isActive") Boolean  isActive);

	
	@Query("select u from VehicleFitness u where u.unitID=:unitID")
	List<VehicleFitness> getByUnitID(@Param("unitID") int unitID);

	
	@Query("select u from VehicleFitness u where u.vehicleRegId=:vehicleRegId")
	VehicleFitness getByVehicleRegId(@Param("vehicleRegId") int vehicleRegId);

	
	 @Modifying
	 @Transactional
	 @Query("update VehicleFitness v set v.documentUpload = :documentUploadUrl where v.vehiclefitnessId=:vehiclefitnessId")

	 void uploadDocument(@Param("vehiclefitnessId") int vehiclefitnessId,@Param("documentUploadUrl") String documentUploadUrl);

	 @Query("select u from VehicleFitness u where u.vendorId=:vendorId")
		List<VehicleFitness> getByVendorId(@Param("vendorId") int vendorId);
	
}
