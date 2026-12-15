package com.biac.vehicle.fleet.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.biac.vehicle.fleet.entity.VehicleOthers;
import com.biac.vehicle.fleet.entity.VehicleReg;

public interface VehicleOthersRepository extends JpaRepository<VehicleOthers, Integer> {

	@Query("select v from VehicleOthers v where v.registrationId = :registrationId")
	List<VehicleOthers> getByRegistrationId(@Param("registrationId") int registrationId);
	
	@Query("select v from VehicleOthers v where v.registrationId = :registrationId and v.unitID= :unitID")
	List<VehicleOthers> getByUnitIdAndRegistrationId(@Param("registrationId") int registrationId,@Param("unitID") int unitID);
	
	@Query("select v from VehicleOthers v where v.registrationId = :registrationId and v.unitID= :unitID and v.vendorId = :vendorId")
	List<VehicleOthers> getByUnitIdAndRegIdAndVendorId(@Param("registrationId") int registrationId,@Param("unitID") int unitID,@Param("vendorId") int vendorId);
	
	
	@Query("select v from VehicleOthers v where  v.unitID= :unitID")
	List<VehicleOthers> getByUnitId(@Param("unitID") int unitID);
	

	@Query("select v from VehicleOthers v where  v.vehicleFor= :vehicleFor and v.vendorId = :vendorId")
	List<VehicleOthers> getByVendorIdAndVehicleFor(@Param("vehicleFor") String vehicleFor,@Param("vendorId") int vendorId);

	
	@Query("select v from VehicleOthers v where  v.unitID= :unitID and v.vendorId = :vendorId")
	List<VehicleOthers> getByUnitIdVendorId(@Param("unitID") int unitID,@Param("vendorId") int vendorId);
	
	 @Query("select u from VehicleOthers u where u.vendorId = :vendorId")
		List<VehicleOthers> getByVendorId(@Param("vendorId") int vendorId);

}
