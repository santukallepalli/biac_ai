package com.biac.vehicle.fleet.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.biac.vehicle.fleet.entity.PassGenerationSchedule;
import com.biac.vehicle.fleet.model.ServiceResponse;
import com.biac.vehicle.fleet.service.PassGenerationScheduleService;

@CrossOrigin(origins ="*", allowedHeaders = "*",maxAge = 3600)
@RestController
@RequestMapping("api/passGenerationSchedule")
public class PassGenerationScheduleController {
	
	@Autowired
	private PassGenerationScheduleService passService;
	
	
	@PostMapping("")
	public PassGenerationSchedule save(@RequestBody PassGenerationSchedule passGenerationSchedule) {
		return passService.saveSchedule(passGenerationSchedule);
	}

	
	@GetMapping("/all")
	public List<PassGenerationSchedule> getAll() {
		return passService.getList();
	}
	
	@GetMapping("/{passGenerationScheduleId}")
	public PassGenerationSchedule getById(@PathVariable("passGenerationScheduleId")int passGenerationScheduleId) {
		return passService.getById(passGenerationScheduleId);
	}
	
	
	@GetMapping("/passGenerationScheduleGatePassStatusUpdation")
	 public ServiceResponse additionalVisitorMainGateStatusUpdation(@RequestParam int passGenerationScheduleId,@RequestParam String gatePassStatus) {
		passService.passGenerationScheduleGatePassStatus(passGenerationScheduleId, gatePassStatus);
		 if(gatePassStatus.equals("IN"))
		 {
			return new ServiceResponse("success", "Status IN updation successfully");
		 }
		 else
		 {
			 
			 return new ServiceResponse("success", "Status OUT updation successfully");
			 
		 }
		
	 }

	
	 @GetMapping("/unitCheckIn")
	 public ServiceResponse unitCheckInUpdate(@RequestParam int passGenerationScheduleId,@RequestParam String unitCheckIn) {
		 passService.unitCheckInUpdate(passGenerationScheduleId, unitCheckIn);
			return new ServiceResponse("success", "UnitCheckIN updation successfully");
	 }
	
	
	 @GetMapping("/unitCheckOut")
	 public ServiceResponse unitCheckOutUpdate(@RequestParam int passGenerationScheduleId,@RequestParam String unitCheckOut) {
		 passService.unitCheckOutUpdate(passGenerationScheduleId, unitCheckOut);
			return new ServiceResponse("success", "UnitCheckOut updation successfully");
	 }
	

	 @GetMapping("/unitStatus")
	 public ServiceResponse unitStatusUpdate(@RequestParam int passGenerationScheduleId,@RequestParam String unitStatus) {
		 passService.unitStatusUpdate(passGenerationScheduleId, unitStatus);
			return new ServiceResponse("success", "UnitStatus updation successfully");
	 }

	 
	 @GetMapping("/passGenerationId")
	 public List<PassGenerationSchedule> getByPassGenerationId(@RequestParam int passGenerationId) {
		return passService.getBypassGenerationId(passGenerationId); 
	 }
	 
	 
}
