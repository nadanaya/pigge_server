package com.example.pigge_server.service;

import com.example.pigge_server.domain.Transaction;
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

    public AiSummaryResponse saveAndGenerateSummary(
            TransactionRequest request
    ) {
        // 1️⃣ 먼저 저장
        save(request);

        int year = request.getDate().getYear();
        int month = request.getDate().getMonthValue();
        String email = request.getUserEmail();

        // 2️⃣ 월별 통계 조회
        MonthlyStat stat =
                repository.findMonthlyStat(email, year, month);

        long income = stat.getIncome();
        long expense = stat.getExpense();
        long balance = income - expense;

        // 3️⃣ AI 호출
        String prompt =
                year + "년 " + month + "월 소비 분석:\n" +
                        "수입: " + income + "\n" +
                        "지출: " + expense + "\n" +
                        "잔액: " + balance + "\n" +
                        "한 줄 조언을 제공해줘.";

        String aiComment = aiClient.ask(prompt);

        // 4️⃣ 응답 반환
        return new AiSummaryResponse(
                year + "-" + month,
                income,
                expense,
                balance,
                aiComment
        );
    }
}