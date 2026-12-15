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
import org.springframework.web.bind.annotation.RestController;

import com.biac.vehicle.fleet.entity.VehicleDepartment;
import com.biac.vehicle.fleet.service.VehicleDepartmentService;

@CrossOrigin(origins = "*", allowedHeaders = "*", maxAge = 3600)
@RestController
@RequestMapping("api/vehicleDepartment")
public class VehicleDepartmentController {

	@Autowired
	private VehicleDepartmentService vDService;

	   @PostMapping("")	
       public VehicleDepartment saveDept(@RequestBody VehicleDepartment vehicleDepartment) {
		return vDService.saveDept(vehicleDepartment);
	   }
	   
	   @GetMapping("/all")
	   public List<VehicleDepartment> getallDepts() {
			
			return vDService.getallDepts();
		}
		
	   @GetMapping("/{departmentId}")
	   public VehicleDepartment getDept(@PathVariable(name="departmentId")Integer departmentId) {
			
			return vDService.getDept(departmentId);
		}
	   
	   
	   @PutMapping(value ="/{departmentId}")
		public VehicleDepartment editVehicleDept(@RequestBody VehicleDepartment vehicleDepartment ) {
			return vDService.editDept(vehicleDepartment);
		}
	   
	   
}
