package com.friends.pigge.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 사용자가 참가/완료한 챌린지 진행 상태.
 * challengeKey는 ChallengeCatalog에 정의된 고정 챌린지 목록의 key와 매칭된다.
 */
@Entity(tableName = "challenge_progress")
data class ChallengeProgress(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userEmail: String,
    val challengeKey: String,
    val joinedAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null
)
