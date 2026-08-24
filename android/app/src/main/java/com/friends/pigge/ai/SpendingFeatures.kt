package com.friends.pigge.ai

// AI가 분석할 핵심 특징(Feature)들을 정의하는 데이터 클래스
data class SpendingFeatures(
    val totalIncome: Long,      // 총수입
    val totalExpense: Long,     // 총지출
    val expenseRate: Int,       // 수입 대비 지출 비율 (%)
    val avgExpense: Long,       // 평균 지출액
    val expenseCount: Int       // 총 지출 횟수
)
