package com.biac.vehicle.fleet.repository;

import java.util.List;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.biac.vehicle.fleet.entity.VehicleReg;


public interface VehicleRegRepository extends JpaRepository<VehicleReg,Integer> {

	
	List<VehicleReg> findByIsActiveAndVendorId(Boolean isActive,int vendorId);
	
	
	@Modifying
	 @Transactional
	@Query("update VehicleReg reg set reg.isActive=:isActive where reg.vehicleRegId=:vehicleRegId")
	void isActiveUpdationById(@Param("vehicleRegId") int vehicleRegId,@Param("isActive") Boolean  isActive);

	@Query("select u from VehicleReg u where u.unitID=:unitID")
	List<VehicleReg> getByUnitID(@Param("unitID") int unitID);
	
	
	 @Modifying
	 @Transactional
	 @Query("update VehicleReg v set v.documentUpload = :documentUploadUrl where v.vehicleRegId=:vehicleRegId")

	 void uploadDocument(@Param("vehicleRegId") int vehicleRegId,@Param("documentUploadUrl") String documentUploadUrl);

	 
	 @Query("select u from VehicleReg u where u.unitID=:unitID and u.vendorId = :vendorId")
		List<VehicleReg> getByUnitIDAndVendorId(@Param("unitID") int unitID,@Param("vendorId") int vendorId);
	
	 
	 @Query("select u from VehicleReg u where u.vendorId = :vendorId")
		List<VehicleReg> getByVendorId(@Param("vendorId") int vendorId);
	
}
