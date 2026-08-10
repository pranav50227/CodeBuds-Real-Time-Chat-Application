package com.app.chatapp.data.repository

import com.app.chatapp.core.database.dao.ChatDao
import com.app.chatapp.core.database.dao.ChatQueryLinkDao
import com.app.chatapp.core.database.dao.MessageDao
import com.app.chatapp.core.database.dao.QueryDao
import com.app.chatapp.core.database.entities.ChatEntity
import com.app.chatapp.core.database.entities.ChatQueryLinkEntity
import com.app.chatapp.core.database.entities.MessageEntity
import com.app.chatapp.core.database.entities.QueryEntity
import com.app.chatapp.domain.model.QueryBud
import com.app.chatapp.domain.model.MessageStatus
import com.app.chatapp.core.database.PreferenceManager
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class QueryRepository(
    private val queryDao: QueryDao,
    private val chatDao: ChatDao,
    private val messageDao: MessageDao,
    private val chatQueryLinkDao: ChatQueryLinkDao,
    private val preferenceManager: PreferenceManager
) {
    private val firestore = FirebaseFirestore.getInstance()

    val queries: Flow<List<QueryBud>> = queryDao.getQueries().map { entities ->
        entities.map { it.toDomain() }
    }

    suspend fun refreshQueries(): com.app.chatapp.core.utils.Resource<Unit> {
        android.util.Log.d("QueryRepository", "refreshQueries: Starting refresh")
        return try {
            val interests = preferenceManager.userInterests.firstOrNull()?.toList() ?: emptyList()
            val userId = preferenceManager.userId.firstOrNull() ?: return com.app.chatapp.core.utils.Resource.Error("User not logged in")
            android.util.Log.d("QueryRepository", "refreshQueries: Interests: $interests")

            val query = if (interests.isNotEmpty()) {
                firestore.collection("queries")
                    .whereArrayContainsAny("tags", interests)
                    .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
            } else {
                firestore.collection("queries")
                    .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
            }

            val snapshot = query.get().await()
            android.util.Log.d("QueryRepository", "refreshQueries: Received ${snapshot.size()} queries")
            
            val queryEntities = snapshot.documents.mapNotNull { doc ->
                try {
                    val data = doc.data ?: return@mapNotNull null
                    val authorId = data["authorId"] as? String ?: ""
                    if (authorId == userId) return@mapNotNull null

                    QueryEntity(
                        id = doc.id,
                        content = data["content"] as? String ?: "",
                        imageUrl = data["imageUrl"] as? String,
                        authorId = authorId,
                        authorName = data["authorName"] as? String ?: "Anonymous",
                        timestamp = data["timestamp"] as? Long ?: 0L
                    )
                } catch (e: Exception) {
                    android.util.Log.e("QueryRepository", "Error parsing query doc ${doc.id}: ${e.message}")
                    null
                }
            }

            queryDao.deleteAllQueries()
            if (queryEntities.isNotEmpty()) {
                queryDao.insertQueries(queryEntities)
                android.util.Log.d("QueryRepository", "refreshQueries: Synced ${queryEntities.size} to Room")
            }
            com.app.chatapp.core.utils.Resource.Success(Unit)
        } catch (e: Exception) {
            android.util.Log.e("QueryRepository", "Error refreshing queries: ${e.message}", e)
            com.app.chatapp.core.utils.Resource.Error(e.localizedMessage ?: "Unknown error")
        }
    }

    suspend fun sendQuery(content: String, imageUrl: String?, tags: List<String>): Boolean {
        android.util.Log.d("QueryRepository", "sendQuery: Sending query with content length ${content.length}")
        return try {
            val userId = preferenceManager.userId.firstOrNull() ?: return false
            val userName = preferenceManager.userName.firstOrNull() ?: "Anonymous"

            val queryMap = hashMapOf(
                "authorId" to userId,
                "authorName" to userName,
                "content" to content,
                "imageUrl" to imageUrl,
                "tags" to tags,
                "timestamp" to System.currentTimeMillis()
            )

            firestore.collection("queries").add(queryMap).await()
            android.util.Log.d("QueryRepository", "sendQuery: Successfully pushed to Firestore")
            true
        } catch (e: Exception) {
            android.util.Log.e("QueryRepository", "sendQuery: Firestore push failed: ${e.message}", e)
            false
        }
    }

    suspend fun replyToQuery(queryBud: QueryBud): String? {
        android.util.Log.d("QueryRepository", "replyToQuery: Replying to query ${queryBud.id}")
        return try {
            val currentUserId = preferenceManager.userId.firstOrNull() ?: return null
            val currentUserName = preferenceManager.userName.firstOrNull() ?: "User"

            val existingChat = chatDao.getChatByUsers(currentUserId, queryBud.authorId)
            val chatId = existingChat?.id ?: UUID.randomUUID().toString()

            // 1. Link query and chat locally
            try {
                chatQueryLinkDao.insertLink(ChatQueryLinkEntity(chatId, queryBud.id))

                // 2. Create the first message (the query content)
                val firstMessageId = "query_${queryBud.id}"
                val firstMessage = MessageEntity(
                    id = firstMessageId,
                    chatId = chatId,
                    senderId = queryBud.authorId,
                    content = queryBud.content,
                    timestamp = queryBud.timestamp,
                    status = MessageStatus.SENT,
                    isFromMe = false,
                    imageUrl = queryBud.imageUrl
                )
                messageDao.insertMessage(firstMessage)
                android.util.Log.d("QueryRepository", "replyToQuery: Local state updated")
            } catch (e: Exception) {
                android.util.Log.e("QueryRepository", "replyToQuery: Local DB update failed: ${e.message}")
            }

            // 3. Sync to Firestore (Loose Bound)
            try {
                val chatData = hashMapOf(
                    "id" to chatId,
                    "participants" to listOf(currentUserId, queryBud.authorId),
                    "participantNames" to mapOf(
                        currentUserId to currentUserName,
                        queryBud.authorId to queryBud.authorName
                    ),
                    "lastMessage" to queryBud.content,
                    "timestamp" to queryBud.timestamp,
                    "isGroup" to false
                )
                firestore.collection("chats").document(chatId).set(chatData).await()
                
                // 4. Also upload the first message to Firestore
                val firstMessageId = "query_${queryBud.id}"
                val firstMessageSync = MessageEntity(
                    id = firstMessageId,
                    chatId = chatId,
                    senderId = queryBud.authorId,
                    content = queryBud.content,
                    timestamp = queryBud.timestamp,
                    status = MessageStatus.SENT,
                    isFromMe = false,
                    imageUrl = queryBud.imageUrl
                )
                firestore.collection("chats").document(chatId)
                    .collection("messages").document(firstMessageId)
                    .set(firstMessageSync).await()
                android.util.Log.d("QueryRepository", "replyToQuery: Successfully synced to Firestore")
            } catch (e: Exception) {
                android.util.Log.e("QueryRepository", "replyToQuery: Firestore sync failed: ${e.message}")
            }

            queryDao.deleteQuery(queryBud.id)

            chatId
        } catch (e: Exception) {
            android.util.Log.e("QueryRepository", "replyToQuery: Critical failure: ${e.message}", e)
            null
        }
    }

    private fun QueryEntity.toDomain() = QueryBud(
        id = id,
        content = content,
        imageUrl = imageUrl,
        authorId = authorId,
        authorName = authorName,
        timestamp = timestamp
    )
}
