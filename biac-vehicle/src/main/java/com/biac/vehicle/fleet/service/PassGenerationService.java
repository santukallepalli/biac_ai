package com.biac.vehicle.fleet.service;

import java.util.Date;
import java.util.List;

import org.springframework.data.repository.query.Param;

import com.biac.vehicle.fleet.entity.PassGeneration;
import com.biac.vehicle.fleet.model.MPassEntryDt;
import com.biac.vehicle.fleet.model.PassRequest;
import com.biac.vehicle.fleet.model.PassRequestBarCode;
import com.biac.vehicle.fleet.model.PassTabRequest;

public interface PassGenerationService {

	PassGeneration savePass(PassGeneration passGeneration);
	
	List<PassGeneration> getAllPassGeneration();
	
	PassGeneration getById(int passGenerationId);
	
	List<PassGeneration> getByBarCodeIdAndValidFromDate(String barCodeId,Date passValidFromDate);

	List<PassRequest> getByPassFor(String passFor);
	
	List<PassGeneration> getBySubmissionAndPassFor(String passFor,String submission,int unitID,int vendorId);
	
	List<PassGeneration> getByApprovedStatusAndPassFor(String passFor,String approvedStatus,int unitID,int vendorId);
	
	List<PassGeneration> getPassFor(String passFor,int unitID,int vendorId);
	
	List<PassTabRequest> getByTabPassFor(String passFor);
	
	List<PassGeneration> getPassGenerationPassFor(String passFor,int vendorId);
		
	List<PassRequestBarCode> getByBarcodeId(String passFor, String barCodeId);
	
	List<PassRequestBarCode> getByBarcodeIdUnit(String passFor, String barCodeId, int UnitID);
		
	void insertAndUpdate(int passGenerationId,String gatePassStatus);
	
	void checkOutUpdate(int passGenerationId,String gatePassStatus);
	
	List<PassGeneration> getByApprovedStatusAndVendorId(String passFor,String approvedStatus,int vendorId);
	
	List<PassGeneration> getByPassIdAndVendorId(String passFor,int passId,int vendorId);
	
	List<PassGeneration> getPassFor(String passFor);
	
	List<PassGeneration> getPassForAndApprovedStatus(String passFor,String approvedStatus);
	
	List<PassGeneration> getPassForSubmission(String passFor,String submission);
	
	List<PassGeneration> getBySubmissionAndPassForVendorId(String passFor,String submission,int vendorId);
	
	List<PassGeneration> getByDetails(String passFor,int vendorId,String gatePassStatus,int unitID);
	
	List<PassGeneration> getByDetailsByDates(String passFor,int vendorId,String gatePassStatus,Date passValidFromDate,Date passValidToDate,int unitID);

	List<PassGeneration> getByDetailsList(String passFor,int vendorId,Date passValidFromDate,Date passValidToDate,int unitID);

	List<PassGeneration> getByListPassForUntiApproval(String passFor,int vendorId,int unitID,String unitApproval);
	
	List<PassGeneration> GetRenewValidateDates(String passFor,int vendorId,int PassID,int unitID );
	
	List<MPassEntryDt> GetPassEntryDt(String passFor, String status ,String fromDate, String toDate, int UnitID);
	
	List<MPassEntryDt> GetUnitPassEntryDt(String passFor, String status ,String fromDate, String toDate, int UnitID);
	
	String getBarCodebyPassID(String PassID,String passFor); 
	
}
