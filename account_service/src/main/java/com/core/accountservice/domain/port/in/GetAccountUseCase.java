package com.core.accountservice.domain.port.in;

import com.core.accountservice.application.dto.AccountResponse;

import java.util.List;

public interface GetAccountUseCase {
    AccountResponse getByAccountId(String accountId);
    AccountResponse getByAccountNumber(String accountNumber);
    List<AccountResponse> getByUserId(String userId);
}
