package com.madhukar.bankapp.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.madhukar.bankapp.entity.Transaction;
import com.madhukar.bankapp.entity.TransactionStatus;
import com.madhukar.bankapp.entity.TransactionType;

public record TransactionResponse(Long id, TransactionType type, BigDecimal amount,
		BigDecimal balanceAfter, TransactionStatus status, String remarks, LocalDateTime createdAt) {

	public static TransactionResponse from(Transaction t) {
		return new TransactionResponse(t.getId(), t.getType(), t.getAmount(), t.getBalanceAfter(),
				t.getStatus(), t.getRemarks(), t.getCreatedAt());
	}
}
