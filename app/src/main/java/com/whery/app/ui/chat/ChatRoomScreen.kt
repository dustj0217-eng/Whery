package com.whery.app.ui.chat

import android.net.Uri
import android.widget.ImageView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

private data class RoomInfo(
    val name: String,
    val item: String,
    val location: String,
    val postId: String,
    val type: String
)

private data class RoomMessage(
    val id: Int,
    val text: String = "",
    val mine: Boolean,
    val time: String,
    val imageUri: Uri? = null
)

@Composable
fun ChatRoomScreen(
    chatId: String,
    onBack: () -> Unit,
    onPostClick: (String) -> Unit = {}
) {
    val ink = Color(0xFF17191D)
    val muted = Color(0xFF707680)
    val background = Color(0xFFFFFFFF)
    val myBubble = Color(0xFFE7EDFC)

    val room = when (chatId) {
        "test-chat-2" -> RoomInfo(
            "박하늘", "파란색 체크카드",
            "학생회관 1층", "test-post-2", "습득"
        )
        "test-chat-3" -> RoomInfo(
            "정다은", "검정색 필통",
            "도서관 2층", "test-post-3", "습득"
        )
        "test-chat-4" -> RoomInfo(
            "이서연", "투명 카드지갑",
            "순헌관 1층", "test-post-4", "분실"
        )
        else -> RoomInfo(
            "김소연", "에어팟 프로 2세대",
            "학생회관 1층 카페 앞", "test-post-1", "분실"
        )
    }

    var input by remember(chatId) { mutableStateOf("") }
    var menuExpanded by remember { mutableStateOf(false) }

    val messages = remember(chatId) {
        val initial = when (chatId) {
            "test-chat-2" -> listOf(
                RoomMessage(1, "안녕하세요. 체크카드를 주우셨나요?", true, "12:40"),
                RoomMessage(2, "네, 학생회관에서 발견했어요.", false, "12:43"),
                RoomMessage(3, "학생회관에 맡겨두었습니다.", false, "12:47")
            )
            "test-chat-3" -> listOf(
                RoomMessage(1, "검정색 필통 주인이신가요?", false, "16:20"),
                RoomMessage(2, "네, 맞는 것 같아요!", true, "16:22"),
                RoomMessage(3, "혹시 사진도 확인 가능할까요?", false, "16:25")
            )
            "test-chat-4" -> listOf(
                RoomMessage(1, "카드지갑을 찾으셨나요?", false, "13:10"),
                RoomMessage(2, "네, 제 지갑인 것 같아요.", true, "13:12"),
                RoomMessage(3, "정말 감사합니다!", false, "13:15")
            )
            else -> listOf(
                RoomMessage(1, "안녕하세요! 에어팟 때문에 연락드렸어요.", false, "14:10"),
                RoomMessage(2, "혹시 어디에서 발견하셨나요?", true, "14:11"),
                RoomMessage(3, "학생회관 1층 카페 앞이요.", false, "14:15"),
                RoomMessage(4, "제 에어팟인 것 같아요!", true, "14:16"),
                RoomMessage(5, "네, 제가 가지고 있어요!", false, "14:18")
            )
        }
        mutableStateListOf<RoomMessage>().apply { addAll(initial) }
    }

    val listState = rememberLazyListState()

    LaunchedEffect(chatId, messages.size) {
        if (messages.isNotEmpty()) {
            listState.scrollToItem(messages.size)
        }
    }

    val imagePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            messages.add(
                RoomMessage(
                    id = (messages.maxOfOrNull { it.id } ?: 0) + 1,
                    mine = true,
                    time = "방금",
                    imageUri = uri
                )
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
            .imePadding()
    ) {

        // 상단 헤더
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .background(Color.White)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "뒤로 가기",
                    tint = ink
                )
            }

            Spacer(Modifier.width(4.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    room.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ink
                )
                Row(verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null,
                        tint = Color(0xFF3865FF), modifier = Modifier.size(12.dp))
                    Text("재학생 인증", fontSize = 11.sp, color = muted)
                }
            }

            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(
                        Icons.Default.MoreVert,
                        contentDescription = "더보기",
                        tint = ink
                    )
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("연결된 게시글 보기") },
                        onClick = {
                            menuExpanded = false
                            onPostClick(room.postId)
                        }
                    )
                }
            }
        }

        HorizontalDivider(color = Color(0xFFECEEF1))
        Row(
            modifier = Modifier.fillMaxWidth().background(Color.White)
                .clickable { onPostClick(room.postId) }
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Inventory2, contentDescription = null,
                tint = muted, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(room.type, fontSize = 12.sp, fontWeight = FontWeight.Medium,
                        color = if (room.type == "분실") Color(0xFF3865FF) else Color(0xFF198D68))
                    Spacer(Modifier.width(8.dp))
                    Text(room.item, modifier = Modifier.weight(1f), fontSize = 14.sp,
                        fontWeight = FontWeight.Medium, color = ink,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Text(room.location, fontSize = 12.sp, color = muted,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.width(8.dp))
            Icon(Icons.Default.ChevronRight, contentDescription = "게시글 보기",
                tint = muted, modifier = Modifier.size(18.dp))
        }
        HorizontalDivider(color = Color(0xFFECEEF1))

        // 대화 목록
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            val bubbleMaxWidth = (maxWidth * 0.65f).coerceAtMost(420.dp)
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 14.dp,
                    end = 14.dp,
                    top = 18.dp,
                    bottom = 20.dp
                )
            ) {
                item {
                    Box(Modifier.fillMaxWidth().padding(bottom = 12.dp), contentAlignment = Alignment.Center) {
                        Text("오늘", fontSize = 12.sp, color = muted)
                    }
                }

                itemsIndexed(
                    items = messages,
                    key = { _, message -> message.id }
                ) { index, chat ->
                    val grouped =
                        index > 0 && messages[index - 1].mine == chat.mine

                    Spacer(
                        Modifier.height(
                            if (grouped) 4.dp else 12.dp
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = if (chat.mine) {
                            Arrangement.End
                        } else {
                            Arrangement.Start
                        }
                    ) {
                        if (!chat.mine) {
                            if (!grouped) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .background(
                                            Color(0xFFF0F1F3),
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        room.name.take(1),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFF505660)
                                    )
                                }
                            } else {
                                Spacer(Modifier.width(30.dp))
                            }

                            Spacer(Modifier.width(8.dp))
                        }

                        Column {
                            Row(
                                verticalAlignment = Alignment.Bottom
                            ) {
                                if (chat.mine) {
                                    Text(
                                        chat.time,
                                        fontSize = 10.sp,
                                        color = muted,
                                        modifier = Modifier.padding(
                                            end = 5.dp,
                                            bottom = 2.dp
                                        )
                                    )
                                }

                                Column(
                                    modifier = Modifier
                                        .widthIn(max = bubbleMaxWidth)
                                        .background(
                                            if (chat.mine) myBubble else Color(0xFFF1F2F4),
                                            RoundedCornerShape(
                                                topStart = 10.dp,
                                                topEnd = 10.dp,
                                                bottomStart = if (chat.mine) 10.dp else 4.dp,
                                                bottomEnd = if (chat.mine) 4.dp else 10.dp
                                            )
                                        )
                                        .padding(
                                            horizontal = if (chat.imageUri != null) 5.dp else 12.dp,
                                            vertical = if (chat.imageUri != null) 5.dp else 9.dp
                                        )
                                ) {
                                    if (chat.imageUri != null) {
                                        AndroidView(
                                            factory = { context ->
                                                ImageView(context).apply {
                                                    scaleType =
                                                        ImageView.ScaleType.CENTER_CROP
                                                }
                                            },
                                            update = {
                                                it.setImageURI(chat.imageUri)
                                            },
                                            modifier = Modifier
                                                .size((bubbleMaxWidth - 10.dp).coerceAtMost(180.dp))
                                                .clip(RoundedCornerShape(6.dp))
                                        )
                                    } else {
                                        Text(
                                            chat.text,
                                            fontSize = 15.sp,
                                            lineHeight = 22.sp,
                                            color = ink
                                        )
                                    }
                                }

                                if (!chat.mine) {
                                    Text(
                                        chat.time,
                                        fontSize = 10.sp,
                                        color = muted,
                                        modifier = Modifier.padding(
                                            start = 5.dp,
                                            bottom = 2.dp
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }

        }

        HorizontalDivider(color = Color(0xFFECEEF1))
        // 하단 입력창
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(
                    start = 8.dp,
                    end = 12.dp,
                    top = 9.dp,
                    bottom = 10.dp
                ),
            verticalAlignment = Alignment.Bottom
        ) {
            IconButton(
                onClick = { imagePicker.launch("image/*") },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "사진 선택",
                    tint = Color(0xFF808893),
                    modifier = Modifier.size(25.dp)
                )
            }

            Spacer(Modifier.width(4.dp))

            BasicTextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .border(1.dp, Color(0xFFE1E4E9), RoundedCornerShape(8.dp))
                    .padding(
                        horizontal = 13.dp,
                        vertical = 11.dp
                    ),
                textStyle = TextStyle(
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = ink
                ),
                maxLines = 4,
                cursorBrush = SolidColor(Color(0xFF3865FF)),
                decorationBox = { innerTextField ->
                    Box {
                        if (input.isEmpty()) {
                            Text(
                                "메시지 입력",
                                fontSize = 14.sp,
                                color = Color(0xFF707680)
                            )
                        }
                        innerTextField()
                    }
                }
            )

            Spacer(Modifier.width(8.dp))

            IconButton(
                onClick = {
                    val text = input.trim()
                    if (text.isNotEmpty()) {
                        messages.add(
                            RoomMessage(
                                id = (messages.maxOfOrNull { it.id } ?: 0) + 1,
                                text = text,
                                mine = true,
                                time = "방금"
                            )
                        )
                        input = ""
                    }
                },
                enabled = input.isNotBlank(),
                modifier = Modifier.size(48.dp)
            ) {
                Box(Modifier.size(36.dp).background(
                    if (input.isNotBlank()) ink else Color(0xFFF0F1F3), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Default.ArrowUpward,
                        contentDescription = "메시지 전송",
                        tint = if (input.isNotBlank()) {
                            Color.White
                        } else {
                            Color(0xFF9A9FA8)
                        }
                    )
                }
            }
        }
    }
}
