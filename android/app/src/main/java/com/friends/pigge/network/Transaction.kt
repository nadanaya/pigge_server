package com.friends.pigge.network

// (Response) 조회 시 서버로부터 받을 단일 거래 내역 모델
data class Transaction(
    val id: Int,
    val userEmail: String,
    val type: String,
    val amount: Int,
    val category: String,
    val memo: String?,
    val date: String
)
