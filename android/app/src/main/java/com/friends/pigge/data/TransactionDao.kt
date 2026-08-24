package com.friends.pigge.data

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface TransactionDao {
    // TransactionLog 관련 쿼리
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: TransactionLog)


    @Query("SELECT COUNT(*) FROM transaction_logs")
    fun getLogsCount(): Int
    @Query("""
        SELECT SUM(CASE WHEN type = '입금' THEN amount ELSE -amount END)
        FROM transaction_logs
        WHERE userEmail = :userEmail
    """)
    fun getBalance(userEmail: String): LiveData<Long?>


    @Query("SELECT * FROM transaction_logs WHERE userEmail = :userEmail ORDER BY date DESC")
    fun getAllLogs(userEmail: String): LiveData<List<TransactionLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(chatMessage: ChatMessage)

    @Query("DELETE FROM transaction_logs WHERE userEmail = :email")
    suspend fun deleteAllLogs(email: String)
    @Query("SELECT * FROM chat_messages WHERE userEmail = :email ORDER BY timestamp ASC")
    fun getAllChatMessages(email: String): LiveData<List<ChatMessage>>


    @Query("UPDATE transaction_logs SET memo = :newMemo WHERE id = :id")
    suspend fun updateMemo(id: Int, newMemo: String)


    /**
     * 채팅 기록을 삭제하는 함수도 필요합니다.
     */
    @Query("DELETE FROM chat_messages WHERE userEmail = :email")
    suspend fun deleteAllChatMessages(email: String)

}
