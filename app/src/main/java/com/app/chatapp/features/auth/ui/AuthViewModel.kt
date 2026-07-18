package com.app.chatapp.features.auth.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.chatapp.domain.repository.AuthRepository
import com.app.chatapp.core.utils.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _loading = MutableStateFlow(false)
    val loading = _loading.asStateFlow()

    fun login(email: String, password: String, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            _loading.value = true
            val result = repository.login(email, password)
            _loading.value = false
            when (result) {
                is Resource.Success -> onResult(true, null)
                is Resource.Error -> onResult(false, result.message)
                else -> {}
            }
        }
    }

    fun signUp(name: String, email: String, password: String, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            _loading.value = true
            val result = repository.signUp(name, email, password)
            _loading.value = false
            when (result) {
                is Resource.Success -> onResult(true, null)
                is Resource.Error -> onResult(false, result.message)
                else -> {}
            }
        }
    }

    fun googleSignIn(idToken: String, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            _loading.value = true
            val result = repository.googleSignIn(idToken)
            _loading.value = false
            when (result) {
                is Resource.Success -> onResult(true, null)
                is Resource.Error -> onResult(false, result.message)
                else -> {}
            }
        }
    }

    fun saveInterests(interests: List<String>, onResult: () -> Unit) {
        viewModelScope.launch {
            _loading.value = true
            repository.saveInterests(interests)
            _loading.value = false
            onResult()
        }
    }
}
