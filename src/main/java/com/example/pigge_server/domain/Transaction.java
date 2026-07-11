package com.example.pigge_server.domain;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private int amount;
    private LocalDate date;
    private String type;       // INCOME / EXPENSE
    private String userEmail;  // ✅ 반드시 필요

    protected Transaction() {} // JPA 기본 생성자

    // ✅ 생성자 (4개 인수)
    public Transaction(String title, int amount, LocalDate date, String type, String userEmail) {
        this.title = title;
        this.amount = amount;
        this.date = date;
        this.type = type;
        this.userEmail = userEmail;
    }

    // ✅ getter 전부 필요
    public Long getId() { return id; }
    public String getTitle() { return title; }
    public int getAmount() { return amount; }
    public LocalDate getDate() { return date; }
    public String getType() { return type; }
    public String getUserEmail() { return userEmail; }
}
