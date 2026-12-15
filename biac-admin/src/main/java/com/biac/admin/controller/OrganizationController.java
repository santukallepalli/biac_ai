package com.biac.admin.controller;

import java.util.Date;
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

import com.biac.admin.entity.Organization;
import com.biac.admin.model.ServiceResponse;
import com.biac.admin.service.OrganizationService;

@RestController
@CrossOrigin(origins="*", allowedHeaders="*")
@RequestMapping("/api/admin/organization")
public class OrganizationController {

	@Autowired
	private OrganizationService orgService;
	
	
	@PostMapping("")
	public Organization addOrganization(@RequestBody Organization organization) {
		
		System.out.println("organization:::"+organization);
		return orgService.addOrganization(organization);
		
	}
	
	@GetMapping("/{orgId}")
	public Organization getOrganization(@PathVariable("orgId") Long orgId) {
		
		return orgService.getOrganization(orgId);
		
	}
	
	@GetMapping("")
	public List<Organization> getOrganization() {
		
		return orgService.getOrganizations();
		
	}
	
	@GetMapping("/search")
	public List<Organization> searchOrganization(@RequestParam("fromDate") Date fromDate, @RequestParam("toDate") Date toDate) {
		
		return orgService.searchOrganizations(fromDate,  toDate);
		
	}
	
	@GetMapping("/parentOrganizations")
	public List<Organization> getParentOrganizations() {
		return orgService.getParentOrganizations();
		
	}
	
	@GetMapping("/units/{orgId}")
	public List<Organization> getOrganizationUnits(@PathVariable("orgId") Long orgId) {
		return orgService.getOrganizationUnits(orgId);
		
	}
	
	
	@GetMapping("/orgStatusUpdation")
	public ServiceResponse statusOrganizationUpdation(@RequestParam(name="orgId") Long orgId,@RequestParam(name="orgStatus") Boolean orgStatus) {
		orgService.statusOrganizationUpdation(orgId, orgStatus);
		String message= null;
		if(orgStatus) {
			message = "Organisation activated successfully";
		}else {
			message = "Organisation deactivated successfully";
		}
		return new ServiceResponse("success", message);
	}
	
	@GetMapping("/allUnits")
	public List<Organization> getAllUnits() {
		return orgService.getUnits();
	}
	
	
	
	

}
