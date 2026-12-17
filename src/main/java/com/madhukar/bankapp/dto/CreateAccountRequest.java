package com.madhukar.bankapp.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public record CreateAccountRequest(
		@NotNull(message = "customerId is required") Long customerId,
		@DecimalMin(value = "0.00", message = "Initial deposit cannot be negative") BigDecimal initialDeposit) {
}
