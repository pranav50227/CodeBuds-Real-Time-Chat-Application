package com.app.chatapp.features.posts.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.chatapp.data.repository.PostRepository
import com.app.chatapp.domain.model.Post
import com.app.chatapp.core.utils.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PostsViewModel(
    private val postRepository: PostRepository
) : ViewModel() {

    private val _refreshState = MutableStateFlow<Resource<Unit>>(Resource.Success(Unit))
    val refreshState = _refreshState.asStateFlow()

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
            _refreshState.value = Resource.Loading()
            val result = postRepository.refreshPosts()
            _refreshState.value = result
        }
    }

    fun createPost(content: String, imageUrl: String?, tags: List<String>, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            val result = postRepository.createPost(content, imageUrl, tags)
            onComplete(result)
        }
    }
}
