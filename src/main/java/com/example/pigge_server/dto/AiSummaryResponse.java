package com.example.pigge_server.dto;

public class AiSummaryResponse {

    private String month;     // 2025-06
    private int income;
    private int expense;
    private int balance;
    private String aiComment;

    public AiSummaryResponse() {}

    public AiSummaryResponse(
            String month,
            int income,
            int expense,
            int balance,
            String aiComment
    ) {
        this.month = month;
        this.income = income;
        this.expense = expense;
        this.balance = balance;
        this.aiComment = aiComment;
    }

    public String getMonth() {
        return month;
    }

    public int getIncome() {
        return income;
    }

    public int getExpense() {
        return expense;
    }

    public int getBalance() {
        return balance;
    }

    public String getAiComment() {
        return aiComment;
    }
}

