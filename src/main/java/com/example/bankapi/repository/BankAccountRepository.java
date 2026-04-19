package com.example.bankapi.repository;

import com.example.bankapi.entity.BankAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BankAccountRepository extends JpaRepository<BankAccount, Long> {
    Optional<BankAccount> findByIban(String iban);
    List<BankAccount> findByOwnerEmail(String email);
}
