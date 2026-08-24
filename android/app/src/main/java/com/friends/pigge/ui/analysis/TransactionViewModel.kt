package com.friends.pigge.ui.analysis

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.map // Transformations.map을 사용하기 위해 import 합니다.
import com.friends.pigge.data.TransactionLog
import com.friends.pigge.data.TransactionRepository
import kotlinx.coroutines.launch

/**
 * 거래 기록 데이터를 관리하고 UI에 제공하는 ViewModel입니다.
 * Repository를 통해 데이터 작업을 처리합니다.
 */
class TransactionViewModel(private val repository: TransactionRepository) : ViewModel() {

    // 이메일을 인자로 받아 잔액과 거래 기록을 가져옵니다.
    // 수정된 부분
    // repository.getBalance(email)가 LiveData<Long?>를 반환하므로,
    // Transformations.map을 사용하여 null일 경우 0L을 반환하도록 변환합니다.
    fun getBalance(email: String): LiveData<Long> {
        return repository.getBalance(email).map { balance ->
            balance ?: 0L
        }
    }

    fun getAllLogs(email: String): LiveData<List<TransactionLog>> = repository.getAllLogs(email)

    /**
     * 새로운 거래 기록을 추가합니다.
     * viewModelScope를 사용하여 코루틴을 실행, 생명주기를 자동으로 관리합니다.
     */
    fun insert(log: TransactionLog) = viewModelScope.launch {
        repository.insert(log)
    }
}

/**
 * TransactionViewModel 인스턴스를 생성하는 Factory 클래스입니다.
 * ViewModel에 Repository와 같은 의존성을 주입할 때 필요합니다.
 */
class TransactionViewModelFactory(private val repository: TransactionRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TransactionViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TransactionViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
