package com.core.userservice.adapter.in.messaging;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

/**
 * Incoming Kafka adapter: listens for external user-related events
 * (e.g., KYC verification result from a compliance service).
 * Delegates to use cases — no business logic here.
 */
@Component
public class UserEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(UserEventConsumer.class);

    // Future: inject use cases for KYC, fraud, etc.
    // private final ActivateUserUseCase activateUserUseCase;

    @KafkaListener(topics = "fincore.kyc.kyc-verified", groupId = "user-service-group")
    public void onKycVerified(ConsumerRecord<String, String> record, Acknowledgment ack) {
        try {
            log.info("Received KYC verified event for userId={}", record.key());
            // TODO: parse payload and call activateUserUseCase.activate(userId)
            ack.acknowledge();
        } catch (Exception e) {
            log.error("Failed to process KYC verified event for key={}", record.key(), e);
            // Do NOT ack — let Kafka retry
        }
    }
}
