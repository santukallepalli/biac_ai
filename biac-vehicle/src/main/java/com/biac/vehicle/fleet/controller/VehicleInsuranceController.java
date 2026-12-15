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

import com.biac.vehicle.fleet.entity.VehicleInsurance;
import com.biac.vehicle.fleet.model.InsuranceRequest;
import com.biac.vehicle.fleet.model.ServiceResponse;
import com.biac.vehicle.fleet.service.VehicleInsuranceService;

@CrossOrigin(origins ="*", allowedHeaders = "*",maxAge = 3600)
@RestController
@RequestMapping("api/vehicleInsurance")

public class VehicleInsuranceController {

	@Autowired
	private VehicleInsuranceService vIService;
	
	 @Autowired
	 ServletContext context;

	
	@PostMapping("")
	public VehicleInsurance saveVehicle(@RequestBody VehicleInsurance vehicleInsurance) {
		return vIService.saveInsurance(vehicleInsurance);
	}
	
	@GetMapping("/all")
	public List<VehicleInsurance> getAllVehicleInsurance() {
		return vIService.getAllVehicleInsurance();
	}
	
	@GetMapping("/allNames")
	public List<InsuranceRequest> getAll(){
		return vIService.getAllVendorNamesAndVehicleNos();
	}
	
	
	@GetMapping("/{vehicleInsuranceId}")
	public VehicleInsurance getVehicleInsurance(@PathVariable(name="vehicleInsuranceId")Integer vehicleInsuranceId) {
		return vIService.getVehicleInsurance(vehicleInsuranceId);
	}
	
	@PutMapping(value="/{vehicleInsuranceId}")
	public VehicleInsurance editVehicleInsurance(@RequestBody VehicleInsurance vehicleInsurance) {
		return vIService.editVehicleInsurance(vehicleInsurance);
	}
	
	
	@GetMapping("/isActiveUpdate")
	public ServiceResponse isActiveUpdation(@RequestParam(name="vehicleInsuranceId") int vehicleInsuranceId,@RequestParam(name="isActive") Boolean isActive) {
		vIService.isActiveUpdate(vehicleInsuranceId, isActive);
		String message= null;
		if(isActive) {
			message = "isActive activated successfully";
		}else {
			message = "isActive deactivated successfully";
		}
		return new ServiceResponse("success", message);
	}
	
	
	
	
	@GetMapping("/unitId")
	public List<VehicleInsurance> getDetailsByUnitID(@RequestParam(name="unitID")int unitID) {
		return vIService.getListByUnitID(unitID);
		
	}
	
	@GetMapping("/id")
	public VehicleInsurance getDetails(@RequestParam(name="vehicleRegId")int vehicleRegId) {
		return vIService.getVehicle(vehicleRegId);
	}

	
	 @PostMapping("/uploadDoc")
		public ServiceResponse uploadDocument(@RequestParam("vehicleInsuranceId")int vehicleInsuranceId,@RequestParam(value ="documentUploadUrl",required=false) MultipartFile documentUploadUrl) {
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
	 	 		 
			vIService.uploadDoc(vehicleInsuranceId, fileDownloadUri);
			return new ServiceResponse("success", "Status updation successfully");

	 }

	
	 @GetMapping("/vendorId")
		public List<VehicleInsurance> getDetailsByVendorID(@RequestParam(name="vendorId")int vendorId) {
			return vIService.getListByVendorID(vendorId);
			
		}
	
	
}
