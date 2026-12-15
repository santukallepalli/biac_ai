package com.biac.vehicle.fleet.repository;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.biac.vehicle.fleet.entity.SecurityClearance;

public interface SecurityClearanceRepository  extends JpaRepository<SecurityClearance, Integer>{

	
	 @Modifying
	 @Transactional
	@Query("update SecurityClearance clearance set  clearance.copyOfCertificate=:cOfCertificate,clearance.companysProfile =:companysProfile,clearance.copyOfValidContract = :cOfValidContract,clearance.pfAndESIpaying = :pfAndEsi,clearance.anyOtherSecurityClearance = :otherSecurity where clearance.contractorId=:contractorId")
	 
  void document(@Param("contractorId") int contractorId,@Param("cOfCertificate") String cOfCertificate,@Param("companysProfile") String companysProfile,@Param("cOfValidContract") String cOfValidContract,@Param("pfAndEsi") String pfAndEsi,@Param("otherSecurity") String otherSecurity);
	
	 
	 
		 @Modifying
		 @Transactional
		 @Query("update SecurityClearance clearance set clearance.copyOfCertificate=:cOfCertificate where clearance.contractorId=:contractorId")

		 void document1(@Param("contractorId") int contractorId,@Param("cOfCertificate") String cOfCertificate);

		 @Modifying
		 @Transactional
		 @Query("update SecurityClearance clearance set clearance.companysProfile =:companysProfile where clearance.contractorId=:contractorId")

		 void document2(@Param("contractorId") int contractorId,@Param("companysProfile") String companysProfile);

		 @Modifying
		 @Transactional
		 @Query("update SecurityClearance clearance set clearance.copyOfValidContract = :cOfValidContract where clearance.contractorId=:contractorId")

		 void document3(@Param("contractorId") int contractorId,@Param("cOfValidContract") String cOfValidContract);

		 @Modifying
		 @Transactional
		 @Query("update SecurityClearance clearance set clearance.pfAndESIpaying = :pfAndEsi where clearance.contractorId=:contractorId")

		 void document4(@Param("contractorId") int contractorId,@Param("pfAndEsi") String pfAndEsi);

		 @Modifying
		 @Transactional
		 @Query("update SecurityClearance clearance set clearance.anyOtherSecurityClearance = :otherSecurity where clearance.contractorId=:contractorId")

		 void document5(@Param("contractorId") int contractorId,@Param("otherSecurity") String otherSecurity);
	 
		 @Query("select clearance from SecurityClearance clearance where clearance.contractorId=:contractorId")
			SecurityClearance getSecurityClearnceByContractorID(@Param("contractorId") int contractorId);


	 
}
