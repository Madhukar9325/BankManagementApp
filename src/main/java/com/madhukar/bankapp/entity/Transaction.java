package com.madhukar.bankapp.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "transactions", indexes = @Index(name = "idx_txn_account_created", columnList = "account_number, created_at"))
public class Transaction {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "account_number", nullable = false)
	private Account account;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 12)
	private TransactionType type;

	@Column(nullable = false, precision = 19, scale = 2)
	private BigDecimal amount;

	// balance after the transaction (unchanged balance for a FAILED one)
	@Column(nullable = false, precision = 19, scale = 2)
	private BigDecimal balanceAfter;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 10)
	private TransactionStatus status;

	@Column(length = 120)
	private String remarks;

	@Column(nullable = false, updatable = false)
	private LocalDateTime createdAt = LocalDateTime.now();

	public Long getId() { return id; }

	public Account getAccount() { return account; }
	public void setAccount(Account account) { this.account = account; }

	public TransactionType getType() { return type; }
	public void setType(TransactionType type) { this.type = type; }

	public BigDecimal getAmount() { return amount; }
	public void setAmount(BigDecimal amount) { this.amount = amount; }

	public BigDecimal getBalanceAfter() { return balanceAfter; }
	public void setBalanceAfter(BigDecimal balanceAfter) { this.balanceAfter = balanceAfter; }

	public TransactionStatus getStatus() { return status; }
	public void setStatus(TransactionStatus status) { this.status = status; }

	public String getRemarks() { return remarks; }
	public void setRemarks(String remarks) { this.remarks = remarks; }

	public LocalDateTime getCreatedAt() { return createdAt; }
}
