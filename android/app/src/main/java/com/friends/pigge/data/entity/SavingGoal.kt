package com.friends.pigge.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 사용자의 저축 목표(목표 통장). 사용자당 하나의 활성 목표를 가진다.
 */
@Entity(tableName = "saving_goal")
data class SavingGoal(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userEmail: String,
    val title: String,
    val targetAmount: Long,
    val savedAmount: Long = 0L,
    val createdAt: Long = System.currentTimeMillis()
)
