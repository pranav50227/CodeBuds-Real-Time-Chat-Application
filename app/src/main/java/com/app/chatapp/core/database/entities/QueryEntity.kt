package com.app.chatapp.core.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "queries")
data class QueryEntity(
    @PrimaryKey val id: String,
    val content: String,
    val imageUrl: String?,
    val authorId: String,
    val authorName: String,
    val timestamp: Long
)
