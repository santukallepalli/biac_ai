package com.biac.vehicle.fleet.repository;

import java.util.List;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.biac.vehicle.fleet.entity.VehiclePermit;

public interface VehiclePermitRepository extends JpaRepository<VehiclePermit,Integer>{

	
	@Modifying
	 @Transactional
	@Query("update VehiclePermit per set per.isActive=:isActive where per.vehiclepermitId=:vehiclepermitId")
	void isActiveUpdationById(@Param("vehiclepermitId") int vehiclepermitId,@Param("isActive") Boolean  isActive);

	
	@Query("select u from VehiclePermit u where u.unitID=:unitID")
	List<VehiclePermit> getByUnitID(@Param("unitID") int unitID);

	
	@Query("select u from VehiclePermit u where u.vehicleRegId=:vehicleRegId")
	VehiclePermit getByVehicleRegId(@Param("vehicleRegId") int vehicleRegId);
	
	
	 @Modifying
	 @Transactional
	 @Query("update VehiclePermit v set v.documentUpload = :documentUploadUrl where v.vehiclepermitId=:vehiclepermitId")

	 void uploadDocument(@Param("vehiclepermitId") int vehiclepermitId,@Param("documentUploadUrl") String documentUploadUrl);
	 
	 
	 @Query("select u from VehiclePermit u where u.vendorId=:vendorId")
		List<VehiclePermit> getByVendorId(@Param("vendorId") int vendorId);


	
}
