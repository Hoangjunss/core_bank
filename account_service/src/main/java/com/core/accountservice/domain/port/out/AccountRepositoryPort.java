package com.core.accountservice.domain.port.out;

import com.core.accountservice.domain.model.Account;

import java.util.List;
import java.util.Optional;

public interface AccountRepositoryPort {
    Account save(Account account);
    Optional<Account> findById(String accountId);
    Optional<Account> findByAccountNumber(String accountNumber);
    List<Account> findByUserId(String userId);
    boolean existsByUserIdAndAccountType(String userId, String accountType);
}
