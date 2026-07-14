package com.app.chatapp.core.utils

import com.app.chatapp.domain.model.Chat
import com.app.chatapp.domain.model.Comment
import com.app.chatapp.domain.model.Message
import com.app.chatapp.domain.model.MessageStatus
import com.app.chatapp.domain.model.Post
import com.app.chatapp.domain.model.User

object SampleData {
    val currentUser = User(
        id = "me",
        name = "John Doe",
        email = "john@example.com",
        profileImageUrl = null,
        isOnline = true,
        interests = listOf("KOTLIN", "ANDROID SDK")
    )
    
    val userPhrase = "Always coding, always learning 🚀"

    val posts = listOf(
        Post(
            id = "1",
            userId = "1",
            userName = "Alice",
            title = "Mastering Kotlin Coroutines",
            content = "Coroutines are a powerful feature in Kotlin for asynchronous programming. They allow you to write non-blocking code that looks like synchronous code.",
            imageUrl = "https://images.unsplash.com/photo-1517694712202-14dd9538aa97",
            likesCount = 42,
            commentsCount = 5,
            timestamp = System.currentTimeMillis() - 3600000
        ),
        Post(
            id = "2",
            userId = "2",
            userName = "Bob",
            title = "Jetpack Compose Tutorial",
            content = "Learn how to build modern UIs with Jetpack Compose. It's the future of Android development!",
            youtubeUrl = "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
            youtubeThumbnailUrl = "https://img.youtube.com/vi/dQw4w9WgXcQ/0.jpg",
            likesCount = 128,
            commentsCount = 12,
            timestamp = System.currentTimeMillis() - 7200000
        )
    )

    val comments = listOf(
        Comment(
            id = "c1",
            postId = "1",
            userId = "2",
            userName = "Bob",
            content = "Great explanation! Coroutines really simplified my code.",
            timestamp = System.currentTimeMillis() - 1800000
        )
    )

    val users = listOf(
        User("1", "Alice", "alice@example.com", null, true, listOf("KOTLIN")),
        User("2", "Bob", "bob@example.com", null, false, listOf("JAVA")),
        User("3", "Charlie", "charlie@example.com", null, true, listOf("PYTHON")),
        User("4", "Android Group", "group@example.com", null, false, listOf("DART"))
    )

    val chats = listOf(
        // Normal Chats
        Chat(
            id = "1",
            name = "Alice",
            lastMessage = "Hey, how are you?",
            timestamp = System.currentTimeMillis(),
            unreadCount = 2,
            lastMessageStatus = MessageStatus.SEEN,
            isArchived = false,
            isQuery = false
        ),
        Chat(
            id = "2",
            name = "Bob",
            lastMessage = "See you tomorrow!",
            timestamp = System.currentTimeMillis() - 3600000,
            lastMessageStatus = MessageStatus.RECEIVED,
            isArchived = false,
            isQuery = false
        ),
        
        // Active Queries (Asked by current user)
        Chat(
            id = "q_asked_1",
            name = "KMP Helper",
            lastMessage = "Anyone knows how to setup KMP with Cocoapods?",
            timestamp = System.currentTimeMillis() - 600000,
            isQuery = true,
            isOutgoing = true,
            messageCount = 1,
            lastMessageStatus = MessageStatus.SENT
        ),
        
        // Resolved Queries (Answered by current user - originally from Find Buds)
        Chat(
            id = "q_answered_1",
            name = "Android Newbie",
            lastMessage = "Thanks! The navigation is working perfectly now.",
            timestamp = System.currentTimeMillis() - 1200000,
            isQuery = true,
            isOutgoing = false,
            messageCount = 4,
            lastMessageStatus = MessageStatus.SEEN
        ),

        // New Incoming Query (Seen in Find Buds screen)
        Chat(
            id = "q_incoming_1",
            name = "Jetpack Learner",
            lastMessage = "How do I implement a custom Layout in Compose?",
            timestamp = System.currentTimeMillis() - 30000,
            isQuery = true,
            isOutgoing = false,
            messageCount = 1,
            lastMessageStatus = MessageStatus.RECEIVED
        )
    )

    val messages = listOf(
        Message("1", "1", "1", "Hi there!", System.currentTimeMillis() - 10000, MessageStatus.SEEN, false)
    )
}
