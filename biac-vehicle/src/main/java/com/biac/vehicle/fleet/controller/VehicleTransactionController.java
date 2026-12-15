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

import com.biac.vehicle.fleet.entity.VehicleTransaction;
import com.biac.vehicle.fleet.service.VehicleTransactionService;

@CrossOrigin(origins = "*", allowedHeaders = "*", maxAge = 3600)
@RestController
@RequestMapping("api/vehicleTransaction")
public class VehicleTransactionController {

	@Autowired
	private VehicleTransactionService vTService;
	
	@PostMapping("")
	public VehicleTransaction saveTrans(@RequestBody VehicleTransaction vehicleTransaction) {
		
		return vTService.saveTrans(vehicleTransaction);
	}
	
	@GetMapping("/all")
	public List<VehicleTransaction> getAllTransactions() {
		
		return vTService.getAllTransactions();
	}
	
	 @GetMapping("/{transactionId}")
	public VehicleTransaction getTrans(@PathVariable(name="transactionId")Integer transactionId) {
		
		return vTService.getTrans(transactionId);
	}

	  @PutMapping(value ="/{transactionId}")
	 public VehicleTransaction editTrans(@RequestBody VehicleTransaction vehicleTransaction) {
			
			return vTService.editTrans(vehicleTransaction);
		}
	 
	 
}
