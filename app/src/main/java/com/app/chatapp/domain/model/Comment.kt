package com.app.chatapp.domain.model

data class Comment(
    val id: String = "",
    val postId: String = "",
    val userId: String = "",
    val userName: String = "",
    val userProfilePicture: String? = null,
    val content: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
