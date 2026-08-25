package com.example.pigge_server.repository;

import com.example.pigge_server.domain.Transaction;
import com.example.pigge_server.dto.MonthlyStat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TransactionRepository
        extends JpaRepository<Transaction, Long> {

    // 유저 전체 거래
    List<Transaction> findByUserEmail(String userEmail);

    // ✅ 월별 거래 목록
    @Query("""
        SELECT t FROM Transaction t
        WHERE t.userEmail = :email
          AND YEAR(t.date) = :year
          AND MONTH(t.date) = :month
    """)
    List<Transaction> findMonthly(
            @Param("email") String email,
            @Param("year") int year,
            @Param("month") int month
    );

    // ✅ 월별 통계
    @Query("""
        SELECT new com.example.pigge_server.dto.MonthlyStat(
            SUM(CASE WHEN t.type = 'INCOME' THEN t.amount ELSE 0 END),
            SUM(CASE WHEN t.type = 'EXPENSE' THEN t.amount ELSE 0 END)
        )
        FROM Transaction t
        WHERE t.userEmail = :email
          AND YEAR(t.date) = :year
          AND MONTH(t.date) = :month
    """)
    MonthlyStat findMonthlyStat(
            @Param("email") String email,
            @Param("year") int year,
            @Param("month") int month
    );

    // ✅ 총 잔액 (수입 - 지출)
    @Query("""
        SELECT COALESCE(SUM(CASE WHEN t.type = 'INCOME' THEN t.amount ELSE -t.amount END), 0)
        FROM Transaction t
        WHERE t.userEmail = :email
    """)
    Long findTotalBalance(@Param("email") String email);
}
