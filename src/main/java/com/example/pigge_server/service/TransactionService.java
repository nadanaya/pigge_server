package com.example.pigge_server.service;

import com.example.pigge_server.domain.Transaction;
import com.example.pigge_server.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;

    public void save(Transaction transaction) {
        transactionRepository.save(transaction);
    }

    public long getTotalBalance(String userEmail) {
        return transactionRepository.findByUserEmail(userEmail)
                .stream()
                .mapToLong(t ->
                        t.getType().equals("INCOME")
                                ? t.getAmount()
                                : -t.getAmount()
                )
                .sum();
    }

    public List<Transaction> getAllByUserEmail(String userEmail) {
        return transactionRepository.findByUserEmailOrderByDateDesc(userEmail);
    }

    public List<Transaction> getMonthlyTransactions(
            String userEmail, int year, int month
    ) {
        return transactionRepository.findMonthly(userEmail, year, month);
    }
}
