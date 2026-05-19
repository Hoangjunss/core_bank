
---

###  `.agent/skills/create-kafka-adapter.md`

```markdown
---
name: create-kafka-adapter
description: Create Kafka consumer (incoming messaging) and producer via outbox pattern
version: 1.0
---

# Skill: Create Kafka Adapter

## Consumer (incoming)
- Create class in `adapter/in/messaging/` with `@Component`.
- Use `@KafkaListener` to consume topics.
- Call appropriate use case.
- Manually acknowledge after processing.

### Example Consumer
```java
@Component
public class PaymentEventConsumer {
    private final HandleFraudResultUseCase handleFraudResultUseCase;

    public PaymentEventConsumer(HandleFraudResultUseCase handleFraudResultUseCase) {
        this.handleFraudResultUseCase = handleFraudResultUseCase;
    }

    @KafkaListener(topics = "fincore.fraud.fraud-check-result", groupId = "payment-group")
    public void consume(FraudCheckResultEvent event, Acknowledgment ack) {
        handleFraudResultUseCase.handle(event);
        ack.acknowledge();
    }
}