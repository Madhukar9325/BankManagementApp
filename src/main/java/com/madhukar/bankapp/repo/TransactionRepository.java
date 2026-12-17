package com.madhukar.bankapp.repo;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.madhukar.bankapp.entity.Transaction;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

	// paginated, newest first; served by idx_txn_account_created
	Page<Transaction> findByAccountAccountNumberOrderByCreatedAtDesc(Long accountNumber, Pageable pageable);
}
