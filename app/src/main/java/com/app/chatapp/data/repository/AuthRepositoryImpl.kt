package com.app.chatapp.data.repository

import android.content.Context
import com.app.chatapp.core.database.PreferenceManager
import com.app.chatapp.core.network.NetworkUtils
import com.app.chatapp.core.utils.Resource
import com.app.chatapp.domain.model.User
import com.app.chatapp.domain.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.tasks.await
import java.util.UUID

class AuthRepositoryImpl(
    private val context: Context,
    private val preferenceManager: PreferenceManager
) : AuthRepository {

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    override suspend fun login(email: String, password: String): Resource<Unit> {
        if (!NetworkUtils.isNetworkAvailable(context)) {
            return Resource.Error("No internet connection")
        }
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val firebaseUser = result.user
            if (firebaseUser != null) {
                val userDoc = firestore.collection("users").document(firebaseUser.uid).get().await()
                val name = userDoc.getString("name") ?: firebaseUser.displayName ?: email.substringBefore("@")
                
                val tokenResult = firebaseUser.getIdToken(true).await()
                val authToken = tokenResult.token
                // Firebase Auth handles refresh tokens internally, but we'll store the ID token
                
                preferenceManager.saveUser(
                    id = firebaseUser.uid,
                    name = name,
                    email = email,
                    authToken = authToken
                )
                Resource.Success(Unit)
            } else {
                Resource.Error("Login failed: User null")
            }
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "An unknown error occurred")
        }
    }

    override suspend fun signUp(name: String, email: String, password: String): Resource<Unit> {
        if (!NetworkUtils.isNetworkAvailable(context)) {
            return Resource.Error("No internet connection")
        }
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val firebaseUser = result.user
            if (firebaseUser != null) {
                val user = User(
                    id = firebaseUser.uid,
                    name = name,
                    email = email,
                    interests = emptyList()
                )
                
                firestore.collection("users")
                    .document(firebaseUser.uid)
                    .set(user)
                    .await()

                val tokenResult = firebaseUser.getIdToken(true).await()
                
                preferenceManager.saveUser(
                    id = firebaseUser.uid,
                    name = name,
                    email = email,
                    authToken = tokenResult.token
                )
                Resource.Success(Unit)
            } else {
                Resource.Error("Sign up failed: User null")
            }
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "An unknown error occurred")
        }
    }

    override suspend fun saveInterests(interests: List<String>): Resource<Unit> {
        return try {
            preferenceManager.saveInterests(interests)
            
            val userId = preferenceManager.userId.firstOrNull() ?: UUID.randomUUID().toString()
            val userName = preferenceManager.userName.firstOrNull() ?: "User"
            
            val user = User(
                id = userId,
                name = userName,
                interests = interests
            )
            
            if (NetworkUtils.isNetworkAvailable(context)) {
                firestore.collection("users")
                    .document(userId)
                    .set(user)
                    .await()
            }
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "An unknown error occurred")
        }
    }

    override fun getUserId(): Flow<String?> = preferenceManager.userId
    override fun getUserName(): Flow<String?> = preferenceManager.userName
}
