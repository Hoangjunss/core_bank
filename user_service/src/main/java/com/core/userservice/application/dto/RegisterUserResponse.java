package com.core.userservice.application.dto;

import lombok.Value;

@Value
public class RegisterUserResponse {
    String userId;
    String username;
    String email;
    String status;
}
