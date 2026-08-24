package com.friends.pigge.ai

import com.friends.pigge.data.TransactionLog
import kotlin.math.abs
import kotlin.random.Random

class SpendingAiEngine {

    private val commentGenerator = AiCommentGenerator()

    private enum class Intent {
        FINANCE_TIP, ANALYSIS_REQUEST, GREETING, UNKNOWN,
        SAVING_STATUS, SPENDING_STATUS, INCOME_STATUS, OUTCOME_STATUS
    }

    private var lastIntent: Intent? = null

    /* =========================
       Public API
       ========================= */

    fun analyze(logs: List<TransactionLog>): AiMessage {
        val metrics = calculateMetrics(logs)
        return commentGenerator.generateAiFeedback(metrics)
    }

    fun answerUserQuestion(question: String, logs: List<TransactionLog>, balance: Long): String {
        val intent = detectIntent(question)
        val metrics = calculateMetrics(logs)
        val baseResponse = when (intent) {
            Intent.FINANCE_TIP -> getFinanceTip(balance, metrics)
            Intent.ANALYSIS_REQUEST -> getAnalysisSummary(metrics)
            Intent.GREETING -> getGreeting()
            Intent.SAVING_STATUS -> getSavingStatus(metrics)
            Intent.SPENDING_STATUS -> getSpendingStatus(metrics)
            Intent.INCOME_STATUS -> getIncomeStatus(metrics)
            Intent.OUTCOME_STATUS -> getOutcomeStatus(metrics)
            Intent.UNKNOWN -> {
                if (lastIntent == Intent.ANALYSIS_REQUEST) {
                    "조금 더 구체적으로 어떤 부분이 궁금하신가요? 예를 들어, '가장 많이 쓴 카테고리가 뭐야?' 처럼 물어볼 수 있어요."
                } else {
                    getFallbackResponse()
                }
            }
        }
        lastIntent = intent
        return applyAiStyle(baseResponse)
    }

    /* =========================
       Private 모듈
       ========================= */

    private fun detectIntent(question: String): Intent {
        val q = question.lowercase().trim()

        if (q.endsWith("해줘") || q.endsWith("알려줘")) {
            if (q.contains("분석") || q.contains("평가")) return Intent.ANALYSIS_REQUEST
            if (q.contains("팁") || q.contains("방법")) return Intent.FINANCE_TIP
        }
        if (q.length <= 6 && listOf("안녕", "하이", "헬로", "피기야").any { q.contains(it) }) {
            return Intent.GREETING
        }
        return keywordScoreIntent(q)
    }

    private fun keywordScoreIntent(q: String): Intent {
        val scores = mutableMapOf(
            Intent.FINANCE_TIP to 0, Intent.ANALYSIS_REQUEST to 0, Intent.SAVING_STATUS to 0,
            Intent.SPENDING_STATUS to 0, Intent.INCOME_STATUS to 0, Intent.OUTCOME_STATUS to 0
        )
        val financeKeywords = listOf("팁", "방법", "어떻게")
        val analysisKeywords = listOf("분석", "평가", "리포트", "어때")
        val savingKeywords = listOf("저축", "적금", "모은 돈")
        val spendingKeywords = listOf("소비", "지출", "쓴 돈")
        val incomeKeywords = listOf("입금", "수입")
        val outcomeKeywords = listOf("출금")

        financeKeywords.forEach { if (q.contains(it)) scores[Intent.FINANCE_TIP] = scores.getValue(Intent.FINANCE_TIP) + 1 }
        analysisKeywords.forEach { if (q.contains(it)) scores[Intent.ANALYSIS_REQUEST] = scores.getValue(Intent.ANALYSIS_REQUEST) + 1 }
        savingKeywords.forEach { if (q.contains(it)) scores[Intent.SAVING_STATUS] = scores.getValue(Intent.SAVING_STATUS) + 1 }
        spendingKeywords.forEach { if (q.contains(it)) scores[Intent.SPENDING_STATUS] = scores.getValue(Intent.SPENDING_STATUS) + 1 }
        incomeKeywords.forEach { if (q.contains(it)) scores[Intent.INCOME_STATUS] = scores.getValue(Intent.INCOME_STATUS) + 1 }
        outcomeKeywords.forEach { if (q.contains(it)) scores[Intent.OUTCOME_STATUS] = scores.getValue(Intent.OUTCOME_STATUS) + 1 }

        if (q.contains("저축") || q.contains("적금")) {
            if (q.contains("방법") || q.contains("어떻게")) scores[Intent.FINANCE_TIP] = scores.getValue(Intent.FINANCE_TIP) + 2
        }
        if (q.contains("소비") || q.contains("지출")) {
            if (q.contains("분석") || q.contains("어때")) scores[Intent.ANALYSIS_REQUEST] = scores.getValue(Intent.ANALYSIS_REQUEST) + 2
        }
        return scores.maxByOrNull { it.value }?.takeIf { it.value > 0 }?.key ?: Intent.UNKNOWN
    }

