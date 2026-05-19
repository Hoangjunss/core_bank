---
description: 
---

---
name: add-payment-flow
description: Build the complete payment flow (saga, outbox, idempotency) in payment-service
version: 1.0
---

# Workflow: /add-payment-flow

## Steps
1. Create `Payment` aggregate (skill `create-domain-aggregate`).
2. Create secondary ports: `PaymentRepositoryPort`, `EventPublisherPort` (outbox).
3. Create primary port `InitiatePaymentUseCase` and its implementation (skill `create-use-case`).
4. Create REST adapter `PaymentController` (skill `create-rest-adapter`).
5. Create persistence adapter with JPA (skill `create-persistence-adapter`).
6. Setup Outbox infrastructure (skill `create-outbox-infrastructure`).
7. Setup idempotency service (skill `create-idempotency-key`).
8. Create Kafka consumer for fraud result (skill `create-kafka-adapter`).
9. Implement saga steps as additional use cases (e.g., `HandleFraudResultUseCase`, `HandleFxResultUseCase`).
10. Write unit tests for domain and application layers.

## Outcome
A fully working payment flow with idempotent API, reliable event publishing via outbox, and saga orchestration using Kafka.