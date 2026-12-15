package com.biac.vehicle.fleet.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.biac.vehicle.fleet.entity.UnitPassTransaction;
import com.biac.vehicle.fleet.model.MUnitPassTransaction;
import com.biac.vehicle.fleet.service.UnitPassTransactionService;

@CrossOrigin(origins = "*", allowedHeaders = "*", maxAge = 3600)
@RestController
@RequestMapping("api/unitpassTransaction")
public class UnitPassTransactionController {

	@Autowired
	private UnitPassTransactionService service;

	@PostMapping("")
	public void save(@RequestBody UnitPassTransaction unitpassTransaction) {

		 service.save(unitpassTransaction);
	}

	@PostMapping("saveUnitPassTransaction")
	public void saveUnitPassTransaction(@RequestBody MUnitPassTransaction unitpassTransaction) {

		 service.saveUnitPassTransaction(unitpassTransaction);
	}

	@GetMapping("/all")
	public List<UnitPassTransaction> getAllUnitPassTransactions() {

		return service.getAllUnitPassTransactions();
	}

	@GetMapping("/{passTransactionId}")
	public UnitPassTransaction getBypassTransactionId(@PathVariable("unitpassTransactionId") int unitpassTransactionId) {

		return service.getByunitpassTransactionId(unitpassTransactionId);
	}

}
