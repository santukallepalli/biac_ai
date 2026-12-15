package com.biac.vehicle.fleet.repository;

import java.util.List;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.biac.vehicle.fleet.entity.VehicleInsurance;

public interface VehicleInsuranceRepository extends JpaRepository<VehicleInsurance, Integer> {

	
	@Modifying
	 @Transactional
	@Query("update VehicleInsurance ins set ins.isActive=:isActive where ins.vehicleInsuranceId=:vehicleInsuranceId")
	void isActiveUpdationById(@Param("vehicleInsuranceId") int vehicleInsuranceId,@Param("isActive") Boolean  isActive);

	
	
	@Query("select u from VehicleInsurance u where u.unitID=:unitID")
	List<VehicleInsurance> getByUnitID(@Param("unitID") int unitID);

	
	@Query("select u from VehicleInsurance u where u.vehicleRegId=:vehicleRegId")
	VehicleInsurance getByVehicleRegId(@Param("vehicleRegId") int vehicleRegId);

	
	 @Modifying
	 @Transactional
	 @Query("update VehicleInsurance v set v.documentUpload = :documentUploadUrl where v.vehicleInsuranceId=:vehicleInsuranceId")

	 void uploadDocument(@Param("vehicleInsuranceId") int vehicleInsuranceId,@Param("documentUploadUrl") String documentUploadUrl);

	 @Query("select u from VehicleInsurance u where u.vendorId=:vendorId")
		List<VehicleInsurance> getByVendorId(@Param("vendorId") int vendorId);

	
	
}
