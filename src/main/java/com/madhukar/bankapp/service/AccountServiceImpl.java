package com.madhukar.bankapp.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.madhukar.bankapp.dto.AccountResponse;
import com.madhukar.bankapp.dto.BalanceResponse;
import com.madhukar.bankapp.dto.CreateAccountRequest;
import com.madhukar.bankapp.dto.TransactionResponse;
import com.madhukar.bankapp.entity.Account;
import com.madhukar.bankapp.entity.AccountStatus;
import com.madhukar.bankapp.entity.Customer;
import com.madhukar.bankapp.entity.Transaction;
import com.madhukar.bankapp.entity.TransactionStatus;
import com.madhukar.bankapp.entity.TransactionType;
import com.madhukar.bankapp.exception.InsufficientBalanceException;
import com.madhukar.bankapp.exception.InvalidTransactionException;
import com.madhukar.bankapp.exception.ResourceNotFoundException;
import com.madhukar.bankapp.repo.AccountRepository;
import com.madhukar.bankapp.repo.CustomerRepository;
import com.madhukar.bankapp.repo.TransactionRepository;

@Service
public class AccountServiceImpl implements AccountService {

	@Autowired
	AccountRepository accountRepo;

	@Autowired
	CustomerRepository customerRepo;

	@Autowired
	TransactionRepository transactionRepo;

	@Override
	@Transactional
	public AccountResponse createAccount(CreateAccountRequest request) {
		Customer customer = customerRepo.findById(request.customerId())
				.orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + request.customerId()));

		BigDecimal initialDeposit = request.initialDeposit() == null ? BigDecimal.ZERO : request.initialDeposit();

		Account account = new Account();
		account.setCustomer(customer);
		account.setBalance(initialDeposit);
		Account account_saved = accountRepo.save(account);

		if (initialDeposit.signum() > 0) {
			recordSuccess(account_saved, TransactionType.DEPOSIT, initialDeposit, "Initial deposit");
		}
		return AccountResponse.from(account_saved);
	}

	@Override
	@Transactional(readOnly = true)
	public AccountResponse getAccountDetailsByAccountNumber(Long accountNumber) {
		Account account_found = accountRepo.findWithCustomerByAccountNumber(accountNumber)
				.orElseThrow(() -> new ResourceNotFoundException("Account is not present: " + accountNumber));
		return AccountResponse.from(account_found);
	}

	@Override
	@Transactional(readOnly = true)
	public List<AccountResponse> getAllAccountDetails() {
		return accountRepo.findAll().stream().map(AccountResponse::from).toList();
	}

	@Override
	@Transactional(readOnly = true)
	public BalanceResponse getBalance(Long accountNumber) {
		BigDecimal balance = accountRepo.findBalanceByAccountNumber(accountNumber)
				.orElseThrow(() -> new ResourceNotFoundException("Account is not present: " + accountNumber));
		return new BalanceResponse(accountNumber, balance);
	}

	@Override
	@Transactional
	public AccountResponse depositAmount(Long accountNumber, BigDecimal amount) {
		validateAmount(amount);
		Account account = getActiveAccountForUpdate(accountNumber);

		account.setBalance(account.getBalance().add(amount));
		recordSuccess(account, TransactionType.DEPOSIT, amount, "Deposit");
		return AccountResponse.from(account);
	}

	// noRollbackFor: the FAILED transaction record is committed together with the (unchanged) account
	@Override
	@Transactional(noRollbackFor = InsufficientBalanceException.class)
	public AccountResponse withdrawAmount(Long accountNumber, BigDecimal amount) {
		validateAmount(amount);
		Account account = getActiveAccountForUpdate(accountNumber);

		if (account.getBalance().compareTo(amount) < 0) {
			recordFailure(account, TransactionType.WITHDRAWAL, amount, "Insufficient balance");
			throw new InsufficientBalanceException("Insufficient balance. Available: " + account.getBalance());
		}

		account.setBalance(account.getBalance().subtract(amount));
		recordSuccess(account, TransactionType.WITHDRAWAL, amount, "Withdrawal");
		return AccountResponse.from(account);
	}

	@Override
	@Transactional(readOnly = true)
	public Page<TransactionResponse> getTransactionHistory(Long accountNumber, Pageable pageable) {
		if (!accountRepo.existsById(accountNumber)) {
			throw new ResourceNotFoundException("Account is not present: " + accountNumber);
		}
		return transactionRepo.findByAccountAccountNumberOrderByCreatedAtDesc(accountNumber, pageable)
				.map(TransactionResponse::from);
	}

	@Override
	@Transactional
	public void closeAccount(Long accountNumber) {
		Account account = getActiveAccountForUpdate(accountNumber);
		if (account.getBalance().signum() != 0) {
			throw new InvalidTransactionException(
					"Withdraw the remaining balance (" + account.getBalance() + ") before closing the account");
		}
		// soft close keeps the transaction history for audit
		account.setStatus(AccountStatus.CLOSED);
	}

	private Account getActiveAccountForUpdate(Long accountNumber) {
		Account account = accountRepo.findByIdForUpdate(accountNumber)
				.orElseThrow(() -> new ResourceNotFoundException("Account is not present: " + accountNumber));
		if (account.getStatus() == AccountStatus.CLOSED) {
			throw new InvalidTransactionException("Account is closed: " + accountNumber);
		}
		return account;
	}

	private void validateAmount(BigDecimal amount) {
		if (amount == null || amount.signum() <= 0) {
			throw new InvalidTransactionException("Amount must be greater than zero");
		}
	}

	private void recordFailure(Account account, TransactionType type, BigDecimal amount, String reason) {
		Transaction txn = new Transaction();
		txn.setAccount(account);
		txn.setType(type);
		txn.setAmount(amount);
		txn.setBalanceAfter(account.getBalance());
		txn.setStatus(TransactionStatus.FAILED);
		txn.setRemarks(reason);
		transactionRepo.save(txn);
	}

	private void recordSuccess(Account account, TransactionType type, BigDecimal amount, String remarks) {
		Transaction txn = new Transaction();
		txn.setAccount(account);
		txn.setType(type);
		txn.setAmount(amount);
		txn.setBalanceAfter(account.getBalance());
		txn.setStatus(TransactionStatus.SUCCESS);
		txn.setRemarks(remarks);
		transactionRepo.save(txn);
	}

}
