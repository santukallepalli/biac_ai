package com.biac.vehicle.fleet.repository;

import java.util.List;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.biac.vehicle.fleet.entity.VehicleRoadTax;

public interface VehicleRoadTaxRepository extends JpaRepository<VehicleRoadTax,Integer>{

	@Modifying
	 @Transactional
	@Query("update VehicleRoadTax tax set tax.isActive=:isActive where tax.vehicleroadtaxId=:vehicleroadtaxId")
	void isActiveUpdationById(@Param("vehicleroadtaxId") int vehicleroadtaxId,@Param("isActive") Boolean  isActive);
	
	
	
	@Query("select u from VehicleRoadTax u where u.unitID=:unitID")
	List<VehicleRoadTax> getByUnitID(@Param("unitID") int unitID);


	@Query("select u from VehicleRoadTax u where u.vehicleRegId=:vehicleRegId")
	VehicleRoadTax getByVehicleRegId(@Param("vehicleRegId") int vehicleRegId);
	
	
	 @Modifying
	 @Transactional
	 @Query("update VehicleRoadTax v set v.documentUpload = :documentUploadUrl where v.vehicleroadtaxId=:vehicleroadtaxId")

	 void uploadDocument(@Param("vehicleroadtaxId") int vehicleroadtaxId,@Param("documentUploadUrl") String documentUploadUrl);
	 
	 @Query("select u from VehicleRoadTax u where u.vendorId=:vendorId")
		List<VehicleRoadTax> getByVendorId(@Param("vendorId") int vendorId);
	 
	 


}
