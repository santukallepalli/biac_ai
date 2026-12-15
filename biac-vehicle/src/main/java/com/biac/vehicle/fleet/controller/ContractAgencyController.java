package com.biac.vehicle.fleet.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.biac.vehicle.fleet.entity.ContractAgency;
import com.biac.vehicle.fleet.model.ContractRequest;
import com.biac.vehicle.fleet.model.MContractDrivers;
import com.biac.vehicle.fleet.model.MContractRequest;
import com.biac.vehicle.fleet.model.MValidatieIdProof;
import com.biac.vehicle.fleet.model.ServiceResponse;
import com.biac.vehicle.fleet.model.VendorDropDown;
import com.biac.vehicle.fleet.service.ContractAgencyService;


@CrossOrigin(origins ="*", allowedHeaders = "*",maxAge = 3600)
@RestController
@RequestMapping("api/contractAgency")
public class ContractAgencyController {

	@Autowired
	private ContractAgencyService contractAgencyService;
	
	
	@PostMapping("")
	public ContractAgency saveContractAgency(@RequestBody ContractAgency contractAgency) {
		return contractAgencyService.saveContractAgency(contractAgency);
	}
	
	
//	@PostMapping("")
//	public ContractAgency saveContractAgency(@RequestBody MContractRequest contract) {
//		return contractAgencyService.saveContractAgency(contract);
//	}
	
	
	
	@GetMapping("/all")
	public List<ContractAgency> getAllContract() {
		return contractAgencyService.getallContractAgency();
	}
	
	@GetMapping("/{contractorId}")
	public ContractAgency getContractAgencyById(@PathVariable("contractorId")Integer contractorId) {
		return contractAgencyService.getContract(contractorId);
	}
	
	@PutMapping(value="/{contractorId}")
	public ContractAgency editContractAgency(@RequestBody ContractAgency contractAgency,@PathVariable("contractorId")Integer contractorId) {
		return contractAgencyService.editContract(contractAgency);
	}
	
	
	@GetMapping("/allDetails")
	public List<ContractRequest> getAllDetails(){
		return contractAgencyService.getAllDetails();
	}
	
	
	@GetMapping("/statusUpdate")
	public ServiceResponse statusUpdation(@RequestParam(name="contractorId") int contractorId,@RequestParam(name="status") String status) {
		contractAgencyService.updateStatus(contractorId, status);
		String message= null;
		if(status != null) {
			message = "status activated successfully";
		}else {
			message = "status deactivated successfully";
		}
		return new ServiceResponse("success", message);
	}

	
	
	@GetMapping("/statusUpdateAndRejectedRemarks")
	public ServiceResponse updateStatusAndRemarks(@RequestParam(name="contractorId") int contractorId,@RequestParam(name="status") String status,@RequestParam(name="rejectedRemarks") String rejectedRemarks) {
		contractAgencyService.updateStatusAndRemakrs(contractorId, status, rejectedRemarks);
		String message = null;
		if(status !=null && rejectedRemarks != null) {
			message = "status and remarks activated successfully";
		}else {
			message = "status and remarks deactivated successfully";
		}
		return new ServiceResponse("success", message);
	}
	
	@GetMapping("/updateSubmission")
	public ServiceResponse updateSubmission(@RequestParam(name="contractorId") int contractorId,@RequestParam(name="submission") String submission) {
		contractAgencyService.updateSubmission(contractorId, submission);
		String message = null;
		if(submission != null) {
			message = "submission activated successfully";
		}else {
			message = "submission deactivated successfully";
		}
		return new ServiceResponse("success", message);
	}
	
	
	@GetMapping("/statusUpdateAndRemarks")
	public ServiceResponse updateRemarks(@RequestParam(name="contractorId") int contractorId,@RequestParam(name="status") String status,@RequestParam(name="remarks") String remarks) {
		contractAgencyService.updateRemarks(contractorId, status, remarks);
		String message = null;
		if(status !=null && remarks != null) {
			message = "status and remarks activated successfully";
		}else {
			message = "status and remarks deactivated successfully";
		}
		return new ServiceResponse("success", message);
	}
	
	
	
