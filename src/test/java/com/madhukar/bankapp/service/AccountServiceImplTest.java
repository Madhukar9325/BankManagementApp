package com.madhukar.bankapp.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.madhukar.bankapp.dto.AccountResponse;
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

@ExtendWith(MockitoExtension.class)
class AccountServiceImplTest {

	@Mock AccountRepository accountRepo;
	@Mock CustomerRepository customerRepo;
	@Mock TransactionRepository transactionRepo;
	@InjectMocks AccountServiceImpl service;

	Account account;

	@BeforeEach
	void setUp() {
		Customer customer = new Customer();
		customer.setId(1L);
		customer.setName("Madhukar");
		account = new Account();
		account.setAccountNumber(100L);
		account.setCustomer(customer);
		account.setBalance(new BigDecimal("1000.00"));
	}

	@Test
	void depositIncreasesBalanceAndStoresTransaction() {
		when(accountRepo.findByIdForUpdate(100L)).thenReturn(Optional.of(account));

		AccountResponse response = service.depositAmount(100L, new BigDecimal("500.00"));

		assertEquals(new BigDecimal("1500.00"), response.balance());
		verify(transactionRepo).save(any(Transaction.class));
	}

	@Test
	void withdrawReducesBalance() {
		when(accountRepo.findByIdForUpdate(100L)).thenReturn(Optional.of(account));

		AccountResponse response = service.withdrawAmount(100L, new BigDecimal("400.00"));

		assertEquals(new BigDecimal("600.00"), response.balance());
	}

	@Test
	void withdrawMoreThanBalanceRecordsFailedTransactionAndThrows() {
		when(accountRepo.findByIdForUpdate(100L)).thenReturn(Optional.of(account));

		assertThrows(InsufficientBalanceException.class,
				() -> service.withdrawAmount(100L, new BigDecimal("5000.00")));

		ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);
		verify(transactionRepo).save(captor.capture());
		assertEquals(TransactionStatus.FAILED, captor.getValue().getStatus());
		assertEquals(TransactionType.WITHDRAWAL, captor.getValue().getType());
		assertEquals(new BigDecimal("1000.00"), account.getBalance());
	}

	@Test
	void negativeAmountIsRejected() {
		assertThrows(InvalidTransactionException.class,
				() -> service.depositAmount(100L, new BigDecimal("-5")));
	}

	@Test
	void unknownAccountThrowsNotFound() {
		when(accountRepo.findByIdForUpdate(999L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class,
				() -> service.depositAmount(999L, BigDecimal.TEN));
	}

	@Test
	void closedAccountCannotTransact() {
		account.setStatus(AccountStatus.CLOSED);
		when(accountRepo.findByIdForUpdate(100L)).thenReturn(Optional.of(account));

		assertThrows(InvalidTransactionException.class,
				() -> service.depositAmount(100L, BigDecimal.TEN));
	}

	@Test
	void accountWithBalanceCannotBeClosed() {
		when(accountRepo.findByIdForUpdate(100L)).thenReturn(Optional.of(account));

		assertThrows(InvalidTransactionException.class, () -> service.closeAccount(100L));
	}
}
