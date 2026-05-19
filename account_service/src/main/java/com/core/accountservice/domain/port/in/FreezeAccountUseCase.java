package com.core.accountservice.domain.port.in;

import com.core.accountservice.application.dto.AccountResponse;

public interface FreezeAccountUseCase {
    AccountResponse freeze(String accountId, String idempotencyKey);
    AccountResponse unfreeze(String accountId, String idempotencyKey);
}
