package com.whery.app.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.whery.app.ui.chat.ChatListScreen
import com.whery.app.ui.chat.ChatRoomScreen
import com.whery.app.ui.detail.DetailScreen
import com.whery.app.ui.home.HomeScreen
import com.whery.app.ui.post.PostScreen
import com.whery.app.ui.search.SearchScreen


@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    // 하단 탭 이동
    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        bottomBar = {
            NavigationBar {

                // 홈
                NavigationBarItem(
                    selected = currentRoute == Routes.HOME,
                    onClick = { navigateToTab(Routes.HOME) },
                    icon = {
                        Icon(
                            Icons.Default.Home,
                            contentDescription = "홈"
                        )
                    },
                    label = { Text("홈") }
                )

                // 검색
                NavigationBarItem(
                    selected = currentRoute == Routes.SEARCH,
                    onClick = { navigateToTab(Routes.SEARCH) },
                    icon = {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = "검색"
                        )
                    },
                    label = { Text("검색") }
                )

                // 글 등록
                NavigationBarItem(
                    selected = currentRoute == Routes.POST,
                    onClick = {
                        navController.navigate(Routes.post("LOST")) {
                            launchSingleTop = true
                        }
                    },
                    icon = {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "글 등록"
                        )
                    },
                    label = { Text("등록") }
                )

                // 채팅
                NavigationBarItem(
                    selected = currentRoute == Routes.CHAT_LIST,
                    onClick = { navigateToTab(Routes.CHAT_LIST) },
                    icon = {
                        Icon(
                            Icons.Default.Chat,
                            contentDescription = "채팅"
                        )
                    },
                    label = { Text("채팅") }
                )

                // 마이페이지
                NavigationBarItem(
                    selected = currentRoute == Routes.MYPAGE,
                    onClick = { navigateToTab(Routes.MYPAGE) },
                    icon = {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = "마이페이지"
                        )
                    },
                    label = { Text("마이") }
                )
            }
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(innerPadding)
        ) {

            // =========================
            // 홈 화면
            // =========================
            composable(Routes.HOME) {
                HomeScreen(
                    onLostClick = {
                        navController.navigate(Routes.post("LOST"))
                    },
                    onFoundClick = {
                        navController.navigate(Routes.post("FOUND"))
                    },
                    onSearchClick = {
                        navigateToTab(Routes.SEARCH)
                    },
                    onChatClick = {
                        navigateToTab(Routes.CHAT_LIST)
                    },
                    onPostClick = {
                        navController.navigate(Routes.post("LOST"))
                    }
                )
            }

            // =========================
            // 검색 화면
            // =========================
            composable(Routes.SEARCH) {
                SearchScreen(
                    onPostClick = { postId ->
                        navController.navigate(
                            Routes.detail(postId)
                        )
                    }
                )
            }

            // =========================
            // 글 등록 화면
            // =========================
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

            // =========================
            // 게시글 상세 화면
            // =========================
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

            // =========================
            // 채팅 목록 화면
            // =========================
            composable(Routes.CHAT_LIST) {
                ChatListScreen(
                    onChatClick = { chatId ->
                        navController.navigate(
                            Routes.chatRoom(chatId)
                        )
                    }
                )
            }

            // =========================
            // 채팅방 화면
            // =========================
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

            // =========================
            // 마이페이지
            // =========================
            composable(Routes.MYPAGE) {
                Text("마이페이지 준비 중")
            }
        }
    }
}