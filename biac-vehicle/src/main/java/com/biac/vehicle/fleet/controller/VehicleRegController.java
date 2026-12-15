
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

import com.biac.vehicle.fleet.entity.VehicleReg;
import com.biac.vehicle.fleet.model.MParameterValidityDates;
import com.biac.vehicle.fleet.model.MParameterValidityPercent;
import com.biac.vehicle.fleet.model.MVehicleAllDetails;
import com.biac.vehicle.fleet.model.NameRequest;
import com.biac.vehicle.fleet.model.ServiceResponse;
import com.biac.vehicle.fleet.model.VehicleDropDown;
import com.biac.vehicle.fleet.model.VehicleRegDetails;
import com.biac.vehicle.fleet.service.VehicleRegService;

@CrossOrigin(origins ="*", allowedHeaders = "*",maxAge = 3600)
@RestController
@RequestMapping("api/vehicleReg")
public class VehicleRegController {

	@Autowired
	private VehicleRegService vService;
	
	 @Autowired
	 ServletContext context;

	
	@PostMapping("")
	public VehicleReg saveVehicle(@RequestBody VehicleReg vehicleReg) {
		return vService.saveVehicle(vehicleReg);
	}
	
	@GetMapping("/allNames")
	public List<NameRequest> getVendorNames(){
		return vService.getAllNamesAndDetails();
	}
	
	@GetMapping("/all")
	public List<VehicleReg> getAllVehicles(){
		return vService.getAllVehicles();
	}
	
	@GetMapping("/{vehicleRegId}")
	public VehicleReg getVehicle(@PathVariable(name="vehicleRegId")Integer vehicleRegId) {
		return vService.getVehicle(vehicleRegId);
	}
	
	@PutMapping(value ="/{vehicleRegId}")
	public VehicleReg editVehicle(@RequestBody VehicleReg vehicleReg) {
		return vService.editVehicle(vehicleReg);
	}
	
	@GetMapping(value ="/id/{vendorId}")
	public List<VehicleRegDetails>  getAllDetails(@PathVariable(name="vendorId")Integer vendorId){
		return vService.getVehicleNoAndId(vendorId);
	}
	
	
	@GetMapping("/isActiveUpdate")
	public ServiceResponse isActiveUpdation(@RequestParam(name="vehicleRegId") int vehicleRegId,@RequestParam(name="isActive") Boolean isActive) {
		vService.isActiveUpdate(vehicleRegId, isActive);
		String message= null;
		if(isActive) {
			message = "isActive activated successfully";
		}else {
			message = "isActive deactivated successfully";
		}
		return new ServiceResponse("success", message);
	}
	
	
	
	@GetMapping("/unitId")
	public List<VehicleReg> getDetailsByUnitID(@RequestParam(name="unitID")int unitID) {
		return vService.getListByUnitID(unitID);
	}
	
	
	@PostMapping("/uploadDoc")
		public ServiceResponse uploadDocument(@RequestParam("vehicleRegId")int vehicleRegId,@RequestParam(value ="documentUploadUrl",required=false) MultipartFile documentUploadUrl) {
		 String fileName = StringUtils.cleanPath(documentUploadUrl.getOriginalFilename());
			//Path path = Paths.get(fileName + fileName);
			try {
				   byte[] bytes = documentUploadUrl.getBytes();
				   Path path = Paths.get(context.getRealPath("files/docs/") + fileName);
					 Files.write(path, documentUploadUrl.getBytes());

			} catch (IOException e) {
				e.printStackTrace();
			}
			String fileDownloadUri = ServletUriComponentsBuilder.fromCurrentContextPath()
					.path("/files/docs/")
					.path(fileName)
					.toUriString();
	 	 		 
			vService.uploadDoc(vehicleRegId, fileDownloadUri);
			return new ServiceResponse("success", "Status updation successfully");

	 }

	
	
	@GetMapping("/unitIdAndVendorId")
	public List<VehicleReg> getDetailsByUnitIDAndVendorId(@RequestParam(name="unitID")int unitID,@RequestParam(name="vendorId")int vendorId) {
		return vService.getListByUnitIDAndVendorId(unitID, vendorId);
	}
	
	
	@GetMapping("/vendorId")
	public List<VehicleReg> getDetailsByVendorId(@RequestParam(name="vendorId")int vendorId) {
		return vService.getListByVendorId(vendorId);
	}
	
	
	@GetMapping("/vehicleRegId")
	public List<MVehicleAllDetails> getDetailsByVehicleRegId(@RequestParam(name="vehicleRegId")int vehicleRegId) {
		return vService.getAllVehicleDetailsByVehicleRegId(vehicleRegId);
	}
	
	
	@GetMapping("/vehicleDropDown")
	public List<VehicleDropDown> getVehicleDropDown(@RequestParam(name="vendorId")int vendorId,@RequestParam(name="unitID")int unitID) {
		return vService.getVehicleDropDown(vendorId, unitID);
	}

	
	@GetMapping("/parameterValidityDates")
	public List<MParameterValidityDates> getDetailsByMParameterValidityDates(@RequestParam(name="vehicleRegId")int vehicleRegId) {
		return vService.getMParameterValidityDates(vehicleRegId);
	}
	
	
	@GetMapping("/validityPercent")
	public List<MParameterValidityPercent> getDetailsByMParameterValidityPercent(@RequestParam(name="vendorId")int vendorId) {
		return vService.getMParameterValidityPercent(vendorId);
	}
	

}
