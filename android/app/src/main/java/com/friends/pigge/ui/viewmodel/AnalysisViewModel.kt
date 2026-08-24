package com.friends.pigge.ui.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.friends.pigge.network.RetrofitClient
import com.friends.pigge.network.Transaction // 실제 거래 내역 데이터 모델
import com.friends.pigge.network.TransactionRequest // 거래 내역 '저장' 요청 모델
import com.friends.pigge.network.TransactionResponse // 거래 내역 '저장' 응답 모델
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.time.LocalDate
import kotlin.String

// 실제 금융 거래 내역 API와 연동하도록 전체 수정
class AnalysisViewModel(application: Application) : AndroidViewModel(application) {

    private val _userEmail = MutableLiveData<String>()
    private val _apiResponseText = MutableLiveData<String>()
    val apiResponseText: LiveData<String> get() = _apiResponseText

    // LiveData의 타입을 실제 데이터 모델인 <List<Transaction>>으로 변경
    private val _transactions = MutableLiveData<List<Transaction>>()
    val transactions: LiveData<List<Transaction>> get() = _transactions

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> get() = _isLoading

    fun setCurrentUser(email: String) {
        if (_userEmail.value == email) return
        _userEmail.value = email
    }

    /**
     * 서버에 실제 거래 내역 저장을 요청하는 함수
     */
    fun saveTransactionToServer(message: String) { // message는 memo로 사용
        val userEmail = _userEmail.value ?: return
        _isLoading.value = true
        val requestBody = TransactionRequest(
            userEmail = userEmail,
            type = "EXPENSE", // 예시: 출금
            amount = 1000, // 예시: 1000원
            title = message, // 'memo'/'category' 대신 'title'에 message를 담아 전달
            date = LocalDate.now().toString()
        )

        // 1. 'saveTransaction' 함수를 호출합니다.
        RetrofitClient.api.saveTransaction(requestBody).enqueue(object : Callback<Void> {
            override fun onResponse(call: Call<Void>, response: Response<Void>) {
                _isLoading.value = false
                if (response.isSuccessful) {
                    _apiResponseText.value = "저장 완료"
                    loadTransactionsFromServer() // 성공 시 목록 새로고침
                } else {
                    _apiResponseText.value = "서버 오류: ${response.code()}"
                }
            }
            override fun onFailure(call: Call<Void>, t: Throwable) {
                _isLoading.value = false
                Log.e("API_ERROR", "데이터 저장 실패", t)
                _apiResponseText.value = "통신 실패: ${t.message}"
            }
        })

    }

    /**
     * 서버로부터 실제 거래 내역 조회를 요청하는 함수
     */
    fun loadTransactionsFromServer() {
        val userEmail = _userEmail.value ?: return
        _isLoading.value = true

        // 2. 'getTransactions' 함수를 호출합니다.
        RetrofitClient.api.getTransactions(userEmail).enqueue(object : Callback<List<Transaction>> {
            override fun onResponse(call: Call<List<Transaction>>, response: Response<List<Transaction>>) {
                _isLoading.value = false
                if (response.isSuccessful) {
                    _transactions.value = response.body() // LiveData 업데이트
                    _apiResponseText.value = "총 ${response.body()?.size ?: 0}개의 기록을 조회했습니다."
                } else {
                    _apiResponseText.value = "조회 실패: ${response.code()}"
                }
            }
            override fun onFailure(call: Call<List<Transaction>>, t: Throwable) {
                _isLoading.value = false
                Log.e("API_ERROR", "데이터 조회 실패", t)
                _apiResponseText.value = "통신 실패: ${t.message}"
            }
        })
    }
}




