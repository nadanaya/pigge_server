package com.example.pigge_server.service;

import com.example.pigge_server.domain.Transaction;
import com.example.pigge_server.ai.AiClient;
import com.example.pigge_server.dto.AiSummaryResponse;
import com.example.pigge_server.dto.MonthlyStat;
import com.example.pigge_server.dto.TransactionRequest;
import com.example.pigge_server.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TransactionService {

    private final TransactionRepository repository;
    private final AiClient aiClient;

    public TransactionService(
            TransactionRepository repository,
            AiClient aiClient
    ) {
        this.repository = repository;
        this.aiClient = aiClient;
    }

    public Transaction save(TransactionRequest request) {
        Transaction transaction = new Transaction(
                request.getTitle(),
                request.getAmount(),
                request.getDate(),
                request.getType(),
                request.getUserEmail()
        );
        return repository.save(transaction);
    }

    public List<Transaction> getAllByUserEmail(String userEmail) {
        return repository.findByUserEmail(userEmail);
    }

    public List<Transaction> getMonthlyTransactions(String userEmail, int year, int month) {
        return repository.findMonthly(userEmail, year, month);
    }

    public long getTotalBalance(String userEmail) {
        return repository.findByUserEmail(userEmail).stream()
                .mapToLong(transaction -> {
                    if ("EXPENSE".equals(transaction.getType())) {
                        return -transaction.getAmount();
                    }
                    return transaction.getAmount();
                })
                .sum();
    }

    public AiSummaryResponse saveAndGenerateSummary(
            TransactionRequest request
    ) {
        save(request);

        int year = request.getDate().getYear();
        int month = request.getDate().getMonthValue();
        String email = request.getUserEmail();

        MonthlyStat stat =
                repository.findMonthlyStat(email, year, month);

        long income = stat.getIncome() != null ? stat.getIncome() : 0;
        long expense = stat.getExpense() != null ? stat.getExpense() : 0;
        long balance = income - expense;

        String prompt =
                year + "년 " + month + "월 소비 분석:\n" +
                        "수입: " + income + "\n" +
                        "지출: " + expense + "\n" +
                        "잔액: " + balance + "\n" +
                        "한 줄 조언을 제공해줘.";

        String aiComment = aiClient.ask(prompt);

        return new AiSummaryResponse(
                year + "-" + month,
                Math.toIntExact(income),
                Math.toIntExact(expense),
                Math.toIntExact(balance),
                aiComment
        );
    }
}
