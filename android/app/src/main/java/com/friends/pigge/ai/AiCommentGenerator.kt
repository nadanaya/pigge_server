package com.friends.pigge.ai
import kotlin.math.max

// AI 멘트와 학습 가중치를 저장하는 데이터 클래스
data class AiMessage(
    val id: String, // 멘트 고유 식별자 (저장용)
    val text: String, // 멘트 내용
    var weight: Double = 1.0 // 학습 가중치
)

/**
 * 사용자 소비/저축 패턴을 분석하고,
 * 피드백을 통해 멘트 선택 가중치를 학습하는 AI 코멘트 생성기.
 */
class AiCommentGenerator {

    // 1️⃣ 시나리오별 멘트 풀
    private val highSpendingMessages = mutableListOf(
        AiMessage("high_spend_1", "이번 달은 저축보다 지출이 훨씬 많아요. 소비 습관을 점검해볼까요?"),
        AiMessage("high_spend_2", "소비 비중이 높아 예산 조정이 필요해 보여요. 줄일 수 있는 부분이 있을 거예요."),
        AiMessage("high_spend_3", "지출이 계속 늘고 있어요. 소비 패턴 점검을 통해 원인을 찾아보는 게 좋아요.")
    )

    private val goodSavingMessages = mutableListOf(
        AiMessage("good_save_1", "저축을 정말 잘하고 계세요! 이대로 꾸준히 하면 목표 달성은 문제 없겠어요 👍"),
        AiMessage("good_save_2", "수입 대비 저축 비율이 아주 이상적이에요. 훌륭한 금융 습관이에요."),
        AiMessage("good_save_3", "이렇게 꾸준히 저축하는 모습이 정말 인상 깊어요. 계속 응원할게요!")
    )

    private val neutralMessages = mutableListOf(
        AiMessage("neutral_1", "균형 잡힌 소비 생활을 하고 계시네요. 잘하고 있어요."),
        AiMessage("neutral_2", "지출과 저축 모두 잘 관리하고 계십니다. 지금처럼 유지해 보세요."),
        AiMessage("neutral_3", "안정적인 소비 패턴을 유지하고 있군요. 다음 달에도 이 흐름을 이어가세요.")
    )

    private val allMessages: List<AiMessage>
        get() = highSpendingMessages + goodSavingMessages + neutralMessages

    /**
     * 분석 지표에 따라 적절한 멘트 풀에서
     * 학습된 가중치를 반영해 멘트를 선택합니다.
     */
    fun generateAiFeedback(metrics: SpendSaveMetrics): AiMessage {
        return when {
            metrics.expenseRatio > 80 ->
                pickMessage(highSpendingMessages)

            metrics.savingRatio > 30 ->
                pickMessage(goodSavingMessages)

            else ->
                pickMessage(neutralMessages)
        }
    }

    /**
     * 사용자 피드백 기반 온라인 학습
     * messageId만 받아 내부에서 메시지를 찾아 가중치 업데이트
     */
    fun updateLearning(messageId: String, isPositive: Boolean) {
        val targetMessage = allMessages.find { it.id == messageId } ?: return

        if (isPositive) {
            targetMessage.weight += 0.3
        } else {
            targetMessage.weight = max(0.5, targetMessage.weight - 0.2)
        }
    }

    /**
     * 가중치 기반 확률 선택
     */
    private fun pickMessage(messages: List<AiMessage>): AiMessage {
        if (messages.isEmpty()) {
            return AiMessage("error", "표시할 메시지가 없습니다.")
        }

        val totalWeight = messages.sumOf { it.weight }
        val randomValue = Math.random() * totalWeight

        var acc = 0.0
        for (msg in messages) {
            acc += msg.weight
            if (randomValue <= acc) {
                return msg
            }
        }
        return messages.last()
    }

    /**
     * 학습된 가중치 복원 (앱 재시작 대응)
     */
    fun loadWeights(loader: (String) -> Double?) {
        allMessages.forEach { msg ->
            loader(msg.id)?.let { msg.weight = it }
        }
    }

    /**
     * 학습된 가중치 저장
     */
    fun saveWeights(saver: (String, Double) -> Unit) {
        allMessages.forEach { msg ->
            saver(msg.id, msg.weight)
        }
    }
}
