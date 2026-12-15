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

import com.biac.vms.entity.VisitorGateTransaction;
import com.biac.vms.service.VisitorGateTransactionService;

@CrossOrigin(origins = "*", allowedHeaders = "*", maxAge = 3600)
@RestController
@RequestMapping("api/vms/visitorGateTransaction")
public class VisitorGateTransactionController {

	@Autowired
	private VisitorGateTransactionService service;

	@PostMapping("")
	public VisitorGateTransaction save(@RequestBody VisitorGateTransaction visitorGateTransaction) {

		return service.save(visitorGateTransaction);
	}

	@GetMapping("/all")
	public List<VisitorGateTransaction> getAll() {

		return service.getAll();
	}
	
	@GetMapping("/{visitorGateTransactionId}")	
	public VisitorGateTransaction getById(@PathVariable("visitorGateTransactionId")int visitorGateTransactionId) {

		return service.getById(visitorGateTransactionId);
	}

}
