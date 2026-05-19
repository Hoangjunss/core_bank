package com.core.accountservice.application.service;

import com.core.accountservice.application.dto.AccountResponse;
import com.core.accountservice.domain.exception.AccountNotFoundException;
import com.core.accountservice.domain.model.Account;
import com.core.accountservice.domain.port.in.FreezeAccountUseCase;
import com.core.accountservice.domain.port.out.AccountEventPublisherPort;
import com.core.accountservice.domain.port.out.AccountRepositoryPort;
import com.core.accountservice.infrastructure.idempotency.IdempotencyService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.core.accountservice.application.service.OpenAccountService.toResponse;

@Service
public class FreezeAccountService implements FreezeAccountUseCase {

    private final AccountRepositoryPort accountRepository;
    private final AccountEventPublisherPort eventPublisher;
    private final IdempotencyService idempotencyService;

    public FreezeAccountService(AccountRepositoryPort accountRepository,
                                AccountEventPublisherPort eventPublisher,
                                IdempotencyService idempotencyService) {
        this.accountRepository  = accountRepository;
        this.eventPublisher     = eventPublisher;
        this.idempotencyService = idempotencyService;
    }

    @Override
    @Transactional
    public AccountResponse freeze(String accountId, String idempotencyKey) {
        return idempotencyService.process(idempotencyKey, AccountResponse.class, () -> {
            Account account = accountRepository.findById(accountId)
                    .orElseThrow(() -> new AccountNotFoundException("Account not found: " + accountId));

            account.freeze();
            Account saved = accountRepository.save(account);

            eventPublisher.publishAccountFrozen(saved);
            return toResponse(saved);
        });
    }

    @Override
    @Transactional
    public AccountResponse unfreeze(String accountId, String idempotencyKey) {
        return idempotencyService.process(idempotencyKey, AccountResponse.class, () -> {
            Account account = accountRepository.findById(accountId)
                    .orElseThrow(() -> new AccountNotFoundException("Account not found: " + accountId));

            account.unfreeze();
            Account saved = accountRepository.save(account);

            eventPublisher.publishAccountUnfrozen(saved);
            return toResponse(saved);
        });
    }
}
