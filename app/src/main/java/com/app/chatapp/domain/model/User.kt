package com.app.chatapp.domain.model

data class User(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val profileImageUrl: String? = null,
    val isOnline: Boolean = false,
    val interests: List<String> = emptyList()
)