	@GetMapping("/status")
	public List<ContractAgency> getAllDetailsByStatus(@RequestParam(name="status")String status) {
		return contractAgencyService.getListByStatus(status);
	}
	
	
	@GetMapping("/submission")
	public List<ContractAgency> getBySubmission(@RequestParam(name="submission")String submission) {
		return contractAgencyService.getListBySubmission(submission);
	}
	
	
	@GetMapping("/unitId")
	public List<ContractAgency> getDetailsByUnitID(@RequestParam(name="unitID")Integer unitID) {
		return contractAgencyService.getListByUnitID(unitID);
	}
	
	
	 
	 @GetMapping("/contractDrivers")
	 public List<MContractDrivers> getMContractDrivers(@RequestParam(name="unitID")Integer unitID,@RequestParam(name="RoleID")Integer RoleID) {
		 return contractAgencyService.getContractDrivers(unitID,RoleID);
	 }
	
	
	
		@GetMapping("/securitySubmissionUpdate")
		public ServiceResponse securitySubmissionUpdation(@RequestParam(name="contractorId") int contractorId,@RequestParam(name="securitySubmission") String securitySubmission) {
			contractAgencyService.updatesecuritySubmission(contractorId, securitySubmission);
			
			String message= null;
			if(securitySubmission != null) {
				message = "securitySubmission activated successfully";
			}else {
				message = "securitySubmission deactivated successfully";
			}
			return new ServiceResponse("success", message);
		}

	
		@GetMapping("/clearanceSubmissionUpdate")
		public ServiceResponse clearanceSubmissionUpdation(@RequestParam(name="contractorId") int contractorId,@RequestParam(name="clearanceSubmission") String clearanceSubmission) {
			contractAgencyService.updateclearanceSubmission(contractorId, clearanceSubmission);
			String message= null;
			if(clearanceSubmission != null) {
				message = "clearanceSubmission activated successfully";
			}else {
				message = "clearanceSubmission deactivated successfully";
			}
			return new ServiceResponse("success", message);
		}

	
	
		@GetMapping("/hodAdminApprovalSubmissionUpdate")
		public ServiceResponse hodAdminApprovalSubmissionUpdation(@RequestParam(name="contractorId") int contractorId,@RequestParam(name="hodAdminApprovalSubmission") String hodAdminApprovalSubmission) {
			contractAgencyService.updatehodAdminApprovalSubmission(contractorId, hodAdminApprovalSubmission);
			
			String message= null;
			if(hodAdminApprovalSubmission != null) {
				message = "hodAdminApprovalSubmission activated successfully";
			}else {
				message = "hodAdminApprovalSubmission deactivated successfully";
			}
			return new ServiceResponse("success", message);
		}

		
		
		@GetMapping("/securitySubmission")
		public List<ContractAgency> getBySecuritySubmission(@RequestParam(name="securitySubmission")String securitySubmission) {
			return contractAgencyService.getListBysecuritySubmission(securitySubmission);
		}
		
		
		@GetMapping("/clearanceSubmission")
		public List<ContractAgency> getByClearanceSubmission(@RequestParam(name="clearanceSubmission")String clearanceSubmission) {
			return contractAgencyService.getListByclearanceSubmission(clearanceSubmission);
		}

		
		@GetMapping("/hodAdminApprovalSubmission")
		public List<ContractAgency> getByhodAdminApprovalSubmission(@RequestParam(name="hodAdminApprovalSubmission")String hodAdminApprovalSubmission) {
			return contractAgencyService.getListByhodAdminApprovalSubmission(hodAdminApprovalSubmission);
		}
		
		
		@GetMapping("/vendorDropDown")
		public List<VendorDropDown> getByVendorDropDown() {
			return contractAgencyService.vendorDropDownDetails();
		}
	
		@GetMapping("/ValidateIDProff")
		public Object ValidateIDProff(String idnumber) {
			return contractAgencyService.GetValidateIDProof(idnumber);
		}
		
}
