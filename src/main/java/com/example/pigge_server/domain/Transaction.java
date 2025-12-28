package com.example.pigge_server.domain;


import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "transactions")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 사용자 구분 (로그인 이메일)
    @Column(nullable = false)
    private String userEmail;

    // INCOME / EXPENSE
    @Column(nullable = false)
    private String type;

    // 금액 (항상 양수)
    @Column(nullable = false)
    private int amount;

    @Column(nullable = false)
    private String category;

    @Column(length = 255)
    private String memo;

    // 날짜 (YYYY-MM-DD)
    @Column(nullable = false)
    private LocalDate date;

    // 생성 시간 (정렬/로그용)
    @Column(nullable = false, updatable = false)
    private LocalDate createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDate.now();
    }

    // ===== getter/setter =====
}
