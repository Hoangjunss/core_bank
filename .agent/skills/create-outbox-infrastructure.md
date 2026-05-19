

---
name: create-outbox-infrastructure
description: Implement Outbox pattern (table, entity, poller) for reliable event publishing
version: 1.0
---

# Skill: Create Outbox Infrastructure

## Steps
1. Create JPA entity `OutboxMessage` in `infrastructure/persistence/entity/` with fields: id, aggregateType, aggregateId, eventType, payload (JSON), status (PENDING/SENT/FAILED), retryCount, createdAt.
2. Create `OutboxJpaRepository` extending `JpaRepository<OutboxMessage, Long>`.
3. Create `OutboxPoller` in `infrastructure/messaging/` with `@Scheduled` fixed delay.
4. In your use case, when you need to publish an event, save an `OutboxMessage` inside the same transaction.

## OutboxPoller Example
```java
@Component
public class OutboxPoller {
    private final OutboxJpaRepository outboxRepo;
    private final KafkaTemplate<String, String> kafkaTemplate;

    public OutboxPoller(OutboxJpaRepository outboxRepo, KafkaTemplate<String, String> kafkaTemplate) {
        this.outboxRepo = outboxRepo;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Scheduled(fixedDelay = 5000)
    @Transactional
    public void poll() {
        List<OutboxMessage> messages = outboxRepo.findTop100ByStatusOrderByCreatedAtAsc("PENDING");
        for (OutboxMessage msg : messages) {
            try {
                kafkaTemplate.send(msg.getEventType(), msg.getPayload()).get();
                msg.setStatus("SENT");
            } catch (Exception e) {
                msg.setRetryCount(msg.getRetryCount() + 1);
                if (msg.getRetryCount() >= 5) msg.setStatus("FAILED");
                // log error
            }
            outboxRepo.save(msg);
        }
    }
}