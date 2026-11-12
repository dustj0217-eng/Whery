
package com.whery.app.ui.chat

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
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
    val unread: Int,
    val type: String
)

@Composable
fun ChatListScreen(
    onChatClick: (String) -> Unit
) {
    val ink = Color(0xFF252932)
    val muted = Color(0xFF969DA8)
    val accent = Color(0xFF477CBD)

    var searching by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    var unreadOnly by rememberSaveable { mutableStateOf(false) }

    // 임시 채팅 목록
    val chats = remember {
        listOf(
            ChatPreview(
                "test-chat-1", "김소연", "에어팟 프로 2세대",
                "네, 제가 가지고 있어요!", "오후 2:18", 2, "분실"
            ),
            ChatPreview(
                "test-chat-2", "박하늘", "파란색 체크카드",
                "학생회관에 맡겨두었습니다.", "오후 12:47", 1, "습득"
            ),
            ChatPreview(
                "test-chat-3", "정다은", "검정색 필통",
                "혹시 사진도 확인 가능할까요?", "어제", 0, "습득"
            ),
            ChatPreview(
                "test-chat-4", "이서연", "투명 카드지갑",
                "정말 감사합니다!", "월요일", 0, "분실"
            )
        )
    }

    val filtered = chats.filter {
        (!unreadOnly || it.unread > 0) &&
                (
                        it.name.contains(query, ignoreCase = true) ||
                                it.item.contains(query, ignoreCase = true) ||
                                it.message.contains(query, ignoreCase = true)
                        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {

        // 헤더
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(start = 20.dp, end = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!searching) {
                Text(
                    "채팅",
                    modifier = Modifier.weight(1f),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = ink
                )

                IconButton(onClick = { searching = true }) {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = "채팅 검색",
                        tint = ink
                    )
                }
            } else {
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            Color(0xFFF4F5F7),
                            RoundedCornerShape(10.dp)
                        )
                        .padding(
                            horizontal = 14.dp,
                            vertical = 11.dp
                        ),
                    singleLine = true,
                    textStyle = TextStyle(
                        fontSize = 14.sp,
                        color = ink
                    ),
                    decorationBox = { innerTextField ->
                        Box {
                            if (query.isEmpty()) {
                                Text(
                                    "이름 또는 물품 검색",
                                    fontSize = 14.sp,
                                    color = muted
                                )
                            }
                            innerTextField()
                        }
                    }
                )

                TextButton(
                    onClick = {
                        searching = false
                        query = ""
                    }
                ) {
                    Text(
                        "취소",
                        color = ink,
                        fontSize = 13.sp
                    )
                }
            }
        }

        // 간결한 필터
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "전체",
                fontSize = 14.sp,
                fontWeight = if (!unreadOnly) {
                    FontWeight.Bold
                } else {
                    FontWeight.Normal
                },
                color = if (!unreadOnly) ink else muted,
                modifier = Modifier
                    .clickable { unreadOnly = false }
                    .padding(end = 20.dp, top = 8.dp, bottom = 8.dp)
            )

            Text(
                "안 읽음",
                fontSize = 14.sp,
                fontWeight = if (unreadOnly) {
                    FontWeight.Bold
                } else {
                    FontWeight.Normal
                },
                color = if (unreadOnly) ink else muted,
                modifier = Modifier
                    .clickable { unreadOnly = true }
                    .padding(vertical = 8.dp)
            )
        }

        HorizontalDivider(
            color = Color(0xFFEBEDF1),
            thickness = 0.5.dp
        )

        if (filtered.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Default.ChatBubbleOutline,
                    contentDescription = null,
                    tint = Color(0xFFB5BDC9),
                    modifier = Modifier.size(36.dp)
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    "채팅 내역이 없습니다",
                    fontSize = 14.sp,
                    color = muted
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                items(filtered, key = { it.id }) { chat ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onChatClick(chat.id)
                            }
                            .padding(
                                horizontal = 20.dp,
                                vertical = 13.dp
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        // 프로필
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .background(
                                    Color(0xFFE8EDF4),
                                    RoundedCornerShape(16.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                chat.name.take(1),
                                color = Color(0xFF60758F),
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Spacer(Modifier.width(12.dp))

                        Column(Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    chat.name,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ink
                                )

                                Spacer(Modifier.width(8.dp))

                                Text(
                                    chat.type,
                                    fontSize = 11.sp,
                                    color = if (chat.type == "분실") {
                                        accent
                                    } else {
                                        Color(0xFF548B72)
                                    }
                                )
                            }

                            Spacer(Modifier.height(4.dp))

                            Text(
                                chat.message,
                                fontSize = 13.sp,
                                color = Color(0xFF58616D),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Spacer(Modifier.height(4.dp))

                            Text(
                                chat.item,
                                fontSize = 11.sp,
                                color = muted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(Modifier.width(8.dp))

                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                chat.time,
                                fontSize = 10.sp,
                                color = muted
                            )

                            Spacer(Modifier.height(12.dp))

                            if (chat.unread > 0) {
                                Box(
                                    modifier = Modifier
                                        .defaultMinSize(
                                            minWidth = 20.dp,
                                            minHeight = 20.dp
                                        )
                                        .background(
                                            accent,
                                            RoundedCornerShape(10.dp)
                                        )
                                        .padding(horizontal = 5.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        chat.unread.toString(),
                                        fontSize = 10.sp,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(start = 78.dp),
                        color = Color(0xFFF0F1F3),
                        thickness = 0.5.dp
                    )
                }
            }
        }
    }
}
