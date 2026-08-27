package com.friends.pigge.ui.menu.goal

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import com.friends.pigge.data.db.AppDatabase
import com.friends.pigge.data.entity.SavingGoal
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class GoalViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getInstance(application).savingGoalDao()

    private val _userEmail = MutableLiveData<String>()

    val activeGoal: LiveData<SavingGoal?> = _userEmail.switchMap { email ->
        dao.getActiveGoal(email)
    }

    fun setCurrentUser(email: String) {
        if (_userEmail.value == email) return
        _userEmail.value = email
    }

    fun createGoal(title: String, targetAmount: Long) {
        val email = _userEmail.value ?: return
        viewModelScope.launch(Dispatchers.IO) {
            dao.upsert(SavingGoal(userEmail = email, title = title, targetAmount = targetAmount))
        }
    }

    fun addToSaved(goalId: Int, amount: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.addToSaved(goalId, amount)
        }
    }

    fun deleteGoal(goalId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.delete(goalId)
        }
    }
}
