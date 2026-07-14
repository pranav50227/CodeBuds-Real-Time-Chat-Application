package com.app.chatapp.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object SignUp : Screen("signup")
    object Interests : Screen("interests")
    object ChatList : Screen("chat_list")
    object Posts : Screen("posts")
    object NewFriend : Screen("new_friend")
    object CreatePost : Screen("create_post")
    object Notifications : Screen("notifications")
    object ChatRoom : Screen("chat_room/{chatId}") {
        fun createRoute(chatId: String) = "chat_room/$chatId"
    }
    object Archived : Screen("archived")
}
