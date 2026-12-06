package com.whery.app.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.whery.app.ui.post.PostViewModel


private val HomeBlue = Color(0xFF3865FF)
private val HomeGreen = Color(0xFF198D68)
private val HomeText = Color(0xFF17191D)
private val HomeSubText = Color(0xFF707680)
private val HomeBackground = Color.White
private val HomeBorder = Color(0xFFE1E4E9)
private val HomeLine = Color(0xFFECEEF1)
private val HomeBlueLight = Color(0xFFF4F6FF)
private val HomeGreenLight = Color(0xFFF3F8F5)

@Composable
fun HomeScreen(
    onNotificationClick: () -> Unit = {},
    postViewModel: PostViewModel,
    onSearchClick: () -> Unit,
    onLostClick: () -> Unit,
    onFindClick: () -> Unit,
    onDetailClick: ((String) -> Unit)? = null,
    unreadNotificationCount: Int = 0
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
        containerColor = HomeBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp)
        ) {
            item(key = "header") {
                HomeHeader(onNotificationClick = onNotificationClick
                ,unreadNotificationCount = unreadNotificationCount)
                Spacer(Modifier.height(12.dp))
                SearchBar(onClick = onSearchClick)
                Spacer(Modifier.height(16.dp))
            }
            item(key = "actions") {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HomeActionCard(
                        modifier = Modifier.weight(1f),
                        title = "분실했어요",
                        description = "잃어버린 물건 등록",
                        icon = Icons.Outlined.Search,
                        backgroundColor = HomeBlueLight,
                        iconColor = HomeBlue,
                        onClick = onLostClick
                    )
                    HomeActionCard(
                        modifier = Modifier.weight(1f),
                        title = "주웠어요/봤어요",
                        description = "발견한 물건 등록",
                        icon = Icons.Outlined.AutoAwesome,
                        backgroundColor = HomeGreenLight,
                        iconColor = HomeGreen,
                        onClick = onFindClick
                    )
                }
                Spacer(Modifier.height(20.dp))
            }
            item(key = "feed_header") {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("최근 등록", fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold, color = HomeText,
                        modifier = Modifier.weight(1f))
                    val feed = firebaseFeed
                    if (feed is HomeFeed.Content) {
                        Text("${feed.posts.size}개", fontSize = 12.sp, color = HomeSubText)
                    }
                }
                Spacer(Modifier.height(8.dp))
                HomeFilter(
                    selectedPlace = selectedPlace,
                    selectedCategory = selectedCategory,
                    onPlaceChange = { selectedPlace = it },
                    onCategoryChange = { selectedCategory = it },
                    onSearchClick = onSearchClick
                )
                Spacer(Modifier.height(12.dp))
                HorizontalDivider(modifier = Modifier.padding(horizontal = 20.dp), color = HomeLine)
            }
            when (val feed = firebaseFeed) {
                HomeFeed.Loading -> item(key = "loading") {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp),
                            color = HomeText, strokeWidth = 2.dp)
                        Spacer(Modifier.height(12.dp))
                        Text("게시물을 불러오는 중이에요.", fontSize = 13.sp, color = HomeSubText)
                    }
                }
                is HomeFeed.Error -> item(key = "error") {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("게시물을 불러오지 못했어요.", fontSize = 15.sp,
                            fontWeight = FontWeight.Medium, color = HomeText)
                        Spacer(Modifier.height(8.dp))
                        Text(feed.message, fontSize = 13.sp, color = HomeSubText,
                            textAlign = TextAlign.Center)
                        TextButton(onClick = { postViewModel.loadPosts() }) {
                            Text("다시 시도", color = HomeBlue)
                        }
                    }
                }
                is HomeFeed.Content -> {
                    if (feed.posts.isEmpty()) {
                        item(key = "empty") {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Outlined.Search, contentDescription = null,
                                    tint = HomeSubText, modifier = Modifier.size(24.dp))
                                Spacer(Modifier.height(12.dp))
                                Text("조건에 맞는 게시물이 없어요.", fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium, color = HomeText)
                                Spacer(Modifier.height(6.dp))
                                Text("다른 장소나 물건으로 검색해 보세요.", fontSize = 13.sp,
                                    color = HomeSubText, textAlign = TextAlign.Center)
                            }
                        }
                    }
                    items(items = feed.posts, key = { "post:${it.id}" }, contentType = { "post" }) { post ->
                        Spacer(Modifier.height(10.dp))
                        HomePostCard(post = post, onClick = { onDetailClick?.invoke(post.id) })
                    }
                }
            }
        }
    }
}

