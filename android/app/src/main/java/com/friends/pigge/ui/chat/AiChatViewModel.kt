package com.friends.pigge.ui.chat

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.friends.pigge.ai.SpendingAiEngine
import com.friends.pigge.data.TransactionLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// 이 데이터 클래스 정의를 여기에 추가했습니다.
/**
 * 채팅 메시지를 표현하는 데이터 클래스.
 */
data class ChatMessage(
    val text: String,
    val isUser: Boolean
)

/**
 * AI 채팅 화면의 모든 데이터와 로직을 관리하는 ViewModel.
 */
class AiChatViewModel : ViewModel() {

    private val aiEngine = SpendingAiEngine()

    // 채팅 메시지 리스트를 관리하는 LiveData
    private val _messages = MutableLiveData<List<ChatMessage>>(emptyList())
    val messages: LiveData<List<ChatMessage>> = _messages

    /**
     * 사용자의 질문, 거래 기록, 그리고 '현재 잔액'을 받아 답변을 생성합니다.
     */
    fun sendMessage(userInput: String, logs: List<TransactionLog>, balance: Long) {
        val currentMessages = _messages.value?.toMutableList() ?: mutableListOf()

        // 1. 사용자 메시지를 리스트에 추가
        currentMessages.add(ChatMessage(userInput, true))
        _messages.value = currentMessages // UI 즉시 업데이트

        // 2. AI 엔진에 질문하여 답변을 생성 (비동기 처리)
        viewModelScope.launch {
            val aiReply = withContext(Dispatchers.Default) {
                aiEngine.answerUserQuestion(userInput, logs, balance)
            }
            val updatedMessages = _messages.value?.toMutableList() ?: mutableListOf()
            updatedMessages.add(ChatMessage(aiReply, false))
            _messages.value = updatedMessages // UI 즉시 업데이트
        }
    }
}
