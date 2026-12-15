package com.biac.vehicle.fleet.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import javax.servlet.ServletContext;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.biac.vehicle.fleet.entity.LabourPass;
import com.biac.vehicle.fleet.model.ServiceResponse;
import com.biac.vehicle.fleet.service.LabourPassService;

@CrossOrigin(origins ="*", allowedHeaders = "*",maxAge = 3600)
@RestController
@RequestMapping("api/labourPass")
public class LabourPassController {

	@Autowired
	private LabourPassService  lPService;
	
	
	 @Autowired
	 ServletContext context;
	
	
	@PostMapping("")
	public LabourPass saveLabourPass(@RequestBody LabourPass labourPass) {
		return lPService.saveLabour(labourPass);
	}
	
	
	@GetMapping("/all")
	public List<LabourPass> getAllLabourPass() {
		return lPService.getAllLabourPass();
	}
	
	@GetMapping("/{labourPassId}")
	public LabourPass getLabourPass(@PathVariable("labourPassId")Long labourPassId) {
		return lPService.getLabourPassById(labourPassId);
	}
	
	@PutMapping(value="/{labourPassId}")
	public LabourPass editLabourPass(@RequestBody LabourPass labourPass) {
		return lPService.editLabourPass(labourPass);
	}
	
	
	
	 @PostMapping("/uploadPhoto")
		public ServiceResponse uploadDocument(@RequestParam("labourPassId")Long labourPassId,@RequestParam(value ="photourl",required=false) MultipartFile photourl) {
		 String fileName = StringUtils.cleanPath(photourl.getOriginalFilename());
			//Path path = Paths.get(fileName + fileName);
			try {
				   byte[] bytes = photourl.getBytes();
		            Path path = Paths.get(context.getRealPath("files/photos/") + fileName);
		            Files.write(path, bytes);

			} catch (IOException e) {
				e.printStackTrace();
			}
			String fileDownloadUri = ServletUriComponentsBuilder.fromCurrentContextPath()
					.path("/files/download/")
					.path(fileName)
					.toUriString();
	 	 		 
			lPService.photoUpload(labourPassId, fileDownloadUri);
			return new ServiceResponse("success", "Status updation successfully");

	 }

	
	 @GetMapping("/updateStatusAndRejectedRemarks")
		public ServiceResponse updateStatusAndRemarks(@RequestParam(name="labourPassId")Long labourPassId,@RequestParam(name="status")String status,@RequestParam(name="rejectedRemarks") String rejectedRemarks) {
		 lPService.updateIsActiveAndRejectedRemarks(labourPassId, status, rejectedRemarks);
			String message = null;
			if(status !=null && rejectedRemarks != null) {
				message = "status and rejectedRemarks activated successfully";
			}else {
				message = "status and rejectedRemarks deactivated successfully";
			}
			return new ServiceResponse("success", message);
		}
		
	
	 @GetMapping("/updateSubmission")
	 public ServiceResponse updateSubmission(@RequestParam(name="labourPassId")Long labourPassId,@RequestParam(name="submission")String submission) {
		 lPService.submissionUpdate(labourPassId, submission);
		 String message = null;
		 
		 if(submission != null) {
			 message = "submission submitted successfully";
		 } else {
			 message = "submission deactivated successfully";
		 }
		 return new ServiceResponse("success",message);
	 }
	
	
	 @GetMapping("/updateStatusRemarks")
	 public ServiceResponse updateStatusRemarks(@RequestParam(name="labourPassId")Long labourPassId,@RequestParam(name="status")String status,@RequestParam(name="remarks") String remarks) {
		 lPService.updateStatusRemarks(labourPassId, status, remarks);
		 String message = null;
		 
		 if(status != null && remarks != null) {
			 message = "status and remarks submitted successfully";
		 } else {
			 message = "status and remarks deactivated successfully";
		 }
		 return new ServiceResponse("success",message);
	 }
	 
	 
	 
		@GetMapping("/status")
		public List<LabourPass> getAllDetailsByStatus(@RequestParam(name="status")String status) {
			return lPService.getListByStatus(status);
		}
		
		
		@GetMapping("/submission")
		public List<LabourPass> getBySubmission(@RequestParam(name="submission")String submission) {
			return lPService.getListBySubmission(submission);
		}

	
		@GetMapping("/UnitId")
		public List<LabourPass> getByrequestUnitId(@RequestParam(name="requestUnitId")int requestUnitId) {
			return lPService.getListByUnitId(requestUnitId);
		}

	 
		@GetMapping("/contractorId")
		public List<LabourPass> getById(@RequestParam(name="contractorId")int contractorId) {
			return lPService.getListByContractorId(contractorId);
		}

	 
		@GetMapping("/UnitIdAndStatus")
		public List<LabourPass> getByrequestUnitIdAndStatus(@RequestParam(name="requestUnitId")int requestUnitId,@RequestParam(name="status")String status) {
			return lPService.getListByUnitIdAndStatus(requestUnitId, status);
		}

	
		@GetMapping("/UnitIdAndSubmission")
		public List<LabourPass> getByrequestUnitIdAndSubmission(@RequestParam(name="requestUnitId")int requestUnitId,@RequestParam(name="submission")String submission) {
			return lPService.getListByUnitIdAndSubmission(requestUnitId, submission);
		}

		
}
