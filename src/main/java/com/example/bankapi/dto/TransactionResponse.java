package com.example.bankapi.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
@Builder
public class TransactionResponse {
    private Long id;
    private BigDecimal amount;
    private String type;
    private LocalDateTime createdAt;
    private String sourceIban;
    private String destinationIban;
    private String description;
}
