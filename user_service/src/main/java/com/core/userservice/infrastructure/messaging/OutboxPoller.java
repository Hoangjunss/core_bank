package com.core.userservice.infrastructure.messaging;

import com.core.userservice.infrastructure.persistence.entity.OutboxMessage;
import com.core.userservice.infrastructure.persistence.repository.OutboxJpaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Polls the outbox table every 5 seconds and publishes pending messages to Kafka.
 * On success: marks status = SENT.
 * On failure: increments retryCount; marks FAILED after 5 attempts.
 */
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
            try {
                kafkaTemplate.send(msg.getEventType(), msg.getAggregateId(), msg.getPayload()).get();
                msg.setStatus("SENT");
                log.info("Outbox: published event={} aggregateId={}", msg.getEventType(), msg.getAggregateId());
            } catch (Exception e) {
                msg.setRetryCount(msg.getRetryCount() + 1);
                if (msg.getRetryCount() >= MAX_RETRIES) {
                    msg.setStatus("FAILED");
                    log.error("Outbox: max retries reached for event={} aggregateId={}",
                            msg.getEventType(), msg.getAggregateId());
                } else {
                    log.warn("Outbox: retry {}/{} for event={}", msg.getRetryCount(), MAX_RETRIES, msg.getEventType());
                }
            }
            outboxRepo.save(msg);
        }
    }
}
