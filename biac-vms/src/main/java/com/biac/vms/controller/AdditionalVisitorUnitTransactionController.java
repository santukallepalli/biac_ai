package com.biac.vms.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.biac.vms.entity.AdditionalVisitorUnitTransaction;
import com.biac.vms.service.AdditionalVisitorUnitTransactionService;

@CrossOrigin(origins = "*", allowedHeaders = "*", maxAge = 3600)
@RestController
@RequestMapping("api/vms/additionalVisitorUnitTransaction")
public class AdditionalVisitorUnitTransactionController {

	@Autowired
	private AdditionalVisitorUnitTransactionService service;

	@PostMapping("")
	public AdditionalVisitorUnitTransaction save(@RequestBody AdditionalVisitorUnitTransaction additionalVisitorUnitTransaction) {

		return service.save(additionalVisitorUnitTransaction);
	}

	@GetMapping("/all")
	public List<AdditionalVisitorUnitTransaction> getAll() {

		return service.getAll();
	}

	@GetMapping("/{additionalVisitorUnitTransactionId}")
	public AdditionalVisitorUnitTransaction getById(@PathVariable("additionalVisitorUnitTransactionId")int additionalVisitorUnitTransactionId) {

		return service.getById(additionalVisitorUnitTransactionId);
	}

}
