package com.example.bankapi.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@AllArgsConstructor
@Builder
public class AccountResponse {
    private Long id;
    private String iban;
    private BigDecimal balance;
    private String ownerEmail;
}
