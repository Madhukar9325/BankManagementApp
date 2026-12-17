package com.madhukar.bankapp.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.madhukar.bankapp.dto.AccountResponse;
import com.madhukar.bankapp.dto.CreateCustomerRequest;
import com.madhukar.bankapp.dto.CustomerResponse;
import com.madhukar.bankapp.service.CustomerService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

	@Autowired
	CustomerService service;

	@PostMapping
	public ResponseEntity<CustomerResponse> createCustomer(@Valid @RequestBody CreateCustomerRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(service.createCustomer(request));
	}

	@GetMapping("/{customerId}")
	public CustomerResponse getCustomer(@PathVariable Long customerId) {
		return service.getCustomer(customerId);
	}

	@GetMapping("/{customerId}/accounts")
	public List<AccountResponse> getAccountsOfCustomer(@PathVariable Long customerId) {
		return service.getAccountsOfCustomer(customerId);
	}
}
