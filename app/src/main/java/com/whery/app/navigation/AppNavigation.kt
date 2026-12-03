
package com.whery.app.navigation

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.whery.app.data.repository.FakeWheryRepository
import com.whery.app.data.repository.FirebaseWheryRepository
import com.whery.app.ui.home.HomeScreen
import com.whery.app.ui.search.SearchScreen
import com.whery.app.ui.post.PostScreen
import com.whery.app.ui.detail.DetailScreen
import com.whery.app.ui.chat.ChatListScreen
import com.whery.app.ui.chat.ChatRoomScreen
import com.whery.app.ui.detail.DetailPost
import com.whery.app.ui.login.LoginScreen
import com.whery.app.ui.login.LoginViewModel
import com.whery.app.ui.mypage.MyPageScreen
import com.whery.app.ui.post.PostViewModel
import android.app.Application
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import com.whery.app.ui.chat.ChatViewModel
import androidx.lifecycle.ViewModelProvider
import com.whery.app.ui.notification.NotificationScreen
import com.whery.app.ui.notification.NotificationViewModel

@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    val application =
        LocalContext.current.applicationContext as Application

    // Firebase Repository 생성
    val firebaseRepository = remember {
        FirebaseWheryRepository(
            fallback = FakeWheryRepository()
        )
    }

    // 공통 PostViewModel 생성
    val postViewModel: PostViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                PostViewModel(
                    repository = firebaseRepository,
                    application = application
                )
            }
        }
    )
    val loginViewModel: LoginViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                LoginViewModel(
                    repository = firebaseRepository
                )
            }
        }
    )

    val chatViewModel: ChatViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                ChatViewModel(
                    repository = firebaseRepository
                )
            }
        }
    )

    val notificationViewModel: NotificationViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                NotificationViewModel(
                    repository = firebaseRepository
                )
            }
        }
    )

    val loginState by loginViewModel.uiState.collectAsState()
    val unreadNotificationCount by notificationViewModel
        .unreadCount.collectAsState()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(
                navController.graph.findStartDestination().id
            ) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }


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
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .navigationBarsPadding()
                ) {
                    HorizontalDivider(
                        thickness = 0.5.dp,
                        color = Color(0xFFE9EBEF)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(68.dp)
                            .padding(horizontal = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        BottomTab(
                            label = "홈",
                            icon = Icons.Default.Home,
                            selected = currentRoute == Routes.HOME,
                            onClick = {
                                navigateToTab(Routes.HOME)
                            }
                        )

                        BottomTab(
                            label = "검색",
                            icon = Icons.Default.Search,
                            selected = currentRoute == Routes.SEARCH,
                            onClick = {
                                navigateToTab(Routes.SEARCH)
                            }
                        )

                        // 중앙 등록 버튼
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable {
                                    navController.navigate(
                                        Routes.post("LOST")
                                    ) {
                                        launchSingleTop = true
                                    }
                                },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(
                                        Color(0xFF252932),
                                        RoundedCornerShape(14.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Add,
                                    contentDescription = "등록",
                                    modifier = Modifier.size(25.dp),
                                    tint = Color.White
                                )
                            }

                            Spacer(Modifier.height(3.dp))

                            Text(
                                "등록",
                                fontSize = 10.sp,
                                color = Color(0xFF747D88)
                            )
                        }

                        BottomTab(
                            label = "채팅",
                            icon = Icons.Default.Chat,
                            selected = currentRoute == Routes.CHAT_LIST,
                            onClick = {
                                navigateToTab(Routes.CHAT_LIST)
                            }
                        )

                        BottomTab(
                            label = "마이",
                            icon = Icons.Default.Person,
                            selected = currentRoute == Routes.MYPAGE,
                            onClick = {
                                navigateToTab(Routes.MYPAGE)
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.LOGIN) {
                LoginScreen(
                    loginViewModel = loginViewModel,
                    onLoginSuccess = {
                        navController.popBackStack()
                    },
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }
            composable(Routes.HOME) {
                HomeScreen(
                    postViewModel = postViewModel,
                    unreadNotificationCount = unreadNotificationCount,
                    onLostClick = {
                        if (loginState.isLoggedIn) {
                            navController.navigate(Routes.post("LOST"))
                        } else {
                            navController.navigate(Routes.LOGIN)
                        }
                    },
                    onFindClick = {
                        navController.navigate(Routes.post("FOUND"))
                    },
                    onSearchClick = {
                        navController.navigate(Routes.SEARCH)
                    },
                    onNotificationClick = {
                        if (loginState.isLoggedIn) {
                            navController.navigate(Routes.NOTIFICATION)
                        } else {
                            navController.navigate(Routes.LOGIN)
                        }
                    },
                    onDetailClick = { postId ->
                        navController.navigate(Routes.detail(postId))
                    }
                )
            }

            // 알림 화면
            composable(Routes.NOTIFICATION) {

                if (loginState.isLoggedIn) {

                    NotificationScreen(
                        notificationViewModel = notificationViewModel,

                        onBack = {
                            navController.popBackStack()
                        },

                        onChatClick = { roomId ->
                            navController.navigate(
                                Routes.chatRoom(roomId)
                            )
                        },

                        onPostClick = { postId ->
                            navController.navigate(
                                Routes.detail(postId)
                            )
                        }
                    )

                } else {

                    LaunchedEffect(Unit) {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.NOTIFICATION) {
                                inclusive = true
                            }
                        }
                    }
                }
            }

            // 검색
            composable(Routes.SEARCH) {
                SearchScreen(
                    postViewModel = postViewModel,
                    onPostClick = { postId ->
                        navController.navigate(
                            Routes.detail(postId)
                        )
                    }
                )
            }

            // 등록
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
                    postViewModel = postViewModel,
                    onClose = {
                        navController.popBackStack()
                    },
                    onSubmit = {postId ->
                        navController.navigate(
                            Routes.detail(postId)
                        ) {
                            popUpTo(Routes.POST) {
                                inclusive = true
                            }
                        }
                    }
                )
            }


            // 게시글 상세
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

                val selectedPost by postViewModel.selectedPost.collectAsState()

                val errorMessage by postViewModel.queryError.collectAsState()

                // Firebase에서 해당 게시물 조회
                LaunchedEffect(postId) {
                    postViewModel.loadPost(postId)
                }

                // Post 데이터를 DetailPost로 변환
                val detailPost = selectedPost
                    ?.takeIf { it.id == postId }
                    ?.let { post ->
                        DetailPost(
                            id = post.id,
                            type = post.type,
                            title = post.title,
                            authorName = if (post.authorId.isBlank()) {
                                "익명 사용자"
                            } else {
                                "어디갔지 사용자"
                            },
                            isStudentVerified = false,
                            locationName = listOf(
                                post.locationName,
                                post.detailLocation
                            ).filter { it.isNotBlank() }
                                .joinToString(" · "),
                            occurredAtText = "${post.date} ${post.time}".trim(),
                            relativeTimeText = "",
                            description = post.description,
                            tags = post.tags,
                            categoryName = when (post.category) {
                                "audio" -> "에어팟·이어폰"
                                "card" -> "카드"
                                "id" -> "학생증·신분증"
                                "wallet" -> "지갑"
                                "umbrella" -> "우산"
                                "charge" -> "충전기"
                                "tumbler" -> "텀블러"
                                "bag" -> "가방"
                                "key" -> "열쇠"
                                "electronics" -> "전자기기"
                                "other" -> post.customCategory.ifBlank { "기타" }
                                else -> post.category
                            },
                            placeScopeName = when (post.place) {
                                "campus" -> "학교"
                                "out_campus" -> "학교 외"
                                else -> post.place
                            }
                        )
                    }

                DetailScreen(
                    postId = postId,
                    post = detailPost,
                    isLoading = detailPost == null && errorMessage == null,
                    errorMessage = errorMessage,
                    onRetry = {
                        postViewModel.loadPost(postId)
                    },
                    onBack = {
                        navController.popBackStack()
                    },
                    onChatClick = {
                        chatViewModel.openChatForPost(postId) { roomId ->
                            navController.navigate(
                                Routes.chatRoom(roomId)
                            )
                        }
                    }
                )
            }

            // 채팅 목록
            // 채팅 목록
            composable(Routes.CHAT_LIST) {

                if (loginState.isLoggedIn) {

                    ChatListScreen(
                        chatViewModel = chatViewModel,
                        onChatClick = { roomId ->
                            navController.navigate(
                                Routes.chatRoom(roomId)
                            )
                        }
                    )

                } else {

                    LaunchedEffect(Unit) {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.CHAT_LIST) {
                                inclusive = true
                            }
                        }
                    }
                }
            }

            // 개별 채팅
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
                    chatViewModel = chatViewModel,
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

            // 마이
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

// AppNavigation.kt 안에서만 사용하는 하단 탭
@Composable
private fun RowScope.BottomTab(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    val selectedColor = Color(0xFF477CBD)
    val unselectedColor = Color(0xFF9DA5AF)

    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            modifier = Modifier.size(23.dp),
            tint = if (selected) selectedColor else unselectedColor
        )

        Spacer(Modifier.height(5.dp))

        Text(
            label,
            fontSize = 10.sp,
            fontWeight = if (selected) {
                FontWeight.SemiBold
            } else {
                FontWeight.Normal
            },
            color = if (selected) {
                selectedColor
            } else {
                unselectedColor
            }
        )
    }
}