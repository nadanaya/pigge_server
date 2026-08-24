package com.friends.pigge.ui.chat

import android.content.Context
import android.database.sqlite.SQLiteDatabase

// 이 클래스는 아직 실제 분석 기능이 구현되지 않은 뼈대입니다.
// 추후 "잔액", "지출" 같은 특정 키워드를 감지하여 간단한 답변을 생성하는 로직을 추가할 수 있습니다.
class TransactionAnalyzer(private val context: Context, private val db: SQLiteDatabase) {

    fun analyzeQuery(userEmail: String, message: String): String? {
        // "잔액" 이라는 단어가 포함되면 미리 준비된 답변을 반환 (예시)
        if (message.contains("잔액")) {
            // 실제 잔액을 DB에서 조회하여 답변하는 로직을 여기에 추가할 수 있습니다.
            return "잔액 조회는 현재 지원되지 않지만, 곧 추가될 예정이에요! 다른 질문이 있으신가요?"
        }

        // 그 외의 경우는 로컬에서 처리할 수 없으므로 null을 반환하여 AI에게 넘기도록 합니다.
        return null
    }
}
