package com.core.accountservice.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Account aggregate root — pure domain object. NO JPA/Spring annotations.
 * Rule #1: domain layer MUST NOT depend on any external framework.
 * Rule #9: @Getter + @Builder replace manual accessors and inner Builder.
 */
@Getter
@Builder
public class Account {

    private final String accountId;
    private final String userId;
    private final String accountNumber;
    private final AccountType accountType;
    private BigDecimal balance;
    private AccountStatus status;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // ── Factory ─────────────────────────────────────────────────────────────

    public static Account open(String userId, AccountType accountType, BigDecimal initialDeposit) {
        if (initialDeposit == null || initialDeposit.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Initial deposit must be zero or positive.");
        }
        LocalDateTime now = LocalDateTime.now();
        return Account.builder()
                .accountId(UUID.randomUUID().toString())
                .userId(userId)
                .accountNumber(generateAccountNumber())
                .accountType(accountType)
                .balance(initialDeposit)
                .status(AccountStatus.ACTIVE)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    // ── Business methods ─────────────────────────────────────────────────────

    public void freeze() {
        if (this.status != AccountStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Cannot freeze account in status: " + this.status);
        }
        this.status = AccountStatus.FROZEN;
        this.updatedAt = LocalDateTime.now();
    }

    public void unfreeze() {
        if (this.status != AccountStatus.FROZEN) {
            throw new IllegalStateException(
                    "Cannot unfreeze account in status: " + this.status);
        }
        this.status = AccountStatus.ACTIVE;
        this.updatedAt = LocalDateTime.now();
    }

    public void close() {
        if (this.status == AccountStatus.CLOSED) {
            throw new IllegalStateException("Account is already closed.");
        }
        if (this.balance.compareTo(BigDecimal.ZERO) != 0) {
            throw new IllegalStateException(
                    "Cannot close account with non-zero balance: " + this.balance);
        }
        this.status = AccountStatus.CLOSED;
        this.updatedAt = LocalDateTime.now();
    }

    public void credit(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Credit amount must be positive.");
        }
        if (this.status != AccountStatus.ACTIVE) {
            throw new IllegalStateException("Cannot credit a non-active account.");
        }
        this.balance = this.balance.add(amount);
        this.updatedAt = LocalDateTime.now();
    }

    public void debit(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Debit amount must be positive.");
        }
        if (this.status != AccountStatus.ACTIVE) {
            throw new IllegalStateException("Cannot debit a non-active account.");
        }
        if (this.balance.compareTo(amount) < 0) {
            throw new IllegalStateException("Insufficient balance.");
        }
        this.balance = this.balance.subtract(amount);
        this.updatedAt = LocalDateTime.now();
    }

    public boolean isActive() {
        return this.status == AccountStatus.ACTIVE;
    }

    // ── Private helpers ──────────────────────────────────────────────────────

    private static String generateAccountNumber() {
        // Format: ACC + 12 digits
        long number = (long) (Math.random() * 900_000_000_000L) + 100_000_000_000L;
        return "ACC" + number;
    }
}
