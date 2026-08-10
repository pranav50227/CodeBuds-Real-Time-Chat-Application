package com.app.chatapp.data.repository

import com.app.chatapp.core.database.dao.FollowDao
import com.app.chatapp.core.database.dao.NotificationDao
import com.app.chatapp.core.database.entities.FollowEntity
import com.app.chatapp.core.database.entities.NotificationEntity
import com.app.chatapp.domain.model.Notification
import com.app.chatapp.domain.model.NotificationType
import com.app.chatapp.core.database.PreferenceManager
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class NotificationRepository(
    private val notificationDao: NotificationDao,
    private val followDao: FollowDao,
    private val preferenceManager: PreferenceManager
) {
    private val firestore = FirebaseFirestore.getInstance()
    private val gson = Gson()
    private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val notifications: Flow<List<Notification>> = notificationDao.getNotifications().map { entities ->
        entities.map { it.toDomain() }
    }

    suspend fun refreshNotifications(): com.app.chatapp.core.utils.Resource<Unit> {
        android.util.Log.d("NotificationRepo", "refreshNotifications: Starting")
        return try {
            val userId = preferenceManager.userId.firstOrNull() ?: return com.app.chatapp.core.utils.Resource.Error("User not logged in")
            val snapshot = firestore.collection("users").document(userId)
                .collection("notifications")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get().await()

            android.util.Log.d("NotificationRepo", "refreshNotifications: Fetched ${snapshot.size()} notifications")
            val entities = snapshot.documents.mapNotNull { doc ->
                try {
                    val data = doc.data ?: return@mapNotNull null
                    NotificationEntity(
                        id = doc.id,
                        type = data["type"] as? String ?: NotificationType.FOLLOW.name,
                        fromUserId = data["fromUserId"] as? String ?: "",
                        fromUserName = data["fromUserName"] as? String ?: "",
                        fromUserImageUrl = data["fromUserImageUrl"] as? String,
                        timestamp = data["timestamp"] as? Long ?: 0L,
                        isRead = data["isRead"] as? Boolean ?: false,
                        extraData = gson.toJson(data["extraData"] as? Map<*, *> ?: emptyMap<String, String>())
                    )
                } catch (e: Exception) {
                    android.util.Log.e("NotificationRepo", "Error parsing notification ${doc.id}: ${e.message}")
                    null
                }
            }
            if (entities.isNotEmpty()) {
                notificationDao.insertNotifications(entities)
                android.util.Log.d("NotificationRepo", "refreshNotifications: Synced ${entities.size} to Room")
            }
            com.app.chatapp.core.utils.Resource.Success(Unit)
        } catch (e: Exception) {
            android.util.Log.e("NotificationRepository", "Error refreshing notifications: ${e.message}", e)
            com.app.chatapp.core.utils.Resource.Error(e.localizedMessage ?: "Unknown error")
        }
    }

    suspend fun followUser(targetUserId: String, targetUserName: String, targetUserImageUrl: String?) {
        android.util.Log.d("NotificationRepo", "followUser: Target $targetUserId")
        try {
            val currentUserId = preferenceManager.userId.firstOrNull() ?: return
            val currentUserName = preferenceManager.userName.firstOrNull() ?: "Anonymous"
            
            // 1. Update Local DB first (Optimistic)
            try {
                followDao.insertFollow(FollowEntity(
                    id = "${currentUserId}_${targetUserId}",
                    followerId = currentUserId,
                    followingId = targetUserId
                ))
            } catch (e: Exception) {
                android.util.Log.e("NotificationRepo", "followUser: Local DB failed: ${e.message}")
            }

            // 2. Update Firestore: Add to current user's following
            val followData = hashMapOf(
                "followerId" to currentUserId,
                "followingId" to targetUserId,
                "timestamp" to System.currentTimeMillis()
            )
            
            try {
                firestore.collection("follows")
                    .document("${currentUserId}_${targetUserId}")
                    .set(followData).await()
                android.util.Log.d("NotificationRepo", "followUser: Firestore follow set")

                // 3. Update Firestore: Send notification to target user
                val notificationData = hashMapOf(
                    "type" to NotificationType.FOLLOW.name,
                    "fromUserId" to currentUserId,
                    "fromUserName" to currentUserName,
                    "fromUserImageUrl" to null, // Add if available
                    "timestamp" to System.currentTimeMillis(),
                    "isRead" to false,
                    "extraData" to emptyMap<String, String>()
                )
                firestore.collection("users").document(targetUserId)
                    .collection("notifications").add(notificationData).await()
                android.util.Log.d("NotificationRepo", "followUser: Firestore notification sent")
            } catch (e: Exception) {
                android.util.Log.e("NotificationRepo", "followUser: Firestore sync failed: ${e.message}")
            }
        } catch (e: Exception) {
            android.util.Log.e("NotificationRepo", "followUser: Critical failure: ${e.message}", e)
        }
    }

    suspend fun markAsRead(notificationId: String) {
        notificationDao.markAsRead(notificationId)
        // Optionally update Firestore
    }

    private fun NotificationEntity.toDomain(): Notification {
        val type = try { NotificationType.valueOf(type) } catch (e: Exception) { NotificationType.FOLLOW }
        val extraDataMap: Map<String, String> = gson.fromJson(extraData, object : TypeToken<Map<String, String>>() {}.type)
        return Notification(
            id = id,
            type = type,
            fromUserId = fromUserId,
            fromUserName = fromUserName,
            fromUserImageUrl = fromUserImageUrl,
            timestamp = timestamp,
            isRead = isRead,
            extraData = extraDataMap
        )
    }
}
