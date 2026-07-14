package com.app.chatapp.core.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.app.chatapp.domain.model.MessageStatus

@Entity(tableName = "chats")
data class ChatEntity(
    @PrimaryKey val id: String,
    val name: String,
    val lastMessage: String,
    val timestamp: Long,
    val unreadCount: Int,
    val imageUrl: String?,
    val isGroup: Boolean,
    val lastMessageStatus: MessageStatus,
    val isArchived: Boolean
)
