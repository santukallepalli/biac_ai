package com.biac.vehicle.fleet.controller;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.biac.vehicle.fleet.entity.PassGeneration;
import com.biac.vehicle.fleet.model.MPassEntryDt;
import com.biac.vehicle.fleet.model.PassRequest;
import com.biac.vehicle.fleet.model.PassRequestBarCode;
import com.biac.vehicle.fleet.model.PassTabRequest;
import com.biac.vehicle.fleet.model.ServiceResponse;
import com.biac.vehicle.fleet.service.PassGenerationService;

@CrossOrigin(origins ="*", allowedHeaders = "*",maxAge = 3600)
@RestController
@RequestMapping("api/passGeneration")
public class PassGenerationController {

	@Autowired
	private PassGenerationService passService;
	
	@PostMapping("")
	public PassGeneration save(@RequestBody PassGeneration passGeneration) {
		return passService.savePass(passGeneration);
	}
	
	@GetMapping("/all")
	public List<PassGeneration> findAllList() {
		return passService.getAllPassGeneration();
	}
	
	@GetMapping("/{passGenerationId}")
	public PassGeneration getByPassGenerationId(@PathVariable("passGenerationId")int passGenerationId) {
		return passService.getById(passGenerationId);
	}
	
	
	@GetMapping("/searchByBarCodeAndFromDate")
	public List<PassGeneration> getDetailsByBarcodeAndFromDate(@DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @RequestParam("passValidFromDate") Date passValidFromDate,
			@RequestParam("barCodeId") String barCodeId ){
		return passService.getByBarCodeIdAndValidFromDate(barCodeId, passValidFromDate);
	}
	
	@GetMapping("/passFor")
	public List<PassRequest> getByPassFor(@RequestParam("passFor") String passFor) {
		return passService.getByPassFor(passFor);
	}
	
	
	@GetMapping("/searchByPassForAndSubmission")
	public List<PassGeneration> getDetailsBySubmissionAndPassFor(@RequestParam("passFor") String passFor,
			@RequestParam("submission") String submission,@RequestParam("unitID")Integer unitID,@RequestParam("vendorId")Integer vendorId ){
		return passService.getBySubmissionAndPassFor(passFor, submission, unitID, vendorId);
	}


	@GetMapping("/searchByPassForAndApprovedStatus")
	public List<PassGeneration> getDetailsByApprovedStatusAndPassFor(@RequestParam("passFor") String passFor,
			@RequestParam("approvedStatus") String approvedStatus,@RequestParam("unitID")Integer unitID,@RequestParam("vendorId")Integer vendorId ){
		return passService.getByApprovedStatusAndPassFor(passFor, approvedStatus, unitID, vendorId);
	}

	
	@GetMapping("/pass")
	public List<PassGeneration> getPassFor(@RequestParam("passFor") String passFor,@RequestParam("unitID")Integer unitID,@RequestParam("vendorId")Integer vendorId) {
		return passService.getPassFor(passFor, unitID, vendorId);
	}
	
	
	@GetMapping("/tabpassFor")
	public List<PassTabRequest> getByTabPassFor(@RequestParam("passFor") String passFor) {
		return passService.getByTabPassFor(passFor);
	}

	
	@GetMapping("/passByVendorId")
	public List<PassGeneration> getByPassFor(@RequestParam("passFor") String passFor,@RequestParam("vendorId")Integer vendorId) {
		return passService.getPassGenerationPassFor(passFor, vendorId);
	}

	
	@GetMapping("/passForAndbarCode")
	public List<PassRequestBarCode> getByTabBarcode(@RequestParam("passFor") String passFor,@RequestParam("barCodeId") String barCodeId) {
		return passService.getByBarcodeId(passFor, barCodeId);
	}
	
	@GetMapping("/passForAndbarCodeUnit")
	public List<PassRequestBarCode> passForAndbarCodeUnit(@RequestParam("passFor") String passFor,@RequestParam("barCodeId") String barCodeId,@RequestParam("UnitID") int UnitID) {
		return passService.getByBarcodeIdUnit(passFor, barCodeId,UnitID);
	}
	
	
	@GetMapping("/insertAndUpdate")
	public ServiceResponse insertAndUpdateByPassGenerationId(@RequestParam int passGenerationId,@RequestParam String gatePassStatus) {
		passService.insertAndUpdate(passGenerationId, gatePassStatus);
		return new ServiceResponse("success", "Status IN updation successfully");
 
	}
	
	
	@GetMapping("/checkOutUpdate")
	public ServiceResponse checkOutUpdateByPassGenerationId(@RequestParam int passGenerationId,@RequestParam String gatePassStatus) {
		passService.checkOutUpdate(passGenerationId, gatePassStatus);
		return new ServiceResponse("success", "Status OUT updation successfully");
 
	}

	
	@GetMapping("/searchByVendorIdAndApprovedStatus")
	public List<PassGeneration> getDetailsByApprovedStatusAndVendorId(@RequestParam("passFor") String passFor,
			@RequestParam("approvedStatus") String approvedStatus,@RequestParam("vendorId")Integer vendorId ){
		return passService.getByApprovedStatusAndVendorId(passFor, approvedStatus, vendorId);
	}


