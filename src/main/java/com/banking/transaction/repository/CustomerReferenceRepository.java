package com.banking.transaction.repository;

import com.banking.transaction.domain.CustomerReference;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CustomerReferenceRepository extends JpaRepository<CustomerReference, UUID> {
}
