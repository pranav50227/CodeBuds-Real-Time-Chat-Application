package com.app.chatapp.domain.repository

import com.app.chatapp.core.utils.Resource
import com.app.chatapp.domain.model.User
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    suspend fun login(email: String, password: String): Resource<Unit>
    suspend fun signUp(name: String, email: String, password: String): Resource<Unit>
    suspend fun googleSignIn(idToken: String): Resource<Unit>
    suspend fun saveInterests(interests: List<String>): Resource<Unit>
    fun getUserId(): Flow<String?>
    fun getUserName(): Flow<String?>
}
