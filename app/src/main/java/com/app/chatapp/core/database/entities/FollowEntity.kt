package com.app.chatapp.core.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "follows")
data class FollowEntity(
    @PrimaryKey val id: String, // followerId_followingId
    val followerId: String,
    val followingId: String,
    val timestamp: Long = System.currentTimeMillis()
)
