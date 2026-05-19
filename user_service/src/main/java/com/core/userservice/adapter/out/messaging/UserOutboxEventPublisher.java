package com.core.userservice.adapter.out.messaging;

import com.core.userservice.domain.model.User;
import com.core.userservice.domain.port.out.UserEventPublisherPort;
import com.core.userservice.infrastructure.persistence.entity.OutboxMessage;
import com.core.userservice.infrastructure.persistence.repository.OutboxJpaRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

/**
 * Outgoing adapter: implements UserEventPublisherPort by persisting
 * events to the Outbox table (same transaction as the use case).
 * The OutboxPoller then asynchronously publishes to Kafka.
 */
@Component
public class UserOutboxEventPublisher implements UserEventPublisherPort {

    private static final String AGGREGATE_TYPE = "User";

    private final OutboxJpaRepository outboxRepo;
    private final ObjectMapper objectMapper;

    public UserOutboxEventPublisher(OutboxJpaRepository outboxRepo, ObjectMapper objectMapper) {
        this.outboxRepo   = outboxRepo;
        this.objectMapper = objectMapper;
    }

    @Override
    public void publishUserRegistered(User user) {
        saveToOutbox(user, "fincore.user.user-registered");
    }

    @Override
    public void publishUserActivated(User user) {
        saveToOutbox(user, "fincore.user.user-activated");
    }

    @Override
    public void publishUserSuspended(User user) {
        saveToOutbox(user, "fincore.user.user-suspended");
    }

    private void saveToOutbox(User user, String eventType) {
        try {
            String payload = objectMapper.writeValueAsString(new UserEventPayload(
                    user.getUserId(), user.getUsername(), user.getEmail(),
                    user.getRole().name(), user.getStatus().name()));
            OutboxMessage msg = new OutboxMessage(AGGREGATE_TYPE, user.getUserId(), eventType, payload);
            outboxRepo.save(msg);
        } catch (Exception e) {
            throw new RuntimeException("Failed to persist outbox event: " + eventType, e);
        }
    }

    // ── Inner payload record ─────────────────────────────────────────────────

    public record UserEventPayload(String userId, String username, String email,
                                   String role, String status) {}
}
