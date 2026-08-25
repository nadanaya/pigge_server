package com.example.pigge_server.service;

import com.example.pigge_server.dto.AiSummaryResponse;
import com.example.pigge_server.dto.MonthlyStat;
import com.example.pigge_server.repository.TransactionRepository;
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

        long income = stat.getIncome() != null ? stat.getIncome() : 0L;
        long expense = stat.getExpense() != null ? stat.getExpense() : 0L;
        long balance = income - expense;

        String comment = generateAiComment(income, expense, balance);

        return new AiSummaryResponse(
                year + "-" + month,
                Math.toIntExact(income),
                Math.toIntExact(expense),
                Math.toIntExact(balance),
                comment
        );
    }

    private String generateAiComment(long income, long expense, long balance) {
        return "이번 달에는 수입 " + income +
                "원, 지출 " + expense +
                "원으로 잔액은 " + balance + "원입니다.";
    }
}
