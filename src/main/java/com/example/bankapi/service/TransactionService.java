package com.example.bankapi.service;

import com.example.bankapi.dto.TransactionResponse;
import com.example.bankapi.dto.TransferRequest;
import com.example.bankapi.entity.BankAccount;
import com.example.bankapi.entity.BankTransaction;
import com.example.bankapi.entity.TransactionType;
import com.example.bankapi.exception.BusinessException;
import com.example.bankapi.exception.ResourceNotFoundException;
import com.example.bankapi.repository.BankAccountRepository;
import com.example.bankapi.repository.BankTransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionService {

    private final BankAccountRepository accountRepository;
    private final BankTransactionRepository transactionRepository;

    @Transactional
    public TransactionResponse transfer(String connectedUserEmail, TransferRequest request) {
        if (request.getSourceIban().equals(request.getDestinationIban())) {
            throw new BusinessException("Le compte source et le compte destination doivent être différents");
        }

        BankAccount source = accountRepository.findByIban(request.getSourceIban())
                .orElseThrow(() -> new ResourceNotFoundException("Compte source introuvable"));

        BankAccount destination = accountRepository.findByIban(request.getDestinationIban())
                .orElseThrow(() -> new ResourceNotFoundException("Compte destination introuvable"));

        if (!source.getOwner().getEmail().equals(connectedUserEmail)) {
            throw new BusinessException("Vous ne pouvez transférer que depuis vos propres comptes");
        }

        if (source.getBalance().compareTo(request.getAmount()) < 0) {
            throw new BusinessException("Solde insuffisant");
        }

        source.setBalance(source.getBalance().subtract(request.getAmount()));
        destination.setBalance(destination.getBalance().add(request.getAmount()));

        BankTransaction transaction = BankTransaction.builder()
                .amount(request.getAmount())
                .type(TransactionType.TRANSFER)
                .createdAt(LocalDateTime.now())
                .sourceAccount(source)
                .destinationAccount(destination)
                .description(request.getDescription())
                .build();

        accountRepository.save(source);
        accountRepository.save(destination);
        BankTransaction saved = transactionRepository.save(transaction);

        if (request.getAmount().compareTo(new BigDecimal("10000.00")) >= 0) {
            log.warn("ALERTE MONTANT ÉLEVÉ - Utilisateur={} source={} destination={} montant={}",
                    connectedUserEmail, source.getIban(), destination.getIban(), request.getAmount());
        } else {
            log.info("Virement effectué - Utilisateur={} source={} destination={} montant={}",
                    connectedUserEmail, source.getIban(), destination.getIban(), request.getAmount());
        }

        return toResponse(saved);
    }

    public List<TransactionResponse> getAccountHistory(String iban) {
        return transactionRepository.findBySourceAccountIbanOrDestinationAccountIbanOrderByCreatedAtDesc(iban, iban)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private TransactionResponse toResponse(BankTransaction tx) {
        return TransactionResponse.builder()
                .id(tx.getId())
                .amount(tx.getAmount())
                .type(tx.getType().name())
                .createdAt(tx.getCreatedAt())
                .sourceIban(tx.getSourceAccount().getIban())
                .destinationIban(tx.getDestinationAccount().getIban())
                .description(tx.getDescription())
                .build();
    }
}
