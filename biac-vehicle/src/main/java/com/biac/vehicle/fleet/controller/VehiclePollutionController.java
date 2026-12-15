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

import com.biac.vehicle.fleet.entity.VehiclePollution;
import com.biac.vehicle.fleet.model.PollutionRequest;
import com.biac.vehicle.fleet.model.ServiceResponse;
import com.biac.vehicle.fleet.service.VehiclePollutionService;

@CrossOrigin(origins ="*", allowedHeaders = "*",maxAge = 3600)
@RestController
@RequestMapping("api/vehiclePollution")
public class VehiclePollutionController {

	@Autowired
	private VehiclePollutionService vPoService;
	
	 @Autowired
	 ServletContext context;

	
	@PostMapping("")
	public VehiclePollution saveVehiclePollution(@RequestBody VehiclePollution vehiclePollution) {
		return vPoService.saveVehiclePollution(vehiclePollution);
	}
	
	@GetMapping("/all")
	public List<VehiclePollution> getAllVehiclesPollution(){
		return vPoService.getAllVehiclePollution();
	}
	
	@GetMapping("/allNames")
	public List<PollutionRequest> getAllNamesAndVehicleNos(){
		return vPoService.getAllPollutionNameAndVehicleNo();
	}
	
	
	
	@GetMapping("/{vehiclepollutionId}")
	public VehiclePollution getVehiclePollution(@PathVariable(name="vehiclepollutionId")Integer vehiclepollutionId) {
		return vPoService.getVehiclePollution(vehiclepollutionId);
	}
	
	@PutMapping(value ="/{vehiclepollutionId}")
	public VehiclePollution editVehiclePollution(@RequestBody VehiclePollution vehiclePollution) {
		return vPoService.editVehiclePollution(vehiclePollution);
	}

	
	
	@GetMapping("/isActiveUpdate")
	public ServiceResponse isActiveUpdation(@RequestParam(name="vehiclepollutionId") int vehiclepollutionId,@RequestParam(name="isActive") Boolean isActive) {
		vPoService.isActiveUpdate(vehiclepollutionId, isActive);
		String message= null;
		if(isActive) {
			message = "isActive activated successfully";
		}else {
			message = "isActive deactivated successfully";
		}
		return new ServiceResponse("success", message);
	}
	
	
	@GetMapping("/unitId")
	public List<VehiclePollution> getDetailsByUnitID(@RequestParam(name="unitID")int unitID) {
		return vPoService.getListByUnitID(unitID);
	
	}
	
	@GetMapping("/id")
	public VehiclePollution getDetails(@RequestParam(name="vehicleRegId")int vehicleRegId) {
		return vPoService.getDetails(vehicleRegId);
	}
	
	
	@PostMapping("/uploadDoc")
		public ServiceResponse uploadDocument(@RequestParam("vehiclepollutionId")int vehiclepollutionId,@RequestParam(value ="documentUploadUrl",required=false) MultipartFile documentUploadUrl) {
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
	 	 		 
			vPoService.uploadDoc(vehiclepollutionId, fileDownloadUri);
			return new ServiceResponse("success", "Status updation successfully");

	 }

	
	@GetMapping("/vendorId")
	public List<VehiclePollution> getDetailsByVendorID(@RequestParam(name="vendorId")int vendorId) {
		return vPoService.getListByVendorId(vendorId);
	
	}
	
	
}
