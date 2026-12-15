package com.biac.vehicle.fleet.repository;

import java.util.Date;
import java.util.List;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.biac.vehicle.fleet.entity.PassGeneration;
import com.biac.vehicle.fleet.model.MPassEntryDt;
import com.biac.vehicle.fleet.model.PassRequest;

public interface PassGenerationRepository extends JpaRepository<PassGeneration, Integer> {

	
	@Query("select p from PassGeneration p where p.barCodeId=:barCodeId and p.passValidFromDate=:passValidFromDate")
	List<PassGeneration> getAllDetailsByBarCodeAndDate(@Param("barCodeId") String barCodeId,@Param("passValidFromDate") Date passValidFromDate);

	@Query("select p.passGenerationId,p.passId,p.approvedStatus,p.rejectedRemarks,p.letterNo,p.unitID,\r\n" + 
			"p.department,p.passFor,p.submission, c.nameOfWorker as name,c.iDProofType,c.iDProofNo from PassGeneration p INNER JOIN ContractorWorker c\r\n" + 
			" on p.passId = c.contractorWorkerId where p.passFor = 1\r\n" + 
			"")
	List<PassRequest> getAllByContractorWorker(@Param("passFor") String passFor);
	
	
	@Query("select p.passGenerationId,p.passId,p.approvedStatus,p.rejectedRemarks,p.letterNo,p.unitID,\r\n" + 
			"p.department,p.passFor,p.submission, s.nameOfSupervisor as name,s.iDProofType,s.iDProofNo\r\n" + 
			"from PassGeneration p INNER JOIN  ContractorSupervisory s\r\n" + 
			" on p.passId = s.contractorSupervisoryId where p.passFor = 2\r\n" + 
			"")
	List<PassRequest> getAllByContractorSupervisory(@Param("passFor") String passFor);
	
	
	@Query("select p.passGenerationId,p.passId,p.approvedStatus,p.rejectedRemarks,p.letterNo,p.unitID,\r\n" + 
			"p.department,p.passFor,p.submission,d.driverName,d.iDProofType,d.iDProofNo\r\n" + 
			"from PassGeneration p INNER JOIN  ContractorDriver d\r\n" + 
			" on p.passId = d.contractorDriverId where p.passFor = 3\r\n" + 
			"")
	List<PassRequest> getAllByContractorDriver(@Param("passFor") String passFor);
	
	
	@Query("select p from PassGeneration p where p.passFor = :passFor and p.submission = :submission and p.unitID=:unitID and p.vendorId=:vendorId")
	List<PassGeneration> getBySubmissionAndPassFor(@Param("passFor") String passFor,@Param("submission") String submission,
			@Param("unitID") int unitID,@Param("vendorId") int vendorId);
	
	
	@Query("select p from PassGeneration p where p.passFor = :passFor and p.approvedStatus = :approvedStatus and p.unitID=:unitID and p.vendorId=:vendorId ")
	List<PassGeneration> getByApprovedStatusAndPassFor(@Param("passFor") String passFor,@Param("approvedStatus") String approvedStatus,
			@Param("unitID") int unitID,@Param("vendorId") int vendorId);
	
	@Query("select p from PassGeneration p where p.passFor = :passFor and p.unitID=:unitID and p.vendorId=:vendorId")
	List<PassGeneration>  getForPassFor(@Param("passFor") String passFor,@Param("unitID") int unitID,@Param("vendorId") int vendorId);
	
		
	@Query("select p from PassGeneration p where p.passFor = :passFor and p.vendorId=:vendorId")
	List<PassGeneration>  getPassGenerationByPassFor(@Param("passFor") String passFor,@Param("vendorId") int vendorId);
	
	
	 @Modifying
	 @Transactional
	 @Query("update PassGeneration pass set pass.gatePassStatus=:gatePassStatus where pass.passGenerationId=:passGenerationId")
	
	void updateGatePassStatus(@Param("gatePassStatus") String gatePassStatus,@Param("passGenerationId") int passGenerationId);
	
	
	 @Modifying
	 @Transactional
	 @Query("update PassGenerationSchedule pass set pass.gatePassStatus=:gatePassStatus,pass.gatePassCheckOut=:gatePassStatus,pass.checkOutTime=:checkOutTime where pass.passGenerationId=:passGenerationId")
	
