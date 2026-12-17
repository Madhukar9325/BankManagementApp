package com.madhukar.bankapp.repo;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.madhukar.bankapp.entity.Account;

import jakarta.persistence.LockModeType;

public interface AccountRepository extends JpaRepository<Account, Long> {

	// fetch the customer together with the account (avoids N+1 selects)
	@EntityGraph(attributePaths = "customer")
	Optional<Account> findWithCustomerByAccountNumber(Long accountNumber);

	@Override
	@EntityGraph(attributePaths = "customer")
	List<Account> findAll();

	@EntityGraph(attributePaths = "customer")
	List<Account> findByCustomerId(Long customerId);

	// row-level lock so two concurrent deposits/withdrawals cannot overwrite each other
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select a from Account a join fetch a.customer where a.accountNumber = :accountNumber")
	Optional<Account> findByIdForUpdate(@Param("accountNumber") Long accountNumber);

	// balance enquiry reads a single column instead of loading the whole entity
	@Query("select a.balance from Account a where a.accountNumber = :accountNumber")
	Optional<BigDecimal> findBalanceByAccountNumber(@Param("accountNumber") Long accountNumber);
}