    private fun getFinanceTip(balance: Long, metrics: SpendSaveMetrics): String {
        if (balance < 100000) return listOf(
            "잔액이 얼마 남지 않았어요. 지금부터는 꼭 필요한 지출만 하는 게 좋겠어요.",
            "잔액이 부족해 보여요. 이번 달 남은 기간 동안은 불필요한 소비를 최대한 줄여보는 걸 추천해요."
        ).random()
        return listOf(
            "고정 지출(통신비, 구독료 등)부터 점검하는 것이 가장 효과적이에요.",
            "일주일 단위로 예산을 나누어 관리하면 과소비를 줄이는 데 도움이 됩니다.",
            "신용카드 대신 체크카드를 사용하는 습관을 들여보는 건 어떨까요?"
        ).random()
    }

    private fun getAnalysisSummary(metrics: SpendSaveMetrics): String {
        val level = if (metrics.expenseRatio > 70) "지출 비중이 조금 높은 편" else "비교적 안정적인 소비 패턴"
        return "현재 소비 데이터를 종합해 분석해봤어요.\n수입 대비 지출 비율은 ${metrics.expenseRatio}%로,\n전반적으로 $level 으로 보여요."
    }

    private fun getGreeting(): String = listOf(
        "안녕하세요! 무엇을 도와드릴까요?",
        "반가워요! 현명한 소비를 돕는 피기입니다."
    ).random()

    private fun getFallbackResponse(): String = listOf(
        "아직 정확히 이해하지 못했어요. '소비 분석해줘' 또는 '절약하는 법 알려줘'처럼 질문해주실래요?",
        "조금 더 자세히 설명해주시면 도움을 드릴 수 있을 것 같아요.",
        "소비 습관에 대한 피드백이나 절약 팁을 물어보셔도 좋아요."
    ).random()

    private fun getSavingStatus(metrics: SpendSaveMetrics): String {
        return if (metrics.totalSaving > 0) "이번 달에는 총 ${metrics.totalSaving}원을 저축하셨네요. 정말 인상적이에요!"
        else if (metrics.totalIncome > metrics.totalExpense) "이번 달 남은 금액은 ${metrics.totalIncome - metrics.totalExpense}원이에요. 이 금액을 저축으로 전환해보는 건 어떨까요?"
        else "이번 달은 아쉽게도 저축액이 없지만, 다음 달을 기약해봐요!"
    }

    private fun getSpendingStatus(metrics: SpendSaveMetrics): String =
        "이번 달에는 총 ${metrics.expenseCount}번, ${metrics.totalExpense}원을 지출하셨어요."

    private fun getIncomeStatus(metrics: SpendSaveMetrics): String =
        "이번 달 순수 수입은 총 ${metrics.totalIncome}원입니다."

    private fun getOutcomeStatus(metrics: SpendSaveMetrics): String =
        "이번 달 순수 소비(지출)는 총 ${metrics.totalExpense}원입니다."

    private fun applyAiStyle(baseText: String): String {
        val empathy = listOf(
            "괜찮아요.",
            "많은 분들이 비슷하게 느끼세요.",
            "충분히 잘하고 계세요.",
            "좋은 질문이에요."
        )
        val endings = listOf(
            " 제가 도와드릴게요.",
            " 같이 하나씩 해결해봐요.",
            " 지금부터 충분히 좋아질 수 있어요!",
            " 또 궁금한 점이 있으면 언제든지 물어보세요."
        )
        return buildString {
            if (Random.nextInt(100) < 40) { append(empathy.random()).append(" ") }
            append(baseText)
            if (Random.nextInt(100) < 60) { append(endings.random()) }
        }
    }

    /**
     * 소비 0% 문제 완전히 해결된 최종 버전
     */
    private fun calculateMetrics(logs: List<TransactionLog>): SpendSaveMetrics {
        // 안전하게 type 체크, 소문자 변환
        val expenseLogs = logs.filter { it.type.lowercase() == "출금" }
        val incomeLogs = logs.filter { it.type.lowercase() == "입금" }

        // 절대값 합계
        val totalExpense = expenseLogs.sumOf { abs(it.amount) }
        val totalIncome = incomeLogs.sumOf { it.amount }

        // 저축 필터링 (빈 문자열도 고려)
        val savingLogs = logs.filter { it.memo?.lowercase()?.contains("저축")==true || it.memo?.lowercase()?.contains("적금")==true }
        val totalSaving = savingLogs.sumOf { abs(it.amount) }

        val expenseCount = expenseLogs.size
        val avgExpense = if (expenseCount > 0) totalExpense / expenseCount else 0L

        val expenseRatio = if (totalIncome > 0) ((totalExpense * 100.0) / totalIncome).toInt() else 0
        val savingRatio = if (totalIncome > 0) ((totalSaving * 100.0) / totalIncome).toInt() else 0

        return SpendSaveMetrics(
            totalIncome = totalIncome,
            totalExpense = totalExpense,
            totalSaving = totalSaving,
            expenseRatio = expenseRatio,
            savingRatio = savingRatio,
            avgExpense = avgExpense,
            expenseCount = expenseCount
        )
    }


    /* =========================
       학습 관련 외부 연동 함수
       ========================= */
    fun applyUserFeedback(messageId: String, isPositive: Boolean) { commentGenerator.updateLearning(messageId, isPositive) }
    fun saveWeights(saver: (String, Double) -> Unit) { commentGenerator.saveWeights(saver) }
    fun loadWeights(loader: (String) -> Double?) { commentGenerator.loadWeights(loader) }
}
