package com.biac.vehicle.fleet.repository;

import java.util.List;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.biac.vehicle.fleet.entity.ContractAgency;
import com.biac.vehicle.fleet.entity.PassGeneration;
import com.biac.vehicle.fleet.model.MValidatieIdProof;

public interface ContractAgencyRepository extends JpaRepository<ContractAgency, Integer>{

	@Modifying
	 @Transactional
	@Query("update ContractAgency agency set  agency.status=:status where agency.contractorId=:contractorId")
	void statusUpdationById(@Param("contractorId") int contractorId,@Param("status") String status);

	
	@Modifying
	 @Transactional
	@Query("update ContractAgency agency set  agency.status=:status,agency.rejectedRemarks=:rejectedRemarks where agency.contractorId=:contractorId")
	void statusAndRemarksById(@Param("contractorId") int contractorId,@Param("status") String status,@Param("rejectedRemarks") String rejectedRemarks);


	@Modifying
	 @Transactional
	@Query("update ContractAgency agency set  agency.submission=:submission where agency.contractorId=:contractorId")
	void updateSubmission(@Param("contractorId") int contractorId,@Param("submission") String submission);

	
	@Modifying
	 @Transactional
	@Query("update ContractAgency agency set  agency.status=:status,agency.remarks=:remarks where agency.contractorId=:contractorId")
	void statusRemarksById(@Param("contractorId") int contractorId,@Param("status") String status,@Param("remarks") String remarks);

	@Query("select c from ContractAgency c where c.status=:status")
	List<ContractAgency> getAllDetailsByStatus(@Param("status") String status);

	@Query("select s from ContractAgency s where s.submission=:submission")
	List<ContractAgency> getAllDetailsBySubmission(@Param("submission") String submission);

	
	@Query("select u from ContractAgency u where u.unitID=:unitID")
	List<ContractAgency> getByUnitId(@Param("unitID") Integer unitID);

	
	@Modifying
	 @Transactional
	@Query("update ContractAgency agency set  agency.securitySubmission=:securitySubmission where agency.contractorId=:contractorId")
	void securitySubmissionUpdateById(@Param("contractorId") int contractorId,@Param("securitySubmission") String securitySubmission);

	
	@Modifying
	 @Transactional
	@Query("update ContractAgency agency set  agency.clearanceSubmission=:clearanceSubmission where agency.contractorId=:contractorId")
	void clearanceSubmissionUpdateById(@Param("contractorId") int contractorId,@Param("clearanceSubmission") String clearanceSubmission);

	
	@Modifying
	 @Transactional
	@Query("update ContractAgency agency set  agency.hodAdminApprovalSubmission=:hodAdminApprovalSubmission where agency.contractorId=:contractorId")
	void hodAdminApprovalSubmissionUpdateById(@Param("contractorId") int contractorId,@Param("hodAdminApprovalSubmission") String hodAdminApprovalSubmission);

	
	@Query("select s from ContractAgency s where s.securitySubmission=:securitySubmission")
	List<ContractAgency> getAllDetailsBysecuritySubmission(@Param("securitySubmission") String securitySubmission);

	
	@Query("select s from ContractAgency s where s.clearanceSubmission=:clearanceSubmission")
	List<ContractAgency> getAllDetailsByclearanceSubmission(@Param("clearanceSubmission") String clearanceSubmission);

	
	@Query("select s from ContractAgency s where s.hodAdminApprovalSubmission=:hodAdminApprovalSubmission")
	List<ContractAgency> getAllDetailsByhodAdminApprovalSubmission(@Param("hodAdminApprovalSubmission") String hodAdminApprovalSubmission);
	
	@Query(value="select (select count(*) as Worker from contractor_worker_tbl where id_proofno=:idnumber) as Worker,(select count(*) as Supervisior from contractor_supervisory_tbl where id_proofno=:idnumber) as Supervisior ,(select count(*) as Driver from contractor_driver_tbl where id_proofno=:idnumber) as Driver", nativeQuery = true)
	MValidatieIdProof GetValidateIDProof(@Param("idnumber") String idnumber);

	
	
}






