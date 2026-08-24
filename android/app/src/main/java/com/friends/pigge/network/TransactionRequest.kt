package com.friends.pigge.network

// (Request) 거래 내역 저장을 위해 서버에 보낼 데이터 모델
data class TransactionRequest(
    val userEmail: String,
    val type: String,
    val amount: Int,
    val title: String,
    val date: String
)
