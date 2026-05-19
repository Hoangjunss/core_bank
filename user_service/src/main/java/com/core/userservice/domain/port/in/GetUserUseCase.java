package com.core.userservice.domain.port.in;

import com.core.userservice.application.dto.UserResponse;

public interface GetUserUseCase {
    UserResponse getByUserId(String userId);
    UserResponse getByUsername(String username);
}
