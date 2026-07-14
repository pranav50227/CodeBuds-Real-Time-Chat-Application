package com.app.chatapp.core.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val type: String,
    val fromUserId: String,
    val fromUserName: String,
    val fromUserImageUrl: String?,
    val timestamp: Long,
    val isRead: Boolean,
    val extraData: String // JSON string
)
