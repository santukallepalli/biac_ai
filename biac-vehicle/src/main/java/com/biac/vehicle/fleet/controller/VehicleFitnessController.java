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

import com.biac.vehicle.fleet.entity.VehicleFitness;
import com.biac.vehicle.fleet.entity.VehicleInsurance;
import com.biac.vehicle.fleet.model.FitnessRequest;
import com.biac.vehicle.fleet.model.ServiceResponse;
import com.biac.vehicle.fleet.service.VehicleFitnessService;

@CrossOrigin(origins ="*", allowedHeaders = "*",maxAge = 3600)
@RestController
@RequestMapping("api/vehicleFitness")
public class VehicleFitnessController {
	
	@Autowired
	private VehicleFitnessService vFService;
	
	 @Autowired
	 ServletContext context;


	@PostMapping("")
	public VehicleFitness saveVehicle(@RequestBody VehicleFitness vehicleFitness) {
		return vFService.saveVehicle(vehicleFitness);
	}
	
	@GetMapping("/all")
	public List<VehicleFitness> getAllVehicleFitness() {
		return vFService.getAllVehicleFitness();
	}
	
	@GetMapping("/allNames")
	public List<FitnessRequest> getAll(){
		return vFService.getAllNamesAndVehicleNumbers();
	}
	
	
	@GetMapping("/{vehiclefitnessId}")
	public VehicleFitness getVehicleFitness(@PathVariable(name="vehiclefitnessId")Integer vehiclefitnessId) {
		return vFService.getVehicleFitness(vehiclefitnessId);
	}
	
	@PutMapping(value="/{vehiclefitnessId}")
	public VehicleFitness editVehicleFitness(@RequestBody VehicleFitness vehicleFitness) {
		return vFService.editVehicleFitness(vehicleFitness);
	}
	
	
	
	@GetMapping("/isActiveUpdate")
	public ServiceResponse isActiveUpdation(@RequestParam(name="vehiclefitnessId") int vehiclefitnessId,@RequestParam(name="isActive") Boolean isActive) {
		vFService.isActiveUpdate(vehiclefitnessId, isActive);
		String message= null;
		if(isActive) {
			message = "isActive activated successfully";
		}else {
			message = "isActive deactivated successfully";
		}
		return new ServiceResponse("success", message);
	}
	
	
	@GetMapping("/unitId")
	public List<VehicleFitness> getDetailsByUnitID(@RequestParam(name="unitID", required = true)int unitID) {
		return vFService.getListByUnitID(unitID);
		
	}
	
	@GetMapping("/id")
	public VehicleFitness getDetails(@RequestParam(name="vehicleRegId")int vehicleRegId) {
		return vFService.getVehicle(vehicleRegId);
	}
	
	
	 @PostMapping("/uploadDoc")
		public ServiceResponse uploadDocument(@RequestParam("vehiclefitnessId")int vehiclefitnessId,@RequestParam(value ="documentUploadUrl",required=false) MultipartFile documentUploadUrl) {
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
	 	 		 
			vFService.uploadDoc(vehiclefitnessId, fileDownloadUri);
			return new ServiceResponse("success", "Status updation successfully");

	 }
	 
	 @GetMapping("/vendorId")
		public List<VehicleFitness> getDetailsByVendorID(@RequestParam(name="vendorId")int vendorId) {
			return vFService.getListByVendorID(vendorId);
			
		}

	
}
