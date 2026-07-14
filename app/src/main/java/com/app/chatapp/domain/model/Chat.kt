package com.app.chatapp.domain.model

data class Chat(
    val id: String,
    val name: String,
    val lastMessage: String,
    val timestamp: Long,
    val unreadCount: Int = 0,
    val imageUrl: String? = null,
    val isGroup: Boolean = false,
    val lastMessageStatus: MessageStatus = MessageStatus.SENT,
    val isArchived: Boolean = false,
    val isQuery: Boolean = false,
    val isOutgoing: Boolean = false,
    val messageCount: Int = 0
)
