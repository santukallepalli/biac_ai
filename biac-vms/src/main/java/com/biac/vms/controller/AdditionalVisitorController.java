package com.biac.vms.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.biac.vms.model.AditionalVisitorDetails;
import com.biac.vms.model.ServiceResponse;
import com.biac.vms.service.AdditionalVisitorService;

@CrossOrigin(origins ="*", allowedHeaders = "*",maxAge = 3600)
@RestController
@RequestMapping("api/vms/additionalVisitor")
public class AdditionalVisitorController {
	
	@Autowired
	private AdditionalVisitorService aVService; 
	
	
//	 @GetMapping("/additionalVisitorStatusUpdation")
//	 public ServiceResponse additionalVisitorStatusUpdation(@RequestParam Long visitorId,@RequestParam Long additionalVisitorId,@RequestParam String status) {
//		 aVService.additionalVisitorStatusUpdation(visitorId, additionalVisitorId, status);
//			return new ServiceResponse("success", "Status updation successfully");
//	 }
//	
	@GetMapping("/additionalVisitorStatusUpdation")
	 public ServiceResponse additionalVisitorStatusUpdation(@RequestParam Long additionalVisitorId,@RequestParam String status) {
		 aVService.additionalVisitorStatusUpdation(additionalVisitorId, status);
			return new ServiceResponse("success", "Status updation successfully","");
	 }

	
	@GetMapping("/GetAdditionalVisitorsByID")
	 public List<AditionalVisitorDetails> getAdditionalVisitor(@RequestParam Long VisitorId) {
		return aVService.getAllAdditionalVisitor(VisitorId);
	 }
	
	
	
	@GetMapping("/additionalVisitorUnitCheckInUpdation")
	 public ServiceResponse additionalVisitorUnitCheckInUpdation(@RequestParam Long additionalVisitorId,@RequestParam String unitCheckIn,@RequestParam String remarks) {
		 aVService.additionalVisitorUnitCheckInUpdation(additionalVisitorId, unitCheckIn,remarks);
			return new ServiceResponse("success", "Status updation successfully","");
	 }


	
	@GetMapping("/additionalVisitorUnitCheckOutUpdation")
	 public ServiceResponse additionalVisitorUnitCheckOutUpdation(@RequestParam Long additionalVisitorId,@RequestParam String unitCheckOut) {
		 aVService.additionalVisitorUnitCheckOutUpdation(additionalVisitorId, unitCheckOut);
			return new ServiceResponse("success", "Status updation successfully","");
	 }

	
	
	
	
	
	@GetMapping("/additionalVisitorUnitStatusUpdation")
	 public ServiceResponse additionalVisitorUnitStatusUpdation(@RequestParam Long additionalVisitorId,@RequestParam String unitStatus) {
		 aVService.additionalVisitorUnitStatusUpdation(additionalVisitorId, unitStatus);
			return new ServiceResponse("success", "Status updation successfully","");
	 }

	

	
	@GetMapping("/additionalVisitorMainGateStatusUpdation")
	 public ServiceResponse additionalVisitorMainGateStatusUpdation(@RequestParam Long additionalVisitorId,@RequestParam String mainGateStatus) {
		 aVService.additionalVisitorMainGateStatusUpdation(additionalVisitorId, mainGateStatus);
		 if(mainGateStatus.equals("IN"))
		 {
			return new ServiceResponse("success", "Status updation successfully","IN");
		 }
		 else
		 {
			 
			 return new ServiceResponse("success", "Status updation successfully","OUT");
			 
		 }
			//return new ServiceResponse("success", "Status updation successfully");
	 }

	
	
//	@GetMapping("/additionalVisitorUnitCheckInUpdation")
//	 public ServiceResponse additionalVisitorUnitCheckIn(@RequestParam Long additionalVisitorId,@RequestParam String unitCheckIn,@RequestParam Long visitorId) {
//		 aVService.additionalVisitorUnitCheckInUpdation(additionalVisitorId, unitCheckIn, visitorId);
//			return new ServiceResponse("success", "Status updation successfully");
//	 }

}
