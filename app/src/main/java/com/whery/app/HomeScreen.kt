package com.whery.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.runtime.getValue
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.SaveableStateHolder
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.whery.app.ui.theme.WheryTheme
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.whery.app.ui.theme.HomeFeed
import com.whery.app.ui.theme.HomePostCard
import com.whery.app.ui.theme.HomeViewModel

@Composable
fun HomeScreen(
    onNotificationClick:() -> Unit,
    onSearchClick:() -> Unit,
    onLostClick:() -> Unit,
    onFindClick:() -> Unit,
    onDetailClick: ((String) -> Unit)? = null


) {
    val repository = LocalHomeRepository.current

    val factory = remember(repository) {
        HomeViewModel.factory(repository)
    }

    val homeViewModel: HomeViewModel = viewModel(
        factory = factory
    )

    val state by homeViewModel.uiState.collectAsStateWithLifecycle()

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    val scope = rememberCoroutineScope()

    Scaffold() {innerpadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerpadding)
        ) {
            item(key = "header"){
                HomeHeader(
                onNotificationClick = onNotificationClick
                )
            }
            item(key = "search"){
                SearchBar (
                    onClick = onSearchClick
                )
            }
            item(key = "actions"){
                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)

                ) {
                    HomeActionCard(
                        modifier = Modifier.weight(1f),
                        title = "분실햇어요",
                        description = "잃어버린 물건을 등록하고 \n비슷한 습득물을 찾아보세요.",
                        icon = Icons.Outlined.Search,
                        backgroundColor = Color(0xFFEEF2FF),
                        iconColor = Color.Blue,
                        onClick = onLostClick
                    )
                    HomeActionCard(
                        modifier = Modifier.weight(1f),
                        title = "주웠어요/봤어요",
                        description = "발견위치와 보관 상태를 남겨 \n주인에게 알려주세요.",
                        icon = Icons.Outlined.AutoAwesome,
                        backgroundColor = Color(0xFFEEF8F2),
                        iconColor = Color(0xFF329A73),
                        onClick = onFindClick
                    )
                }
                }
            item(key = "filters") {
                HomeFilter(
                    selectedPlace = state.query.place,
                    selectedCategory = state.query.category,
                    onPlaceChange = homeViewModel::selectPlace,
                    onCategoryChange = homeViewModel::selectCategory,
                    onSearchClick = onSearchClick
                )
            }
            item(key = "feed_header") {
                Column(
                    modifier = Modifier.padding(horizontal = 24.dp)
                ) {
                    Text(
                        text = "최근 등록",
                        color = Color.LightGray,
                        fontSize = 11.sp
                    )

                    Spacer(Modifier.height(5.dp))

                    Row(
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            text = "지금 올라온 분실·습득물",
                            modifier = Modifier.weight(1f),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )

                        val feed = state.feed

                        if (feed is HomeFeed.Content) {
                            // 서버 전체 개수가 아니라 현재 불러온 개수
                            Text(
                                text = "${feed.posts.size}개",
                                color = Color.LightGray,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }

            when (val feed = state.feed) {

                HomeFeed.Loading -> {
                    item(key = "loading") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),

                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(28.dp),
                                color = Color.Blue
                            )
                        }
                    }
                }

                is HomeFeed.Error -> {
                    item(key = "error") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp),

                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = feed.message,
                                color = Color.LightGray,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center
                            )

                            TextButton(
                                onClick = homeViewModel::retry
                            ) {
                                Text(
                                    text = "다시 시도",
                                    color = Color.Blue
                                )
                            }
                        }
                    }
                }

                is HomeFeed.Content -> {
                    if (feed.posts.isEmpty()) {
                        item(key = "empty") {
                            Text(
                                text = "조건에 맞는 게시물이 아직 없어요.",
                                modifier = Modifier.padding(
                                    horizontal = 24.dp,
                                    vertical = 20.dp
                                ),
                                color = Color.LightGray,
                                fontSize = 13.sp
                            )
                        }
                    }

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

@Composable
fun HomeHeader( //맨위
    onNotificationClick: () -> Unit //알림 버튼누른 후 동작
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
    ) {
        Column() {
            Row() {
                Text(
                    text = "어디갔지"
                )
                Spacer(Modifier.width(24.dp))
                Text(
                    text = "교내 분실물"
                )
            }
            Spacer(Modifier.height(35.dp))
            Text(
                text = "찾는 시간을 줄여드릴게요.",
                fontWeight = FontWeight.Bold,
                fontSize = 35.sp
            )
        }
        IconButton(
            onClick = onNotificationClick,
            colors = IconButtonDefaults.filledIconButtonColors(Color.LightGray)
        ) {
            Icon(
                imageVector = Icons.Outlined.NotificationsNone,
                contentDescription = "알림"
            )
        }

    }
}

