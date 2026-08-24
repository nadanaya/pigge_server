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
     * 저장과 동시에 AI 분석 결과를 받아오는 새로운 함수
     */
    fun saveTransactionToServer(type: String, amount: Int, title: String, date: String) {
        val userEmail = _userEmail.value ?: return
        val requestBody = TransactionRequest(userEmail, type, amount, title, date)

        // 3. 새로운 API(saveTransactionWithAi)를 호출합니다.
        RetrofitClient.api.saveTransactionWithAi(requestBody).enqueue(object : Callback<MonthlySummaryResponse> {
            override fun onResponse(call: Call<MonthlySummaryResponse>, response: Response<MonthlySummaryResponse>) {
                if (response.isSuccessful) {
                    val summaryWithAi = response.body()
                    _toastMessage.postValue("저장 완료")
                    if (summaryWithAi != null) {
                    // 4. 서버가 보내준 최신 데이터로 LiveData를 한 번에 업데이트!
                    _monthlySummary.postValue(summaryWithAi)

                    _aiComment.postValue(summaryWithAi?.comment ?: "AI 코멘트를 생성하지 못했습니다.")

                    } else {
                        // (옵션) 응답 본문이 비어있을 경우의 처리
                        _toastMessage.postValue("저장에 성공했지만, 요약 정보를 받지 못했습니다.")
                    }

                    // 리스트와 총 잔액은 별도로 다시 불러옵니다.
                    loadMonthlyTransactions()
                    loadTotalBalance()
                } else {
                    _toastMessage.postValue("저장 실패: ${response.code()}")
                }
            }
            override fun onFailure(call: Call<MonthlySummaryResponse>, t: Throwable) {
                Log.e("HomeViewModel", "저장+AI 통신 실패", t)
                _toastMessage.postValue("네트워크 오류")
            }
        })
    }
}
