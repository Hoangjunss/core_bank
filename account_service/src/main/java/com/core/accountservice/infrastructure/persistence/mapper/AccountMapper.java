package com.core.accountservice.infrastructure.persistence.mapper;

import com.core.accountservice.domain.model.Account;
import com.core.accountservice.domain.model.AccountStatus;
import com.core.accountservice.domain.model.AccountType;
import com.core.accountservice.infrastructure.persistence.entity.AccountEntity;
import org.springframework.stereotype.Component;

@Component
public class AccountMapper {

    public AccountEntity toEntity(Account account) {
        return AccountEntity.builder()
                .accountId(account.getAccountId())
                .userId(account.getUserId())
                .accountNumber(account.getAccountNumber())
                .accountType(account.getAccountType().name())
                .balance(account.getBalance())
                .status(account.getStatus().name())
                .createdAt(account.getCreatedAt())
                .updatedAt(account.getUpdatedAt())
                .build();
    }

    public Account toDomain(AccountEntity entity) {
        return Account.builder()
                .accountId(entity.getAccountId())
                .userId(entity.getUserId())
                .accountNumber(entity.getAccountNumber())
                .accountType(AccountType.valueOf(entity.getAccountType()))
                .balance(entity.getBalance())
                .status(AccountStatus.valueOf(entity.getStatus()))
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
