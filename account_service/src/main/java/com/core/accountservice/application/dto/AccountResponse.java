package com.core.accountservice.application.dto;

import lombok.Value;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Value
public class AccountResponse {
    String accountId;
    String userId;
    String accountNumber;
    String accountType;
    BigDecimal balance;
    String status;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
}
