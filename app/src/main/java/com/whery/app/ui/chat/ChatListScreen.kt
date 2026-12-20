package com.whery.app.ui.chat

import com.whery.app.ui.components.WheryEmpty
import com.whery.app.ui.components.WheryChip
import com.whery.app.data.repository.MemberRepository
import com.whery.app.data.model.PublicMemberProfile
import kotlinx.coroutines.CancellationException
import com.whery.app.ui.theme.*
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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
    chatViewModel: ChatViewModel,
    onChatClick: (String) -> Unit,
    onBrowse: (() -> Unit)? = null
) {
    val ink = WheryInk
    val muted = WheryMuted
    val accent = WheryBlue

    var searching by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    var unreadOnly by rememberSaveable { mutableStateOf(false) }

    // Firebase 실시간 채팅방 목록
    val rooms by chatViewModel.rooms.collectAsState()

// ChatRoom을 기존 UI 모델인 ChatPreview로 변환
    val profiles = remember(chatViewModel.currentUserId) { mutableStateMapOf<String, PublicMemberProfile>() }
    val memberRepo = remember { MemberRepository() }
    val ids = rooms.map { it.participantId }.filter { it.isNotBlank() }.distinct()
    LaunchedEffect(ids, chatViewModel.currentUserId) {
        ids.forEach { uid ->
            try { memberRepo.getPublicProfile(uid)?.let { profiles[uid] = it } }
            catch (e: CancellationException) { throw e } catch (_: Exception) { }
        }
    }
    val chats = rooms.map { room ->

        ChatPreview(
            id = room.id,
            name = profiles[room.participantId]?.nickname?.takeIf { it.isNotBlank() } ?: room.participantName,
            item = room.post.title,
            message = room.lastMessagePreview.ifBlank {
                "대화를 시작해 보세요."
            },
            time = if (room.lastMessageAt > 0L) {
                SimpleDateFormat(
                    "a h:mm",
                    Locale.KOREAN
                ).format(Date(room.lastMessageAt))
            } else {
                ""
            },
            unread = room.unreadCount,
            type = room.post.type.displayName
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
                        .background(WherySoft, RoundedCornerShape(14.dp))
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

        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            WheryChip("전체", !unreadOnly) { unreadOnly = false }
            WheryChip("안 읽음 ${chats.count { it.unread > 0 }}", unreadOnly) { unreadOnly = true }
        }
        HorizontalDivider(color = WheryLine)

        if (filtered.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                WheryEmpty(
                    title = when { query.isNotBlank() -> "검색 결과가 없어요"; unreadOnly -> "읽지 않은 채팅이 없어요"; else -> "아직 채팅이 없어요" },
                    description = "찾고 있는 물건을 발견하면 작성자에게 연락해 보세요.", icon = Icons.Default.ChatBubbleOutline,
                    action = if (query.isNotBlank() || unreadOnly) "조건 초기화" else if (onBrowse != null) "분실물 둘러보기" else null,
                    onAction = { if (query.isNotBlank() || unreadOnly) { query = ""; unreadOnly = false } else onBrowse?.invoke() })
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
                            modifier = Modifier.size(48.dp).background(WheryBlueSoft, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(chat.name.take(1), color = WheryBlue,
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
                                    color = if (chat.type == "분실") accent else WheryGreen)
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
                        color = WheryLine,
                        thickness = 0.5.dp
                    )
                }
            }
        }
    }
}
