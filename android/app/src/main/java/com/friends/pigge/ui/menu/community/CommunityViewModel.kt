package com.friends.pigge.ui.menu.community

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.friends.pigge.network.CommunityPost
import com.friends.pigge.network.CommunityPostRequest
import com.friends.pigge.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class CommunityViewModel(application: Application) : AndroidViewModel(application) {

    private var userEmail: String? = null

    private val _posts = MutableLiveData<List<CommunityPost>>(emptyList())
    val posts: LiveData<List<CommunityPost>> get() = _posts

    private val _toastMessage = MutableLiveData<String?>()
    val toastMessage: LiveData<String?> get() = _toastMessage

    fun setCurrentUser(email: String) {
        userEmail = email
    }

    fun load() {
        RetrofitClient.api.getCommunityPosts().enqueue(object : Callback<List<CommunityPost>> {
            override fun onResponse(call: Call<List<CommunityPost>>, response: Response<List<CommunityPost>>) {
                _posts.value = response.body() ?: emptyList()
            }
            override fun onFailure(call: Call<List<CommunityPost>>, t: Throwable) {
                Log.e("CommunityViewModel", "게시글 목록 조회 실패", t)
                _toastMessage.value = "게시글을 불러오지 못했어요"
            }
        })
    }

    fun submit(content: String) {
        val email = userEmail ?: return
        if (content.isBlank()) {
            _toastMessage.value = "내용을 입력해주세요"
            return
        }
        RetrofitClient.api.postCommunityPost(CommunityPostRequest(email, content))
            .enqueue(object : Callback<CommunityPost> {
                override fun onResponse(call: Call<CommunityPost>, response: Response<CommunityPost>) {
                    if (response.isSuccessful) {
                        _toastMessage.value = "🎉 게시글이 등록됐어요!"
                        load()
                    } else {
                        _toastMessage.value = "등록 실패: ${response.code()}"
                    }
                }
                override fun onFailure(call: Call<CommunityPost>, t: Throwable) {
                    Log.e("CommunityViewModel", "게시글 등록 실패", t)
                    _toastMessage.value = "네트워크 오류로 등록하지 못했어요"
                }
            })
    }

    fun clearToast() {
        _toastMessage.value = null
    }
}
