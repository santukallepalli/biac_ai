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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.biac.vehicle.fleet.entity.SecurityClearance;
import com.biac.vehicle.fleet.model.ServiceResponse;
import com.biac.vehicle.fleet.service.SecurityClearanceService;

@CrossOrigin(origins ="*", allowedHeaders = "*",maxAge = 3600)
@RestController
@RequestMapping("api/securityClearance")

public class SecurityClearanceController {
	
	@Autowired
	private SecurityClearanceService  service;
	
	
	 @Autowired
	 ServletContext context;
	
	
	@PostMapping("")
	public SecurityClearance saveSecurity(@RequestBody SecurityClearance securityClearance) {
		return service.saveSecurity(securityClearance);
	}

	@GetMapping("/all")
	public List<SecurityClearance> getSecurity() {
		return service.getAllSecurity();
	}
	
	@GetMapping("/{contractorId}")
	public SecurityClearance getSecurity(@PathVariable(name = "contractorId")int contractorId) {
		return service.getById(contractorId);
	}
	
	
	
	 @PostMapping("/uploadDocument")
	 public ServiceResponse uploadDocument(@RequestParam("contractorId") int contractorId,@RequestParam(value="cOfCertificate",required=false) MultipartFile cOfCertificate,
	 @RequestParam(value="companysProfile",required=false) MultipartFile companysProfile,@RequestParam(value="cOfValidContract",required=false) MultipartFile cOfValidContract,
	 @RequestParam(value="pfAndEsi",required=false) MultipartFile pfAndEsi,@RequestParam(value="otherSecurity",required=false) MultipartFile otherSecurity) {

	 String fileName="" ;
	 String fileName1 ="";
	 String fileName2="" ;
	 String fileName3 ="";
	 String fileName4="" ;
	 String fileDownloadUri="";
	 String fileDownloadUrii="";
	 String fileDownloadUri2="";
	 String fileDownloadUri3="";
	 String fileDownloadUri4="";

	 //Path path = Paths.get(fileName + fileName);
	 try {

	 if(cOfCertificate!=null)
	 {
	 fileName = StringUtils.cleanPath(cOfCertificate.getOriginalFilename());
	 byte[] bytes = fileName.getBytes();
	 Path path = Paths.get(context.getRealPath("files/docs/") + fileName);
	 Files.write(path, cOfCertificate.getBytes());
	 fileDownloadUri = ServletUriComponentsBuilder.fromCurrentContextPath()
	 .path("/files/docs/")
	 .path(fileName)
	 .toUriString();
	 System.out.print(0);
	 }


	 if(companysProfile!=null)
	 {

	 fileName1 = StringUtils.cleanPath(companysProfile.getOriginalFilename());
	 byte[] bytes1 = fileName1.getBytes();
	 Path path1 = Paths.get(context.getRealPath("files/docs/") + fileName1);
	 Files.write(path1, companysProfile.getBytes());
	 fileDownloadUrii = ServletUriComponentsBuilder.fromCurrentContextPath()
	 .path("/files/docs/")
	 .path(fileName1)
	 .toUriString();
System.out.print(1);
	 }


	 if(cOfValidContract!=null)
	 {

	 fileName2 = StringUtils.cleanPath(cOfValidContract.getOriginalFilename());
	 byte[] bytes2 = fileName2.getBytes();
	 Path path2 = Paths.get(context.getRealPath("files/docs/") + fileName2);
	 Files.write(path2, cOfValidContract.getBytes());

	 fileDownloadUri2 = ServletUriComponentsBuilder.fromCurrentContextPath()
	 .path("/files/docs/")
	 .path(fileName2)
	 .toUriString();System.out.print(2);
	 }

	 if(pfAndEsi!=null)
	 {

	 fileName3 = StringUtils.cleanPath(pfAndEsi.getOriginalFilename());
	 byte[] bytes3 = fileName3.getBytes();
	 Path path3 = Paths.get(context.getRealPath("files/docs/") + fileName3);
	 Files.write(path3, pfAndEsi.getBytes());
	 fileDownloadUri3 = ServletUriComponentsBuilder.fromCurrentContextPath()
	 .path("/files/docs/")
	 .path(fileName3)
	 .toUriString();
	 System.out.print(3);
	 }

	 if(otherSecurity!=null)
	 {


	 fileName4 = StringUtils.cleanPath(otherSecurity.getOriginalFilename());

	 byte[] bytes4 = fileName4.getBytes();

	 Path path4 = Paths.get(context.getRealPath("files/docs/") + fileName4);

	 Files.write(path4, otherSecurity.getBytes());

	 fileDownloadUri4 = ServletUriComponentsBuilder.fromCurrentContextPath()
	 .path("/files/docs/")
	 .path(fileName4)
	 .toUriString();
	 System.out.print(4);
	 }
	 service.documentUpload(contractorId, fileDownloadUri, fileDownloadUrii, fileDownloadUri2, fileDownloadUri3, fileDownloadUri4);

	 } catch (IOException e) {
	 e.printStackTrace();
	 } 



	 return new ServiceResponse("success", "Status updation successfully");
	 }

	
	
	
//	 @PostMapping("/uploadDocument")
//		public ServiceResponse uploadDocument(@RequestParam("contractorId")  int contractorId,@RequestParam("cOfCertificate") MultipartFile cOfCertificate,
//				@RequestParam("companysProfile") MultipartFile companysProfile,@RequestParam("cOfValidContract") MultipartFile cOfValidContract,
//				@RequestParam("pfAndEsi") MultipartFile pfAndEsi,@RequestParam("otherSecurity") MultipartFile otherSecurity) {
//		 
//		 String fileName = StringUtils.cleanPath(cOfCertificate.getOriginalFilename());
//		 String fileName1 = StringUtils.cleanPath(companysProfile.getOriginalFilename());
//		 String fileName2 = StringUtils.cleanPath(cOfValidContract.getOriginalFilename());
//		 String fileName3 = StringUtils.cleanPath(pfAndEsi.getOriginalFilename());
//		 String fileName4 = StringUtils.cleanPath(otherSecurity.getOriginalFilename());
//					
//		 
//		 
//			//Path path = Paths.get(fileName + fileName);
//			try {
//				   byte[] bytes = fileName.getBytes();
//				   byte[] bytes1 = fileName1.getBytes();
//				   byte[] bytes2 = fileName2.getBytes();
//				   byte[] bytes3 = fileName3.getBytes();
//				   byte[] bytes4 = fileName4.getBytes();				   
//				   	Path path = Paths.get(context.getRealPath("files/docs/") + fileName);
//		            Path path1 = Paths.get(context.getRealPath("files/docs/") + fileName1);
//		            Path path2 = Paths.get(context.getRealPath("files/docs/") + fileName2);
//		            Path path3 = Paths.get(context.getRealPath("files/docs/") + fileName3);              
//		            Path path4 = Paths.get(context.getRealPath("files/docs/") + fileName4);
//		            
//		            
//		            Files.write(path, bytes);
//		            Files.write(path1, bytes1);
//		            Files.write(path2, bytes2);
//		            Files.write(path3, bytes3);
//		            Files.write(path4, bytes4);
//
//
//		            
//			} catch (IOException e) {
//				e.printStackTrace();
//			}
//			String fileDownloadUri = ServletUriComponentsBuilder.fromCurrentContextPath()
//					.path("/files/docs/")
//					.path(fileName)
//					.toUriString();
//		 		 
//			
//			String fileDownloadUrii = ServletUriComponentsBuilder.fromCurrentContextPath()
//					.path("/files/docs/")
//					.path(fileName1)
//					.toUriString();
//		 	
//			String fileDownloadUri2 = ServletUriComponentsBuilder.fromCurrentContextPath()
//					.path("/files/docs/")
//					.path(fileName2)
//					.toUriString();
//		 	
//			String fileDownloadUri3 = ServletUriComponentsBuilder.fromCurrentContextPath()
//					.path("/files/docs/")
//					.path(fileName3)
//					.toUriString();
//			String fileDownloadUri4 = ServletUriComponentsBuilder.fromCurrentContextPath()
//					.path("/files/docs/")
//					.path(fileName4)
//					.toUriString();
//		 	
//			
//		 service.documentUpload(contractorId, fileDownloadUri, fileDownloadUrii, fileDownloadUri2, fileDownloadUri3, fileDownloadUri4);
//			return new ServiceResponse("success", "Status updation successfully");
//		}
//
//	
	
	
		
	
}
