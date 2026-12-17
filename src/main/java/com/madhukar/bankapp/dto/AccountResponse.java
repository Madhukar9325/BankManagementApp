package com.madhukar.bankapp.dto;

import java.math.BigDecimal;

import com.madhukar.bankapp.entity.Account;
import com.madhukar.bankapp.entity.AccountStatus;

public record AccountResponse(Long accountNumber, Long customerId, String customerName,
		BigDecimal balance, AccountStatus status) {

	public static AccountResponse from(Account a) {
		return new AccountResponse(a.getAccountNumber(), a.getCustomer().getId(),
				a.getCustomer().getName(), a.getBalance(), a.getStatus());
	}
}
