package com.biac.vehicle.fleet.repository;

import java.util.List;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.biac.vehicle.fleet.entity.LabourPass;

public interface LabourPassRepository extends JpaRepository<LabourPass, Long>{

	 @Modifying
	 @Transactional
	 @Query("update LabourPass pass set pass.photo = :photourl where pass.labourPassId=:labourPassId")

	 void uploadPhoto(@Param("labourPassId") Long labourPassId,@Param("photourl") String photourl);

	 
	 
	 
	 
		@Modifying
		 @Transactional
		@Query("update LabourPass pass set  pass.status=:status,pass.rejectedRemarks=:rejectedRemarks where pass.labourPassId=:labourPassId")
		void isActiveAndRemarksById(@Param("labourPassId")Long labourPassId,@Param("status") String status,@Param("rejectedRemarks") String rejectedRemarks);


		@Modifying
		 @Transactional
		@Query("update LabourPass pass set  pass.submission=:submission where pass.labourPassId=:labourPassId")
		void updateSubmission(@Param("labourPassId")Long labourPassId,@Param("submission") String submission);

		
		@Modifying
		 @Transactional
		@Query("update LabourPass pass set  pass.status=:status,pass.remarks=:remarks where pass.labourPassId=:labourPassId")
		void statusRemarksById(@Param("labourPassId")Long labourPassId,@Param("status") String status,@Param("remarks") String remarks);

	 
		
		@Query("select l from LabourPass l where l.status=:status")
		List<LabourPass> getAllDetailsByStatus(@Param("status") String status);

		@Query("select s from LabourPass s where s.submission=:submission")
		List<LabourPass> getAllDetailsBySubmission(@Param("submission") String submission);

		
		@Query("select u from LabourPass u where u.requestUnitId=:requestUnitId")
		List<LabourPass> getByUnitId(@Param("requestUnitId") int requestUnitId);
		
		
		@Query("select u from LabourPass u where u.contractorId=:contractorId")
		List<LabourPass> getByContractorId(@Param("contractorId") int contractorId);

		
		@Query("select u from LabourPass u where u.requestUnitId=:requestUnitId and u.status=:status")
		List<LabourPass> getByUnitIdStatus(@Param("requestUnitId") int requestUnitId,@Param("status") String status);
		
		
		@Query("select u from LabourPass u where u.requestUnitId=:requestUnitId and u.submission=:submission")
		List<LabourPass> getByUnitIdSubmission(@Param("requestUnitId") int requestUnitId,@Param("submission") String submission);
		
		
}
