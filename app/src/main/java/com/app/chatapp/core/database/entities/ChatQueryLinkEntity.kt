package com.app.chatapp.core.database.entities

import androidx.room.Entity

@Entity(tableName = "chat_query_links", primaryKeys = ["chatId", "queryId"])
data class ChatQueryLinkEntity(
    val chatId: String,
    val queryId: String
)
