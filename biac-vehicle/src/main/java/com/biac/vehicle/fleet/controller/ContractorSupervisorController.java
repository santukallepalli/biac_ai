package com.biac.vehicle.fleet.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

import javax.servlet.ServletContext;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.biac.vehicle.fleet.entity.ContractorSupervisory;
import com.biac.vehicle.fleet.entity.ContractorWorker;
import com.biac.vehicle.fleet.model.ServiceResponse;
import com.biac.vehicle.fleet.service.ContractorSupervisorService;

@CrossOrigin(origins ="*", allowedHeaders = "*",maxAge = 3600)
@RestController
@RequestMapping("api/contractorSupervisor")
public class ContractorSupervisorController {

	@Autowired
	private ContractorSupervisorService  contractorSupervisorService;
	
	 @Autowired
	 ServletContext context;
	
	
	@PostMapping("")
	public ContractorSupervisory saveContractorSupervisory(@RequestBody ContractorSupervisory contractorSupervisory) {
		return contractorSupervisorService.saveContractorSupervisor(contractorSupervisory);
	}
		
	
	@GetMapping("/all")
	public List<ContractorSupervisory> getAllContract() {
		return contractorSupervisorService.getallContractorSupervisor();
	}
	
	@GetMapping("/{contractorSupervisoryId}")
	public ContractorSupervisory getContractorSupervisoryById(@PathVariable("contractorSupervisoryId")Integer contractorSupervisoryId) {
		return contractorSupervisorService.getContract(contractorSupervisoryId);
	}
	
	@GetMapping("/updateStatus")
	public ServiceResponse updateStatus(@RequestParam(name="contractorSupervisoryId") int contractorSupervisoryId,@RequestParam(name="status") String status) {
		contractorSupervisorService.updateStatus(contractorSupervisoryId, status);
		String message = null;
		if(status !=null) {
			message = "status and  activated successfully";
		}else {
			message = "status and  deactivated successfully";
		}
		return new ServiceResponse("success", message);
	}
	
	
	@GetMapping("/getByUnitContractorId")
	public List<ContractorSupervisory> getByIds(@RequestParam(name="unitID") int unitID,@RequestParam(name="contractorId") int contractorId) {
		return contractorSupervisorService.getByUnitContractorId(unitID, contractorId);
		
	}

	
	 @PostMapping("/uploadPhoto")
		public ServiceResponse uploadDocument(@RequestParam("contractorSupervisoryId")int contractorSupervisoryId,@RequestParam(value ="photourl",required=false) MultipartFile photourl) {
		 String fileName = StringUtils.cleanPath(photourl.getOriginalFilename());
			//Path path = Paths.get(fileName + fileName);
		 UUID uuid = UUID.randomUUID();
			try {
				   byte[] bytes = photourl.getBytes();
		            Path path = Paths.get(context.getRealPath("files/photos/")+ uuid + fileName);
		            Files.write(path, bytes);

			} catch (IOException e) {
				e.printStackTrace();
			}
			String fileDownloadUri = ServletUriComponentsBuilder.fromCurrentContextPath()
					.path("/files/photos/")
					.path(uuid+ fileName )
					.toUriString();
	 	 		 
			contractorSupervisorService.photoUpload(contractorSupervisoryId, fileDownloadUri);
			return new ServiceResponse("success", "Status updation successfully");

	 }


	 
	 @GetMapping("/getByContractorId")
		public List<ContractorSupervisory> getByContractorId(@RequestParam(name="contractorId") int contractorId) {
			return contractorSupervisorService.getByContractorId(contractorId);
			
		}

	 
}
