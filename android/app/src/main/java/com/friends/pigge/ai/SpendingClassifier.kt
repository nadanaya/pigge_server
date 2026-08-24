package com.friends.pigge.ai

// 사용자의 소비 성향을 정의하는 Enum 클래스
enum class SpendingType {
    STABLE,// 안정형
    IMPULSIVE,  // 충동소비형
    FIXED,      // 고정지출형
    RISK        // 위험
}

// 소비 특징(Features)을 기반으로 소비 성향(Type)을 분류하는 분류기
object SpendingClassifier {

    fun classify(features: SpendingFeatures): SpendingType {
        return when {
            // 수입 대비 지출이 80% 이상이면 '위험'
            features.expenseRate >= 80 -> SpendingType.RISK
            // 지출 횟수가 20번 이상이고 평균 지출액이 2만원 미만이면 '충동소비'
            features.expenseCount >= 20 && features.avgExpense < 20000 -> SpendingType.IMPULSIVE
            // 평균 지출액이 15만원 이상이면 '고정지출' (월세, 학원비 등)
            features.avgExpense >= 150000 -> SpendingType.FIXED
            // 그 외 모든 경우는 '안정'
            else -> SpendingType.STABLE
        }
    }
}
