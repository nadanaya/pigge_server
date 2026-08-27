package com.friends.pigge.ui.menu.challenge

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import com.friends.pigge.data.db.AppDatabase
import com.friends.pigge.data.entity.ChallengeProgress
import com.friends.pigge.network.RetrofitClient
import com.friends.pigge.network.Transaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ChallengeViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val dao = db.challengeProgressDao()
    private val goalDao = db.savingGoalDao()
    private val chatDao = db.chatMessageDao()

    private val _userEmail = MutableLiveData<String>()

    val progressList: LiveData<List<ChallengeProgress>> = _userEmail.switchMap { email ->
        dao.getAllForUser(email)
    }

    private val _toastMessage = MutableLiveData<String?>()
    val toastMessage: LiveData<String?> get() = _toastMessage

    fun setCurrentUser(email: String) {
        if (_userEmail.value == email) return
        _userEmail.value = email
    }

    fun join(challengeKey: String) {
        val email = _userEmail.value ?: return
        viewModelScope.launch(Dispatchers.IO) {
            dao.join(ChallengeProgress(userEmail = email, challengeKey = challengeKey))
        }
    }

    /** 실제 검증 없이 "정직하게 스스로 인증"하는 챌린지(예: 오늘 하루 무지출)만 여기로 온다. */
    fun completeManually(progressId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.complete(progressId, System.currentTimeMillis())
        }
    }

    /**
     * 챌린지 종류에 맞는 실제 데이터를 확인한 뒤에만 완료 처리한다.
     * 조건을 못 채웠으면 완료시키지 않고 왜 안 되는지 토스트로 알려준다.
     */
    fun verifyAndComplete(challenge: Challenge, progressId: Int) {
        val email = _userEmail.value ?: return
        when (challenge.key) {
            "log_5_transactions" -> verifyTransactionCount(email, progressId, challenge, requiredCount = 5)
            "set_goal" -> verifyGoalExists(email, progressId, challenge)
            "save_10k" -> verifyGoalSavedAtLeast(email, progressId, challenge, minAmount = 10_000L)
            "reach_goal_half" -> verifyGoalProgressAtLeast(email, progressId, challenge, minPercent = 50)
            "ask_ai" -> verifyAskedAi(email, progressId, challenge)
            else -> {
                completeManually(progressId)
                _toastMessage.value = "🎉 챌린지 완료! +${challenge.rewardPoints}P"
            }
        }
    }

    private fun verifyTransactionCount(email: String, progressId: Int, challenge: Challenge, requiredCount: Int) {
        RetrofitClient.api.getTransactions(email).enqueue(object : Callback<List<Transaction>> {
            override fun onResponse(call: Call<List<Transaction>>, response: Response<List<Transaction>>) {
                val count = response.body()?.size ?: 0
                if (response.isSuccessful && count >= requiredCount) {
                    markComplete(progressId, challenge)
                } else {
                    _toastMessage.value = "아직 거래가 ${count}번밖에 없어요. ${requiredCount}번 이상 기록해보세요!"
                }
            }

            override fun onFailure(call: Call<List<Transaction>>, t: Throwable) {
                _toastMessage.value = "서버 확인에 실패했어요. 네트워크를 확인해주세요."
            }
        })
    }

    private fun verifyGoalExists(email: String, progressId: Int, challenge: Challenge) {
        viewModelScope.launch(Dispatchers.IO) {
            val goal = goalDao.getActiveGoalOnce(email)
            if (goal != null) {
                markComplete(progressId, challenge)
            } else {
                _toastMessage.postValue("아직 목표 통장이 없어요. 먼저 목표를 만들어보세요!")
            }
        }
    }

    private fun verifyGoalSavedAtLeast(email: String, progressId: Int, challenge: Challenge, minAmount: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            val goal = goalDao.getActiveGoalOnce(email)
            when {
                goal == null -> _toastMessage.postValue("아직 목표 통장이 없어요. 먼저 목표를 만들어보세요!")
                goal.savedAmount >= minAmount -> markComplete(progressId, challenge)
                else -> _toastMessage.postValue("아직 ${goal.savedAmount}원 모았어요. ${minAmount}원 이상 모아보세요!")
            }
        }
    }

    private fun verifyGoalProgressAtLeast(email: String, progressId: Int, challenge: Challenge, minPercent: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val goal = goalDao.getActiveGoalOnce(email)
            when {
                goal == null -> _toastMessage.postValue("아직 목표 통장이 없어요. 먼저 목표를 만들어보세요!")
                goal.targetAmount <= 0 -> _toastMessage.postValue("목표 금액이 올바르지 않아요.")
                (goal.savedAmount * 100 / goal.targetAmount) >= minPercent -> markComplete(progressId, challenge)
                else -> {
                    val percent = (goal.savedAmount * 100 / goal.targetAmount).toInt()
                    _toastMessage.postValue("아직 진행률 ${percent}%예요. ${minPercent}% 이상 모아보세요!")
                }
            }
        }
    }

    private fun verifyAskedAi(email: String, progressId: Int, challenge: Challenge) {
        viewModelScope.launch(Dispatchers.IO) {
            val count = chatDao.countUserMessages(email)
            if (count > 0) {
                markComplete(progressId, challenge)
            } else {
                _toastMessage.postValue("아직 피기에게 질문한 적이 없어요. AI 분석 탭에서 물어봐주세요!")
            }
        }
    }

    private fun markComplete(progressId: Int, challenge: Challenge) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.complete(progressId, System.currentTimeMillis())
        }
        _toastMessage.postValue("🎉 챌린지 완료! +${challenge.rewardPoints}P")
    }

    fun clearToast() {
        _toastMessage.value = null
    }
}
