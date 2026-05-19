package com.core.accountservice.application.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OpenAccountRequest {
    private String userId;
    private String accountType; // "SAVINGS", "CHECKING", "FIXED_DEPOSIT"
    private BigDecimal initialDeposit;
}
