package com.biac.vms.controller;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.biac.vms.entity.VisitingSchedule;
import com.biac.vms.model.ServiceResponse;
import com.biac.vms.service.VisitingScheduleService;

@RestController
@RequestMapping("api/vms/visitor")
@CrossOrigin(origins ="*", allowedHeaders = "*",maxAge = 3600)
public class VisitingScheduleController {

	@Autowired
	VisitingScheduleService visitingScheduleService;
	
	@PutMapping("/approve")
	VisitingSchedule approveVisitor(@RequestBody VisitingSchedule visitingSchedule) {
		return visitingScheduleService.approveVisitor(visitingSchedule);
    }
	
	
	
	 @GetMapping("/date")
	 public List<VisitingSchedule> findDate(@DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @RequestParam("startDate") Date startDate,
			 @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @RequestParam("endDate") Date endDate){
		 
		 System.out.println(startDate +" , "+endDate);
		 return visitingScheduleService.findByDate(startDate, endDate);
	 }
	
	 
	 @GetMapping("/visitingScheduleStartDateUpdation")
	 public ServiceResponse visitingScheduleStartDateUpdation(@DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @RequestParam("startDate") Date startDate,
			 @RequestParam Long visitingScheduleId) {
		 visitingScheduleService.VisitingScheduleStartDate(startDate, visitingScheduleId);
			return new ServiceResponse("success", "Status updation successfully","");
	 }


	 
	 @GetMapping("/visitingScheduleEndDateUpdation")
	 public ServiceResponse visitingScheduleEndDateUpdation( @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @RequestParam("endDate") Date endDate,
			 @RequestParam Long visitingScheduleId) {
		 visitingScheduleService.VisitingScheduleEndDate(endDate, visitingScheduleId);
			return new ServiceResponse("success", "Status updation successfully","");
	 }

	 
	 @GetMapping("/visitorUnitCheckInStatusUpdation")
	 public ServiceResponse visitorUnitCheckInStatusUpdation(@RequestParam String unitCheckIn,@RequestParam Long visitingScheduleId,@RequestParam String remarks) {
		 visitingScheduleService.visitorUnitCheckInUpdation(unitCheckIn, visitingScheduleId,remarks);
			return new ServiceResponse("success", "Status updation successfully","");
	 }


	 @GetMapping("/visitorUnitCheckOutStatusUpdation")
	 public ServiceResponse visitorUnitCheckOutStatusUpdation(@RequestParam String unitCheckOut,@RequestParam Long visitingScheduleId) {
		 visitingScheduleService.visitorUnitCheckOutUpdation(unitCheckOut, visitingScheduleId);
			return new ServiceResponse("success", "Status updation successfully","");
	 }

	
	 @GetMapping("/visitorUnitStatusUpdation")
	 public ServiceResponse visitorUnitStatusUpdation(@RequestParam String unitStatus,@RequestParam Long visitingScheduleId) {
		 visitingScheduleService.visitorUnitStatusUpdation(unitStatus, visitingScheduleId);
			return new ServiceResponse("success", "Status updation successfully","");
	 }

	 
	 @GetMapping("/visitorMainGateStatusUpdation")
	 public ServiceResponse visitorMainGateStatusUpdation(@RequestParam String mainGateStatus,@RequestParam Long visitingScheduleId) {
		 visitingScheduleService.visitorMainGateStatusUpdation(mainGateStatus, visitingScheduleId);
			return new ServiceResponse("success", "Status updation successfully","");
	 }

	 
	 @GetMapping("/visitorMainGateCheckInUpdation")
	 public ServiceResponse visitorMainGateCheckInUpdation(@RequestParam String fromTime,@RequestParam Long visitingScheduleId) {
		 visitingScheduleService.visitorMainGateCheckInUpdation(fromTime, visitingScheduleId);
			return new ServiceResponse("success", "Status updation successfully","");
	 }

	
	 @GetMapping("/visitorMainGateCheckOutUpdation")
	 public ServiceResponse visitorMainGateCheckOutUpdation(@RequestParam String toTime,@RequestParam Long visitingScheduleId) {
		 visitingScheduleService.visitorMainGateCheckOutUpdation(toTime, visitingScheduleId);
			return new ServiceResponse("success", "Status updation successfully","");
	 }

	 
}
