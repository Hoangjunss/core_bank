---
trigger: always_on
---

---
name: fincore-hexagonal-rules
description: Core architectural rules for fincore-banking using Hexagonal Architecture
version: 1.0
---

# Fincore Banking – Hexagonal Architecture Rules

## 1. Dependency Rule (most important)
- **Domain layer** MUST NOT depend on any external framework or library (no Spring, no JPA, no Jackson). Use pure Java.
- **Application layer** may depend on domain, but NOT on adapter or infrastructure.
- **Adapter layer** may depend on application and domain.
- **Infrastructure layer** provides technical components; may depend on adapter/application but NO business logic.

## 2. Standard package structure for each service
src/main/java/com/fincore/<service-name>/
├── domain/
│ ├── model/ # Aggregate roots, entities, value objects
│ ├── port/ # interfaces (in/out)
│ │ ├── in/ # primary ports (use case interfaces)
│ │ └── out/ # secondary ports (repository, client, publisher)
│ └── service/ # domain services (plain Java, no Spring)
├── application/
│ └── service/ # use case implementations (@Service)
├── adapter/
│ ├── in/
│ │ ├── web/ # REST controllers
│ │ └── messaging/ # Kafka consumers
│ └── out/
│ ├── persistence/ # JPA repository implementations
│ └── client/ # REST clients (Feign/WebClient)
└── infrastructure/
├── config/ # Spring configuration
├── messaging/ # outbox poller, Kafka producers
└── persistence/ # JPA entities, mappers

## 3. Naming conventions
- Domain aggregate: `{Name}` (e.g., `Payment`, `Account`)
- Domain service: `{Domain}DomainService` (e.g., `FraudDomainService`)
- Use case interface (primary port): `{Action}{Noun}UseCase` (e.g., `InitiatePaymentUseCase`)
- Use case impl: `{Action}{Noun}Service` (e.g., `InitiatePaymentService`)
- Secondary port: `{Noun}RepositoryPort`, `{Noun}ClientPort`, `{Noun}PublisherPort`
- REST adapter: `{Noun}Controller`
- Kafka consumer: `{Noun}EventConsumer`
- Persistence adapter: `{Noun}JpaAdapter` (implements repository port)
- DTOs: `{Noun}Request`, `{Noun}Response`, `{Noun}Dto`

## 4. Flow of a use case (e.g., initiate payment)
1. HTTP request → `PaymentController` (adapter/in/web)
2. Controller calls `InitiatePaymentUseCase` (application/service)
3. Use case calls domain service or secondary ports (e.g., `PaymentRepositoryPort`, `FraudClientPort`)
4. Use case returns domain object or DTO
5. Controller converts to HTTP response

## 5. Kafka event handling
- **Incoming**: Kafka message → `PaymentEventConsumer` (adapter/in/messaging) → calls use case.
- **Outgoing**: Use case calls `EventPublisherPort` (domain/port/out) → implementation uses Outbox pattern in infrastructure.

## 6. Outbox pattern (mandatory)
- Each service must have an `outbox` table in its database.
- When publishing an event, DO NOT send directly to Kafka. Instead, store an `OutboxMessage` within the same transaction.
- `OutboxPoller` (infrastructure) reads and sends to Kafka.

## 7. Idempotency
- All mutation APIs (POST, PUT, PATCH) must accept an `Idempotency-Key` header.
- Store the key and the result in Redis (or DB) for 24 hours.
- If the key already exists, return the previous result immediately (no re-processing).

## 8. Testing
- Domain: pure unit tests (no Spring)
- Application: mock ports
- Adapter: `@WebMvcTest`, `@KafkaTest`
- Infrastructure: testcontainers (PostgreSQL, Kafka, Redis)
## 9. Lombok usage (MANDATORY)

To reduce boilerplate code, this project **MANDATES** the use of Lombok for all layers (Domain, Adapter, Infrastructure). The agent MUST follow these rules:

- **Domain Models (`domain/model/`)**: Use `@Value` or `@Data` (with `@Builder` for immutable objects).
- **JPA Entities (`infrastructure/persistence/entity/`)**: Use `@Data`, `@NoArgsConstructor`, `@AllArgsConstructor`, and `@Builder`.
- **DTOs (`adapter/in/web/` and `adapter/out/*`)**: Use `@Data` or `@Value` as appropriate.
- **The agent MUST NOT manually write getters, setters, equals, hashCode, toString, or constructors for classes annotated with Lombok.
- Ensure `org.projectlombok:lombok` dependency is present in each module's `pom.xml`.

## 10. Refactoring to Lombok

If existing code was generated without Lombok, the agent MUST refactor it to use Lombok annotations when requested.
