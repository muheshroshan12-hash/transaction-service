package com.banking.transaction.repository;

import com.banking.transaction.domain.BankTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface BankTransactionRepository extends JpaRepository<BankTransaction, UUID> {
}
