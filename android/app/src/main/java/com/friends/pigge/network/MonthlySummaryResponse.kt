package com.friends.pigge.network

// 1. 서버의 통계 응답을 받을 데이터 클래스
data class MonthlySummaryResponse(
    val comment: String?,
    val year: Int,
    val month: Int,
    val income: Long,
    val expense: Long,
    val total: Long
)
