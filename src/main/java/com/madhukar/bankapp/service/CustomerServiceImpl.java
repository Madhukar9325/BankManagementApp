package com.madhukar.bankapp.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.madhukar.bankapp.dto.AccountResponse;
import com.madhukar.bankapp.dto.CreateCustomerRequest;
import com.madhukar.bankapp.dto.CustomerResponse;
import com.madhukar.bankapp.entity.Customer;
import com.madhukar.bankapp.exception.InvalidTransactionException;
import com.madhukar.bankapp.exception.ResourceNotFoundException;
import com.madhukar.bankapp.repo.AccountRepository;
import com.madhukar.bankapp.repo.CustomerRepository;

@Service
public class CustomerServiceImpl implements CustomerService {

	@Autowired
	CustomerRepository customerRepo;

	@Autowired
	AccountRepository accountRepo;

	@Override
	@Transactional
	public CustomerResponse createCustomer(CreateCustomerRequest request) {
		if (customerRepo.existsByEmail(request.email())) {
			throw new InvalidTransactionException("Customer with this email already exists");
		}
		Customer customer = new Customer();
		customer.setName(request.name());
		customer.setEmail(request.email());
		customer.setPhone(request.phone());
		return CustomerResponse.from(customerRepo.save(customer));
	}

	@Override
	@Transactional(readOnly = true)
	public CustomerResponse getCustomer(Long customerId) {
		Customer customer = customerRepo.findById(customerId)
				.orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + customerId));
		return CustomerResponse.from(customer);
	}

	@Override
	@Transactional(readOnly = true)
	public List<AccountResponse> getAccountsOfCustomer(Long customerId) {
		if (!customerRepo.existsById(customerId)) {
			throw new ResourceNotFoundException("Customer not found: " + customerId);
		}
		return accountRepo.findByCustomerId(customerId).stream().map(AccountResponse::from).toList();
	}

}
