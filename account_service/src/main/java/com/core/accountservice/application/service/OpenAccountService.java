package com.core.accountservice.application.service;

import com.core.accountservice.application.dto.AccountResponse;
import com.core.accountservice.application.dto.OpenAccountRequest;
import com.core.accountservice.domain.model.Account;
import com.core.accountservice.domain.model.AccountType;
import com.core.accountservice.domain.port.in.OpenAccountUseCase;
import com.core.accountservice.domain.port.out.AccountEventPublisherPort;
import com.core.accountservice.domain.port.out.AccountRepositoryPort;
import com.core.accountservice.infrastructure.idempotency.IdempotencyService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OpenAccountService implements OpenAccountUseCase {

    private final AccountRepositoryPort accountRepository;
    private final AccountEventPublisherPort eventPublisher;
    private final IdempotencyService idempotencyService;

    public OpenAccountService(AccountRepositoryPort accountRepository,
                              AccountEventPublisherPort eventPublisher,
                              IdempotencyService idempotencyService) {
        this.accountRepository  = accountRepository;
        this.eventPublisher     = eventPublisher;
        this.idempotencyService = idempotencyService;
    }

    @Override
    @Transactional
    public AccountResponse open(OpenAccountRequest request, String idempotencyKey) {
        return idempotencyService.process(idempotencyKey, AccountResponse.class, () -> {
            AccountType accountType = AccountType.valueOf(request.getAccountType().toUpperCase());

            Account account = Account.open(request.getUserId(), accountType, request.getInitialDeposit());
            Account saved   = accountRepository.save(account);

            // Rule #6: publish via Outbox — same transaction
            eventPublisher.publishAccountOpened(saved);

            return toResponse(saved);
        });
    }

    static AccountResponse toResponse(Account account) {
        return new AccountResponse(
                account.getAccountId(),
                account.getUserId(),
                account.getAccountNumber(),
                account.getAccountType().name(),
                account.getBalance(),
                account.getStatus().name(),
                account.getCreatedAt(),
                account.getUpdatedAt());
    }
}
