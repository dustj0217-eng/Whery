package com.whery.app.ui.chat

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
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
    val ink = Color(0xFF17191D)
    val muted = Color(0xFF707680)
    val accent = Color(0xFF3865FF)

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

    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(searching) {
        if (searching) focusRequester.requestFocus()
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
                .heightIn(min = 56.dp)
                .padding(start = 20.dp, end = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!searching) {
                Text(
                    "채팅",
                    modifier = Modifier.weight(1f),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.SemiBold,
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
                        .focusRequester(focusRequester)
                        .border(1.dp, Color(0xFFE1E4E9), RoundedCornerShape(8.dp))
                        .padding(
                            horizontal = 14.dp,
                            vertical = 11.dp
                        ),
                    singleLine = true,
                    cursorBrush = SolidColor(accent),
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

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            listOf(false to "전체", true to "안 읽음").forEach { (unread, label) ->
                val selected = unreadOnly == unread
                Box(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .selectable(selected = selected, role = Role.Tab) { unreadOnly = unread },
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(label, fontSize = 14.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (selected) ink else muted)
                        if (unread) Text(chats.count { it.unread > 0 }.toString(),
                            fontSize = 12.sp, color = accent)
                    }
                    if (selected) Box(Modifier.matchParentSize()) {
                        Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(2.dp).background(ink))
                    }
                }
            }
        }
        HorizontalDivider(color = Color(0xFFECEEF1))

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
                    when { query.isNotBlank() -> "검색 결과가 없습니다"; unreadOnly -> "읽지 않은 채팅이 없습니다"; else -> "채팅 내역이 없습니다" },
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
                        modifier = Modifier.fillMaxWidth()
                            .clickable { onChatClick(chat.id) }
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier.size(40.dp).background(Color(0xFFF0F1F3), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(chat.name.take(1), color = Color(0xFF505660),
                                fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(chat.name, modifier = Modifier.weight(1f), fontSize = 15.sp,
                                    fontWeight = if (chat.unread > 0) FontWeight.SemiBold else FontWeight.Medium,
                                    color = ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Spacer(Modifier.width(8.dp))
                                Text(chat.time, fontSize = 11.sp, color = muted)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(chat.type, fontSize = 12.sp,
                                    color = if (chat.type == "분실") accent else Color(0xFF198D68))
                                Text(" · ", color = muted, fontSize = 12.sp)
                                Text(chat.item, modifier = Modifier.weight(1f), fontSize = 12.sp,
                                    color = muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(chat.message, modifier = Modifier.weight(1f), fontSize = 14.sp,
                                    color = if (chat.unread > 0) ink else muted,
                                    fontWeight = if (chat.unread > 0) FontWeight.Medium else FontWeight.Normal,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                                if (chat.unread > 0) {
                                    Spacer(Modifier.width(8.dp))
                                    Box(Modifier.defaultMinSize(minWidth = 18.dp, minHeight = 18.dp)
                                        .background(accent, CircleShape).padding(horizontal = 5.dp),
                                        contentAlignment = Alignment.Center) {
                                        Text(chat.unread.toString(), fontSize = 10.sp, color = Color.White)
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(start = 72.dp, end = 20.dp),
                        color = Color(0xFFECEEF1),
                        thickness = 0.5.dp
                    )
                }
            }
        }
    }
}
