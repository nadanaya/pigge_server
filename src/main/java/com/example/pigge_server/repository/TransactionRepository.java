package com.example.pigge_server.repository;

import com.friends.pigge.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByUserEmail(String userEmail);

    List<Transaction> findByUserEmailOrderByDateDesc(String userEmail);

    @Query("""
        SELECT t FROM Transaction t
        WHERE t.userEmail = :userEmail
        AND YEAR(t.date) = :year
        AND MONTH(t.date) = :month
        ORDER BY t.date DESC
    """)
    List<Transaction> findMonthly(
            @Param("userEmail") String userEmail,
            @Param("year") int year,
            @Param("month") int month
    );
}
