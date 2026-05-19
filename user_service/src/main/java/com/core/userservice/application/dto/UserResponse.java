package com.core.userservice.application.dto;

import lombok.Value;

import java.time.LocalDateTime;

@Value
public class UserResponse {
    String userId;
    String username;
    String email;
    String role;
    String status;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
}
