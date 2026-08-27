package com.friends.pigge.network

data class Review(
    val id: Int,
    val userEmail: String,
    val rating: Int,
    val content: String,
    val createdAt: String?
)

data class ReviewRequest(
    val userEmail: String,
    val rating: Int,
    val content: String
)
