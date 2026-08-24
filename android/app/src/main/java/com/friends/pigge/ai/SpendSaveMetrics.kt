package com.friends.pigge.ai

// 지출/저축 분석에 사용될 핵심 지표들을 정의하는 데이터 클래스
data class SpendSaveMetrics(
    val totalIncome: Long,      // 총 수입
    val totalExpense: Long,     // 총 지출
    val totalSaving: Long,      // 총 저축 (수입 - 지출)
    val expenseRatio: Int,      // 수입 대비 지출 비율 (%)
    val savingRatio: Int,       // 수입 대비 저축 비율 (%)
    val avgExpense: Long,       // 평균 지출액
    val expenseCount: Int       // 총 지출 횟수
)

