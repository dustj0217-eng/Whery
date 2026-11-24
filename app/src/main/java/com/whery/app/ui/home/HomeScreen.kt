package com.whery.app.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.whery.app.ui.post.PostViewModel


// ==============================
// 홈 화면 공통 색상
// ==============================

private val HomeBlue = Color(0xFF4563D8)
private val HomeGreen = Color(0xFF329A73)

private val HomeText = Color(0xFF192338)
private val HomeSubText = Color(0xFF667085)

private val HomeBackground = Color(0xFFFFFFFF)
private val HomeGray = Color(0xFFF5F6F9)
private val HomeBorder = Color(0xFFE5E7EB)

private val HomeBlueLight = Color(0xFFEEF2FF)
private val HomeGreenLight = Color(0xFFEEF8F2)


// ==============================
// 홈 화면 전체 구성
// ==============================

@Composable
fun HomeScreen(
    onNotificationClick: () -> Unit,
    postViewModel: PostViewModel,
    onSearchClick: () -> Unit,
    onLostClick: () -> Unit,
    onFindClick: () -> Unit,
    onDetailClick: ((String) -> Unit)? = null
) {
    val firebasePosts by postViewModel.posts.collectAsState()
    val isLoading by postViewModel.isPostsLoading.collectAsState()
    val errorMessage by postViewModel.queryError.collectAsState()

    var selectedPlace by rememberSaveable {
        mutableStateOf(PlaceScope.ALL)
    }

    var selectedCategory by rememberSaveable {
        mutableStateOf(ItemCategory.ALL)
    }

    LaunchedEffect(Unit) {
        postViewModel.loadPosts()
    }

// 게시물 필터링 및 최신순 정렬
    val recentPosts = firebasePosts
        .filter { post ->
            val placeMatch =
                selectedPlace == PlaceScope.ALL ||
                        post.place == selectedPlace.serverValue

            val categoryMatch =
                selectedCategory == ItemCategory.ALL ||
                        post.category == selectedCategory.serverValue

            placeMatch && categoryMatch
        }
        .sortedByDescending { it.createdAt }
        .take(20)
        .map { post ->
            HomePost(
                id = post.id,
                type = PostType.valueOf(post.type.name),
                title = post.title,
                locationName = post.locationName,
                time = post.createdAt,
                thumbnailUrl = post.imageUrls.firstOrNull()
            )
        }

// 게시물 조회 상태
    val firebaseFeed: HomeFeed = when {
        isLoading -> HomeFeed.Loading

        errorMessage != null -> HomeFeed.Error(
            errorMessage ?: "게시물 조회에 실패했습니다."
        )

        else -> HomeFeed.Content(recentPosts)
    }
    Scaffold(
        containerColor = HomeBackground
    ) { innerpadding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerpadding),

            contentPadding = PaddingValues(
                top = 16.dp,
                bottom = 24.dp
            ),

            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {

            // 상단 헤더
            item(key = "header") {
                HomeHeader(
                    onNotificationClick = onNotificationClick
                )
            }

            // 검색창
            item(key = "search") {
                SearchBar(
                    onClick = onSearchClick
                )
            }

            // 분실 및 습득 카드
            item(key = "actions") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),

                    horizontalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {
                    HomeActionCard(
                        modifier = Modifier.weight(1f),
                        title = "분실했어요",
                        description = "잃어버린 물건을 등록하고 찾아보세요.",
                        icon = Icons.Outlined.Search,
                        backgroundColor = HomeBlueLight,
                        iconColor = HomeBlue,
                        onClick = onLostClick
                    )

                    HomeActionCard(
                        modifier = Modifier.weight(1f),
                        title = "주웠어요/봤어요",
                        description = "발견한 물건을 등록하고 주인에게 알려주세요.",
                        icon = Icons.Outlined.AutoAwesome,
                        backgroundColor = HomeGreenLight,
                        iconColor = HomeGreen,
                        onClick = onFindClick
                    )
                }
            }

            // 장소 및 물건 필터
            item(key = "filters") {
                HomeFilter(
                    // 장소 및 물건 필터
                    selectedPlace = selectedPlace,
                    selectedCategory = selectedCategory,
                    onPlaceChange = { selectedPlace = it },
                    onCategoryChange = { selectedCategory = it },
                    onSearchClick = onSearchClick
                )
            }


        // 구분선
        item(key = "divider") {
            HorizontalDivider(
                modifier = Modifier.padding(
                    horizontal = 20.dp
                ),
                thickness = 1.dp,
                color = HomeBorder
            )
        }

        // 최근 게시물 제목
        item(key = "feed_header") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Text(
                    text = "최근 등록",
                    color = HomeSubText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "지금 올라온 분실·습득물",
                        modifier = Modifier.weight(1f),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = HomeText
                    )

                    val feed = firebaseFeed

                    if (feed is HomeFeed.Content) {
                        Surface(
                            color = HomeGray,
                            shape = CircleShape
                        ) {
                            Text(
                                text = "${feed.posts.size}개",
                                color = HomeSubText,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(
                                    horizontal = 12.dp,
                                    vertical = 6.dp
                                )
                            )
                        }
                    }
                }
            }
        }

        // 게시물 상태에 따른 화면 구성
        when (val feed = firebaseFeed) {

            // 로딩 중
            HomeFeed.Loading -> {
                item(key = "loading") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),

                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(28.dp),
                            color = HomeBlue,
                            strokeWidth = 3.dp
                        )

                        Spacer(Modifier.height(12.dp))

                        Text(
                            text = "게시물을 불러오는 중이에요.",
                            color = HomeSubText,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            // 오류 발생
            is HomeFeed.Error -> {
                item(key = "error") {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),

                        color = HomeGray,
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),

                            horizontalAlignment =
                                Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "게시물을 불러오지 못했어요.",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = HomeText
                            )

                            Spacer(Modifier.height(8.dp))

                            Text(
                                text = feed.message,
                                color = HomeSubText,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center
                            )

                            Spacer(Modifier.height(8.dp))

                            TextButton(
                                onClick = { postViewModel.loadPosts() }
                            ) {
                                Text(
                                    text = "다시 시도",
                                    color = HomeBlue,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // 게시물 조회 성공
            is HomeFeed.Content -> {

                // 게시물이 없는 경우
                if (feed.posts.isEmpty()) {
                    item(key = "empty") {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),

                            color = HomeGray,
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(28.dp),

                                horizontalAlignment =
                                    Alignment.CenterHorizontally
                            ) {
                                Surface(
                                    modifier = Modifier.size(56.dp),
                                    color = Color.White,
                                    shape = CircleShape
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector =
                                                Icons.Outlined.Search,
                                            contentDescription = null,
                                            tint = HomeSubText,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                }

                                Spacer(Modifier.height(16.dp))

                                Text(
                                    text = "아직 등록된 게시물이 없어요.",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = HomeText
                                )

                                Spacer(Modifier.height(6.dp))

                                Text(
                                    text = "다른 장소나 물건으로 검색해 보세요.",
                                    fontSize = 13.sp,
                                    color = HomeSubText,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                // 게시물 목록
                items(
                    items = feed.posts,
                    key = { post -> "post:${post.id}" },
                    contentType = { "post" }
                ) { post ->

                    HomePostCard(
                        post = post,
                        onClick = {
                            onDetailClick?.invoke(post.id)
                        }
                    )
                }
            }
        }
    }
}
}


