
package com.whery.app.ui.chat

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class ChatPreview(
    val id: String,
    val name: String,
    val item: String,
    val message: String,
    val time: String,
    val unreadCount: Int,
    val type: String
)

@Composable
fun ChatListScreen(
    onChatClick: (String) -> Unit
) {
    val darkColor = Color(0xFF252A35)
    val blueColor = Color(0xFF6688BE)

    var searchText by rememberSaveable {
        mutableStateOf("")
    }

    var unreadOnly by rememberSaveable {
        mutableStateOf(false)
    }

    // 서버 연결 전 화면 확인용 임시 데이터
    val chats = remember {
        listOf(
            ChatPreview(
                "test-chat-1",
                "김소연",
                "에어팟 프로 2세대",
                "네, 제가 가지고 있어요!",
                "14:18",
                2,
                "분실"
            ),
            ChatPreview(
                "test-chat-2",
                "박하늘",
                "파란색 체크카드",
                "학생회관에 맡겨두었습니다.",
                "12:47",
                1,
                "습득"
            ),
            ChatPreview(
                "test-chat-3",
                "정다은",
                "검정색 필통",
                "혹시 사진도 확인 가능할까요?",
                "어제",
                0,
                "습득"
            ),
            ChatPreview(
                "test-chat-4",
                "이서연",
                "투명 카드지갑",
                "정말 감사합니다!",
                "월요일",
                0,
                "분실"
            )
        )
    }

    val filteredChats = chats.filter {
        val matchesSearch =
            it.name.contains(searchText, ignoreCase = true) ||
                    it.item.contains(searchText, ignoreCase = true)

        val matchesUnread =
            !unreadOnly || it.unreadCount > 0

        matchesSearch && matchesUnread
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {

        Column(
            modifier = Modifier.padding(
                start = 22.dp,
                end = 22.dp,
                top = 28.dp,
                bottom = 18.dp
            )
        ) {

            Text(
                text = "채팅",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = darkColor
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "분실물에 대해 안전하게 대화해 보세요.",
                fontSize = 13.sp,
                color = Color(0xFF9299A5)
            )

            Spacer(modifier = Modifier.height(22.dp))

            // 채팅 검색
            OutlinedTextField(
                value = searchText,
                onValueChange = {
                    searchText = it
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        "이름 또는 물품명 검색",
                        fontSize = 13.sp,
                        color = Color(0xFFA5ABB5)
                    )
                },
                leadingIcon = {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = null,
                        tint = Color(0xFF929AA7)
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFFF6F8FB),
                    unfocusedContainerColor = Color(0xFFF6F8FB),
                    focusedBorderColor = Color(0xFFB6C9EB),
                    unfocusedBorderColor = Color.Transparent
                )
            )

            Spacer(modifier = Modifier.height(17.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "전체 ${filteredChats.size}개",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = darkColor
                )

                FilterChip(
                    selected = unreadOnly,
                    onClick = {
                        unreadOnly = !unreadOnly
                    },
                    label = {
                        Text(
                            "안 읽은 채팅",
                            fontSize = 12.sp
                        )
                    },
                    shape = RoundedCornerShape(20.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFFEDF3FC),
                        selectedLabelColor = blueColor
                    )
                )
            }
        }

        HorizontalDivider(
            color = Color(0xFFF0F2F5)
        )

        if (filteredChats.isEmpty()) {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "채팅 내역이 없습니다.",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = darkColor
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "다른 이름이나 물품명으로 검색해 보세요.",
                        fontSize = 12.sp,
                        color = Color(0xFF9BA2AD)
                    )
                }
            }

        } else {

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    horizontal = 20.dp,
                    vertical = 8.dp
                )
            ) {
                items(
                    items = filteredChats,
                    key = { it.id }
                ) { chat ->

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onChatClick(chat.id)
                            }
                            .padding(vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        // 프로필
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .background(
                                    Color(0xFFEBF1FC),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = chat.name.take(1),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = blueColor
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        // 채팅 내용
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {

                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                Text(
                                    text = chat.name,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = darkColor
                                )

                                Spacer(modifier = Modifier.width(7.dp))

                                Text(
                                    text = chat.type,
                                    fontSize = 10.sp,
                                    color = if (chat.type == "분실") {
                                        blueColor
                                    } else {
                                        Color(0xFF609E83)
                                    },
                                    modifier = Modifier
                                        .background(
                                            if (chat.type == "분실") {
                                                Color(0xFFEDF3FC)
                                            } else {
                                                Color(0xFFEDF7F2)
                                            },
                                            RoundedCornerShape(6.dp)
                                        )
                                        .padding(
                                            horizontal = 6.dp,
                                            vertical = 3.dp
                                        )
                                )
                            }

                            Spacer(modifier = Modifier.height(5.dp))

                            Text(
                                text = chat.item,
                                fontSize = 12.sp,
                                color = Color(0xFF8894A5),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = chat.message,
                                fontSize = 13.sp,
                                color = Color(0xFF525967),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // 시간 및 읽지 않은 메시지
                        Column(
                            horizontalAlignment = Alignment.End
                        ) {

                            Text(
                                text = chat.time,
                                fontSize = 10.sp,
                                color = Color(0xFFA0A6B0)
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            if (chat.unreadCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .background(
                                            darkColor,
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = chat.unreadCount.toString(),
                                        fontSize = 10.sp,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(
                        color = Color(0xFFF3F4F6)
                    )
                }
            }
        }
    }
}
