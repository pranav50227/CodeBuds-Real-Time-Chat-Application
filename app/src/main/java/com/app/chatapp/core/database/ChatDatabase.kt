package com.app.chatapp.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.app.chatapp.core.database.dao.ChatDao
import com.app.chatapp.core.database.dao.ChatQueryLinkDao
import com.app.chatapp.core.database.dao.FollowDao
import com.app.chatapp.core.database.dao.MessageDao
import com.app.chatapp.core.database.dao.NotificationDao
import com.app.chatapp.core.database.dao.PostDao
import com.app.chatapp.core.database.dao.QueryDao
import com.app.chatapp.core.database.entities.ChatEntity
import com.app.chatapp.core.database.entities.ChatQueryLinkEntity
import com.app.chatapp.core.database.entities.FollowEntity
import com.app.chatapp.core.database.entities.MessageEntity
import com.app.chatapp.core.database.entities.NotificationEntity
import com.app.chatapp.core.database.entities.PostEntity
import com.app.chatapp.core.database.entities.QueryEntity

@Database(
    entities = [
        ChatEntity::class, 
        MessageEntity::class, 
        PostEntity::class, 
        FollowEntity::class, 
        NotificationEntity::class,
        QueryEntity::class,
        ChatQueryLinkEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class ChatDatabase : RoomDatabase() {
    abstract fun chatDao(): ChatDao
    abstract fun messageDao(): MessageDao
    abstract fun postDao(): PostDao
    abstract fun followDao(): FollowDao
    abstract fun notificationDao(): NotificationDao
    abstract fun queryDao(): QueryDao
    abstract fun chatQueryLinkDao(): ChatQueryLinkDao

    companion object {
        @Volatile
        private var INSTANCE: ChatDatabase? = null

        fun getDatabase(context: Context): ChatDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ChatDatabase::class.java,
                    "chat_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
