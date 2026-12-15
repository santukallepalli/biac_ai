package com.biac.vehicle.fleet.repository;

import java.util.List;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.biac.vehicle.fleet.entity.ContractorDriver;
import com.biac.vehicle.fleet.entity.ContractorWorker;

public interface ContractorDriverRepository extends JpaRepository<ContractorDriver, Integer> {

	@Modifying
	 @Transactional
	@Query("update ContractorDriver c set  c.status=:status where c.contractorDriverId=:contractorDriverId")
	void statusUpdationById(@Param("contractorDriverId") int contractorId,@Param("status") String status);


	@Query("select u from ContractorDriver u where u.unitID=:unitID and u.contractorId=:contractorId")
	List<ContractorDriver> getByUnitIdAndContractorId(@Param("unitID") int unitID,@Param("contractorId") int contractorId);

	 @Modifying
	 @Transactional
	 @Query("update ContractorDriver c set c.photo = :photourl where c.contractorDriverId=:contractorDriverId")

	 void uploadPhoto(@Param("contractorDriverId") int contractorDriverId,@Param("photourl") String photourl);

	 @Query("select u from ContractorDriver u where  u.contractorId=:contractorId")
		List<ContractorDriver> getByContractorId(@Param("contractorId") int contractorId);

}
