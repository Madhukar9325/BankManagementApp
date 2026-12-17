package com.madhukar.bankapp.dto;

import java.math.BigDecimal;

public record BalanceResponse(Long accountNumber, BigDecimal balance) {
}
