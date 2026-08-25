package com.example.pigge_server.controller;

import com.example.pigge_server.domain.Transaction;
import com.example.pigge_server.dto.AiSummaryResponse;
import com.example.pigge_server.dto.BalanceResponse;
import com.example.pigge_server.dto.TransactionRequest;
import com.example.pigge_server.service.AiSummaryService;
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
    private final AiSummaryService aiSummaryService;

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
        // saveAndGenerateSummary saves the transaction internally, so we don't save it twice here.
        AiSummaryResponse response =
                transactionService.saveAndGenerateSummary(request);

        return ResponseEntity.ok(response);
    }

    /**
     * 거래 삭제
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        transactionService.deleteById(id);
        return ResponseEntity.ok().build();
    }

    /**
     * 총 잔액 조회
     */
    @GetMapping("/balance/{userEmail}")
    public ResponseEntity<BalanceResponse> getBalance(
            @PathVariable String userEmail
    ) {
        return ResponseEntity.ok(
                new BalanceResponse(transactionService.getTotalBalance(userEmail))
        );
    }

    /**
     * 월별 요약 (빠른 응답용 - AI 호출 없이 통계 + 짧은 코멘트만 반환)
     */
    @GetMapping("/month/summary")
    public ResponseEntity<AiSummaryResponse> getMonthlySummary(
            @RequestParam String userEmail,
            @RequestParam int year,
            @RequestParam int month
    ) {
        return ResponseEntity.ok(
                aiSummaryService.getMonthlySummary(userEmail, year, month)
        );
    }
}
