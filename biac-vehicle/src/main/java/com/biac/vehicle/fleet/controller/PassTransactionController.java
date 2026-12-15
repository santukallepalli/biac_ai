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

import com.biac.vehicle.fleet.entity.PassTransaction;
import com.biac.vehicle.fleet.service.PassTransactionService;

@CrossOrigin(origins = "*", allowedHeaders = "*", maxAge = 3600)
@RestController
@RequestMapping("api/passTransaction")
public class PassTransactionController {

	@Autowired
	private PassTransactionService service;

	@PostMapping("")
	public PassTransaction save(@RequestBody PassTransaction passTransaction) {

		return service.save(passTransaction);
	}

	@GetMapping("/all")
	public List<PassTransaction> getAllPassTransactions() {

		return service.getAllPassTransactions();
	}

	@GetMapping("/{passTransactionId}")
	public PassTransaction getBypassTransactionId(@PathVariable("passTransactionId") int passTransactionId) {

		return service.getBypassTransactionId(passTransactionId);
	}

}
