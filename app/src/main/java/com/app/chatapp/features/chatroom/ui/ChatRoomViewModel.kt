package com.app.chatapp.features.chatroom.ui

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.chatapp.data.repository.ChatRepository
import com.app.chatapp.domain.model.Message
import com.app.chatapp.domain.model.MessageStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.UUID

class ChatRoomViewModel(
    private val repository: ChatRepository,
    private val chatId: String
) : ViewModel() {

    private val _messages = MutableStateFlow<List<Message>>(emptyList())
    val messages: StateFlow<List<Message>> = _messages.asStateFlow()

    init {
        observeMessages()
        startSync()
    }

    private fun observeMessages() {
        viewModelScope.launch {
            repository.observeMessages(chatId).collect {
                _messages.value = it
            }
        }
    }

    private fun startSync() {
        viewModelScope.launch {
            repository.startRealtimeSync(chatId).collectLatest { }
        }
    }

    fun sendMessage(content: String, imageUri: Uri? = null) {
        val newMessage = Message(
            id = UUID.randomUUID().toString(),
            chatId = chatId,
            senderId = "me", // In a real app, get from AuthRepository
            content = content,
            timestamp = System.currentTimeMillis(),
            status = MessageStatus.SENT,
            isFromMe = true,
            imageUrl = imageUri?.toString() // Simplified for now, should upload to storage first
        )
        viewModelScope.launch {
            repository.sendMessage(newMessage)
        }
    }
}
