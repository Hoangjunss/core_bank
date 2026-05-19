package com.core.accountservice.domain.port.in;

import com.core.accountservice.application.dto.AccountResponse;

public interface CloseAccountUseCase {
    AccountResponse close(String accountId, String idempotencyKey);
}
