package com.friends.pigge.network

// (Response) 저장 후 서버로부터 받을 응답 모델
data class TransactionResponse(
    val message: String,
    val id: Int?
)