@Composable
fun HomeHeader(onNotificationClick: () -> Unit,
               unreadNotificationCount: Int = 0) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp)
            .heightIn(min = 56.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text("어디갔지", fontSize = 24.sp, fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.6).sp, color = HomeText)
            Text("교내 분실물", fontSize = 12.sp, color = HomeSubText)
        }
        IconButton(onClick = onNotificationClick) {
            BadgedBox(
                badge = {
                    if (unreadNotificationCount > 0) {
                        Badge(
                            containerColor = Color(0xFF3865FF),
                            contentColor = Color.White
                        ) {
                            Text(
                                text = if (unreadNotificationCount > 99) {
                                    "99+"
                                } else {
                                    unreadNotificationCount.toString()
                                }
                            )
                        }
                    }
                }
            ) {
                Icon(
                    imageVector = Icons.Outlined.NotificationsNone,
                    contentDescription = "알림"
                )
            }
        }
    }
}

@Composable
fun SearchBar(onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        color = Color.White,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, HomeBorder),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).heightIn(min = 48.dp)
    ) {
        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Search, contentDescription = null,
                tint = HomeSubText, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Text("물건명, 장소, 특징으로 검색", fontSize = 14.sp, color = HomeSubText,
                modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.width(8.dp))
            Icon(Icons.Outlined.Tune, contentDescription = "상세 검색",
                tint = HomeSubText, modifier = Modifier.size(19.dp))
        }
    }
}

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
    Surface(onClick = onClick, color = backgroundColor,
        shape = RoundedCornerShape(10.dp), modifier = modifier.heightIn(min = 88.dp)) {
        Column(modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(19.dp))
                Spacer(Modifier.weight(1f))
                Icon(Icons.Outlined.ArrowForward, contentDescription = null,
                    tint = iconColor, modifier = Modifier.size(16.dp))
            }
            Text(title, fontSize = 14.sp, lineHeight = 20.sp,
                fontWeight = FontWeight.SemiBold, color = HomeText)
            Text(description, fontSize = 12.sp, lineHeight = 17.sp, color = HomeSubText)
        }
    }
}

@Composable
fun HomeFilter(
    selectedPlace: PlaceScope,
    selectedCategory: ItemCategory,
    onPlaceChange: (PlaceScope) -> Unit,
    onCategoryChange: (ItemCategory) -> Unit,
    onSearchClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Text("장소 · 물품 종류", modifier = Modifier.weight(1f),
                fontSize = 12.sp, color = HomeSubText)
            TextButton(onClick = onSearchClick, contentPadding = PaddingValues(horizontal = 4.dp)) {
                Text("상세 검색", color = HomeBlue, fontSize = 12.sp)
                Spacer(Modifier.width(4.dp))
                Icon(Icons.Outlined.ArrowForward, contentDescription = null,
                    tint = HomeBlue, modifier = Modifier.size(14.dp))
            }
        }
        LazyRow(contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(items = PlaceScope.entries.toList(), key = { it.name }) { place ->
                HomeFilterChip(place.label, selectedPlace == place) { onPlaceChange(place) }
            }
        }
        LazyRow(contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(items = ItemCategory.entries.toList(), key = { it.name }) { category ->
                HomeFilterChip(category.label, selectedCategory == category) { onCategoryChange(category) }
            }
        }
    }
}

@Composable
fun HomeFilterChip(text: String, selected: Boolean, onClick: () -> Unit) {
    // The outer surface provides a 48dp touch target; only the inner chip is filled.
    Surface(selected = selected, onClick = onClick, color = Color.Transparent,
        shape = RoundedCornerShape(6.dp)) {
        Box(modifier = Modifier.heightIn(min = 48.dp), contentAlignment = Alignment.Center) {
            Surface(
                color = if (selected) HomeText else Color.White,
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, if (selected) HomeText else HomeBorder)
            ) {
                Text(text, modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                    fontSize = 13.sp, lineHeight = 18.sp,
                    color = if (selected) Color.White else HomeSubText,
                    fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal)
            }
        }
    }
}
