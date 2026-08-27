package com.friends.pigge.ui.menu.challenge

/** 챌린지를 완료했을 때 "바로가기"로 연결할 화면. */
enum class ChallengeLink {
    NONE, HOME, GOAL, REPORT, STORE, CHAT
}

data class Challenge(
    val key: String,
    val emoji: String,
    val title: String,
    val description: String,
    val rewardPoints: Int,
    /** true면 "완료 인증"이 서버 데이터로 자동 검증된다. false면 사용자가 직접 완료 처리한다. */
    val autoVerified: Boolean = false,
    /** 완료 후 "바로가기" 버튼을 누르면 이동할 화면. NONE이면 바로가기가 없다. */
    val link: ChallengeLink = ChallengeLink.NONE
)

object ChallengeCatalog {
    val all = listOf(
        Challenge(
            key = "log_5_transactions",
            emoji = "📝",
            title = "거래 5번 기록하기",
            description = "입금/출금을 총 5번 이상 기록해보세요. 완료 인증을 누르면 서버 기록을 확인해요.",
            rewardPoints = 50,
            autoVerified = true,
            link = ChallengeLink.HOME
        ),
        Challenge(
            key = "no_spend_day",
            emoji = "🚭",
            title = "오늘 하루 무지출 도전",
            description = "오늘은 출금 없이 하루를 보내보세요!",
            rewardPoints = 30,
            link = ChallengeLink.HOME
        ),
        Challenge(
            key = "save_10k",
            emoji = "💰",
            title = "목표 통장에 1만원 모으기",
            description = "목표 통장 저축액을 1만원 이상으로 만들어보세요. 완료 인증을 누르면 실제 저축액을 확인해요.",
            rewardPoints = 40,
            autoVerified = true,
            link = ChallengeLink.GOAL
        ),
        Challenge(
            key = "ask_ai",
            emoji = "🐷",
            title = "피기에게 질문하기",
            description = "AI 분석 탭에서 피기에게 소비/잔액을 물어보세요. 완료 인증을 누르면 실제로 질문했는지 확인해요.",
            rewardPoints = 20,
            autoVerified = true,
            link = ChallengeLink.CHAT
        ),
        Challenge(
            key = "set_goal",
            emoji = "🎯",
            title = "저축 목표 세우기",
            description = "목표 통장에서 나만의 저축 목표를 만들어보세요. 완료 인증을 누르면 목표가 실제로 있는지 확인해요.",
            rewardPoints = 20,
            autoVerified = true,
            link = ChallengeLink.GOAL
        ),
        Challenge(
            key = "reach_goal_half",
            emoji = "🏁",
            title = "목표 절반 달성하기",
            description = "저축 목표 진행률을 50% 이상으로 만들어보세요. 완료 인증을 누르면 실제 진행률을 확인해요.",
            rewardPoints = 60,
            autoVerified = true,
            link = ChallengeLink.GOAL
        ),
        Challenge(
            key = "check_report",
            emoji = "📊",
            title = "이번 달 소비 리포트 확인하기",
            description = "소비 리포트에서 이번 달 수입/지출을 확인해보세요.",
            rewardPoints = 20,
            link = ChallengeLink.REPORT
        ),
        Challenge(
            key = "visit_store",
            emoji = "🛒",
            title = "상점 구경하기",
            description = "상점에서 어떤 아이템이 있는지 둘러보세요.",
            rewardPoints = 10,
            link = ChallengeLink.STORE
        ),
        Challenge(
            key = "no_spend_3days",
            emoji = "🔥",
            title = "3일 연속 무지출 도전",
            description = "3일 동안 출금 없이 버텨보세요. 절약의 재미를 느껴보세요!",
            rewardPoints = 80,
            link = ChallengeLink.HOME
        )
    )

    fun byKey(key: String) = all.first { it.key == key }
}
