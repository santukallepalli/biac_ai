package com.biac.vehicle.fleet.repository;

import java.util.List;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.biac.vehicle.fleet.entity.VendorBuses;

public interface VendorBusesRepository extends JpaRepository<VendorBuses,Integer>{

	//VendorRequest save(VendorRequest vendor);

//	List<VendorBuses> findByIsActive(String flag);
	
//	@Query("select vendorName,vendorId from VendorBuses where isActive=true")
	
	
	List<VendorBuses> findByIsActive(Boolean isActive);

	
	@Modifying
	 @Transactional
	@Query("update VendorBuses buses set buses.isActive=:isActive where buses.vendorId=:vendorId")
	void isActiveUpdationById(@Param("vendorId") int vendorId,@Param("isActive") Boolean  isActive);

	
}
 