	@GetMapping("/searchByVendorIdAndPassId")
	public List<PassGeneration> getDetailsByPassIdAndVendorId(@RequestParam("passFor") String passFor,
			@RequestParam("passId") Integer passId,@RequestParam("vendorId")Integer vendorId ){
		return passService.getByPassIdAndVendorId(passFor, passId, vendorId);
	}

	
	@GetMapping("/searchByPassFor")
	public List<PassGeneration> getDetailsByPassFor(@RequestParam("passFor") String passFor ){
		return passService.getPassFor(passFor);
	}

	
	@GetMapping("/searchByPassForApprovedStatus")
	public List<PassGeneration> getDetailsByPassForStatus(@RequestParam("passFor") String passFor,@RequestParam("approvedStatus") String approvedStatus ){
		return passService.getPassForAndApprovedStatus(passFor, approvedStatus);
	}
	
	@GetMapping("/searchByPassForSubmission")
	public List<PassGeneration> getDetailsByPassForSubmission(@RequestParam("passFor") String passFor,@RequestParam("submission") String submission ){
		return passService.getPassForSubmission(passFor, submission);
	}
	
	@GetMapping("/searchByPassForSubmissionAndVendorId")
	public List<PassGeneration> getDetailsByVendorIdSubmission(@RequestParam("passFor") String passFor,@RequestParam("submission") String submission,@RequestParam("vendorId")Integer vendorId ){
		return passService.getBySubmissionAndPassForVendorId(passFor, submission, vendorId);
	}
	
	
	@GetMapping("/getByDetails")
	public List<PassGeneration> getDetails(@RequestParam String passFor,@RequestParam Integer vendorId,@RequestParam String gatePassStatus,@RequestParam int unitID ){
		return passService.getByDetails(passFor, vendorId, gatePassStatus, unitID);
	}
	

	@GetMapping("/getByDetailsByDates")
	public List<PassGeneration> getDetailsByDates(@RequestParam ("passFor")String passFor,@RequestParam ("vendorId")Integer vendorId,
			@RequestParam ("gatePassStatus")String gatePassStatus,@RequestParam ("unitID")int unitID,@DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @RequestParam("passValidFromDate") Date passValidFromDate,
			 @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @RequestParam("passValidToDate") Date passValidToDate ){
		
		 System.out.println(passFor+" , "+vendorId+" , "+gatePassStatus+" , "+passValidFromDate +" , "+passValidToDate+" , "+unitID);
		return passService.getByDetailsByDates(passFor, vendorId, gatePassStatus, passValidFromDate, passValidToDate, unitID);
	}


	
	@GetMapping("/getByDetailsByList")
	public List<PassGeneration> getDetailsByList(@RequestParam ("passFor")String passFor,@RequestParam ("vendorId")Integer vendorId,
			@RequestParam ("unitID")int unitID,@DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @RequestParam("passValidFromDate") Date passValidFromDate,
			 @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @RequestParam("passValidToDate") Date passValidToDate ){
		
		 System.out.println(passFor+" , "+vendorId+" , "+passValidFromDate +" , "+passValidToDate+" , "+unitID);
		return passService.getByDetailsList(passFor, vendorId, passValidFromDate, passValidToDate, unitID);
	}

	
	@GetMapping("/getByDetailsList")
	public List<PassGeneration> getDetailsList(@RequestParam String passFor,@RequestParam Integer vendorId,@RequestParam String unitApproval,@RequestParam int unitID ){
		return passService.getByListPassForUntiApproval(passFor, vendorId, unitID, unitApproval);
	}
	
	@GetMapping("/GetRenewValidateDates")
	public List<PassGeneration> GetRenewValidateDates(@RequestParam String passFor,@RequestParam Integer vendorId,@RequestParam Integer PassID,@RequestParam int unitID ){
		return passService.GetRenewValidateDates(passFor, vendorId, PassID, unitID);
	}
	
	@GetMapping("/GetPassEntryDt")
     public List<MPassEntryDt> GetPassEntryDt(String passFor, String status ,String fromDate, String toDate, int unitId) {
		
		return passService.GetPassEntryDt(passFor, status, fromDate, toDate,unitId);
	}
	
	@GetMapping("/GetUnitPassEntryDt")
    public List<MPassEntryDt> GetUnitPassEntryDt(String passFor, String status ,String fromDate, String toDate, int unitId) {
		
		return passService.GetUnitPassEntryDt(passFor, status, fromDate, toDate,unitId);
	}
	
	@GetMapping("/GetBarCodebyPassID")
    public  String getBarCodebyPassID (@RequestParam String PassID,@RequestParam String passFor)  {
		
		return passService.getBarCodebyPassID(PassID,passFor);
	}

}
