package com.biac.vehicle.fleet.repository;

import java.util.List;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.biac.vehicle.fleet.entity.ContractorDriver;
import com.biac.vehicle.fleet.entity.ContractorSupervisory;

public interface ContractorSupervisoryRepository extends JpaRepository<ContractorSupervisory, Integer> {

	@Modifying
	 @Transactional
	@Query("update ContractorSupervisory c set  c.status=:status where c.contractorSupervisoryId=:contractorSupervisoryId")
	void statusUpdationById(@Param("contractorSupervisoryId") int contractorSupervisoryId,@Param("status") String status);


	@Query("select u from ContractorSupervisory u where u.unitID=:unitID and u.contractorId=:contractorId")
	List<ContractorSupervisory> getByUnitIdAndContractorId(@Param("unitID") int unitID,@Param("contractorId") int contractorId);

	
	 @Modifying
	 @Transactional
	 @Query("update ContractorSupervisory c set c.photo = :photourl where c.contractorSupervisoryId=:contractorSupervisoryId")

	 void uploadPhoto(@Param("contractorSupervisoryId") int contractorSupervisoryId,@Param("photourl") String photourl);
	 
	 
	 @Query("select u from ContractorSupervisory u where  u.contractorId=:contractorId")
		List<ContractorSupervisory> getByContractorId(@Param("contractorId") int contractorId);


}
