package com.example.pigge_server.dto;

import java.time.LocalDate;

public class TransactionRequest {

    private String title;
    private int amount;
    private LocalDate date;
    private String type;
    private String userEmail;

    public TransactionRequest() {}

    public TransactionRequest(String title, int amount, LocalDate date, String type, String userEmail) {
        this.title = title;
        this.amount = amount;
        this.date = date;
        this.type = type;
        this.userEmail = userEmail;
    }

    public String getTitle() { return title; }
    public int getAmount() { return amount; }
    public LocalDate getDate() { return date; }
    public String getType() { return type; }
    public String getUserEmail() { return userEmail; }
}
