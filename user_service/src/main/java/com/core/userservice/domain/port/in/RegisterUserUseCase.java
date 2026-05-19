package com.core.userservice.domain.port.in;

import com.core.userservice.application.dto.RegisterUserRequest;
import com.core.userservice.application.dto.RegisterUserResponse;

public interface RegisterUserUseCase {
    RegisterUserResponse register(RegisterUserRequest request, String idempotencyKey);
}
