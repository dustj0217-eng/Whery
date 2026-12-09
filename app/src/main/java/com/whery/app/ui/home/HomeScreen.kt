package com.whery.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.whery.app.ui.components.WheryEmpty
import com.whery.app.ui.post.PostViewModel
import com.whery.app.ui.theme.*

// 기존 Navigation의 호출 방식은 유지한다. 등록은 하단 메뉴에서만 진행한다.
@Suppress("UNUSED_PARAMETER")
@Composable
fun HomeScreen(
    onNotificationClick: () -> Unit,
    postViewModel: PostViewModel,
    onSearchClick: () -> Unit,
    onLostClick: () -> Unit,
    onFindClick: () -> Unit,
    onDetailClick: ((String) -> Unit)? = null,
    showNotifications: Boolean = false
) {
    val posts by postViewModel.posts.collectAsState()
    val loading by postViewModel.isPostsLoading.collectAsState()
    val error by postViewModel.queryError.collectAsState()
    LaunchedEffect(Unit) { postViewModel.loadPosts() }

    val latest = posts.sortedByDescending { it.createdAt }.take(4).map { post ->
        HomePost(
            id = post.id,
            type = PostType.valueOf(post.type.name),
            title = post.title,
            locationName = post.locationName,
            time = post.createdAt,
            thumbnailUrl = post.imageUrls.firstOrNull { it.isNotBlank() },
            category = post.category
        )
    }

    BoxWithConstraints(Modifier.fillMaxSize().background(WheryBackground)) {
        // 2열 너비와 실제 가용 높이로 이미지 크기를 계산한다.
        // 보통 화면에서는 스크롤 범위가 0이며, 작은 화면/큰 글자에서는 넘친 만큼만 스크롤된다.
        val cardWidth = ((maxWidth - 48.dp) / 2).coerceAtLeast(1.dp)
        val imageHeight = minOf(cardWidth * 0.88f, ((maxHeight - 310.dp) / 2).coerceAtLeast(96.dp), 220.dp)
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                .padding(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 12.dp)
        ) {
            HomeHeader(onNotificationClick, showNotifications)
            Spacer(Modifier.height(10.dp))
            SearchBar(onSearchClick)
            Spacer(Modifier.height(14.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("최근 등록된 물건", Modifier.weight(1f), color = WheryInk,
                    fontSize = 19.sp, fontWeight = FontWeight.SemiBold, lineHeight = 25.sp)
                TextButton(onClick = onSearchClick, contentPadding = PaddingValues(start = 8.dp)) {
                    Text("전체보기", color = WheryMuted, fontSize = 13.sp)
                    Icon(Icons.Outlined.KeyboardArrowRight, contentDescription = null,
                        tint = WheryMuted, modifier = Modifier.size(18.dp))
                }
            }
            Spacer(Modifier.height(6.dp))
            when {
                loading && latest.isEmpty() -> Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(Modifier.size(26.dp), color = WheryBlue, strokeWidth = 2.dp)
                }
                error != null && latest.isEmpty() -> WheryEmpty(
                    title = "게시물을 불러오지 못했어요",
                    description = "인터넷 연결을 확인하고 다시 시도해 주세요.",
                    action = "다시 시도", onAction = { postViewModel.loadPosts() }
                )
                latest.isEmpty() -> WheryEmpty(
                    title = "아직 등록된 물건이 없어요",
                    description = "하단 등록 메뉴에서 첫 번째 물건을 등록해 보세요.",
                    action = "전체보기", onAction = onSearchClick
                )
                else -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    latest.chunked(2).forEach { rowPosts ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            rowPosts.forEach { post ->
                                HomeGalleryCard(post, imageHeight, Modifier.weight(1f)) {
                                    onDetailClick?.invoke(post.id)
                                }
                            }
                            if (rowPosts.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HomeHeader(onNotificationClick: () -> Unit, showNotifications: Boolean = false) {
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            Text("어디갔지", fontSize = 25.sp, fontWeight = FontWeight.Bold,
                letterSpacing = (-0.9).sp, color = WheryInk)
            Text("?", fontSize = 25.sp, fontWeight = FontWeight.Bold, color = WheryBlue)
        }
        if (showNotifications) {
            IconButton(onClick = onNotificationClick, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Outlined.NotificationsNone, "알림", tint = WheryInk, modifier = Modifier.size(24.dp))
            }
        }
    }
}

@Composable
fun SearchBar(onClick: () -> Unit) {
    Surface(onClick = onClick, color = WherySoft, shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
        Row(Modifier.padding(horizontal = 13.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Search, contentDescription = null, tint = WheryMuted, modifier = Modifier.size(21.dp))
            Spacer(Modifier.width(9.dp))
            Text("어떤 물건을 찾고 계세요?", fontSize = 14.sp, color = WheryMuted,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
