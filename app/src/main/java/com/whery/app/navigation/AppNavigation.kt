
package com.whery.app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

import com.whery.app.ui.home.HomeScreen
import com.whery.app.ui.post.PostScreen
import com.whery.app.ui.search.SearchScreen
import com.whery.app.ui.detail.DetailScreen
import com.whery.app.ui.chat.ChatListScreen
import com.whery.app.ui.chat.ChatRoomScreen

@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.HOME
    ) {

        composable(Routes.HOME) {
            HomeScreen(
                onLostClick = {
                    navController.navigate(Routes.post("LOST"))
                },
                onFoundClick = {
                    navController.navigate(Routes.post("FOUND"))
                },
                onSearchClick = {
                    navController.navigate(Routes.SEARCH)
                },
                onChatClick = {
                    navController.navigate(Routes.CHAT_LIST)
                },
                onPostClick = {
                    navController.navigate(Routes.post("LOST"))
                },
                onDetailClick = { postId ->
                    navController.navigate(Routes.detail(postId))
                }
            )
        }

        composable(
            route = Routes.POST,
            arguments = listOf(
                navArgument("type") {
                    type = NavType.StringType
                }
            )
        ) { entry ->

            val type = entry.arguments
                ?.getString("type") ?: "LOST"

            PostScreen(
                type = type,
                onClose = {
                    navController.popBackStack()
                },
                onSubmit = {
                    navController.navigate(
                        Routes.detail("test-post-1")
                    )
                }
            )
        }

        composable(Routes.SEARCH) {
            SearchScreen(
                onPostClick = { postId ->
                    navController.navigate(
                        Routes.detail(postId)
                    )
                }
            )
        }

        composable(
            route = Routes.DETAIL,
            arguments = listOf(
                navArgument("postId") {
                    type = NavType.StringType
                }
            )
        ) { entry ->

            val postId = entry.arguments
                ?.getString("postId") ?: ""

            DetailScreen(
                postId = postId,
                onBack = {
                    navController.popBackStack()
                },
                onChatClick = {
                    navController.navigate(
                        Routes.chatRoom("test-chat-1")
                    )
                }
            )
        }

        composable(Routes.CHAT_LIST) {
            ChatListScreen(
                onChatClick = { chatId ->
                    navController.navigate(
                        Routes.chatRoom(chatId)
                    )
                }
            )
        }

        composable(
            route = Routes.CHAT_ROOM,
            arguments = listOf(
                navArgument("chatId") {
                    type = NavType.StringType
                }
            )
        ) { entry ->

            val chatId = entry.arguments
                ?.getString("chatId") ?: ""

            ChatRoomScreen(
                chatId = chatId,
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
