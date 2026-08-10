package com.app.chatapp.data.repository

import com.app.chatapp.core.database.dao.ChatDao
import com.app.chatapp.core.database.dao.MessageDao
import com.app.chatapp.core.database.entities.ChatEntity
import com.app.chatapp.core.database.entities.MessageEntity
import com.app.chatapp.domain.model.Chat
import com.app.chatapp.domain.model.Message
import com.app.chatapp.core.database.PreferenceManager
import com.app.chatapp.domain.model.MessageStatus
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class ChatRepository(
    private val chatDao: ChatDao,
    private val messageDao: MessageDao,
    private val preferenceManager: PreferenceManager
) {
    private val firestore = FirebaseFirestore.getInstance()
    private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    
    private var currentUserId: String? = null

    init {
        repositoryScope.launch {
            preferenceManager.userId.collect { id ->
                currentUserId = id
            }
        }
    }

    val activeChats: Flow<List<Chat>> = chatDao.getActiveChats().map { entities ->
        entities.map { it.toDomain() }
    }

    val archivedChats: Flow<List<Chat>> = chatDao.getArchivedChats().map { entities ->
        entities.map { it.toDomain() }
    }

    /**
     * Observe messages from Room DB (Single Source of Truth)
     */
    fun observeMessages(chatId: String): Flow<List<Message>> = 
        messageDao.getMessagesForChat(chatId).map { entities ->
            entities.map { it.toDomain() }
        }

    suspend fun sendMessage(message: Message) {
        android.util.Log.d("ChatRepository", "sendMessage: Sending message to chat ${message.chatId}")
        
        // 1. Save to Local Room DB immediately (Single Source of Truth)
        try {
            messageDao.insertMessage(message.toEntity())
            
            // 2. Update local chat metadata for the list view
            val chat = chatDao.getChatById(message.chatId)
            chat?.let {
                chatDao.updateChat(it.copy(
                    lastMessage = message.content,
                    timestamp = message.timestamp,
                    lastMessageStatus = message.status
                ))
            }
            android.util.Log.d("ChatRepository", "sendMessage: Saved to local DB")
        } catch (e: Exception) {
            android.util.Log.e("ChatRepository", "sendMessage: Local DB update failed: ${e.message}")
        }

        // 3. Sync to Firebase Firestore (Loose Bound - Failure here doesn't break local state)
        try {
            // Update the message
            firestore.collection("chats")
                .document(message.chatId)
                .collection("messages")
                .document(message.id)
                .set(message)
                .await()

            // Update the parent chat document with latest info
            firestore.collection("chats")
                .document(message.chatId)
                .update(
                    "lastMessage", message.content,
                    "timestamp", message.timestamp
                ).await()
            android.util.Log.d("ChatRepository", "sendMessage: Successfully synced to Firestore")
        } catch (e: Exception) {
            android.util.Log.e("ChatRepository", "sendMessage: Firestore sync failed: ${e.message}. Message will be sent later or remains local.")
            // Note: In a production app, we'd add a 'syncPending' flag here to retry later
        }
    }

    /**
     * Listens to Firestore for new messages and syncs them to Room.
     * The UI stays reactive by observing Room, not Firestore directly.
     */
    fun startRealtimeSync(chatId: String): Flow<Unit> = callbackFlow {
        android.util.Log.d("ChatRepository", "startRealtimeSync: Starting sync for $chatId")
        val listener = firestore.collection("chats")
            .document(chatId)
            .collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    android.util.Log.e("ChatRepository", "startRealtimeSync: Snapshot listener error: ${error.message}")
                    return@addSnapshotListener
                }
                
                snapshot?.let { querySnapshot ->
                    android.util.Log.d("ChatRepository", "startRealtimeSync: Received ${querySnapshot.size()} documents from Firestore")
                    val messages = querySnapshot.documents.mapNotNull { doc ->
                        try {
                            mapDocumentToMessage(doc.id, chatId, doc.data)
                        } catch (e: Exception) {
                            android.util.Log.e("ChatRepository", "Error parsing message doc: ${doc.id}")
                            null
                        }
                    }
                    
                    // Sync incoming messages to Room
                    repositoryScope.launch {
                        try {
                            messages.forEach { msg ->
                                messageDao.insertMessage(msg.toEntity())
                            }
                            
                            // Also update the chat's last message if there's a new one
                            if (messages.isNotEmpty()) {
                                val lastMsg = messages.last()
                                val chat = chatDao.getChatById(chatId)
                                chat?.let {
                                    if (lastMsg.timestamp > it.timestamp) {
                                        chatDao.updateChat(it.copy(
                                            lastMessage = lastMsg.content,
                                            timestamp = lastMsg.timestamp,
                                            lastMessageStatus = lastMsg.status
                                        ))
                                    }
                                }
                            }
                        } catch (e: Exception) {
                            android.util.Log.e("ChatRepository", "Error syncing messages to Room: ${e.message}")
                        }
                    }
                }
            }
        awaitClose { 
            android.util.Log.d("ChatRepository", "startRealtimeSync: Closing sync for $chatId")
            listener.remove() 
        }
    }

    private fun mapDocumentToMessage(id: String, chatId: String, data: Map<String, Any>?): Message? {
        if (data == null) return null
        val senderId = data["senderId"] as? String ?: ""
        return Message(
            id = id,
            chatId = chatId,
            senderId = senderId,
            content = data["content"] as? String ?: "",
            timestamp = data["timestamp"] as? Long ?: 0L,
            status = MessageStatus.valueOf(data["status"] as? String ?: "SENT"),
            isFromMe = senderId == currentUserId,
            imageUrl = data["imageUrl"] as? String
        )
    }

    suspend fun toggleArchive(chatId: String, isArchived: Boolean) {
        chatDao.updateArchivedStatus(chatId, isArchived)
    }

    suspend fun insertInitialChats(chats: List<Chat>) {
        chatDao.insertChats(chats.map { it.toEntity() })
    }

    // Mappers
    private fun ChatEntity.toDomain() = Chat(
        id = id,
        name = name,
        lastMessage = lastMessage,
        timestamp = timestamp,
        unreadCount = unreadCount,
        imageUrl = imageUrl,
        isGroup = isGroup,
        lastMessageStatus = lastMessageStatus,
        isArchived = isArchived
    )

    private fun Chat.toEntity() = ChatEntity(
        id = id,
        name = name,
        lastMessage = lastMessage,
        timestamp = timestamp,
        unreadCount = unreadCount,
        imageUrl = imageUrl,
        isGroup = isGroup,
        lastMessageStatus = lastMessageStatus,
        isArchived = isArchived
    )

    private fun MessageEntity.toDomain() = Message(
        id = id,
        chatId = chatId,
        senderId = senderId,
        content = content,
        timestamp = timestamp,
        status = status,
        isFromMe = isFromMe,
        imageUrl = imageUrl
    )

    private fun Message.toEntity() = MessageEntity(
        id = id,
        chatId = chatId,
        senderId = senderId,
        content = content,
        timestamp = timestamp,
        status = status,
        isFromMe = isFromMe,
        imageUrl = imageUrl
    )
}
