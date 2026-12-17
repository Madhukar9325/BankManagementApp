package com.madhukar.bankapp.service;

import java.util.List;

import com.madhukar.bankapp.dto.AccountResponse;
import com.madhukar.bankapp.dto.CreateCustomerRequest;
import com.madhukar.bankapp.dto.CustomerResponse;

public interface CustomerService {

	public CustomerResponse createCustomer(CreateCustomerRequest request);
	public CustomerResponse getCustomer(Long customerId);
	public List<AccountResponse> getAccountsOfCustomer(Long customerId);

}