// ==============================
// 상단 헤더
// ==============================

@Composable
fun HomeHeader(
    onNotificationClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {

        // 앱 이름 및 알림 버튼
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "어디갔지",
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = HomeText,
                letterSpacing = (-1).sp
            )

            Spacer(Modifier.width(10.dp))

            Surface(
                color = HomeBlueLight,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "교내 분실물",
                    color = HomeBlue,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(
                        horizontal = 8.dp,
                        vertical = 5.dp
                    )
                )
            }

            Spacer(Modifier.weight(1f))

            IconButton(
                onClick = onNotificationClick,
                modifier = Modifier.size(44.dp),

                colors = IconButtonDefaults
                    .filledIconButtonColors(
                        containerColor = HomeGray,
                        contentColor = HomeText
                    )
            ) {
                Icon(
                    imageVector = Icons.Outlined.NotificationsNone,
                    contentDescription = "알림",
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(Modifier.height(28.dp))

        // 메인 문구
        Text(
            text = "찾는 시간을",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = HomeText,
            lineHeight = 38.sp,
            letterSpacing = (-1).sp
        )

        Text(
            text = "줄여드릴게요.",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = HomeBlue,
            lineHeight = 38.sp,
            letterSpacing = (-1).sp
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = "잃어버린 소중한 물건을 찾아보세요.",
            fontSize = 13.sp,
            color = HomeSubText
        )
    }
}


// ==============================
// 검색창
// ==============================