	 void updateCheckOut(@Param("gatePassStatus") String gatePassStatus,@Param("passGenerationId") int passGenerationId,@Param("checkOutTime") String checkOutTime);
	 
	 
	
	 @Query("select p from PassGeneration p where p.passFor = :passFor and p.approvedStatus = :approvedStatus and p.vendorId=:vendorId ")
		List<PassGeneration> getByApprovedStatusAndVendorId(@Param("passFor") String passFor,@Param("approvedStatus") String approvedStatus,
			@Param("vendorId") int vendorId);
		
	
	
	 @Query("select p from PassGeneration p where p.passFor = :passFor and p.passId = :passId and p.vendorId=:vendorId ")
		List<PassGeneration> getByPassIdAndVendorId(@Param("passFor") String passFor,@Param("passId") int passId,
			@Param("vendorId") int vendorId);
	

	 @Query("select p from PassGeneration p where p.passFor = :passFor")
		List<PassGeneration>  getByPassFor(@Param("passFor") String passFor);
		
	
	 @Query("select p from PassGeneration p where p.passFor = :passFor and p.approvedStatus = :approvedStatus")
		List<PassGeneration>  getByPassForApprovedStatus(@Param("passFor") String passFor,@Param("approvedStatus") String approvedStatus);
	
	 
	 @Query("select p from PassGeneration p where p.passFor = :passFor and p.submission = :submission")
		List<PassGeneration> getBySubmissionPassFor(@Param("passFor") String passFor,@Param("submission") String submission);
		
	 
	 @Query("select p from PassGeneration p where p.passFor = :passFor and p.submission = :submission and p.vendorId=:vendorId ")
		List<PassGeneration> getBySubmissionAndVendorId(@Param("passFor") String passFor,@Param("submission") String submission,
			@Param("vendorId") int vendorId);
	 
	 @Query("select p from PassGeneration p where p.passFor = :passFor and p.vendorId=:vendorId and p.gatePassStatus =:gatePassStatus and p.unitID=:unitID ")
	 List<PassGeneration> getByIdsAndStatus(@Param("passFor") String passFor,@Param("vendorId") int vendorId,@Param("gatePassStatus") String gatePassStatus,
			@Param("unitID") int unitID);
	 
	 
	 
	 @Query("select p from PassGeneration p where p.passFor = :passFor and p.vendorId=:vendorId and p.gatePassStatus =:gatePassStatus and p.unitID=:unitID "
	 		+ "and passValidFromDate BETWEEN :passValidFromDate and :passValidToDate")
		List<PassGeneration> getByDetails(@Param("passFor") String passFor,@Param("vendorId") int vendorId,@Param("gatePassStatus") String gatePassStatus,
				@Param("passValidFromDate") Date passValidFromDate,@Param("passValidToDate") Date passValidToDate,
			@Param("unitID") int unitID);
	 
	
	 @Query("select p from PassGeneration p where p.passFor = :passFor and p.vendorId=:vendorId and p.unitID=:unitID "
		 		+ "and passValidFromDate BETWEEN :passValidFromDate and :passValidToDate")
			List<PassGeneration> getByList(@Param("passFor") String passFor,@Param("vendorId") int vendorId,
					@Param("passValidFromDate") Date passValidFromDate,@Param("passValidToDate") Date passValidToDate,
				@Param("unitID") int unitID);

	 
	
	 @Query("select p from PassGeneration p where p.passFor = :passFor and p.vendorId=:vendorId and p.unitID=:unitID and"
	 		+ " p.unitApproval =:unitApproval")
		List<PassGeneration> getByUnitApprovalPassForVendorId(@Param("passFor") String passFor,@Param("vendorId") int vendorId,
				@Param("unitID") int unitID,@Param("unitApproval") String unitApproval);
	 //@Query(value="SELECT *  FROM pass_generation_tbl where barcode_id=:barCodeId limit 1", nativeQuery = true)
	  @Query("select p from PassGeneration p where p.barCodeId=:barCodeId")
		List<PassGeneration> getAllDetailsByBarCode(@Param("barCodeId") String barCodeId);
	  
	  
	  //@Query("select p from PassGeneration p where p.passFor = :passFor and p.vendorId=:vendorId and p.unitID=:UnitID and"
		 		//+ " p.passId =:PassID order by passGenerationId desc limit 1")
			//List<PassGeneration> GetRenewValidateDates(@Param("passFor") String passFor,@Param("vendorId") int vendorId,
				//	@Param("PassID") int PassID,@Param("UnitID") int IntID);
	  
