package com.core.accountservice.infrastructure.messaging;

import com.core.accountservice.infrastructure.persistence.entity.OutboxMessage;
import com.core.accountservice.infrastructure.persistence.repository.OutboxJpaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class OutboxPoller {

    private static final Logger log = LoggerFactory.getLogger(OutboxPoller.class);
    private static final int MAX_RETRIES = 5;

    private final OutboxJpaRepository outboxRepo;
    private final KafkaTemplate<String, String> kafkaTemplate;

    public OutboxPoller(OutboxJpaRepository outboxRepo,
                        KafkaTemplate<String, String> kafkaTemplate) {
        this.outboxRepo    = outboxRepo;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Scheduled(fixedDelay = 5000)
    @Transactional
    public void poll() {
        List<OutboxMessage> messages =
                outboxRepo.findTop100ByStatusOrderByCreatedAtAsc("PENDING");

        for (OutboxMessage msg : messages) {
            int updated = outboxRepo.updateStatus(msg.getId(), "PENDING", "PROCESSING");
            if (updated == 0) {
                continue; // Someone else grabbed it
            }
            try {
                kafkaTemplate.send(msg.getEventType(), msg.getAggregateId(), msg.getPayload()).get();
                outboxRepo.updateStatus(msg.getId(), "PROCESSING", "SENT");
                log.info("Outbox: published event={} aggregateId={}", msg.getEventType(), msg.getAggregateId());
            } catch (Exception e) {
                msg.setRetryCount(msg.getRetryCount() + 1);
                if (msg.getRetryCount() >= MAX_RETRIES) {
                    outboxRepo.updateStatus(msg.getId(), "PROCESSING", "FAILED");
                    log.error("Outbox: max retries reached for event={} aggregateId={}",
                            msg.getEventType(), msg.getAggregateId());
                } else {
                    outboxRepo.updateStatus(msg.getId(), "PROCESSING", "PENDING"); // reset for retry
                    log.warn("Outbox: retry {}/{} for event={}", msg.getRetryCount(), MAX_RETRIES, msg.getEventType());
                }
                outboxRepo.save(msg); // Update retry count
            }
        }
    }
}
