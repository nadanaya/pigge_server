package com.friends.pigge.network

// (Response) 조회 시 서버로부터 받을 단일 거래 내역 모델
// 서버(TransactionController)가 실제로 내려주는 필드와 이름을 맞춘다: id, title, amount, date, type, userEmail
data class Transaction(
    val id: Int,
    val userEmail: String,
    val type: String,
    val amount: Int,
    val title: String,
    val date: String
)
