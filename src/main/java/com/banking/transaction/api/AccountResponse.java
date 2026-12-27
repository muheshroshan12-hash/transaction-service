package com.banking.transaction.api;

import com.banking.transaction.domain.BankAccount;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record AccountResponse(
        UUID id,
        UUID customerId,
        String accountNumber,
        String currencyCode,
        BigDecimal balance,
        Instant createdAt
) {

    public static AccountResponse from(BankAccount account) {
        return new AccountResponse(
                account.getId(),
                account.getCustomerId(),
                account.getAccountNumber(),
                account.getCurrencyCode(),
                account.getBalance(),
                account.getCreatedAt()
        );
    }
}
