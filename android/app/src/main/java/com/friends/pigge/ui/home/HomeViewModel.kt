package com.friends.pigge.ui.home

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.friends.pigge.network.BalanceResponse
import com.friends.pigge.network.MonthlySummaryResponse
import com.friends.pigge.network.RetrofitClient
import com.friends.pigge.network.Transaction
import com.friends.pigge.network.TransactionRequest
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.time.YearMonth

// 누락된 코드를 모두 채우고, "저장 + AI 분석" 흐름까지 완성한 최종본
class HomeViewModel(application: Application) : AndroidViewModel(application) {

    // 1. 누락된 LiveData 변수들을 모두 선언합니다.
    private val _transactions = MutableLiveData<List<Transaction>>()
    val transactions: LiveData<List<Transaction>> get() = _transactions

    private val _balance = MutableLiveData<Long>()
    val balance: LiveData<Long> get() = _balance

    private val _toastMessage = MutableLiveData<String>()
    val toastMessage: LiveData<String> get() = _toastMessage

    private val _userEmail = MutableLiveData<String>()

    private val _currentYearMonth = MutableLiveData<YearMonth>()
    val currentYearMonth: LiveData<YearMonth> get() = _currentYearMonth

    private val _monthlySummary = MutableLiveData<MonthlySummaryResponse>()
    val monthlySummary: LiveData<MonthlySummaryResponse> get() = _monthlySummary

    private val _aiComment = MutableLiveData<String>()
    val aiComment: LiveData<String> get() = _aiComment

    init {
        _currentYearMonth.value = YearMonth.now()
    }

    fun setCurrentUser(email: String) {
        if (_userEmail.value == email) return
        _userEmail.value = email
    }

    fun isUserSet(): Boolean {
        return _userEmail.value != null
    }

    // 2. 누락된 다른 함수들을 모두 추가합니다.
    fun loadTotalBalance() {
        Log.d("API_CALL", "loadTotalBalance() 호출됨")
        val userEmail = _userEmail.value ?: return
        RetrofitClient.api.getTotalBalance(userEmail).enqueue(object : Callback<BalanceResponse> {
            override fun onResponse(call: Call<BalanceResponse>, response: Response<BalanceResponse>) {
                if (response.isSuccessful) { _balance.postValue(response.body()?.balance ?: 0L) }
            }
            override fun onFailure(call: Call<BalanceResponse>, t: Throwable) {
                _toastMessage.postValue("잔액 정보 로딩 실패")
            }
        })
    }

    fun loadMonthlyTransactions() {
        Log.d("API_CALL", "loadMonthlyTransactions() 호출됨")
        val userEmail = _userEmail.value ?: return
        val ym = _currentYearMonth.value ?: return
        RetrofitClient.api.getMonthlyTransactions(userEmail, ym.year, ym.monthValue).enqueue(object : Callback<List<Transaction>> {
            override fun onResponse(call: Call<List<Transaction>>, response: Response<List<Transaction>>) {
                if (response.isSuccessful) { _transactions.postValue(response.body() ?: emptyList()) }
                else { _toastMessage.postValue("월별 내역 로딩 실패: ${response.code()}") }
            }
            override fun onFailure(call: Call<List<Transaction>>, t: Throwable) { _toastMessage.postValue("네트워크 오류") }
        })
    }

    fun loadMonthlySummary() {
        Log.d("API_CALL", "loadMonthlySummary() 호출됨")
        val userEmail = _userEmail.value ?: return
        val yearMonth = _currentYearMonth.value ?: return
        RetrofitClient.api.getMonthlySummary(userEmail, yearMonth.year, yearMonth.monthValue).enqueue(object : Callback<MonthlySummaryResponse> {
            override fun onResponse(call: Call<MonthlySummaryResponse>, response: Response<MonthlySummaryResponse>) {
                if (response.isSuccessful) { _monthlySummary.postValue(response.body()) }
            }
            override fun onFailure(call: Call<MonthlySummaryResponse>, t: Throwable) {
                Log.e("HomeViewModel", "월별 통계 조회 실패", t)
            }
        })
    }

    fun changeMonth(offset: Long) {
        _currentYearMonth.value = _currentYearMonth.value?.plusMonths(offset)
        loadMonthlyTransactions()
        loadMonthlySummary()
    }

    /**
     * 거래를 저장한다.
     *
     * 이전에는 AI 요약까지 함께 받아오는 /with-ai 엔드포인트를 호출했는데,
     * 이 엔드포인트는 서버가 로컬 Ollama 모델에게 실제로 질의하느라 응답에 15~30초가 걸린다.
     * 입금/출금처럼 빠르게 끝나야 하는 동작에는 맞지 않고, 응답을 오래 기다리는 동안
     * 사용자가 "안 눌렸나?" 하고 다시 탭하면 같은 거래가 중복 저장되는 원인이 되기도 했다.
     * 그래서 여기서는 AI 호출이 없는 빠른 저장 엔드포인트를 사용한다.
     */
    fun saveTransactionToServer(type: String, amount: Int, title: String, date: String) {
        val userEmail = _userEmail.value ?: return
        val requestBody = TransactionRequest(userEmail, type, amount, title, date)

        RetrofitClient.api.saveTransaction(requestBody).enqueue(object : Callback<Void> {
            override fun onResponse(call: Call<Void>, response: Response<Void>) {
                if (response.isSuccessful) {
                    _toastMessage.postValue("저장 완료")
                    // 리스트, 총 잔액, 이번 달 요약을 다시 불러온다.
                    loadMonthlyTransactions()
                    loadTotalBalance()
                    loadMonthlySummary()
                } else {
                    _toastMessage.postValue("저장 실패: ${response.code()}")
                }
            }
            override fun onFailure(call: Call<Void>, t: Throwable) {
                Log.e("HomeViewModel", "거래 저장 통신 실패", t)
                _toastMessage.postValue("네트워크 오류")
            }
        })
    }
}
