package com.whery.app.ui.home

import android.text.format.DateUtils
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.SubcomposeAsyncImage
import com.whery.app.ui.theme.*

private data class ItemVisual(val icon: ImageVector, val background: Color, val foreground: Color)

private fun itemVisual(category: String): ItemVisual = when (category) {
    "audio" -> ItemVisual(Icons.Default.Headphones, Color(0xFFEDF0FC), Color(0xFF5268B7))
    "card", "id" -> ItemVisual(Icons.Default.CreditCard, Color(0xFFF1EDF8), Color(0xFF8269AA))
    "wallet" -> ItemVisual(Icons.Default.AccountBalanceWallet, Color(0xFFF5EEE6), Color(0xFF95704B))
    "umbrella" -> ItemVisual(Icons.Default.Umbrella, Color(0xFFE5F2ED), Color(0xFF47836D))
    "charge" -> ItemVisual(Icons.Default.ElectricalServices, Color(0xFFEAF0F8), Color(0xFF5C789E))
    "tumbler" -> ItemVisual(Icons.Default.LocalCafe, Color(0xFFF5EEE6), Color(0xFF95704B))
    "bag" -> ItemVisual(Icons.Default.Backpack, Color(0xFFE5F2ED), Color(0xFF47836D))
    "key" -> ItemVisual(Icons.Default.Key, Color(0xFFFAF1DB), Color(0xFF9B7B35))
    "electronics" -> ItemVisual(Icons.Default.Devices, Color(0xFFEAF0F8), Color(0xFF5C789E))
    else -> ItemVisual(Icons.Default.Inventory2, WherySoft, WheryMuted)
}

@Composable
private fun PostThumbnail(post: HomePost, modifier: Modifier, iconSize: Dp, radius: Dp) {
    val visual = itemVisual(post.category)
    Box(modifier.clip(RoundedCornerShape(radius)).background(visual.background), contentAlignment = Alignment.Center) {
        if (post.thumbnailUrl.isNullOrBlank()) {
            Icon(visual.icon, contentDescription = "물품 사진 없음", tint = visual.foreground, modifier = Modifier.size(iconSize))
        } else {
            SubcomposeAsyncImage(
                model = post.thumbnailUrl, contentDescription = "${post.title} 사진",
                contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize(),
                loading = { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(Modifier.size(20.dp), color = WheryBlue, strokeWidth = 2.dp)
                } },
                error = { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(visual.icon, "사진을 불러오지 못했어요", tint = visual.foreground, modifier = Modifier.size(iconSize))
                } }
            )
        }
    }
}

private fun relativeTime(time: Long): String = if (time > 0) {
    DateUtils.getRelativeTimeSpanString(time, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS).toString()
} else ""

@Composable
private fun StatusText(post: HomePost) {
    Text(post.type.label, color = if (post.type == PostType.FOUND) WheryGreen else WheryBlue,
        fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold)
}

// 홈 전용: 사진이 주인공인 2열 갤러리 카드.
@Composable
internal fun HomeGalleryCard(post: HomePost, imageHeight: Dp, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(onClick = onClick, modifier = modifier, color = WheryBackground, shape = RoundedCornerShape(12.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            PostThumbnail(post, Modifier.fillMaxWidth().height(imageHeight), 40.dp, 12.dp)
            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                StatusText(post)
                Text(relativeTime(post.time), color = WheryMuted, fontSize = 11.sp, lineHeight = 15.sp,
                    maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            }
            Text(post.title.ifBlank { "제목 없는 물건" }, color = WheryInk,
                fontSize = 15.sp, lineHeight = 19.sp, fontWeight = FontWeight.Medium,
                modifier = Modifier.fillMaxWidth().heightIn(min = 38.dp), maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(post.locationName.ifBlank { "장소 미입력" }, color = WheryMuted, fontSize = 12.sp,
                lineHeight = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

// 검색 전용: 별도 카드 테두리/그림자 없이 간결한 구분선과 촘촘한 행.
@Composable
internal fun HomePostCard(post: HomePost, onClick: () -> Unit) {
    Surface(onClick = onClick, color = WheryBackground, modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp)) {
        Column {
            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                PostThumbnail(post, Modifier.size(76.dp), 28.dp, 10.dp)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    StatusText(post)
                    Text(post.title.ifBlank { "제목 없는 물건" }, color = WheryInk,
                        fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium,
                        maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(listOf(post.locationName, relativeTime(post.time)).filter { it.isNotBlank() }.joinToString(" · "),
                        color = WheryMuted, fontSize = 12.sp, lineHeight = 17.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            HorizontalDivider(color = WheryLine)
        }
    }
}
