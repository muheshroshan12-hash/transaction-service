package com.banking.transaction.service;

import com.banking.transaction.api.AccountResponse;
import com.banking.transaction.api.CreateAccountRequest;
import com.banking.transaction.api.CreateTransferRequest;
import com.banking.transaction.api.TransactionResponse;
import com.banking.transaction.domain.BankAccount;
import com.banking.transaction.domain.BankTransaction;
import com.banking.transaction.repository.BankAccountRepository;
import com.banking.transaction.repository.BankTransactionRepository;
import com.banking.transaction.repository.CustomerReferenceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional
public class TransactionService {

    private final BankAccountRepository accountRepository;
    private final BankTransactionRepository transactionRepository;
    private final CustomerReferenceRepository customerReferenceRepository;

    public TransactionService(
            BankAccountRepository accountRepository,
            BankTransactionRepository transactionRepository,
            CustomerReferenceRepository customerReferenceRepository
    ) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.customerReferenceRepository = customerReferenceRepository;
    }

    public AccountResponse createAccount(CreateAccountRequest request) {
        String accountNumber = request.accountNumber().trim();
        if (accountRepository.existsByAccountNumber(accountNumber)) {
            throw new AccountNumberAlreadyUsedException(accountNumber);
        }

        if (!customerReferenceRepository.existsById(request.customerId())) {
            throw new CustomerNotFoundException(request.customerId());
        }

        BankAccount account = new BankAccount(
                request.customerId(),
                accountNumber,
                request.currencyCode().toUpperCase(Locale.ROOT),
                request.initialBalance()
        );
        return AccountResponse.from(accountRepository.save(account));
    }

    @Transactional(readOnly = true)
    public AccountResponse getAccount(UUID id) {
        return accountRepository.findById(id)
                .map(AccountResponse::from)
                .orElseThrow(() -> new AccountNotFoundException(id));
    }

    public TransactionResponse transfer(CreateTransferRequest request) {
        if (request.fromAccountId().equals(request.toAccountId())) {
            throw new InvalidTransferException("Source and destination accounts must be different");
        }

        List<BankAccount> accounts = accountRepository.findAllByIdsForUpdate(
                List.of(request.fromAccountId(), request.toAccountId())
        );
        Map<UUID, BankAccount> accountsById = accounts.stream()
                .collect(Collectors.toMap(BankAccount::getId, Function.identity()));
        BankAccount source = accountsById.get(request.fromAccountId());
        BankAccount destination = accountsById.get(request.toAccountId());
        if (source == null) {
            throw new AccountNotFoundException(request.fromAccountId());
        }
        if (destination == null) {
            throw new AccountNotFoundException(request.toAccountId());
        }

        String currencyCode = request.currencyCode().toUpperCase(Locale.ROOT);
        if (!source.getCurrencyCode().equals(currencyCode)
                || !destination.getCurrencyCode().equals(currencyCode)) {
            throw new InvalidTransferException("Transfer currency must match both account currencies");
        }
        if (source.getBalance().compareTo(request.amount()) < 0) {
            throw new InsufficientFundsException();
        }

        source.debit(request.amount());
        destination.credit(request.amount());
        BankTransaction transaction = new BankTransaction(
                source.getId(),
                destination.getId(),
                request.amount(),
                currencyCode,
                "COMPLETED"
        );
        return TransactionResponse.from(transactionRepository.save(transaction));
    }

    @Transactional(readOnly = true)
    public TransactionResponse getTransaction(UUID id) {
        return transactionRepository.findById(id)
                .map(TransactionResponse::from)
                .orElseThrow(() -> new TransactionNotFoundException(id));
    }
}
