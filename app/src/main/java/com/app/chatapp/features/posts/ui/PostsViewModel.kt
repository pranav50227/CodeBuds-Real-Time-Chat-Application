package com.app.chatapp.features.posts.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.chatapp.data.repository.PostRepository
import com.app.chatapp.domain.model.Post
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PostsViewModel(
    private val postRepository: PostRepository
) : ViewModel() {

    val posts: StateFlow<List<Post>> = postRepository.posts
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        refreshPosts()
    }

    fun refreshPosts() {
        viewModelScope.launch {
            postRepository.refreshPosts()
        }
    }

    fun createPost(content: String, imageUrl: String?, tags: List<String>, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            val result = postRepository.createPost(content, imageUrl, tags)
            onComplete(result)
        }
    }
}
