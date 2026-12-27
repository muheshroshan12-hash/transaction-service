package com.banking.transaction.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "customer_references")
public class CustomerReference {

    @Id
    @Column(name = "customer_id", nullable = false)
    private UUID customerId;

    protected CustomerReference() {
    }

    public CustomerReference(UUID customerId) {
        this.customerId = customerId;
    }
}
