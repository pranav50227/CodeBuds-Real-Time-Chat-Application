package com.app.chatapp.core.database.dao

import androidx.room.*
import com.app.chatapp.core.database.entities.ChatEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ChatDao {
    @Query("SELECT * FROM chats WHERE isArchived = 0 ORDER BY timestamp DESC")
    fun getActiveChats(): Flow<List<ChatEntity>>

    @Query("SELECT * FROM chats WHERE isArchived = 1 ORDER BY timestamp DESC")
    fun getArchivedChats(): Flow<List<ChatEntity>>

    @Query("SELECT * FROM chats WHERE id = :chatId")
    suspend fun getChatById(chatId: String): ChatEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChats(chats: List<ChatEntity>)

    @Update
    suspend fun updateChat(chat: ChatEntity)

    @Query("UPDATE chats SET isArchived = :isArchived WHERE id = :chatId")
    suspend fun updateArchivedStatus(chatId: String, isArchived: Boolean)

    @Query("SELECT * FROM chats WHERE id IN (SELECT chatId FROM messages WHERE senderId = :user1Id OR senderId = :user2Id GROUP BY chatId HAVING COUNT(DISTINCT senderId) = 2) LIMIT 1")
    suspend fun getChatByUsers(user1Id: String, user2Id: String): ChatEntity?
}
