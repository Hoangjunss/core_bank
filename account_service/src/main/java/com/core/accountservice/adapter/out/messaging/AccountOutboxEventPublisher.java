package com.core.accountservice.adapter.out.messaging;

import com.core.accountservice.domain.model.Account;
import com.core.accountservice.domain.port.out.AccountEventPublisherPort;
import com.core.accountservice.infrastructure.persistence.entity.OutboxMessage;
import com.core.accountservice.infrastructure.persistence.repository.OutboxJpaRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class AccountOutboxEventPublisher implements AccountEventPublisherPort {

    private static final String AGGREGATE_TYPE = "Account";

    private final OutboxJpaRepository outboxRepo;
    private final ObjectMapper objectMapper;

    public AccountOutboxEventPublisher(OutboxJpaRepository outboxRepo, ObjectMapper objectMapper) {
        this.outboxRepo   = outboxRepo;
        this.objectMapper = objectMapper;
    }

    @Override
    public void publishAccountOpened(Account account) {
        saveToOutbox(account, "fincore.account.account-opened");
    }

    @Override
    public void publishAccountClosed(Account account) {
        saveToOutbox(account, "fincore.account.account-closed");
    }

    @Override
    public void publishAccountFrozen(Account account) {
        saveToOutbox(account, "fincore.account.account-frozen");
    }

    @Override
    public void publishAccountUnfrozen(Account account) {
        saveToOutbox(account, "fincore.account.account-unfrozen");
    }

    private void saveToOutbox(Account account, String eventType) {
        try {
            String payload = objectMapper.writeValueAsString(new AccountEventPayload(
                    account.getAccountId(), account.getUserId(), account.getAccountNumber(),
                    account.getAccountType().name(), account.getBalance(), account.getStatus().name()));
            OutboxMessage msg = new OutboxMessage(AGGREGATE_TYPE, account.getAccountId(), eventType, payload);
            outboxRepo.save(msg);
        } catch (Exception e) {
            throw new RuntimeException("Failed to persist outbox event: " + eventType, e);
        }
    }

    public record AccountEventPayload(String accountId, String userId, String accountNumber,
                                      String accountType, BigDecimal balance, String status) {}
}
