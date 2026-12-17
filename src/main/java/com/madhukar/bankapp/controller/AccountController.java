package com.madhukar.bankapp.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.madhukar.bankapp.dto.AccountResponse;
import com.madhukar.bankapp.dto.AmountRequest;
import com.madhukar.bankapp.dto.BalanceResponse;
import com.madhukar.bankapp.dto.CreateAccountRequest;
import com.madhukar.bankapp.dto.TransactionResponse;
import com.madhukar.bankapp.service.AccountService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

	@Autowired
	AccountService service;

	//create the account
	@PostMapping
	public ResponseEntity<AccountResponse> createAccount(@Valid @RequestBody CreateAccountRequest request) {
		AccountResponse createAccount = service.createAccount(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(createAccount);
	}

	@GetMapping("/{accountNumber}")
	public AccountResponse getAccountByAccountNumber(@PathVariable Long accountNumber) {
		return service.getAccountDetailsByAccountNumber(accountNumber);
	}

	@GetMapping
	public List<AccountResponse> getAllAccountDetails() {
		return service.getAllAccountDetails();
	}

	// balance inquiry
	@GetMapping("/{accountNumber}/balance")
	public BalanceResponse getBalance(@PathVariable Long accountNumber) {
		return service.getBalance(accountNumber);
	}

	@PostMapping("/{accountNumber}/deposit")
	public AccountResponse depositAccount(@PathVariable Long accountNumber, @Valid @RequestBody AmountRequest request) {
		return service.depositAmount(accountNumber, request.amount());
	}

	@PostMapping("/{accountNumber}/withdraw")
	public AccountResponse withdrawAccount(@PathVariable Long accountNumber, @Valid @RequestBody AmountRequest request) {
		return service.withdrawAmount(accountNumber, request.amount());
	}

	// transaction history, newest first
	@GetMapping("/{accountNumber}/transactions")
	public Page<TransactionResponse> getTransactionHistory(@PathVariable Long accountNumber,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
		return service.getTransactionHistory(accountNumber, PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100)));
	}

	@DeleteMapping("/{accountNumber}")
	public ResponseEntity<String> closeAccount(@PathVariable Long accountNumber) {
		service.closeAccount(accountNumber);
		return ResponseEntity.ok("Account closed");
	}
}
