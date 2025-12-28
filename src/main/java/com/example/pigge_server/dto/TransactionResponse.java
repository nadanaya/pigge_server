package com.example.pigge_server.dto;


public class TransactionResponse {

    private String message;

    public TransactionResponse(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
