package com.example.bankapi.service;

import com.example.bankapi.dto.AccountResponse;
import com.example.bankapi.dto.CreateAccountRequest;
import com.example.bankapi.entity.BankAccount;
import com.example.bankapi.entity.User;
import com.example.bankapi.exception.ResourceNotFoundException;
import com.example.bankapi.repository.BankAccountRepository;
import com.example.bankapi.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountService {

    private final BankAccountRepository accountRepository;
    private final UserRepository userRepository;

    public AccountResponse createAccount(String userEmail, CreateAccountRequest request) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable"));

        BankAccount account = BankAccount.builder()
                .iban(generateFakeIban())
                .balance(request.getInitialBalance())
                .owner(user)
                .build();

        BankAccount saved = accountRepository.save(account);
        log.info("Compte créé pour {} avec IBAN {}", userEmail, saved.getIban());
        return toResponse(saved);
    }

    public List<AccountResponse> getMyAccounts(String userEmail) {
        return accountRepository.findByOwnerEmail(userEmail)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public AccountResponse getByIban(String iban) {
        BankAccount account = accountRepository.findByIban(iban)
                .orElseThrow(() -> new ResourceNotFoundException("Compte introuvable"));
        return toResponse(account);
    }

    private String generateFakeIban() {
        return "FR76" + UUID.randomUUID().toString().replace("-", "").substring(0, 20).toUpperCase();
    }

    private AccountResponse toResponse(BankAccount account) {
        return AccountResponse.builder()
                .id(account.getId())
                .iban(account.getIban())
                .balance(account.getBalance())
                .ownerEmail(account.getOwner().getEmail())
                .build();
    }
}
