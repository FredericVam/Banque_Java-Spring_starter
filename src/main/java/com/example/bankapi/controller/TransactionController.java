package com.example.bankapi.controller;

import com.example.bankapi.dto.TransactionResponse;
import com.example.bankapi.dto.TransferRequest;
import com.example.bankapi.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping("/transfer")
    public ResponseEntity<TransactionResponse> transfer(@Valid @RequestBody TransferRequest request,
                                                        Authentication authentication) {
        return ResponseEntity.ok(transactionService.transfer(authentication.getName(), request));
    }

    @GetMapping("/history/{iban}")
    public ResponseEntity<List<TransactionResponse>> history(@PathVariable String iban) {
        return ResponseEntity.ok(transactionService.getAccountHistory(iban));
    }
}
