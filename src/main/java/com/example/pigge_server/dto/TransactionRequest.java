package com.example.pigge_server.dto;

import java.time.LocalDate;

public class TransactionRequest {

    private String title;
    private int amount;
    private LocalDate date;
    private String type;
    private String userEmail;

    public String getTitle() { return title; }
    public int getAmount() { return amount; }
    public LocalDate getDate() { return date; }
    public String getType() { return type; }
    public String getUserEmail() { return userEmail; }
}
