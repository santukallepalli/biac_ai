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

import com.biac.vms.entity.AdditionalVisitorGateTransaction;
import com.biac.vms.service.AdditionalVisitorGateTransactionService;

@CrossOrigin(origins ="*", allowedHeaders = "*",maxAge = 3600)
@RestController
@RequestMapping("api/vms/additionalVisitorGateTransaction")
public class AdditionalVisitorGateTransactionController {

	@Autowired
	private AdditionalVisitorGateTransactionService  service;
	
	@PostMapping("")
	public AdditionalVisitorGateTransaction save(@RequestBody AdditionalVisitorGateTransaction additionalVisitorGateTransaction) {
		
		return service.save(additionalVisitorGateTransaction);
	}

	@GetMapping("/all")
	public List<AdditionalVisitorGateTransaction> getAll() {
		
		return service.getAll();
	}

	@GetMapping("/{additionalVisitorGateTransactionId}")
	public AdditionalVisitorGateTransaction getById(@PathVariable("additionalVisitorGateTransactionId")int additionalVisitorGateTransactionId) {
		
		return service.getById(additionalVisitorGateTransactionId);
	}

	
	
	
}
