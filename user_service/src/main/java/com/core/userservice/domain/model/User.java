package com.core.userservice.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * User aggregate root — pure domain object, NO JPA/Spring annotations.
 * All state transitions are encapsulated in business methods.
 * Lombok @Getter replaces manual accessors; @Builder replaces the inner Builder class.
 */
@Getter
@Builder
public class User {

    private final String userId;
    private String username;
    private String email;
    private String passwordHash;
    private UserRole role;
    private UserStatus status;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // ── Factory ─────────────────────────────────────────────────────────────

    public static User create(String username, String email, String passwordHash, UserRole role) {
        LocalDateTime now = LocalDateTime.now();
        return User.builder()
                .userId(UUID.randomUUID().toString())
                .username(username)
                .email(email)
                .passwordHash(passwordHash)
                .role(role)
                .status(UserStatus.PENDING_VERIFICATION)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    // ── Business methods ────────────────────────────────────────────────────

    public void activate() {
        if (this.status != UserStatus.PENDING_VERIFICATION) {
            throw new IllegalStateException(
                    "Cannot activate user in status: " + this.status);
        }
        this.status = UserStatus.ACTIVE;
        this.updatedAt = LocalDateTime.now();
    }

    public void suspend(String reason) {
        if (this.status == UserStatus.SUSPENDED) {
            throw new IllegalStateException("User is already suspended.");
        }
        this.status = UserStatus.SUSPENDED;
        this.updatedAt = LocalDateTime.now();
    }

    public void deactivate() {
        this.status = UserStatus.INACTIVE;
        this.updatedAt = LocalDateTime.now();
    }

    public void changePassword(String newPasswordHash) {
        if (newPasswordHash == null || newPasswordHash.isBlank()) {
            throw new IllegalArgumentException("Password hash must not be blank.");
        }
        this.passwordHash = newPasswordHash;
        this.updatedAt = LocalDateTime.now();
    }

    public void changeRole(UserRole newRole) {
        this.role = newRole;
        this.updatedAt = LocalDateTime.now();
    }

    public boolean isActive() {
        return this.status == UserStatus.ACTIVE;
    }
}
