package com.friends.pigge.data

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

/**
 * 'chat_messages' 테이블에 접근하기 위한 명령어(쿼리)들을 정의하는 인터페이스.
 */
@Dao
interface ChatMessageDao {

    /**
     * 1. 새로운 채팅 메시지를 데이터베이스에 삽입합니다.
     */
    @Insert
    suspend fun insertChatMessage(chatMessage: ChatMessage)

    /**
     * 2. 특정 사용자의 모든 채팅 메시지를 시간 순서대로 불러옵니다.
     * LiveData로 반환하여, 데이터가 변경되면 UI가 자동으로 업데이트되도록 합니다.
     */
    @Query("SELECT * FROM chat_messages WHERE userEmail = :email ORDER BY timestamp ASC")
    fun getAllChatMessages(email: String): LiveData<List<ChatMessage>>

    /**
     * 3. 특정 사용자의 모든 채팅 메시지를 데이터베이스에서 삭제합니다.
     */
    @Query("DELETE FROM chat_messages WHERE userEmail = :email")
    suspend fun deleteAllChatMessages(email: String)

    /** 챌린지 완료 조건 확인용: 사용자가 직접 보낸(피기가 아닌) 메시지 개수. */
    @Query("SELECT COUNT(*) FROM chat_messages WHERE userEmail = :email AND isUser = 1")
    suspend fun countUserMessages(email: String): Int
}