	  @Query(value="select * from pass_generation_tbl p where p.passfor = :passFor and p.vendor_id=:vendorId and p.unit_id=:UnitID and p.pass_id =:PassID order by pass_generation_id desc limit 1", nativeQuery = true)
			List<PassGeneration> GetRenewValidateDates(@Param("passFor") String passFor,@Param("vendorId") int vendorId,
					@Param("PassID") int PassID,@Param("UnitID") int IntID);
	 
	  @Query(value="SELECT pt.pass_transaction_id as PassTransactionID,pg.pass_id  as PassID, pg.department as DeptID,pg.passfor as PassFor,pg.work_location as WorkLocation, pt.gate_checkin_and_checkout as Time,pt.gate_status as Status,pg.type_of_pass as PassType,pt.unit_id as UnitID , pg.vendor_id as VendorID,pg.pass_generation_id as passGenerationId , cd.name_of_supervisor as Name from pass_transaction_tbl pt left join pass_generation_tbl pg on pg.pass_generation_id=pt.pass_id left join contractor_supervisory_tbl cd on cd.contractor_supervisory_id=pg.pass_id  where pt.gate_status=:status and pg.passfor=:passFor and pt.date between :fromDate and :toDate group by pt.pass_transaction_id,pg.pass_id , pg.department,pg.passfor,pg.work_location,pt.gate_checkin_and_checkout,pt.gate_status,pg.type_of_pass,pt.unit_id,pg.vendor_id,pg.pass_generation_id ,cd.name_of_supervisor", nativeQuery = true)
		List<MPassEntryDt> GetPassEntryDtSup(@Param("passFor") String passFor,@Param("status") String status,@Param("fromDate") String fromDate,@Param("toDate") String toDate);
	  
	  @Query(value="SELECT pt.pass_transaction_id as PassTransactionID,pg.pass_id  as PassID, pg.department as DeptID,pg.passfor as PassFor,pg.work_location as WorkLocation, pt.gate_checkin_and_checkout as Time,pt.gate_status as Status,pg.type_of_pass as PassType,pt.unit_id as UnitID , pg.vendor_id as VendorID,pg.pass_generation_id as passGenerationId , cd.driver_name as Name from pass_transaction_tbl pt left join pass_generation_tbl pg on pg.pass_generation_id=pt.pass_id left join contractor_driver_tbl cd on cd.contractor_driver_id=pg.pass_id  where pt.gate_status=:status and pg.passfor=:passFor and pt.date between :fromDate and :toDate group by pt.pass_transaction_id,pg.pass_id , pg.department,pg.passfor,pg.work_location,pt.gate_checkin_and_checkout,pt.gate_status,pg.type_of_pass,pt.unit_id,pg.vendor_id,pg.pass_generation_id ,cd.driver_name", nativeQuery = true)
		List<MPassEntryDt> GetPassEntryDtDriver(@Param("passFor") String passFor,@Param("status") String status,@Param("fromDate") String fromDate,@Param("toDate") String toDate);
	  
	  @Query(value="SELECT pt.pass_transaction_id as PassTransactionID,pg.pass_id  as PassID, pg.department as DeptID,pg.passfor as PassFor,pg.work_location as WorkLocation, pt.gate_checkin_and_checkout as Time,pt.gate_status as Status,pg.type_of_pass as PassType,pt.unit_id as UnitID , pg.vendor_id as VendorID,pg.pass_generation_id as passGenerationId , cd.name_of_worker as Name from pass_transaction_tbl pt left join pass_generation_tbl pg on pg.pass_generation_id=pt.pass_id left join contractor_worker_tbl cd on cd.contractor_worker_id=pg.pass_id  where pt.gate_status=:status and pg.passfor=:passFor and pt.date between :fromDate and :toDate group by pt.pass_transaction_id,pg.pass_id , pg.department,pg.passfor,pg.work_location,pt.gate_checkin_and_checkout,pt.gate_status,pg.type_of_pass,pt.unit_id,pg.vendor_id,pg.pass_generation_id ,cd.name_of_worker", nativeQuery = true)
		List<MPassEntryDt> GetPassEntryDtWorker(@Param("passFor") String passFor,@Param("status") String status,@Param("fromDate") String fromDate,@Param("toDate") String toDate);


	 
}
