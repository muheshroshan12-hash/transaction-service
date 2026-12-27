package com.banking.transaction.api;

import com.banking.transaction.domain.BankTransaction;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TransactionResponse(
        UUID id,
        UUID fromAccountId,
        UUID toAccountId,
        BigDecimal amount,
        String currencyCode,
        String status,
        Instant createdAt
) {

    public static TransactionResponse from(BankTransaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getFromAccountId(),
                transaction.getToAccountId(),
                transaction.getAmount(),
                transaction.getCurrencyCode(),
                transaction.getStatus(),
                transaction.getCreatedAt()
        );
    }
}
