package com.friends.pigge.ui.chat

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import com.friends.pigge.data.ChatMessage
import com.friends.pigge.data.db.AppDatabase
import com.friends.pigge.network.BalanceResponse
import com.friends.pigge.network.ChatRequest
import com.friends.pigge.network.ChatResponse
import com.friends.pigge.network.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

/**
 * "AI 분석" 탭의 실시간 대화 화면을 담당하는 ViewModel.
 * - 대화 내역은 Room(chat_messages)에 사용자별로 저장되어 다시 들어와도 이어진다.
 * - 질문을 보낼 때 서버에서 현재 잔액을 먼저 불러온 뒤, 그 맥락과 함께 실제 서버(Ollama) AI에게 질문을 던진다.
 */
class ChatViewModel(application: Application) : AndroidViewModel(application) {

    private val chatMessageDao = AppDatabase.getInstance(application).chatMessageDao()

    private val _userEmail = MutableLiveData<String>()

    val messages: LiveData<List<ChatMessage>> = _userEmail.switchMap { email ->
        chatMessageDao.getAllChatMessages(email)
    }

    private val _isSending = MutableLiveData(false)
    val isSending: LiveData<Boolean> get() = _isSending

    fun setCurrentUser(email: String) {
        if (_userEmail.value == email) return
        _userEmail.value = email
    }

    /** 대화 기록이 비어 있을 때 Fragment가 최초 1회 호출해 인사말을 남긴다. */
    fun sendGreetingIfNeeded(email: String) {
        viewModelScope.launch(Dispatchers.IO) {
            chatMessageDao.insertChatMessage(
                ChatMessage(
                    userEmail = email,
                    text = "안녕하세요! 🐷 피기예요. 이번 달 소비나 잔액이 궁금하면 편하게 물어보세요!",
                    isUser = false
                )
            )
        }
    }

    fun sendMessage(text: String) {
        val email = _userEmail.value ?: return
        if (text.isBlank()) return

        viewModelScope.launch(Dispatchers.IO) {
            chatMessageDao.insertChatMessage(ChatMessage(userEmail = email, text = text, isUser = true))
        }

        _isSending.value = true

        // 1) 현재 잔액을 먼저 서버에서 불러와 AI에게 맥락으로 함께 전달한다.
        RetrofitClient.api.getTotalBalance(email).enqueue(object : Callback<BalanceResponse> {
            override fun onResponse(call: Call<BalanceResponse>, response: Response<BalanceResponse>) {
                val balance = if (response.isSuccessful) response.body()?.balance ?: 0L else 0L
                askAi(email, text, balance)
            }

            override fun onFailure(call: Call<BalanceResponse>, t: Throwable) {
                // 잔액 조회가 실패해도 대화 자체는 계속 진행한다.
                askAi(email, text, null)
            }
        })
    }

    private fun askAi(email: String, question: String, balance: Long?) {
        val prompt = buildString {
            append("너는 '피기'라는 이름의 친근한 가계부 앱 AI 비서야. 사용자의 질문에 한국어로 짧고 다정하게 답해줘.\n")
            if (balance != null) {
                append("사용자의 현재 잔액은 ${balance}원이야.\n")
            }
            append("사용자 질문: ").append(question)
        }

        RetrofitClient.api.chat(ChatRequest(message = prompt, userEmail = email))
            .enqueue(object : Callback<ChatResponse> {
                override fun onResponse(call: Call<ChatResponse>, response: Response<ChatResponse>) {
                    _isSending.value = false
                    val reply = if (response.isSuccessful) response.body()?.reply else null
                    saveAiReply(email, reply ?: "죄송해요, 지금은 답변을 가져오지 못했어요. 잠시 후 다시 시도해주세요 🥲")
                }

                override fun onFailure(call: Call<ChatResponse>, t: Throwable) {
                    Log.e("ChatViewModel", "AI 채팅 통신 실패", t)
                    _isSending.value = false
                    saveAiReply(email, "지금은 서버와 연결할 수 없어요. 네트워크 상태를 확인해주세요 🥲")
                }
            })
    }

    private fun saveAiReply(email: String, text: String) {
        viewModelScope.launch(Dispatchers.IO) {
            chatMessageDao.insertChatMessage(ChatMessage(userEmail = email, text = text, isUser = false))
        }
    }
}
