package com.friends.pigge.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userEmail: String, // userEmail 필드가 반드시 있어야 합니다.
    val text: String,
    val isUser: Boolean,
    val timestamp: Date = Date()
)
