package com.core.accountservice.domain.port.in;

import com.core.accountservice.application.dto.OpenAccountRequest;
import com.core.accountservice.application.dto.AccountResponse;

public interface OpenAccountUseCase {
    AccountResponse open(OpenAccountRequest request, String idempotencyKey);
}
