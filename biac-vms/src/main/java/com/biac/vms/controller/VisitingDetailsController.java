package com.biac.vms.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.biac.vms.entity.VisitingDetails;
import com.biac.vms.service.VisitingDetailsService;

@RestController
@RequestMapping("api/vms/visitor/details")
@CrossOrigin(origins ="*", allowedHeaders = "*",maxAge = 3600)
public class VisitingDetailsController {

	@Autowired
	VisitingDetailsService visitingDetailsService;
	
//	 @PostMapping("")
//	 public VisitingDetails saveVisitingdetails(@RequestBody VisitingDetails visitingdetails) {
//		 return vdservice.saveVisitingDetails(visitingdetails);
//	 }
	
	@PutMapping("/unBlockVisitor")
	public VisitingDetails updateVisitorStatus(@RequestBody VisitingDetails visitingDetails) {
		return visitingDetailsService.updateVisitorDetails(visitingDetails);
	}
}
