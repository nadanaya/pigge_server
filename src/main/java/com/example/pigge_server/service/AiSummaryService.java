package com.example.pigge_server.service;

import com.example.pigge_server.client.OpenAiClient;
import com.example.pigge_server.dto.AiSummaryResponse;
import com.example.pigge_server.dto.MonthlyStat;
import com.example.pigge_server.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service

public class AiSummaryService {

    private final TransactionRepository transactionRepository;

    public AiSummaryService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public AiSummaryResponse getMonthlySummary(
            String email, int year, int month
    ) {
        MonthlyStat stat =
                transactionRepository.findMonthlyStat(email, year, month);

        int income = stat.getIncome() != null
                ? stat.getIncome().intValue()
                : 0;

        int expense = stat.getExpense() != null
                ? stat.getExpense().intValue()
                : 0;

        int balance = income - expense;

        String aiComment = generateAiComment(income, expense, balance);

        return new AiSummaryResponse(
                year + "-" + month,
                income,
                expense,
                balance,
                aiComment
        );
    }

    private String generateAiComment(int income, int expense, int balance) {
        return "이번 달에는 수입 " + income +
                "원, 지출 " + expense +
                "원으로 잔액은 " + balance + "원입니다.";
    }
}
