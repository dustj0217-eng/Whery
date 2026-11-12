
package com.whery.app.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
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
import com.whery.app.ui.mypage.MyPageScreen
import com.whery.app.ui.post.PostScreen
import com.whery.app.ui.search.SearchScreen

@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val darkColor = Color(0xFF252A35)
    val grayColor = Color(0xFFADB4BF)

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    // 주요 탭에서만 하단 내비게이션 표시
    val showBottomBar = currentRoute in listOf(
        Routes.HOME,
        Routes.SEARCH,
        Routes.CHAT_LIST,
        Routes.MYPAGE
    )

    Scaffold(
        containerColor = Color.White,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = Color.White,
                    tonalElevation = 0.dp
                ) {
                    val navColors = NavigationBarItemDefaults.colors(
                        selectedIconColor = darkColor,
                        selectedTextColor = darkColor,
                        unselectedIconColor = grayColor,
                        unselectedTextColor = grayColor,
                        indicatorColor = Color(0xFFEDF2FC)
                    )

                    // 홈
                    NavigationBarItem(
                        selected = currentRoute == Routes.HOME,
                        onClick = {
                            navigateToTab(Routes.HOME)
                        },
                        icon = {
                            Icon(
                                imageVector = Icons.Default.Home,
                                contentDescription = "홈"
                            )
                        },
                        label = { Text("홈") },
                        colors = navColors
                    )

                    // 검색
                    NavigationBarItem(
                        selected = currentRoute == Routes.SEARCH,
                        onClick = {
                            navigateToTab(Routes.SEARCH)
                        },
                        icon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "검색"
                            )
                        },
                        label = { Text("검색") },
                        colors = navColors
                    )

                    // 등록
                    NavigationBarItem(
                        selected = false,
                        onClick = {
                            navController.navigate(
                                Routes.post("LOST")
                            ) {
                                launchSingleTop = true
                            }
                        },
                        icon = {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(
                                        darkColor,
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "글 등록",
                                    tint = Color.White,
                                    modifier = Modifier.size(27.dp)
                                )
                            }
                        },
                        label = { Text("등록") },
                        colors = navColors
                    )

                    // 채팅
                    NavigationBarItem(
                        selected = currentRoute == Routes.CHAT_LIST,
                        onClick = {
                            navigateToTab(Routes.CHAT_LIST)
                        },
                        icon = {
                            Icon(
                                imageVector = Icons.Default.Chat,
                                contentDescription = "채팅"
                            )
                        },
                        label = { Text("채팅") },
                        colors = navColors
                    )

                    // 마이
                    NavigationBarItem(
                        selected = currentRoute == Routes.MYPAGE,
                        onClick = {
                            navigateToTab(Routes.MYPAGE)
                        },
                        icon = {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "마이"
                            )
                        },
                        label = { Text("마이") },
                        colors = navColors
                    )
                }
            }
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(innerPadding)
        ) {

            // 홈 화면
            composable(Routes.HOME) {
                HomeScreen(
                    onLostClick = {
                        navController.navigate(
                            Routes.post("LOST")
                        )
                    },
                    onFoundClick = {
                        navController.navigate(
                            Routes.post("FOUND")
                        )
                    },
                    onSearchClick = {
                        navigateToTab(Routes.SEARCH)
                    },
                    onChatClick = {
                        navigateToTab(Routes.CHAT_LIST)
                    },
                    onPostClick = {
                        navController.navigate(
                            Routes.post("LOST")
                        )
                    }
                )
            }

            // 검색 화면
            composable(Routes.SEARCH) {
                SearchScreen(
                    onPostClick = { postId ->
                        navController.navigate(
                            Routes.detail(postId)
                        )
                    }
                )
            }

            // 글 등록 화면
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

            // 게시글 상세 화면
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

            // 채팅 목록 화면
            composable(Routes.CHAT_LIST) {
                ChatListScreen(
                    onChatClick = { chatId ->
                        navController.navigate(
                            Routes.chatRoom(chatId)
                        )
                    }
                )
            }

            // 개별 채팅 화면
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
                    },
                    onPostClick = { postId ->
                        navController.navigate(
                            Routes.detail(postId)
                        )
                    }
                )
            }

            // 마이페이지
            composable(Routes.MYPAGE) {
                MyPageScreen(
                    onChatClick = {
                        navigateToTab(Routes.CHAT_LIST)
                    }
                )
            }
        }
    }
}
