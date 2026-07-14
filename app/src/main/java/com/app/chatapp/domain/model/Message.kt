package com.app.chatapp.domain.model

enum class MessageStatus {
    SENT, RECEIVED, SEEN
}

data class Message(
    val id: String,
    val chatId: String,
    val senderId: String,
    val content: String,
    val timestamp: Long,
    val status: MessageStatus = MessageStatus.SENT,
    val isFromMe: Boolean = false,
    val imageUrl: String? = null
)
