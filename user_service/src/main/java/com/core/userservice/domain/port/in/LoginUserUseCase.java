package com.core.userservice.domain.port.in;

import com.core.userservice.application.dto.LoginRequest;
import com.core.userservice.application.dto.LoginResponse;

public interface LoginUserUseCase {
    LoginResponse login(LoginRequest request);
}
