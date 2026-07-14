package com.app.chatapp.core.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.app.chatapp.domain.model.MessageStatus

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey val id: String,
    val chatId: String,
    val senderId: String,
    val content: String,
    val timestamp: Long,
    val status: MessageStatus,
    val isFromMe: Boolean,
    val imageUrl: String? = null
)
