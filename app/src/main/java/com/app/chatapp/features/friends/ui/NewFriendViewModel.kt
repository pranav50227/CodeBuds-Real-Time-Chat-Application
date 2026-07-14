package com.app.chatapp.features.friends.ui

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.chatapp.data.repository.QueryRepository
import com.app.chatapp.domain.model.QueryBud
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

sealed class NewFriendUiState {
    object Idle : NewFriendUiState()
    object Loading : NewFriendUiState()
    data class Success(val receivedQueries: List<QueryBud>) : NewFriendUiState()
    data class Error(val message: String) : NewFriendUiState()
}

class NewFriendViewModel(
    private val queryRepository: QueryRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow<NewFriendUiState>(NewFriendUiState.Loading)
    val uiState = _uiState.asStateFlow()

    init {
        observeQueries()
        refreshQueries()
    }

    private fun observeQueries() {
        viewModelScope.launch {
            queryRepository.queries
                .catch { e ->
                    _uiState.value = NewFriendUiState.Error(e.localizedMessage ?: "Failed to load queries")
                }
                .collect { queries ->
                    _uiState.value = NewFriendUiState.Success(queries)
                }
        }
    }

    fun refreshQueries() {
        viewModelScope.launch {
            queryRepository.refreshQueries()
        }
    }

    fun sendQuery(text: String, imageUri: Uri? = null, tags: List<String> = emptyList(), onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            // In a real app, upload imageUri to Firebase Storage first
            val imageUrl = imageUri?.toString() 
            val success = queryRepository.sendQuery(text, imageUrl, tags)
            onResult(success)
        }
    }

    fun replyToQuery(query: QueryBud, onNavigateToChat: (String) -> Unit) {
        viewModelScope.launch {
            val chatId = queryRepository.replyToQuery(query)
            if (chatId != null) {
                onNavigateToChat(chatId)
            }
        }
    }
}
