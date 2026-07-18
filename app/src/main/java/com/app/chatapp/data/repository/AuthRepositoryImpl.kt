package com.app.chatapp.data.repository

import android.content.Context
import com.app.chatapp.core.database.PreferenceManager
import com.app.chatapp.core.network.NetworkUtils
import com.app.chatapp.core.utils.Resource
import com.app.chatapp.domain.model.User
import com.app.chatapp.domain.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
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
            android.util.Log.d("AuthRepositoryImpl", "Step 1: Attempting login for $email")
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val firebaseUser = result.user
            
            if (firebaseUser != null) {
                android.util.Log.d("AuthRepositoryImpl", "Step 2: Auth successful, fetching Firestore doc for ${firebaseUser.uid}")
                
                // Use a local variable to store name in case Firestore fails
                var name = firebaseUser.displayName ?: email.substringBefore("@")
                
                try {
                    // Try to get user data but don't hang forever if Firestore is acting up
                    val userDoc = firestore.collection("users").document(firebaseUser.uid).get().await()
                    if (userDoc.exists()) {
                        name = userDoc.getString("name") ?: name
                        android.util.Log.d("AuthRepositoryImpl", "Step 3: Firestore doc found, name: $name")
                    }
                } catch (e: Exception) {
                    android.util.Log.e("AuthRepositoryImpl", "Firestore fetch failed, continuing with default name", e)
                }
                
                val tokenResult = firebaseUser.getIdToken(true).await()
                preferenceManager.saveUser(
                    id = firebaseUser.uid,
                    name = name,
                    email = email,
                    authToken = tokenResult.token
                )
                Resource.Success(Unit)
            } else {
                Resource.Error("Login failed: User null")
            }
        } catch (e: Exception) {
            android.util.Log.e("AuthRepositoryImpl", "Login error: ${e.message}", e)
            Resource.Error(e.localizedMessage ?: "An unknown error occurred")
        }
    }

    override suspend fun googleSignIn(idToken: String): Resource<Unit> {
        if (!NetworkUtils.isNetworkAvailable(context)) {
            return Resource.Error("No internet connection")
        }
        return try {
            android.util.Log.d("AuthRepositoryImpl", "Step 1: Google Sign In with token")
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val result = auth.signInWithCredential(credential).await()
            val firebaseUser = result.user
            
            if (firebaseUser != null) {
                android.util.Log.d("AuthRepositoryImpl", "Step 2: Google Auth successful, checking Firestore")
                val name = firebaseUser.displayName ?: "User"
                val email = firebaseUser.email ?: ""
                
                try {
                    val userDoc = firestore.collection("users").document(firebaseUser.uid).get().await()
                    if (!userDoc.exists()) {
                        android.util.Log.d("AuthRepositoryImpl", "Step 3: Creating new user in Firestore")
                        val user = User(
                            id = firebaseUser.uid,
                            name = name,
                            email = email,
                            interests = emptyList()
                        )
                        firestore.collection("users").document(firebaseUser.uid).set(user).await()
                    } else {
                        android.util.Log.d("AuthRepositoryImpl", "Step 3: User already exists in Firestore")
                    }
                } catch (e: Exception) {
                    android.util.Log.e("AuthRepositoryImpl", "Firestore check/create failed during Google Sign-In", e)
                    // We continue anyway because the Auth was successful
                }

                val tokenResult = firebaseUser.getIdToken(true).await()
                preferenceManager.saveUser(
                    id = firebaseUser.uid,
                    name = name,
                    email = email,
                    authToken = tokenResult.token
                )
                Resource.Success(Unit)
            } else {
                Resource.Error("Google Sign In failed: User null")
            }
        } catch (e: Exception) {
            android.util.Log.e("AuthRepositoryImpl", "Google Sign In error: ${e.message}", e)
            Resource.Error(e.localizedMessage ?: "An unknown error occurred")
        }
    }

    override suspend fun signUp(name: String, email: String, password: String): Resource<Unit> {
        if (!NetworkUtils.isNetworkAvailable(context)) {
            return Resource.Error("No internet connection")
        }
        return try {
            android.util.Log.d("AuthRepositoryImpl", "Step 1: Creating user $email")
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val firebaseUser = result.user
            
            if (firebaseUser != null) {
                android.util.Log.d("AuthRepositoryImpl", "Step 2: Auth created, saving to Firestore")
                try {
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
                    android.util.Log.d("AuthRepositoryImpl", "Step 3: Firestore save successful")
                } catch (e: Exception) {
                    android.util.Log.e("AuthRepositoryImpl", "Firestore save failed during SignUp", e)
                    // Even if firestore fails, the account is created in Auth
                }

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
            android.util.Log.e("AuthRepositoryImpl", "SignUp error: ${e.message}", e)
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
            android.util.Log.e("AuthRepositoryImpl", "Login error: ${e.message}", e)
            Resource.Error(e.localizedMessage ?: "An unknown error occurred")
        }
    }

    override fun getUserId(): Flow<String?> = preferenceManager.userId
    override fun getUserName(): Flow<String?> = preferenceManager.userName
}
