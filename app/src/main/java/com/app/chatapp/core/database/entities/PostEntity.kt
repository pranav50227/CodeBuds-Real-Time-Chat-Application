package com.app.chatapp.core.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "posts")
data class PostEntity(
    @PrimaryKey val id: String,
    val authorId: String,
    val authorName: String,
    val authorImageUrl: String?,
    val content: String,
    val imageUrl: String?,
    val tags: String, // Stored as comma-separated string or use a converter
    val timestamp: Long,
    val likesCount: Int,
    val commentsCount: Int
)
