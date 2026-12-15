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

import com.biac.vms.entity.VisitorUnitTransaction;
import com.biac.vms.service.VisitorUnitTransactionService;

@CrossOrigin(origins = "*", allowedHeaders = "*", maxAge = 3600)
@RestController
@RequestMapping("api/vms/visitorUnitTransaction")
public class VisitorUnitTransactionController {

	@Autowired
	private VisitorUnitTransactionService service;
	
	@PostMapping("")
	public VisitorUnitTransaction save(@RequestBody VisitorUnitTransaction visitorUnitTransaction) {

		return service.save(visitorUnitTransaction);
	}

	@GetMapping("/all")
	public List<VisitorUnitTransaction> getAll() {

		return service.getAll();
	}

	@GetMapping("/{visitorUnitTransactionId}")
	public VisitorUnitTransaction getById(@PathVariable("visitorUnitTransactionId")int visitorUnitTransactionId) {

		return service.getById(visitorUnitTransactionId);
	}

}
