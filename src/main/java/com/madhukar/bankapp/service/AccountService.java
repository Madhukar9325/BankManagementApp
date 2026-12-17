package com.madhukar.bankapp.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.madhukar.bankapp.dto.AccountResponse;
import com.madhukar.bankapp.dto.BalanceResponse;
import com.madhukar.bankapp.dto.CreateAccountRequest;
import com.madhukar.bankapp.dto.TransactionResponse;

public interface AccountService {

	public AccountResponse createAccount(CreateAccountRequest request);
	public AccountResponse getAccountDetailsByAccountNumber(Long accountNumber);
	public List<AccountResponse> getAllAccountDetails();
	public BalanceResponse getBalance(Long accountNumber);
	public AccountResponse depositAmount(Long accountNumber, BigDecimal amount);
	public AccountResponse withdrawAmount(Long accountNumber, BigDecimal amount);
	public Page<TransactionResponse> getTransactionHistory(Long accountNumber, Pageable pageable);
	public void closeAccount(Long accountNumber);

}
