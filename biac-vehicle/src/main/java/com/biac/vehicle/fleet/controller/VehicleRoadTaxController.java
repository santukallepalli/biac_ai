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

import com.biac.vehicle.fleet.entity.VehicleRoadTax;
import com.biac.vehicle.fleet.model.RoadTaxRequest;
import com.biac.vehicle.fleet.model.ServiceResponse;
import com.biac.vehicle.fleet.service.VehicleRoadTaxService;

@CrossOrigin(origins ="*", allowedHeaders = "*",maxAge = 3600)
@RestController
@RequestMapping("api/vehicleRoadTax")
public class VehicleRoadTaxController {

	@Autowired
	private VehicleRoadTaxService vRTService;
	
	 @Autowired
	 ServletContext context;

	
	@PostMapping("")
	public VehicleRoadTax saveVehicle(@RequestBody VehicleRoadTax vehicleRoadTax) {
		return vRTService.saveVehicleRoadTax(vehicleRoadTax);
	}
	
	@GetMapping("/all")
	public List<VehicleRoadTax> getAllVehiclesRoadTax(){
		return vRTService.getAllVehiclesRoadTax();
	}
	
	@GetMapping("/allNames")
	public List<RoadTaxRequest> getAllNamesAndVehicleNos(){
		return vRTService.getAllRoadTaxWithNamesAndVechicleNos();
	}
	
	@GetMapping("/{vehicleroadtaxId}")
	public VehicleRoadTax getVehicleRoadTax(@PathVariable(name="vehicleroadtaxId")Integer vehicleroadtaxId) {
		return vRTService.getVehicleRoadTax(vehicleroadtaxId);
	}
	
	@PutMapping(value ="/{vehicleroadtaxId}")
	public VehicleRoadTax editVehicle(@RequestBody VehicleRoadTax vehicleRoadTax) {
		return vRTService.editVehicleRoadTax(vehicleRoadTax);
	}

	
	@GetMapping("/isActiveUpdate")
	public ServiceResponse isActiveUpdation(@RequestParam(name="vehicleroadtaxId") int vehicleroadtaxId,@RequestParam(name="isActive") Boolean isActive) {
		vRTService.isActiveUpdate(vehicleroadtaxId, isActive);
		String message= null;
		if(isActive) {
			message = "isActive activated successfully";
		}else {
			message = "isActive deactivated successfully";
		}
		return new ServiceResponse("success", message);
	}
	
	
	@GetMapping("/unitId")
	public List<VehicleRoadTax> getDetailsByUnitID(@RequestParam(name="unitID")int unitID) {
		return vRTService.getListByUnitID(unitID);
	}
	
	
	@GetMapping("/id")
	public VehicleRoadTax getDetails(@RequestParam(name="vehicleRegId")int vehicleRegId) {
		return vRTService.getDetails(vehicleRegId);
	}
	
	
	@PostMapping("/uploadDoc")
		public ServiceResponse uploadDocument(@RequestParam("vehicleroadtaxId")int vehicleroadtaxId,@RequestParam(value ="documentUploadUrl",required=false) MultipartFile documentUploadUrl) {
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
	 	 		 
			vRTService.uploadDoc(vehicleroadtaxId, fileDownloadUri);
			return new ServiceResponse("success", "Status updation successfully");

	 }
	
	@GetMapping("/vendorId")
	public List<VehicleRoadTax> getDetailsByVendorID(@RequestParam(name="vendorId")int vendorId) {
		return vRTService.getListByVendorID(vendorId);
		
	}

	
}
