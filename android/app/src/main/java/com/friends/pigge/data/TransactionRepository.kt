package com.friends.pigge.data

import androidx.lifecycle.LiveData

/**
 * 데이터 소스(DAO)와 ViewModel 사이의 중개자 역할.
 * 이제 TransactionDao와 ChatMessageDao, 두 개의 DAO를 모두 관리합니다.
 */
// 생성자가 두 개의 DAO를 받도록 수정되었습니다!
class TransactionRepository(
    private val transactionDao: TransactionDao,
    private val chatMessageDao: ChatMessageDao
) {

    // --- TransactionLog 관련 함수들 (TransactionDao 사용) ---

    fun getBalance(userEmail: String): LiveData<Long?> = transactionDao.getBalance(userEmail)

    fun getAllLogs(userEmail: String): LiveData<List<TransactionLog>> = transactionDao.getAllLogs(userEmail)

    suspend fun insert(log: TransactionLog) {
        transactionDao.insert(log)
    }

    suspend fun deleteAllLogs(email: String) {
        transactionDao.deleteAllLogs(email)
    }

    // --- ChatMessage 관련 함수들 (ChatMessageDao 사용) ---

    fun getAllChatMessages(email: String): LiveData<List<ChatMessage>> {
        return chatMessageDao.getAllChatMessages(email)
    }

    suspend fun insertChatMessage(chatMessage: ChatMessage) {
        chatMessageDao.insertChatMessage(chatMessage)
    }


    suspend fun updateMemo(id: Int, newMemo: String) {
        transactionDao.updateMemo(id, newMemo)
    }

    suspend fun deleteAllChatMessages(email: String) {
        chatMessageDao.deleteAllChatMessages(email)
    }
}
