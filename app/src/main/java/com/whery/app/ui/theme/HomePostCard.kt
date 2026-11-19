package com.whery.app.ui.theme

import android.text.format.DateUtils
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.SubcomposeAsyncImage
import com.whery.app.HomePost
import com.whery.app.HomeRepository
import com.whery.app.PostType

@Composable
internal fun HomePostCard(
    post: HomePost,
    onClick: () -> Unit
) {
    val context = LocalContext.current

    val accentColor = if (post.type == PostType.LOST) {
        Color.Blue
    } else {
        Color(0xFF329A73)
    }

    val thumbnailColor = if (post.type == PostType.LOST) {
        Color(0xFFE8EEFF)
    } else {
        Color(0xFFE5F4EC)
    }


    Surface(
        onClick = onClick,
        color = Color(0xFFF7F8FA),
        shape = RoundedCornerShape(24.dp),

        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(17.dp))
                    .background(thumbnailColor)
            ) {
                if (post.thumbnailUrl.isNullOrBlank()) {
                    PostImagePlaceholder(
                        backgroundColor = thumbnailColor,
                        iconColor = accentColor
                    )
                } else {
                    SubcomposeAsyncImage(
                        model = post.thumbnailUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),

                        loading = {
                            PostImagePlaceholder(
                                backgroundColor = thumbnailColor,
                                iconColor = accentColor
                            )
                        },

                        error = {
                            PostImagePlaceholder(
                                backgroundColor = thumbnailColor,
                                iconColor = accentColor
                            )
                        }
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = thumbnailColor,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = post.type.label,
                            modifier = Modifier.padding(
                                horizontal = 7.dp,
                                vertical = 3.dp
                            ),
                            color = accentColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = DateUtils.formatDateTime(
                            context,
                            post.time,
                            DateUtils.FORMAT_SHOW_DATE or
                                    DateUtils.FORMAT_SHOW_TIME
                        ),
                        modifier = Modifier.weight(1f),
                        color = Color.LightGray,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis // ...
                    )
                }

                Text(
                    text = post.title,
                    color = Color.Black,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = post.locationName,
                    color = Color.LightGray,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Icon(
                imageVector = Icons.Outlined.ChevronRight,
                contentDescription = null,
                tint = Color.Gray,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun PostImagePlaceholder( // 기본 이미지 설정
    backgroundColor: Color,
    iconColor: Color
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor),

        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.Search,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(24.dp)
        )
    }
}