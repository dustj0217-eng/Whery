package com.whery.app.ui.notification

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.whery.app.data.model.NotificationType
import com.whery.app.data.model.WheryNotification
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val NotiInk = Color(0xFF17191D)
private val NotiGray = Color(0xFF707680)
private val NotiBlue = Color(0xFF3865FF)
private val NotiGreen = Color(0xFF258561)
private val NotiLine = Color(0xFFECEEF1)

@Composable
fun NotificationScreen(
    notificationViewModel: NotificationViewModel,
    onBack: () -> Unit,
    onChatClick: (String) -> Unit,
    onPostClick: (String) -> Unit
) {
    val notifications by notificationViewModel
        .notifications.collectAsState()

    val isLoading by notificationViewModel
        .isLoading.collectAsState()

    val errorMessage by notificationViewModel
        .errorMessage.collectAsState()

    var selectedFilter by rememberSaveable {
        mutableStateOf("전체")
    }

    val filteredNotifications = notifications.filter {
        when (selectedFilter) {
            "채팅" -> it.type == NotificationType.CHAT
            "분실물" -> it.type == NotificationType.LOST_ITEM
            else -> true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {

        // 상단 제목 영역
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.Outlined.ArrowBack,
                    contentDescription = "뒤로가기",
                    tint = NotiInk
                )
            }

            Text(
                text = "알림",
                fontSize = 24.sp,
                fontWeight = FontWeight.SemiBold,
                color = NotiInk,
                modifier = Modifier.weight(1f)
            )

            TextButton(
                onClick = {
                    notificationViewModel.markAllAsRead()
                },
                enabled = notifications.any { !it.isRead }
            ) {
                Text(
                    text = "모두 읽음",
                    fontSize = 13.sp,
                    color = if (notifications.any { !it.isRead })
                        NotiBlue else NotiGray
                )
            }
        }

        // 알림 필터
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("전체", "채팅", "분실물").forEach { filter ->
                NotificationFilter(
                    text = filter,
                    selected = selectedFilter == filter,
                    onClick = {
                        selectedFilter = filter
                    }
                )
            }
        }

        HorizontalDivider(color = NotiLine)

        when {

            // 로딩 화면
            isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = NotiBlue
                    )
                }
            }

            // 알림이 없는 경우
            filteredNotifications.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Outlined.NotificationsNone,
                            contentDescription = null,
                            tint = NotiGray,
                            modifier = Modifier.size(48.dp)
                        )

                        Spacer(Modifier.height(12.dp))

                        Text(
                            text = "아직 알림이 없어요.",
                            color = NotiGray,
                            fontSize = 15.sp
                        )
                    }
                }
            }

            // 알림 목록
            else -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(20.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(10.dp)
                ) {
                    items(
                        items = filteredNotifications,
                        key = { it.id }
                    ) { notification ->

                        NotificationCard(
                            notification = notification,
                            onClick = {
                                notificationViewModel.markAsRead(
                                    notification.id
                                )

                                when (notification.type) {
                                    NotificationType.CHAT -> {
                                        if (
                                            notification.roomId.isNotBlank()
                                        ) {
                                            onChatClick(
                                                notification.roomId
                                            )
                                        }
                                    }

                                    NotificationType.LOST_ITEM -> {
                                        if (
                                            notification.postId.isNotBlank()
                                        ) {
                                            onPostClick(
                                                notification.postId
                                            )
                                        }
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    // 오류 안내
    errorMessage?.let { message ->
        AlertDialog(
            onDismissRequest = {
                notificationViewModel.clearError()
            },
            title = {
                Text("알림")
            },
            text = {
                Text(message)
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        notificationViewModel.clearError()
                    }
                ) {
                    Text("확인")
                }
            }
        )
    }
}

// 알림 필터 버튼
@Composable
private fun NotificationFilter(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        color = if (selected) NotiInk else Color.White,
        border = if (selected) null else
            androidx.compose.foundation.BorderStroke(
                1.dp,
                NotiLine
            )
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(
                horizontal = 14.dp,
                vertical = 9.dp
            ),
            color = if (selected) Color.White else NotiGray,
            fontSize = 13.sp
        )
    }
}

// 개별 알림 카드
@Composable
private fun NotificationCard(
    notification: WheryNotification,
    onClick: () -> Unit
) {
    val isChat = notification.type == NotificationType.CHAT

    val iconColor = if (isChat) NotiBlue else NotiGreen

    val timeText = if (notification.createdAt > 0L) {
        SimpleDateFormat(
            "M월 d일 a h:mm",
            Locale.KOREAN
        ).format(Date(notification.createdAt))
    } else {
        ""
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (notification.isRead) {
            Color(0xFFF7F8FA)
        } else {
            Color(0xFFF1F5FF)
        }
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {

            // 알림 종류 아이콘
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(
                        iconColor.copy(alpha = 0.1f),
                        RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isChat) {
                        Icons.Outlined.ChatBubbleOutline
                    } else {
                        Icons.Outlined.Search
                    },
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(Modifier.width(12.dp))

            // 알림 내용
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement =
                    Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = notification.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = NotiInk
                )

                Text(
                    text = notification.message,
                    fontSize = 13.sp,
                    color = NotiGray
                )

                Text(
                    text = timeText,
                    fontSize = 11.sp,
                    color = NotiGray
                )
            }

            Spacer(Modifier.width(8.dp))

            // 읽지 않은 알림 표시
            if (!notification.isRead) {
                Box(
                    modifier = Modifier
                        .padding(top = 5.dp)
                        .size(7.dp)
                        .background(
                            NotiBlue,
                            CircleShape
                        )
                )
            }

            Spacer(Modifier.width(6.dp))

            Icon(
                Icons.Outlined.ChevronRight,
                contentDescription = null,
                tint = NotiGray,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}