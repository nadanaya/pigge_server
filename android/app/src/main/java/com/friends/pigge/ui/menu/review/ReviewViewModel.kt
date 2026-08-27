package com.friends.pigge.ui.menu.review

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.friends.pigge.network.Review
import com.friends.pigge.network.ReviewRequest
import com.friends.pigge.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ReviewViewModel(application: Application) : AndroidViewModel(application) {

    private var userEmail: String? = null

    private val _reviews = MutableLiveData<List<Review>>(emptyList())
    val reviews: LiveData<List<Review>> get() = _reviews

    private val _toastMessage = MutableLiveData<String?>()
    val toastMessage: LiveData<String?> get() = _toastMessage

    fun setCurrentUser(email: String) {
        userEmail = email
    }

    fun load() {
        RetrofitClient.api.getReviews().enqueue(object : Callback<List<Review>> {
            override fun onResponse(call: Call<List<Review>>, response: Response<List<Review>>) {
                _reviews.value = response.body() ?: emptyList()
            }
            override fun onFailure(call: Call<List<Review>>, t: Throwable) {
                Log.e("ReviewViewModel", "후기 목록 조회 실패", t)
                _toastMessage.value = "후기를 불러오지 못했어요"
            }
        })
    }

    fun submit(rating: Int, content: String) {
        val email = userEmail ?: return
        if (content.isBlank()) {
            _toastMessage.value = "후기 내용을 입력해주세요"
            return
        }
        RetrofitClient.api.postReview(ReviewRequest(email, rating, content))
            .enqueue(object : Callback<Review> {
                override fun onResponse(call: Call<Review>, response: Response<Review>) {
                    if (response.isSuccessful) {
                        _toastMessage.value = "🎉 후기가 등록됐어요. 감사합니다!"
                        load()
                    } else {
                        _toastMessage.value = "등록 실패: ${response.code()}"
                    }
                }
                override fun onFailure(call: Call<Review>, t: Throwable) {
                    Log.e("ReviewViewModel", "후기 등록 실패", t)
                    _toastMessage.value = "네트워크 오류로 등록하지 못했어요"
                }
            })
    }

    fun clearToast() {
        _toastMessage.value = null
    }
}
