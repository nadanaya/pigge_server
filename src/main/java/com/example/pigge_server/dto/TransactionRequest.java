package com.example.pigge_server.dto;


import java.time.LocalDate;

public class TransactionRequest {

    private String userEmail;
    private String type;
    private int amount;
    private String category;
    private String memo;
    private LocalDate date;

    // getter / setter
}

