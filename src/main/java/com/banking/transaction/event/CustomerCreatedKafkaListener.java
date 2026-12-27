package com.banking.transaction.event;

import com.banking.transaction.domain.CustomerReference;
import com.banking.transaction.repository.CustomerReferenceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class CustomerCreatedKafkaListener {

    private static final Logger logger = LoggerFactory.getLogger(CustomerCreatedKafkaListener.class);

    private final CustomerReferenceRepository customerReferenceRepository;

    public CustomerCreatedKafkaListener(CustomerReferenceRepository customerReferenceRepository) {
        this.customerReferenceRepository = customerReferenceRepository;
    }

    @KafkaListener(
            topics = "${app.kafka.customer-created-topic}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void onCustomerCreated(String customerId) {
        UUID id = UUID.fromString(customerId);
        customerReferenceRepository.save(new CustomerReference(id));
        logger.info("Registered customer {} from Kafka event", id);
    }
}
