package com.friends.pigge.data

import androidx.room.Entity
import androidx.room.PrimaryKey

// 1. 테이블 이름을 DAO에서 사용하는 'transaction_logs'로 수정합니다.
@Entity(tableName = "transaction_logs")
data class TransactionLog(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userEmail: String,
    val type: String, // "입금" 또는 "출금"
    val amount: Long,
    val category: String, // 예: "식비", "월급" 등
    val memo: String?,
    val date: String // "YYYY-MM-DD" 형식
)
