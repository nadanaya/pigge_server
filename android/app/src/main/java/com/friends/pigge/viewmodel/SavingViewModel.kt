package com.friends.pigge.viewmodel

import android.app.Application
import androidx.lifecycle.*
import com.friends.pigge.data.repository.SavingRepository
import com.friends.pigge.data.entity.SavingEntity
import kotlinx.coroutines.launch

class SavingViewModel(application: Application, private val repo: SavingRepository) : AndroidViewModel(application) {

    private val _balance = MutableLiveData<Int>(0)
    val balance: LiveData<Int> = _balance

    fun loadBalance() = viewModelScope.launch {
        val deposit = repo.getTotalDeposit()
        val withdraw = repo.getTotalWithdraw()
        _balance.postValue(deposit - withdraw)
    }

    fun addMoney(amount: Int) = viewModelScope.launch {
        repo.insert(SavingEntity(amount = amount, type = "deposit", date = System.currentTimeMillis()))
        loadBalance()
    }

    fun withdraw(amount: Int) = viewModelScope.launch {
        repo.insert(SavingEntity(amount = amount, type = "withdraw", date = System.currentTimeMillis()))
        loadBalance()
    }
}

class SavingViewModelFactory(private val app: Application, private val repo: SavingRepository) : ViewModelProvider.AndroidViewModelFactory(app) {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SavingViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SavingViewModel(app, repo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
