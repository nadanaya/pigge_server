package com.friends.pigge.network

data class CommunityPost(
    val id: Int,
    val userEmail: String,
    val content: String,
    val createdAt: String?
)

data class CommunityPostRequest(
    val userEmail: String,
    val content: String
)

data class CommunityComment(
    val id: Int,
    val postId: Int,
    val userEmail: String,
    val content: String,
    val createdAt: String?
)

data class CommunityCommentRequest(
    val userEmail: String,
    val content: String
)
