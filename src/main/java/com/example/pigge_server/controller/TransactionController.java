package com.example.pigge_server.controller;


import com.example.pigge_server.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/transactions")
@CrossOrigin(origins = "*") // 안드로이드 통신용
public class TransactionController {

    private final TransactionService transactionService;

    /**
     * ✅ 거래 저장 (입금 / 출금)
     * POST /api/transactions
     */
    @PostMapping
    public ResponseEntity<?> saveTransaction(
            @RequestBody Transaction transaction
    ) {
        transactionService.save(transaction);
        return ResponseEntity.ok().body(
                java.util.Map.of("message", "저장 완료")
        );
    }

    /**
     * ✅ 사용자 전체 잔액 조회
     * GET /api/transactions/balance/{userEmail}
     */
    @GetMapping("/balance/{userEmail}")
    public ResponseEntity<?> getTotalBalance(
            @PathVariable String userEmail
    ) {
        long balance = transactionService.getTotalBalance(userEmail);
        return ResponseEntity.ok().body(
                java.util.Map.of("balance", balance)
        );
    }

    /**
     * ✅ 사용자 전체 거래 내역 조회
     * GET /api/transactions/{userEmail}
     */
    @GetMapping("/{userEmail}")
    public ResponseEntity<List<Transaction>> getAllTransactions(
            @PathVariable String userEmail
    ) {
        return ResponseEntity.ok(
                transactionService.getAllByUserEmail(userEmail)
        );
    }

    /**
     * 🔥🔥🔥 월별 거래 내역 조회 (지금 문제의 핵심)
     * GET /api/transactions/month?userEmail=xxx&year=2025&month=12
     */
    @GetMapping("/month")
    public ResponseEntity<List<Transaction>> getMonthlyTransactions(
            @RequestParam String userEmail,
            @RequestParam int year,
            @RequestParam int month
    ) {
        return ResponseEntity.ok(
                transactionService.getMonthlyTransactions(userEmail, year, month)
        );
    }
}
