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

import com.biac.vehicle.fleet.entity.VehicleEmployee;
import com.biac.vehicle.fleet.model.MEmployeeRequest;
import com.biac.vehicle.fleet.model.ServiceResponse;
import com.biac.vehicle.fleet.service.VehicleEmployeeService;

@CrossOrigin(origins = "*", allowedHeaders = "*", maxAge = 3600)
@RestController
@RequestMapping("api/vehicleEmployee")
public class VehicleEmployeeController {

	@Autowired
	private VehicleEmployeeService vEService;
	
		@PostMapping("")
		public VehicleEmployee saveEmp(@RequestBody VehicleEmployee vehicleEmployee) {
		
		return vEService.saveEmp(vehicleEmployee);
	}

		@GetMapping("/all")
		public List<VehicleEmployee> getallEmployees() {
			
			return vEService.getallEmployees();
		}
	
		
		 @GetMapping("/{employeeId}")
		   public VehicleEmployee getEmp(@PathVariable(name="employeeId")Integer employeeId) {
				
				return vEService.getEmp(employeeId);
			}
		   
		   
		   @PutMapping(value ="/{employeeId}")
			public VehicleEmployee editEmp(@RequestBody VehicleEmployee vehicleEmployee ) {
				return vEService.editEmp(vehicleEmployee);
			}

		   @GetMapping("/updateLastName")
		   public ServiceResponse update(@RequestParam("tLastName") String tLastName,@RequestParam("iEmployeeNum") int iEmployeeNum) {
			   vEService.updateTLastName(tLastName, iEmployeeNum);
			   return new ServiceResponse("success", "lastname updation successfully");
			   
		   }
		   
		   @GetMapping("/getIdAndRouteNo")
		   public List<MEmployeeRequest> getIdAndRouteNo() {
			   return vEService.getIdAndRouteNo();
		   }
		   
		
		   
		   @GetMapping("/employeeInActive")
		   public ServiceResponse updateEmployeeInactive(@RequestParam("iEmployeeNum") int iEmployeeNum) {
			   vEService.employeeInactive(iEmployeeNum);
			   return new ServiceResponse("success", "employeeInActive successfully");
			   
		   }
		
	
}
