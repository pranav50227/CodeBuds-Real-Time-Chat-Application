package com.app.chatapp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.app.chatapp.core.database.ChatDatabase
import com.app.chatapp.core.database.PreferenceManager
import com.app.chatapp.data.repository.AuthRepositoryImpl
import com.app.chatapp.data.repository.ChatRepository
import com.app.chatapp.features.auth.ui.*
import com.app.chatapp.features.chatroom.ui.ChatRoomScreen
import com.app.chatapp.features.chatroom.ui.ChatRoomViewModel
import com.app.chatapp.features.chatroom.ui.ChatRoomViewModelFactory
import com.app.chatapp.features.chatlist.ui.ArchivedScreen
import com.app.chatapp.features.main.MainScreen

object RootRoute {
    const val MAIN = "main_root"
    const val AUTH = "auth_root"
}

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Login.route
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginClick = { 
                    navController.navigate(Screen.Interests.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onSignUpClick = { navController.navigate(Screen.SignUp.route) }
            )
        }
        composable(Screen.SignUp.route) {
            SignUpScreen(
                onSignUpClick = { 
                    navController.navigate(Screen.Interests.route) {
                        popUpTo(Screen.SignUp.route) { inclusive = true }
                    }
                },
                onLoginClick = { navController.navigate(Screen.Login.route) }
            )
        }
        
        composable(Screen.Interests.route) {
            val context = LocalContext.current
            val preferenceManager = remember { PreferenceManager(context) }
            val repository = remember { AuthRepositoryImpl(context, preferenceManager) }
            val viewModel: AuthViewModel = viewModel(
                factory = AuthViewModelFactory(repository)
            )

            InterestsScreen(
                onContinueClick = { interests ->
                    viewModel.saveInterests(interests) {
                        navController.navigate(RootRoute.MAIN) {
                            popUpTo(Screen.Interests.route) { inclusive = true }
                        }
                    }
                }
            )
        }
        
        composable(RootRoute.MAIN) {
            MainScreen(rootNavController = navController)
        }

        composable(Screen.Archived.route) {
            ArchivedScreen(
                onBackClick = { navController.popBackStack() },
                onChatClick = { chat ->
                    navController.navigate(Screen.ChatRoom.createRoute(chat.id))
                }
            )
        }

        composable(
            route = Screen.ChatRoom.route,
            arguments = listOf(navArgument("chatId") { type = NavType.StringType })
        ) { backStackEntry ->
            val chatId = backStackEntry.arguments?.getString("chatId") ?: ""
            val context = LocalContext.current
            val database = ChatDatabase.getDatabase(context)
            val preferenceManager = PreferenceManager(context)
            val repository = ChatRepository(database.chatDao(), database.messageDao(), preferenceManager)
            val viewModel: ChatRoomViewModel = viewModel(
                factory = ChatRoomViewModelFactory(repository, chatId)
            )
            ChatRoomScreen(
                chatId = chatId,
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
