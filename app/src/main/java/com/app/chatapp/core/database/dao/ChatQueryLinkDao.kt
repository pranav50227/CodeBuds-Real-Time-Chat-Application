package com.app.chatapp.core.database.dao

import androidx.room.*
import com.app.chatapp.core.database.entities.ChatQueryLinkEntity

@Dao
interface ChatQueryLinkDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLink(link: ChatQueryLinkEntity)

    @Query("SELECT chatId FROM chat_query_links WHERE queryId = :queryId LIMIT 1")
    suspend fun getChatIdForQuery(queryId: String): String?
}
