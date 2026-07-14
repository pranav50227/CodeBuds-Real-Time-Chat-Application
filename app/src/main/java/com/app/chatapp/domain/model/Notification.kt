package com.app.chatapp.domain.model

data class Notification(
    val id: String,
    val type: NotificationType,
    val fromUserId: String,
    val fromUserName: String,
    val fromUserImageUrl: String? = null,
    val timestamp: Long,
    val isRead: Boolean = false,
    val extraData: Map<String, String> = emptyMap()
)

enum class NotificationType {
    FOLLOW,
    LIKE,
    COMMENT
}
