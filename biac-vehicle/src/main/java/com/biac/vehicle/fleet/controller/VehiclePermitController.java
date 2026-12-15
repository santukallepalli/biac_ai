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

import com.biac.vehicle.fleet.entity.VehiclePermit;
import com.biac.vehicle.fleet.model.PermitRequest;
import com.biac.vehicle.fleet.model.ServiceResponse;
import com.biac.vehicle.fleet.service.VehiclePermitService;

@CrossOrigin(origins ="*", allowedHeaders = "*",maxAge = 3600)
@RestController
@RequestMapping("api/vehiclePermit")
public class VehiclePermitController {

	@Autowired
	private VehiclePermitService vPService;

	 @Autowired
	 ServletContext context;

	
	@PostMapping("")
	public VehiclePermit saveVehiclePermit(@RequestBody VehiclePermit vehiclePermit) {
		return vPService.saveVehiclePermit(vehiclePermit);
	}
	
	@GetMapping("/all")
	public List<VehiclePermit> getAllPermitedVehicles(){
		return vPService.getAllPermitedVehicles();
	}
	
	@GetMapping("/allNames")
	public List<PermitRequest> getAllRequests() {
		return vPService.getAllPermitedVehiclesNosAndNames();
	}
	
	
	@GetMapping("/{vehiclepermitId}")
	public VehiclePermit getVehiclePermit(@PathVariable(name="vehiclepermitId")Integer vehiclepermitId) {
		return vPService.getPermitedVehicle(vehiclepermitId);
	}
	
	@PutMapping(value ="/{vehiclepermitId}")
	public VehiclePermit editVehiclePermit(@RequestBody VehiclePermit vehiclePermit) {
		return vPService.editPermitedVehicle(vehiclePermit);
	}


	@GetMapping("/isActiveUpdate")
	public ServiceResponse isActiveUpdation(@RequestParam(name="vehiclepermitId") int vehiclepermitId,@RequestParam(name="isActive") Boolean isActive) {
		vPService.isActiveUpdate(vehiclepermitId, isActive);
		String message= null;
		if(isActive) {
			message = "isActive activated successfully";
		}else {
			message = "isActive deactivated successfully";
		}
		return new ServiceResponse("success", message);
	}
	

	
	@GetMapping("/unitId")
	public List<VehiclePermit> getDetailsByUnitID(@RequestParam(name="unitID")int unitID) {
		return vPService.getListByUnitID(unitID);
	}
	
	
	@GetMapping("/id")
	public VehiclePermit getDetails(@RequestParam(name="vehicleRegId")int vehicleRegId) {
		return vPService.getPermited(vehicleRegId);
	}
	
	
	 @PostMapping("/uploadDoc")
		public ServiceResponse uploadDocument(@RequestParam("vehiclepermitId")int vehiclepermitId,@RequestParam(value ="documentUploadUrl",required=false) MultipartFile documentUploadUrl) {
		 String fileName = StringUtils.cleanPath(documentUploadUrl.getOriginalFilename());
			//Path path = Paths.get(fileName + fileName);
			try {
				   byte[] bytes = documentUploadUrl.getBytes();
		            Path path = Paths.get(context.getRealPath("files/docs/") + fileName);
		            Files.write(path, bytes);

			} catch (IOException e) {
				e.printStackTrace();
			}
			String fileDownloadUri = ServletUriComponentsBuilder.fromCurrentContextPath()
					.path("/files/docs/")
					.path(fileName)
					.toUriString();
	 	 		 
			vPService.uploadDoc(vehiclepermitId, fileDownloadUri);
			return new ServiceResponse("success", "Status updation successfully");

	 }
	 
	 @GetMapping("/vendorId")
		public List<VehiclePermit> getDetailsByVendorID(@RequestParam(name="vendorId")int vendorId) {
			return vPService.getListByVendorID(vendorId);
			
		}


	
}
