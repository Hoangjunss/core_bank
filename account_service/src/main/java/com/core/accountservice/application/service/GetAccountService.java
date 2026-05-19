package com.core.accountservice.application.service;

import com.core.accountservice.application.dto.AccountResponse;
import com.core.accountservice.domain.exception.AccountNotFoundException;
import com.core.accountservice.domain.model.Account;
import com.core.accountservice.domain.port.in.GetAccountUseCase;
import com.core.accountservice.domain.port.out.AccountRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.core.accountservice.application.service.OpenAccountService.toResponse;

@Service
public class GetAccountService implements GetAccountUseCase {

    private final AccountRepositoryPort accountRepository;

    public GetAccountService(AccountRepositoryPort accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public AccountResponse getByAccountId(String accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException("Account not found: " + accountId));
        return toResponse(account);
    }

    @Override
    @Transactional(readOnly = true)
    public AccountResponse getByAccountNumber(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException("Account not found: " + accountNumber));
        return toResponse(account);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AccountResponse> getByUserId(String userId) {
        return accountRepository.findByUserId(userId)
                .stream()
                .map(OpenAccountService::toResponse)
                .toList();
    }
}
