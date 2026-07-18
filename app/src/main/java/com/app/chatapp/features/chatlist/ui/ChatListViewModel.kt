package com.app.chatapp.features.chatlist.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.ViewModelProvider
import com.app.chatapp.core.utils.Resource
import com.app.chatapp.data.repository.ChatRepository
import com.app.chatapp.domain.model.Chat
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ChatListViewModel(
    private val repository: ChatRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<ChatListUiState>(ChatListUiState.Loading)
    val uiState: StateFlow<ChatListUiState> = _uiState.asStateFlow()

    init {
        loadChats()
    }

    private fun loadChats() {
        viewModelScope.launch {
            repository.activeChats
                .catch { e ->
                    _uiState.value = ChatListUiState.Error(e.localizedMessage ?: "Failed to load chats")
                }
                .collect { chats ->
                    _uiState.value = ChatListUiState.Success(chats)
                }
        }
    }

    fun archiveChat(chatId: String) {
        viewModelScope.launch {
            try {
                repository.toggleArchive(chatId, true)
            } catch (e: Exception) {
                // Handle error (e.g., show a snackbar)
            }
        }
    }

    fun unarchiveChat(chatId: String) {
        viewModelScope.launch {
            try {
                repository.toggleArchive(chatId, false)
            } catch (e: Exception) {
                // Handle error
            }
        }
    }
}

class ChatListViewModelFactory(
    private val repository: ChatRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ChatListViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ChatListViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

sealed class ChatListUiState {
    object Loading : ChatListUiState()
    data class Success(val chats: List<Chat>) : ChatListUiState()
    data class Error(val message: String) : ChatListUiState()
}
