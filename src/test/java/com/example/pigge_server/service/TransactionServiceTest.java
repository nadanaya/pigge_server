package com.example.pigge_server.service;

import com.example.pigge_server.ai.AiClient;
import com.example.pigge_server.domain.Transaction;
import com.example.pigge_server.dto.AiSummaryResponse;
import com.example.pigge_server.dto.TransactionRequest;
import com.example.pigge_server.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.when;

@SpringBootTest
class TransactionServiceTest {

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private TransactionRepository transactionRepository;

    @MockitoBean
    private AiClient aiClient;

    @Test
    void savesTransactionAndCalculatesBalanceByUser() {
        transactionRepository.deleteAll();

        transactionService.save(request("salary", 3000, "INCOME", "nayoung@example.com"));
        transactionService.save(request("rent", 900, "EXPENSE", "nayoung@example.com"));
        transactionService.save(request("other salary", 5000, "INCOME", "other@example.com"));

        List<Transaction> transactions =
                transactionService.getAllByUserEmail("nayoung@example.com");

        assertThat(transactions)
                .extracting(Transaction::getTitle)
                .containsExactlyInAnyOrder("salary", "rent");
        assertThat(transactionService.getTotalBalance("nayoung@example.com"))
                .isEqualTo(2100);
    }

    @Test
    void returnsTransactionsForSelectedMonthOnly() {
        transactionRepository.deleteAll();

        transactionService.save(request("july income", 1200, LocalDate.of(2026, 7, 1), "INCOME"));
        transactionService.save(request("august income", 1500, LocalDate.of(2026, 8, 1), "INCOME"));
        transactionService.save(request("august food", 200, LocalDate.of(2026, 8, 12), "EXPENSE"));

        List<Transaction> monthly =
                transactionService.getMonthlyTransactions("nayoung@example.com", 2026, 8);

        assertThat(monthly)
                .extracting(Transaction::getTitle)
                .containsExactlyInAnyOrder("august income", "august food");
    }

    @Test
    void savesTransactionAndGeneratesMonthlyAiSummary() {
        transactionRepository.deleteAll();
        when(aiClient.ask(contains("2026년 8월 소비 분석")))
                .thenReturn("지출이 안정적입니다.");

        transactionService.save(request("salary", 3000, LocalDate.of(2026, 8, 1), "INCOME"));

        AiSummaryResponse response = transactionService.saveAndGenerateSummary(
                request("rent", 900, LocalDate.of(2026, 8, 3), "EXPENSE")
        );

        assertThat(response.getMonth()).isEqualTo("2026-8");
        assertThat(response.getIncome()).isEqualTo(3000);
        assertThat(response.getExpense()).isEqualTo(900);
        assertThat(response.getBalance()).isEqualTo(2100);
        assertThat(response.getAiComment()).isEqualTo("지출이 안정적입니다.");
    }

    private TransactionRequest request(String title, int amount, String type, String userEmail) {
        return new TransactionRequest(
                title,
                amount,
                LocalDate.of(2026, 8, 1),
                type,
                userEmail
        );
    }

    private TransactionRequest request(String title, int amount, LocalDate date, String type) {
        return new TransactionRequest(
                title,
                amount,
                date,
                type,
                "nayoung@example.com"
        );
    }
}