@Composable
fun SearchBar(
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = HomeGray,
        shape = RoundedCornerShape(16.dp),

        border = BorderStroke(
            width = 1.dp,
            color = HomeBorder
        ),

        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .height(56.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = "검색",
                tint = HomeSubText,
                modifier = Modifier.size(22.dp)
            )

            Spacer(Modifier.width(12.dp))

            Text(
                text = "물건명, 장소, 특징으로 검색",
                fontSize = 13.sp,
                color = HomeSubText,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.width(8.dp))

            Icon(
                imageVector = Icons.Outlined.Tune,
                contentDescription = "상세 검색",
                tint = HomeSubText,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}


// ==============================
// 분실 및 습득 카드
// ==============================

@Composable
fun HomeActionCard(
    title: String,
    description: String,
    icon: ImageVector,
    backgroundColor: Color,
    iconColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = backgroundColor,
        shape = RoundedCornerShape(20.dp),
        modifier = modifier.height(184.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {

            // 원형 아이콘 배경
            Surface(
                color = Color.White,
                shape = CircleShape,
                modifier = Modifier.size(44.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(23.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // 카드 제목
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = iconColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(6.dp))

            // 카드 설명
            Text(
                text = description,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = HomeSubText,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.weight(1f))

            // 우측 하단 화살표
            Icon(
                imageVector = Icons.Outlined.ArrowForward,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier
                    .align(Alignment.End)
                    .size(20.dp)
            )
        }
    }
}


// ==============================
// 장소 및 물건 필터
// ==============================

@Composable
fun HomeFilter(
    selectedPlace: PlaceScope,
    selectedCategory: ItemCategory,
    onPlaceChange: (PlaceScope) -> Unit,
    onCategoryChange: (ItemCategory) -> Unit,
    onSearchClick: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {

        // 필터 제목
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),

            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "어디에서 찾을까요?",
                modifier = Modifier.weight(1f),
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = HomeText
            )

            TextButton(
                onClick = onSearchClick
            ) {
                Text(
                    text = "상세 검색",
                    color = HomeBlue,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(Modifier.width(4.dp))

                Icon(
                    imageVector = Icons.Outlined.ArrowForward,
                    contentDescription = null,
                    tint = HomeBlue,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        // 장소 필터
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),

            horizontalArrangement =
                Arrangement.spacedBy(8.dp)
        ) {
            items(
                items = PlaceScope.entries,
                key = { it.name }
            ) { place ->

                HomeFilterChip(
                    text = place.label,
                    selected = selectedPlace == place,
                    onClick = {
                        onPlaceChange(place)
                    }
                )
            }
        }

        // 물건 카테고리 필터
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),

            horizontalArrangement =
                Arrangement.spacedBy(8.dp)
        ) {
            items(
                items = ItemCategory.entries,
                key = { it.name }
            ) { category ->

                HomeFilterChip(
                    text = category.label,
                    selected = selectedCategory == category,
                    onClick = {
                        onCategoryChange(category)
                    }
                )
            }
        }
    }
}


// ==============================
// 개별 필터 버튼
// ==============================

@Composable
fun HomeFilterChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        selected = selected,
        onClick = onClick,

        color = if (selected) HomeBlue
        else Color.White,

        contentColor = if (selected) Color.White
        else HomeSubText,

        border = BorderStroke(
            width = 1.dp,
            color = if (selected) HomeBlue
            else HomeBorder
        ),

        shape = CircleShape
    ) {
        Box(
            modifier = Modifier
                .defaultMinSize(minHeight = 38.dp)
                .padding(horizontal = 16.dp),

            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                fontSize = 12.sp,

                fontWeight = if (selected)
                    FontWeight.SemiBold
                else
                    FontWeight.Medium
            )
        }
    }
}


// ==============================
// 하단 네비게이션 바
// ==============================

@Composable
private fun HomeBottomBar(
    onSearchClick: () -> Unit,
    onChatClick: () -> Unit,
    onPostClick: () -> Unit,
    onMyClick: () -> Unit
) {
    Surface(
        color = Color.White,
        shadowElevation = 6.dp
    ) {
        Column {

            HorizontalDivider(
                color = HomeBorder,
                thickness = 1.dp
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(
                        horizontal = 12.dp,
                        vertical = 8.dp
                    ),

                verticalAlignment = Alignment.CenterVertically
            ) {

                // 홈
                HomeBottomItem(
                    label = "홈",
                    icon = Icons.Outlined.Home,
                    selected = true,
                    onClick = {},
                    modifier = Modifier.weight(1f)
                )

                // 검색
                HomeBottomItem(
                    label = "검색",
                    icon = Icons.Outlined.Search,
                    onClick = onSearchClick,
                    modifier = Modifier.weight(1f)
                )

                // 게시물 등록
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    FloatingActionButton(
                        onClick = onPostClick,
                        shape = CircleShape,
                        containerColor = HomeBlue,
                        contentColor = Color.White,
                        modifier = Modifier.size(52.dp),

                        elevation =
                            FloatingActionButtonDefaults.elevation(
                                defaultElevation = 2.dp
                            )
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = "게시물 등록",
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }

                // 채팅
                HomeBottomItem(
                    label = "채팅",
                    icon = Icons.Outlined.ChatBubbleOutline,
                    onClick = onChatClick,
                    modifier = Modifier.weight(1f)
                )

                // 마이페이지
                HomeBottomItem(
                    label = "마이",
                    icon = Icons.Outlined.AccountCircle,
                    onClick = onMyClick,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}


// ==============================
// 하단 네비게이션 개별 버튼
// ==============================

@Composable
private fun HomeBottomItem(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false
) {
    val color = if (selected) HomeBlue
    else HomeSubText

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .heightIn(min = 52.dp)
            .padding(vertical = 6.dp),

        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Surface(
            color = if (selected) HomeBlueLight
            else Color.Transparent,

            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,

                modifier = Modifier
                    .padding(
                        horizontal = 14.dp,
                        vertical = 5.dp
                    )
                    .size(22.dp)
            )
        }

        Text(
            text = label,
            color = color,
            fontSize = 11.sp,

            fontWeight = if (selected)
                FontWeight.SemiBold
            else
                FontWeight.Normal
        )
    }
}