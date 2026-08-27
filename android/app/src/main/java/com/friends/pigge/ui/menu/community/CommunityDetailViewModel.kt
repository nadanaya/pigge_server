package com.friends.pigge.ui.menu.community

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.friends.pigge.network.CommunityComment
import com.friends.pigge.network.CommunityCommentRequest
import com.friends.pigge.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class CommunityDetailViewModel(application: Application) : AndroidViewModel(application) {

    private var userEmail: String? = null
    private var postId: Int = -1

    private val _comments = MutableLiveData<List<CommunityComment>>(emptyList())
    val comments: LiveData<List<CommunityComment>> get() = _comments

    private val _toastMessage = MutableLiveData<String?>()
    val toastMessage: LiveData<String?> get() = _toastMessage

    fun init(email: String, postId: Int) {
        this.userEmail = email
        this.postId = postId
    }

    fun load() {
        RetrofitClient.api.getComments(postId).enqueue(object : Callback<List<CommunityComment>> {
            override fun onResponse(call: Call<List<CommunityComment>>, response: Response<List<CommunityComment>>) {
                _comments.value = response.body() ?: emptyList()
            }
            override fun onFailure(call: Call<List<CommunityComment>>, t: Throwable) {
                Log.e("CommunityDetailViewModel", "댓글 조회 실패", t)
                _toastMessage.value = "댓글을 불러오지 못했어요"
            }
        })
    }

    fun submitComment(content: String) {
        val email = userEmail ?: return
        if (content.isBlank()) return
        RetrofitClient.api.postComment(postId, CommunityCommentRequest(email, content))
            .enqueue(object : Callback<CommunityComment> {
                override fun onResponse(call: Call<CommunityComment>, response: Response<CommunityComment>) {
                    if (response.isSuccessful) {
                        load()
                    } else {
                        _toastMessage.value = "댓글 등록 실패: ${response.code()}"
                    }
                }
                override fun onFailure(call: Call<CommunityComment>, t: Throwable) {
                    Log.e("CommunityDetailViewModel", "댓글 등록 실패", t)
                    _toastMessage.value = "네트워크 오류로 댓글을 등록하지 못했어요"
                }
            })
    }

    fun clearToast() {
        _toastMessage.value = null
    }
}
