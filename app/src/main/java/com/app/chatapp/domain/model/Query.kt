package com.app.chatapp.domain.model

data class QueryBud(
    val id: String,
    val content: String,
    val imageUrl: String? = null,
    val authorId: String,
    val authorName: String,
    val timestamp: Long = System.currentTimeMillis()
)
