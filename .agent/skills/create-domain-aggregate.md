---
name: create-domain-aggregate
description: Create a domain aggregate root following Hexagonal Architecture (pure Java, no annotations)
version: 1.0
---

# Skill: Create Domain Aggregate

## Steps
1. Identify the aggregate name (e.g., `Payment`).
2. Create class in `domain/model/` with final fields (immutable) or protected setters.
3. Add business methods that modify state (e.g., `approve()`, `fail()`).
4. **DO NOT** use `@Entity`, `@Table`, `@Id`, or any JPA/Spring annotations.
5. Use Builder pattern or factory method for construction.

## Example
```java
package com.fincore.payment.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class Payment {
    private final String paymentId;
    private final String userId;
    private final BigDecimal amount;
    private PaymentStatus status;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private Payment(Builder builder) {
        this.paymentId = builder.paymentId;
        this.userId = builder.userId;
        this.amount = builder.amount;
        this.status = builder.status;
        this.createdAt = builder.createdAt;
        this.updatedAt = builder.updatedAt;
    }

    public void approve() {
        if (this.status != PaymentStatus.PENDING) throw new IllegalStateException();
        this.status = PaymentStatus.APPROVED;
        this.updatedAt = LocalDateTime.now();
    }

    // getters, builder...
}

public enum PaymentStatus { PENDING, APPROVED, REJECTED, COMPLETED }