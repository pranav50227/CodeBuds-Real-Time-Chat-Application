package com.app.chatapp.domain.model

data class Post(
    val id: String,
    val authorId: String,
    val authorName: String,
    val authorImageUrl: String? = null,
    val content: String,
    val imageUrl: String? = null,
    val tags: List<String> = emptyList(),
    val timestamp: Long = System.currentTimeMillis(),
    val likesCount: Int = 0,
    val commentsCount: Int = 0
)
