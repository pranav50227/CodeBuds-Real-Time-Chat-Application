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
        return try {
            val interests = preferenceManager.userInterests.firstOrNull()?.toList() ?: emptyList()
            
            val query = if (interests.isNotEmpty()) {
                firestore.collection("posts")
                    .whereArrayContainsAny("tags", interests)
                    .orderBy("timestamp", Query.Direction.DESCENDING)
            } else {
                firestore.collection("posts")
                    .orderBy("timestamp", Query.Direction.DESCENDING)
            }

            val snapshot = query.get().await()
            val postEntities = snapshot.documents.mapNotNull { doc ->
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
            }

            postDao.deleteAllPosts()
            if (postEntities.isNotEmpty()) {
                postDao.insertPosts(postEntities)
            }
            com.app.chatapp.core.utils.Resource.Success(Unit)
        } catch (e: Exception) {
            android.util.Log.e("PostRepository", "Error refreshing posts: ${e.message}", e)
            com.app.chatapp.core.utils.Resource.Error(e.localizedMessage ?: "Unknown error")
        }
    }

    suspend fun createPost(content: String, imageUrl: String?, tags: List<String>): Boolean {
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

            val docRef = firestore.collection("posts").add(postMap).await()
            
            // Immediately sync to local DB for responsiveness
            val newPostEntity = PostEntity(
                id = docRef.id,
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
            true
        } catch (e: Exception) {
            e.printStackTrace()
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
