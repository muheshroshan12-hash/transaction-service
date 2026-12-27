package com.banking.transaction.service;

import com.banking.transaction.api.CreateAccountRequest;
import com.banking.transaction.domain.BankAccount;
import com.banking.transaction.repository.BankAccountRepository;
import com.banking.transaction.repository.BankTransactionRepository;
import com.banking.transaction.repository.CustomerReferenceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private BankAccountRepository accountRepository;

    @Mock
    private BankTransactionRepository transactionRepository;

    @Mock
    private CustomerReferenceRepository customerReferenceRepository;

    @InjectMocks
    private TransactionService transactionService;

    @Test
    void accountIsRejectedUntilCustomerKafkaEventHasBeenConsumed() {
        UUID customerId = UUID.randomUUID();
        when(accountRepository.existsByAccountNumber("10000001")).thenReturn(false);
        when(customerReferenceRepository.existsById(customerId)).thenReturn(false);

        CreateAccountRequest request = new CreateAccountRequest(
                customerId,
                "10000001",
                "USD",
                new BigDecimal("500.00")
        );

        assertThrows(CustomerNotFoundException.class, () -> transactionService.createAccount(request));
        verify(accountRepository, never()).save(any(BankAccount.class));
    }
}