@Composable
fun SearchBar(
    onClick: () -> Unit
) {
    var searchText by rememberSaveable { mutableStateOf("") }
    Surface(onClick = onClick, color = Color.LightGray) {
        Row() {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = "검색", tint = Color.Gray
            )
            Spacer(Modifier.width(16.dp))
            TextField(
                value = searchText,
                onValueChange = { Text -> searchText = Text },
                placeholder = { Text("물건명, 장소, 특징으로 검색") },
            )
            Spacer(Modifier.width(40.dp))
            Icon(
                imageVector = Icons.Outlined.Tune,
                contentDescription = "필터", tint = Color.Gray
            )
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
    Surface(
        onClick = onClick,
        color = backgroundColor,
        shape = RoundedCornerShape(24.dp),
        modifier = modifier

    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Surface(
                color = Color.White,
                shape = CircleShape,
                shadowElevation = 1.dp
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier
                        .padding(10.dp)
                        .size(19.dp)
                )
            }
            Spacer(modifier.width(16.dp))
            Text(text = title)
            Spacer(modifier.width(6.dp))
            Text(text = description)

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
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth() ,
                    verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "어디에서 찾을까요?",
                modifier = Modifier.weight(1f),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )

            TextButton(
                onClick = onSearchClick
            ) {
                Text(
                    text = "상세 검색",
                    color = Color.LightGray,
                    fontSize = 11.sp
                )
            }
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                items = PlaceScope.entries,
                key = { it.name }
            ) { place ->
                HomeFilterChip(
                    text = place.label,
                    selected = selectedPlace == place,
                    onClick = { onPlaceChange(place) }
                )
            }
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                items = ItemCategory.entries,
                key = { it.name }
            ) { category ->
                HomeFilterChip(
                    text = category.label,
                    selected = selectedCategory == category,
                    onClick = { onCategoryChange(category) }
                )
            }
        }
    }
    }

@Composable
fun HomeFilterChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit) {
    Surface(
        selected = selected,
        onClick = onClick,

        color = if (selected) Color.Black else Color.LightGray,
        contentColor = if (selected) Color.White else Color.Gray,

        shape = CircleShape
    ) {
        Box(
            modifier = Modifier
                .defaultMinSize(minHeight = 40.dp)
                .padding(horizontal = 14.dp),

            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

    }
}
@Composable
private fun HomeBottomBar(
    onSearchClick: () -> Unit,
    onChatClick: () -> Unit,
    onPostClick: () -> Unit,
    onMyClick: () -> Unit
) {
    Surface(
        color = Color.White,
        shadowElevation = 12.dp
    ) {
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
            HomeBottomItem(
                label = "홈",
                icon = Icons.Outlined.Home,
                selected = true,
                onClick = {},
                modifier = Modifier.weight(1f)
            )

            HomeBottomItem(
                label = "검색",
                icon = Icons.Outlined.Search,
                onClick = onSearchClick,
                modifier = Modifier.weight(1f)
            )

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                FloatingActionButton(
                    onClick = onPostClick,
                    shape = CircleShape,
                    containerColor = Color.Black,
                    contentColor = Color.White,
                    modifier = Modifier.size(54.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = "게시물 등록"
                    )
                }
            }

            HomeBottomItem(
                label = "채팅",
                icon = Icons.Outlined.ChatBubbleOutline,
                onClick = onChatClick,
                modifier = Modifier.weight(1f)
            )

            HomeBottomItem(
                label = "마이",
                icon = Icons.Outlined.AccountCircle,
                onClick = onMyClick,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun HomeBottomItem(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false
) {
    val color = if (selected) Color.Black else Color.LightGray

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .heightIn(min = 52.dp)
            .padding(vertical = 6.dp),

        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(22.dp)
        )

        Text(
            text = label,
            color = color,
            fontSize = 10.sp
        )
    }
}




