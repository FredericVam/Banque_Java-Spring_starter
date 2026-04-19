package com.example.bankapi.repository;

import com.example.bankapi.entity.BankTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BankTransactionRepository extends JpaRepository<BankTransaction, Long> {
    List<BankTransaction> findBySourceAccountIbanOrDestinationAccountIbanOrderByCreatedAtDesc(String sourceIban, String destinationIban);
}
