package com.app.chatapp.features.main

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PostAdd
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.app.chatapp.core.database.ChatDatabase
import com.app.chatapp.core.database.PreferenceManager
import com.app.chatapp.data.repository.PostRepository
import com.app.chatapp.data.repository.ChatRepository
import com.app.chatapp.data.repository.QueryRepository
import com.app.chatapp.features.chatlist.ui.ChatListScreen
import com.app.chatapp.features.chatlist.ui.ChatListViewModel
import com.app.chatapp.features.chatlist.ui.ChatListViewModelFactory
import com.app.chatapp.features.friends.ui.NewFriendScreen
import com.app.chatapp.features.friends.ui.NewFriendViewModel
import com.app.chatapp.features.friends.ui.NewFriendViewModelFactory
import com.app.chatapp.features.notifications.ui.NotificationScreen
import com.app.chatapp.features.notifications.ui.NotificationViewModel
import com.app.chatapp.features.notifications.ui.NotificationViewModelFactory
import com.app.chatapp.data.repository.NotificationRepository
import com.app.chatapp.features.posts.ui.CreatePostScreen
import com.app.chatapp.features.posts.ui.PostsScreen
import com.app.chatapp.features.posts.ui.PostsViewModel
import com.app.chatapp.features.posts.ui.PostsViewModelFactory
import com.app.chatapp.navigation.Screen

@Composable
fun MainScreen(rootNavController: NavHostController) {
    val bottomNavController = rememberNavController()
    val navBackStackEntry by bottomNavController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    
    val items = listOf(
        BottomNavItem("Chats", Screen.ChatList.route, Icons.AutoMirrored.Filled.Chat),
        BottomNavItem("Posts", Screen.Posts.route, Icons.Default.PostAdd),
        BottomNavItem("Connect", Screen.NewFriend.route, Icons.Default.PersonAdd),
        BottomNavItem("Alerts", Screen.Notifications.route, Icons.Default.Notifications)
    )

    val showBars = items.any { it.route == currentDestination?.route }

    Scaffold(
        bottomBar = {
            if (showBars) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp,
                    windowInsets = WindowInsets(0, 0, 0, 0) // Minimizes height and pushes it to the bottom
                ) {
                    items.forEach { item ->
                        NavigationBarItem(
                            icon = { Icon(item.icon, contentDescription = item.title) },
                            label = { Text(item.title) },
                            selected = currentDestination?.hierarchy?.any { it.route == item.route } == true,
                            onClick = {
                                bottomNavController.navigate(item.route) {
                                    popUpTo(bottomNavController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = bottomNavController,
            startDestination = Screen.ChatList.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.ChatList.route) {
                val context = LocalContext.current
                val database = ChatDatabase.getDatabase(context)
                val preferenceManager = PreferenceManager(context)
                val repository = ChatRepository(database.chatDao(), database.messageDao(), preferenceManager)
                val viewModel: ChatListViewModel = viewModel(
                    factory = ChatListViewModelFactory(repository)
                )
                ChatListScreen(
                    viewModel = viewModel,
                    onChatClick = { chat ->
                        rootNavController.navigate(Screen.ChatRoom.createRoute(chat.id))
                    },
                    onArchivedClick = {
                        rootNavController.navigate(Screen.Archived.route)
                    }
                )
            }
            composable(Screen.Posts.route) {
                val context = LocalContext.current
                val database = ChatDatabase.getDatabase(context)
                val preferenceManager = PreferenceManager(context)
                val repository = PostRepository(database.postDao(), preferenceManager)
                val viewModel: PostsViewModel = viewModel(
                    factory = PostsViewModelFactory(repository)
                )
                PostsScreen(
                    viewModel = viewModel,
                    onCreatePostClick = {
                        bottomNavController.navigate(Screen.CreatePost.route)
                    }
                )
            }
            composable(Screen.CreatePost.route) {
                val context = LocalContext.current
                val database = ChatDatabase.getDatabase(context)
                val preferenceManager = PreferenceManager(context)
                val repository = PostRepository(database.postDao(), preferenceManager)
                val viewModel: PostsViewModel = viewModel(
                    factory = PostsViewModelFactory(repository)
                )
                CreatePostScreen(
                    viewModel = viewModel,
                    onBackClick = {
                        bottomNavController.popBackStack()
                    }
                )
            }
            composable(Screen.NewFriend.route) {
                val context = LocalContext.current
                val database = ChatDatabase.getDatabase(context)
                val preferenceManager = PreferenceManager(context)
                val repository = QueryRepository(
                    database.queryDao(),
                    database.chatDao(),
                    database.messageDao(),
                    database.chatQueryLinkDao(),
                    preferenceManager
                )
                val viewModel: NewFriendViewModel = viewModel(
                    factory = NewFriendViewModelFactory(repository)
                )
                NewFriendScreen(
                    viewModel = viewModel,
                    onBackClick = {
                        bottomNavController.popBackStack()
                    },
                    onChatClick = { chatId ->
                        rootNavController.navigate(Screen.ChatRoom.createRoute(chatId))
                    }
                )
            }
            composable(Screen.Notifications.route) {
                val context = LocalContext.current
                val database = ChatDatabase.getDatabase(context)
                val preferenceManager = PreferenceManager(context)
                val repository = NotificationRepository(database.notificationDao(), database.followDao(), preferenceManager)
                val viewModel: NotificationViewModel = viewModel(
                    factory = NotificationViewModelFactory(repository)
                )
                NotificationScreen(
                    viewModel = viewModel,
                    onBackClick = {
                        bottomNavController.popBackStack()
                    }
                )
            }
        }
    }
}

data class BottomNavItem(
    val title: String,
    val route: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)
