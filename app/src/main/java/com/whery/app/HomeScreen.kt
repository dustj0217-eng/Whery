package com.whery.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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


class HomeScreen : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WheryTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) {
                    HomeScreen()
                }
            }
        }
    }
}

@Composable
fun HomeScreen(
    onNotificationClick:() -> Unit,
    onSearchClick:() -> Unit,
    onLostClick:() -> Unit,
    onFindClick:() -> Unit
) {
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
    onClick: () -> Unit,
    selectedPlace: HomeRepository.PlaceScope,
    selectedCategory: HomeRepository.ItemCategory
    onPlaceChange: (HomeRepository.PlaceScope) -> Unit,
    onCategoryChange: (HomeRepository.ItemCategory) -> Unit,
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
                items = HomeRepository.PlaceScope.entries,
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
                items = HomeRepository.ItemCategory.entries,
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




