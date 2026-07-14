package com.app.chatapp.features.notifications.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.chatapp.data.repository.NotificationRepository
import com.app.chatapp.domain.model.Notification
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NotificationViewModel(
    private val notificationRepository: NotificationRepository
) : ViewModel() {

    val notifications: StateFlow<List<Notification>> = notificationRepository.notifications
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        refreshNotifications()
    }

    fun refreshNotifications() {
        viewModelScope.launch {
            notificationRepository.refreshNotifications()
        }
    }

    fun followBack(userId: String, userName: String, userImageUrl: String?, notificationId: String) {
        viewModelScope.launch {
            notificationRepository.followUser(userId, userName, userImageUrl)
            notificationRepository.markAsRead(notificationId)
        }
    }

    fun markAsRead(notificationId: String) {
        viewModelScope.launch {
            notificationRepository.markAsRead(notificationId)
        }
    }
}
