package com.example.pigge_server.controller;

import com.example.pigge_server.domain.Transaction;
import com.example.pigge_server.dto.TransactionRequest;
import com.example.pigge_server.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    /**
     * 거래 저장
     */
    @PostMapping
    public ResponseEntity<Void> save(
            @RequestBody TransactionRequest request
    ) {
        transactionService.save(request); // ✅ 핵심 수정
        return ResponseEntity.ok().build();
    }

    /**
     * 전체 거래 조회
     */
    @GetMapping("/{userEmail}")
    public ResponseEntity<List<Transaction>> getAll(
            @PathVariable String userEmail
    ) {
        return ResponseEntity.ok(
                transactionService.getAllByUserEmail(userEmail)
        );
    }

    /**
     * 월별 거래 조회
     */
    @GetMapping("/month")
    public ResponseEntity<List<Transaction>> getMonthly(
            @RequestParam String userEmail,
            @RequestParam int year,
            @RequestParam int month
    ) {
        return ResponseEntity.ok(
                transactionService.getMonthlyTransactions(userEmail, year, month)
        );
    }
    @PostMapping("/with-ai")
    public ResponseEntity<AiSummaryResponse> saveWithAi(
            @RequestBody TransactionRequest request
    ) {
        // 1️⃣ 저장
        transactionService.save(request);

        // 2️⃣ 월별 통계 + AI 요약 생성
        AiSummaryResponse response =
                transactionService.saveAndGenerateSummary(request);

        return ResponseEntity.ok(response);
    }

    /**
     * 총 잔액 조회
     */
    @GetMapping("/balance/{userEmail}")
    public ResponseEntity<Long> getBalance(
            @PathVariable String userEmail
    ) {
        return ResponseEntity.ok(
                transactionService.getTotalBalance(userEmail)
        );
    }
}
