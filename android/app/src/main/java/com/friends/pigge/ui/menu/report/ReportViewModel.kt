package com.friends.pigge.ui.menu.report

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.friends.pigge.network.MonthlySummaryResponse
import com.friends.pigge.network.RetrofitClient
import com.friends.pigge.network.Transaction
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.time.YearMonth

class ReportViewModel(application: Application) : AndroidViewModel(application) {

    private var userEmail: String? = null
    private val yearMonth = YearMonth.now()

    private val _summary = MutableLiveData<MonthlySummaryResponse?>()
    val summary: LiveData<MonthlySummaryResponse?> get() = _summary

    private val _transactions = MutableLiveData<List<Transaction>>(emptyList())
    val transactions: LiveData<List<Transaction>> get() = _transactions

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> get() = _isLoading

    fun load(email: String) {
        userEmail = email
        _isLoading.value = true

        RetrofitClient.api.getMonthlySummary(email, yearMonth.year, yearMonth.monthValue)
            .enqueue(object : Callback<MonthlySummaryResponse> {
                override fun onResponse(call: Call<MonthlySummaryResponse>, response: Response<MonthlySummaryResponse>) {
                    _summary.value = response.body()
                }
                override fun onFailure(call: Call<MonthlySummaryResponse>, t: Throwable) {
                    Log.e("ReportViewModel", "월별 요약 조회 실패", t)
                }
            })

        RetrofitClient.api.getMonthlyTransactions(email, yearMonth.year, yearMonth.monthValue)
            .enqueue(object : Callback<List<Transaction>> {
                override fun onResponse(call: Call<List<Transaction>>, response: Response<List<Transaction>>) {
                    _isLoading.value = false
                    _transactions.value = response.body() ?: emptyList()
                }
                override fun onFailure(call: Call<List<Transaction>>, t: Throwable) {
                    _isLoading.value = false
                    Log.e("ReportViewModel", "월별 거래 조회 실패", t)
                }
            })
    }

    fun currentYearMonthLabel(): String = "${yearMonth.year}년 ${yearMonth.monthValue}월"
}
