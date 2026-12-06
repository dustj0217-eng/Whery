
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
// FEATURE_AUTH: 로그인 목적지 보존 및 회원 정보 연결.
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.credentials.CredentialManager
import androidx.credentials.ClearCredentialStateRequest
import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import com.whery.app.data.model.PublicMemberProfile
import com.whery.app.ui.login.LoginUiState
import com.whery.app.ui.mypage.MyPageViewModel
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
                    repository = firebaseRepository.memberRepository // FEATURE_AUTH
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

    // FEATURE_AUTH [NEW]: 채팅 ViewModel과 별개의 회원 전용 ViewModel.
    val myPageViewModel: MyPageViewModel = viewModel(
        factory = viewModelFactory {
            initializer { MyPageViewModel(firebaseRepository.memberRepository) }
        }
    )
    val loginState by loginViewModel.uiState.collectAsState()
    val unreadNotificationCount by notificationViewModel
        .unreadCount.collectAsState()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    // 화면 회전 시에도 로그인 이전 목적지를 기억.
    var pendingDestination by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(loginState.isLoggedIn, loginState.userId) {
        myPageViewModel.bindUser(loginState.userId.takeIf { loginState.isLoggedIn })
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    // FEATURE_AUTH [NEW]: 보호 목적지로 가기 전 로그인 화면을 열고 원래 목적지를 보존.
    fun requestLogin(destination: String? = null) {
        pendingDestination = destination
        if (navController.currentDestination?.route != Routes.LOGIN) {
            navController.navigate(Routes.LOGIN) { launchSingleTop = true }
        }
    }

    fun navigateToTab(route: String) {
        // FEATURE_AUTH: 홈/검색은 공개, 채팅/마이는 회원 전용.
        if (route in listOf(Routes.CHAT_LIST, Routes.MYPAGE) && !loginState.isLoggedIn) {
            requestLogin(route)
            return
        }
        navController.navigate(route) {
            popUpTo(
                navController.graph.findStartDestination().id
            ) {
                // FEATURE_AUTH: 공개 탭만 상태 저장. 보호 탭의 이전 계정 화면은 복원하지 않음.
                saveState = navController.currentDestination?.route in listOf(Routes.HOME, Routes.SEARCH)
            }
            launchSingleTop = true
            restoreState = route in listOf(Routes.HOME, Routes.SEARCH)
        }
    }


    // FEATURE_AUTH: 등록 경로(하단 + / 홈 분실 / 홈 습득)의 공통 접근 검사.
    fun openPost(type: String) {
        val destination = Routes.post(type)
        if (loginState.isLoggedIn) {
            navController.navigate(destination) { launchSingleTop = true }
        } else requestLogin(destination)
    }

    // FEATURE_AUTH: 저장된 보호 경로가 직접 복원되거나 계정이 만료된 경우도 차단.
    fun redirectProtected(routePattern: String, destination: String) {
        if (navController.currentDestination?.route != routePattern) return
        pendingDestination = destination
        navController.navigate(Routes.LOGIN) {
            popUpTo(routePattern) { inclusive = true }
            launchSingleTop = true
        }
    }

    fun logout() {
        // FEATURE_AUTH: 회원/게시물 UI 상태 및 보호 화면 백스택 초기화.
        pendingDestination = null
        myPageViewModel.bindUser(null)
        postViewModel.resetPostState()
        loginViewModel.signOut()
        navController.navigate(Routes.HOME) {
            popUpTo(navController.graph.findStartDestination().id) { inclusive = true }
            launchSingleTop = true
        }
        // Google Credential Manager의 세션 상태도 정리. 채팅 리스너는 변경하지 않음.
        scope.launch {
            try {
                CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w("WheryAuth", "Credential state clear failed: ${e.javaClass.simpleName}")
            }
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
                                    openPost("LOST") // FEATURE_AUTH: 하단 + 로그인 검사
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
                    // FEATURE_AUTH: 회원 문서까지 준비되면 원래 목적지로 이동.
                    onLoginSuccess = {
                        if (navController.currentDestination?.route == Routes.LOGIN) {
                            val destination = pendingDestination
                            pendingDestination = null
                            if (!navController.popBackStack()) {
                                navController.navigate(Routes.HOME) {
                                    popUpTo(Routes.LOGIN) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                            when (destination) {
                                Routes.CHAT_LIST, Routes.MYPAGE -> navigateToTab(destination)
                                null -> Unit // 상세 채팅 버튼은 상세 화면으로 돌아간 뒤 다시 누름.
                                else -> navController.navigate(destination) { launchSingleTop = true }
                            }
                        }
                    },
                    onBack = {
                        pendingDestination = null
                        if (!navController.popBackStack()) {
                            navController.navigate(Routes.HOME) {
                                popUpTo(Routes.LOGIN) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    }
                )
            }
            composable(Routes.HOME) {
                HomeScreen(
                    postViewModel = postViewModel,
                    unreadNotificationCount = unreadNotificationCount,
                    onLostClick = { openPost("LOST") },
                    onFindClick = { openPost("FOUND") },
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

                // FEATURE_AUTH: 복원/직접 진입 시에도 글쓰기 화면 자체를 보호.
                MemberGate(loginState, onLoginRequired = {
                    redirectProtected(Routes.POST, Routes.post(type))
                }) {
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
                } // FEATURE_AUTH: MemberGate 끝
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

                // FEATURE_AUTH: 공개 프로필에서 닉네임/인증 상태만 조회. 비공개 users 접근 없음.
                val authorId = selectedPost?.takeIf { it.id == postId }?.authorId.orEmpty()
                var publicProfile by remember(authorId) { mutableStateOf<PublicMemberProfile?>(null) }
                LaunchedEffect(authorId) {
                    if (authorId.isNotBlank()) {
                        try {
                            publicProfile = firebaseRepository.memberRepository.getPublicProfile(authorId)
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            // 공개 문서가 없는 기존 게시물도 정상 조회되도록 기본 문구 유지.
                            Log.w("WheryAuth", "Public profile read failed: ${e.javaClass.simpleName}")
                        }
                    }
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
                                publicProfile?.nickname?.takeIf { it.isNotBlank() } ?: "어디갔지 사용자"
                            },
                            isStudentVerified = publicProfile?.isStudentVerified == true, // FEATURE_AUTH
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
                        // FEATURE_AUTH: 비회원은 로그인만 요청. 채팅 생성 방식은 변경하지 않음.
                        // 로그인 완료 후 상세 화면에서 채팅 버튼을 다시 누르면 기존 동작 실행.
                        if (!loginState.isLoggedIn) {
                            requestLogin()
                        } else chatViewModel.openChatForPost(postId) { roomId ->
                            navController.navigate(
                                Routes.chatRoom(roomId)
                            )
                        }
                    }
                )
            }

            // 채팅 목록
            composable(Routes.CHAT_LIST) {
                // FEATURE_AUTH: 공통 접근 검사만 적용. 내부 채팅 구현은 기존 그대로.
                MemberGate(loginState, onLoginRequired = {
                    redirectProtected(Routes.CHAT_LIST, Routes.CHAT_LIST)
                }) {
                    ChatListScreen(
                        chatViewModel = chatViewModel,
                        onChatClick = { roomId ->
                            navController.navigate(
                                Routes.chatRoom(roomId)
                            )
                        }
                    )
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

                // FEATURE_AUTH: 채팅방의 직접 접근/복원만 차단. ChatRoomScreen 내부 변경 없음.
                MemberGate(loginState, onLoginRequired = {
                    redirectProtected(Routes.CHAT_ROOM, Routes.chatRoom(chatId))
                }) {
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
                } // FEATURE_AUTH: MemberGate 끝
            }

            // 마이
            composable(Routes.MYPAGE) {
                // FEATURE_AUTH: 로그인 완료 후 실제 회원 데이터 연결.
                MemberGate(loginState, onLoginRequired = {
                    redirectProtected(Routes.MYPAGE, Routes.MYPAGE)
                }) {
                    val uid = loginState.userId
                    if (uid != null) {
                        MyPageScreen(
                            userId = uid,
                            myPageViewModel = myPageViewModel,
                            onChatClick = { navigateToTab(Routes.CHAT_LIST) },
                            onPostClick = { postId -> navController.navigate(Routes.detail(postId)) },
                            onLogout = { logout() }
                        )
                    }
                }
            }
        }
    }
}

// FEATURE_AUTH [NEW]: 인증 확인이 끝나기 전에 보호 화면을 구성하지 않음.
@Composable
private fun MemberGate(
    loginState: LoginUiState,
    onLoginRequired: () -> Unit,
    content: @Composable () -> Unit
) {
    when {
        loginState.isAuthChecking || loginState.isLoading -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        loginState.isLoggedIn -> content()
        else -> {
            LaunchedEffect(Unit) { onLoginRequired() }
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