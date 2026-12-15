package com.biac.vehicle.fleet.repository;

import java.util.List;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.biac.vehicle.fleet.entity.ContractorWorker;

public interface ContractorWorkerRepository extends JpaRepository<ContractorWorker, Integer> {
	
	@Modifying
	 @Transactional
	@Query("update ContractorWorker c set  c.status=:status where c.contractorWorkerId=:contractorWorkerId")
	void statusUpdationById(@Param("contractorWorkerId") int contractorWorkerId,@Param("status") String status);


	@Query("select u from ContractorWorker u where u.unitID=:unitID and u.contractorId=:contractorId")
	List<ContractorWorker> getByUnitIdAndContractorId(@Param("unitID") int unitID,@Param("contractorId") int contractorId);

	 @Modifying
	 @Transactional
	 @Query("update ContractorWorker c set c.photo = :photourl where c.contractorWorkerId=:contractorWorkerId")

	 void uploadPhoto(@Param("contractorWorkerId") int contractorWorkerId,@Param("photourl") String photourl);
	 
	 
		@Query("select u from ContractorWorker u where  u.contractorId=:contractorId")
		List<ContractorWorker> getByContractorId(@Param("contractorId") int contractorId);
 

}
