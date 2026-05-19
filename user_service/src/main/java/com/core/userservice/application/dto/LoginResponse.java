package com.core.userservice.application.dto;

import lombok.Value;

@Value
public class LoginResponse {
    String userId;
    String username;
    String role;
    String token;
}
