
---
name: create-persistence-adapter
description: Create a JPA-based persistence adapter implementing a secondary port
version: 1.0
---

# Skill: Create Persistence Adapter (Outgoing)

## Steps
1. Define the secondary port interface in `domain/port/out/` (e.g., `PaymentRepositoryPort`).
2. Create JPA entity in `infrastructure/persistence/entity/` (with `@Entity`, `@Table`).
3. Create a mapper to convert between domain aggregate and JPA entity.
4. Implement the port interface in `adapter/out/persistence/` using the JPA repository.

## Example
```java
// domain/port/out/PaymentRepositoryPort.java
public interface PaymentRepositoryPort {
    Payment save(Payment payment);
    Optional<Payment> findById(String paymentId);
}

// adapter/out/persistence/PaymentJpaAdapter.java
@Component
public class PaymentJpaAdapter implements PaymentRepositoryPort {
    private final PaymentJpaRepository jpaRepository;
    private final PaymentMapper mapper;

    public PaymentJpaAdapter(PaymentJpaRepository jpaRepository, PaymentMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Payment save(Payment payment) {
        PaymentEntity entity = mapper.toEntity(payment);
        PaymentEntity saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Payment> findById(String paymentId) {
        return jpaRepository.findById(paymentId).map(mapper::toDomain);
    }
}