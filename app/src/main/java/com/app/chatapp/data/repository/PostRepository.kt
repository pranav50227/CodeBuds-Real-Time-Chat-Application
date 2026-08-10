package com.app.chatapp.data.repository

import com.app.chatapp.core.database.dao.PostDao
import com.app.chatapp.core.database.entities.PostEntity
import com.app.chatapp.domain.model.Post
import com.app.chatapp.core.database.PreferenceManager
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class PostRepository(
    private val postDao: PostDao,
    private val preferenceManager: PreferenceManager
) {
    private val firestore = FirebaseFirestore.getInstance()
    private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /**
     * Observe posts from Room DB.
     */
    val posts: Flow<List<Post>> = postDao.getPosts().map { entities ->
        entities.map { it.toDomain() }
    }

    /**
     * Fetches posts from Firestore based on user interests and syncs to Room.
     */
    suspend fun refreshPosts(): com.app.chatapp.core.utils.Resource<Unit> {
        android.util.Log.d("PostRepository", "refreshPosts: Starting refresh")
        return try {
            val interests = preferenceManager.userInterests.firstOrNull()?.toList() ?: emptyList()
            android.util.Log.d("PostRepository", "refreshPosts: User interests: $interests")
            
            val query = if (interests.isNotEmpty()) {
                firestore.collection("posts")
                    .whereArrayContainsAny("tags", interests)
                    .orderBy("timestamp", Query.Direction.DESCENDING)
            } else {
                firestore.collection("posts")
                    .orderBy("timestamp", Query.Direction.DESCENDING)
            }

            val snapshot = query.get().await()
            android.util.Log.d("PostRepository", "refreshPosts: Received ${snapshot.size()} posts from Firestore")
            
            val postEntities = snapshot.documents.mapNotNull { doc ->
                try {
                    val data = doc.data ?: return@mapNotNull null
                    PostEntity(
                        id = doc.id,
                        authorId = data["authorId"] as? String ?: "",
                        authorName = data["authorName"] as? String ?: "",
                        authorImageUrl = data["authorImageUrl"] as? String,
                        content = data["content"] as? String ?: "",
                        imageUrl = data["imageUrl"] as? String,
                        tags = (data["tags"] as? List<*>)?.joinToString(",") ?: "",
                        timestamp = data["timestamp"] as? Long ?: 0L,
                        likesCount = (data["likesCount"] as? Long)?.toInt() ?: 0,
                        commentsCount = (data["commentsCount"] as? Long)?.toInt() ?: 0
                    )
                } catch (e: Exception) {
                    android.util.Log.e("PostRepository", "Error parsing post ${doc.id}: ${e.message}")
                    null
                }
            }

            postDao.deleteAllPosts()
            if (postEntities.isNotEmpty()) {
                postDao.insertPosts(postEntities)
                android.util.Log.d("PostRepository", "refreshPosts: Successfully synced ${postEntities.size} posts to Room")
            }
            com.app.chatapp.core.utils.Resource.Success(Unit)
        } catch (e: Exception) {
            android.util.Log.e("PostRepository", "Error refreshing posts: ${e.message}", e)
            com.app.chatapp.core.utils.Resource.Error(e.localizedMessage ?: "Unknown error")
        }
    }

    suspend fun createPost(content: String, imageUrl: String?, tags: List<String>): Boolean {
        android.util.Log.d("PostRepository", "createPost: Creating post with content length ${content.length}")
        return try {
            val userId = preferenceManager.userId.firstOrNull() ?: ""
            val userName = preferenceManager.userName.firstOrNull() ?: "Anonymous"
            // Use placeholders for profile picture if not available
            val authorImageUrl = null 

            val postMap = hashMapOf(
                "authorId" to userId,
                "authorName" to userName,
                "authorImageUrl" to authorImageUrl,
                "content" to content,
                "imageUrl" to imageUrl,
                "tags" to tags,
                "timestamp" to System.currentTimeMillis(),
                "likesCount" to 0,
                "commentsCount" to 0
            )

            // Step 1: Save to local DB first for immediate UI update (Optimistic UI)
            val tempId = java.util.UUID.randomUUID().toString()
            val newPostEntity = PostEntity(
                id = tempId,
                authorId = userId,
                authorName = userName,
                authorImageUrl = authorImageUrl,
                content = content,
                imageUrl = imageUrl,
                tags = tags.joinToString(","),
                timestamp = postMap["timestamp"] as Long,
                likesCount = 0,
                commentsCount = 0
            )
            postDao.insertPosts(listOf(newPostEntity))
            android.util.Log.d("PostRepository", "createPost: Saved to local DB (Optimistic)")

            // Step 2: Push to Firestore
            try {
                val docRef = firestore.collection("posts").add(postMap).await()
                android.util.Log.d("PostRepository", "createPost: Successfully pushed to Firestore with ID: ${docRef.id}")
                
                // Update the local entry with the real Firestore ID
                postDao.deletePostById(tempId)
                postDao.insertPosts(listOf(newPostEntity.copy(id = docRef.id)))
            } catch (e: Exception) {
                android.util.Log.e("PostRepository", "Firestore push failed, post remains local-only for now", e)
                // We return true because it's at least in the local DB
            }
            
            true
        } catch (e: Exception) {
            android.util.Log.e("PostRepository", "createPost: Critical failure: ${e.message}", e)
            false
        }
    }

    private fun PostEntity.toDomain() = Post(
        id = id,
        authorId = authorId,
        authorName = authorName,
        authorImageUrl = authorImageUrl,
        content = content,
        imageUrl = imageUrl,
        tags = if (tags.isEmpty()) emptyList() else tags.split(","),
        timestamp = timestamp,
        likesCount = likesCount,
        commentsCount = commentsCount
    )
}
