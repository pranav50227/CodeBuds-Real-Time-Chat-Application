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

    suspend fun refreshQueries() {
        try {
            val interests = preferenceManager.userInterests.firstOrNull()?.toList() ?: emptyList()
            val userId = preferenceManager.userId.firstOrNull() ?: return

            val query = if (interests.isNotEmpty()) {
                firestore.collection("queries")
                    .whereArrayContainsAny("tags", interests)
                    .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
            } else {
                firestore.collection("queries")
                    .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
            }

            val snapshot = query.get().await()
            val queryEntities = snapshot.documents.mapNotNull { doc ->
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
            }

            queryDao.deleteAllQueries()
            if (queryEntities.isNotEmpty()) {
                queryDao.insertQueries(queryEntities)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun sendQuery(content: String, imageUrl: String?, tags: List<String>): Boolean {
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
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun replyToQuery(queryBud: QueryBud): String? {
        return try {
            val currentUserId = preferenceManager.userId.firstOrNull() ?: return null

            val existingChat = chatDao.getChatByUsers(currentUserId, queryBud.authorId)
            val chatId = existingChat?.id ?: UUID.randomUUID().toString()

            // Link query and chat
            chatQueryLinkDao.insertLink(ChatQueryLinkEntity(chatId, queryBud.id))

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
            
            queryDao.deleteQuery(queryBud.id)

            chatId
        } catch (e: Exception) {
            e.printStackTrace()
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
