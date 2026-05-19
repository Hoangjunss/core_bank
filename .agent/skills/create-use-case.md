
---

### `.agent/skills/create-use-case.md`

```markdown
---
name: create-use-case
description: Create a use case (application layer) implementing a primary port
version: 1.0
---

# Skill: Create Use Case (Application Layer)

## Steps
1. Define interface in `domain/port/in/` (primary port) with the method signature.
2. Create implementation in `application/service/` annotated with `@Service`.
3. Inject secondary ports (e.g., repository, client) via constructor.
4. **DO NOT** place complex business logic here – delegate to domain service or aggregate methods.
5. Use `@Transactional` if needed.

## Example
```java
// domain/port/in/InitiatePaymentUseCase.java
package com.fincore.payment.domain.port.in;

public interface InitiatePaymentUseCase {
    PaymentResponse initiate(PaymentRequest request, String idempotencyKey);
}

// application/service/InitiatePaymentService.java
package com.fincore.payment.application.service;

@Service
public class InitiatePaymentService implements InitiatePaymentUseCase {
    private final PaymentRepositoryPort paymentRepository;
    private final FraudClientPort fraudClient;
    private final IdempotencyService idempotencyService;

    public InitiatePaymentService(PaymentRepositoryPort paymentRepository,
                                  FraudClientPort fraudClient,
                                  IdempotencyService idempotencyService) {
        this.paymentRepository = paymentRepository;
        this.fraudClient = fraudClient;
        this.idempotencyService = idempotencyService;
    }

    @Override
    @Transactional
    public PaymentResponse initiate(PaymentRequest request, String idempotencyKey) {
        return idempotencyService.process(idempotencyKey, () -> {
            // business logic: create aggregate, call ports, etc.
            Payment payment = new Payment.Builder().withUserId(request.getUserId()).build();
            paymentRepository.save(payment);
            fraudClient.check(payment); // async via outbox
            return new PaymentResponse(payment.getPaymentId());
        });
    }
}