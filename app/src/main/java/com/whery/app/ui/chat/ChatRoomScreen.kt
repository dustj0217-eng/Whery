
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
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
    val ink = Color(0xFF252932)
    val muted = Color(0xFF8F97A3)
    val background = Color(0xFFF0F3F7)
    val myBubble = Color(0xFFDDEBFF)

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
    val focusManager = LocalFocusManager.current

    LaunchedEffect(chatId, messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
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
                    Icons.Default.ArrowBack,
                    contentDescription = "뒤로 가기",
                    tint = ink
                )
            }

            Spacer(Modifier.width(4.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    room.name,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ink
                )
                Text(
                    "재학생 인증",
                    fontSize = 11.sp,
                    color = muted
                )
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

        // 연결된 게시글: 카드 대신 간결한 정보 행
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .clickable { onPostClick(room.postId) }
                .padding(
                    start = 20.dp,
                    end = 16.dp,
                    top = 10.dp,
                    bottom = 12.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(
                        Color(0xFFF0F2F5),
                        RoundedCornerShape(8.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Inventory2,
                    contentDescription = null,
                    tint = Color(0xFF798696),
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    "${room.type} · ${room.item}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ink,
                    maxLines = 1
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    room.location,
                    fontSize = 12.sp,
                    color = muted,
                    maxLines = 1
                )
            }

            Icon(
                Icons.Default.ChevronRight,
                contentDescription = "게시글 보기",
                tint = Color(0xFFA5ADB8),
                modifier = Modifier.size(20.dp)
            )
        }

        HorizontalDivider(
            thickness = 0.5.dp,
            color = Color(0xFFE7EAF0)
        )

        // 대화 목록
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(
                start = 14.dp,
                end = 14.dp,
                top = 18.dp,
                bottom = 20.dp
            )
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        color = Color(0xFFDDE2E9)
                    )
                    Text(
                        "오늘",
                        modifier = Modifier.padding(horizontal = 16.dp),
                        fontSize = 11.sp,
                        color = muted
                    )
                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        color = Color(0xFFDDE2E9)
                    )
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
                                    .size(34.dp)
                                    .background(
                                        Color(0xFFDCE4ED),
                                        RoundedCornerShape(12.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    room.name.take(1),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF526779)
                                )
                            }
                        } else {
                            Spacer(Modifier.width(34.dp))
                        }

                        Spacer(Modifier.width(8.dp))
                    }

                    Column {
                        if (!chat.mine && !grouped) {
                            Text(
                                room.name,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = ink,
                                modifier = Modifier.padding(bottom = 5.dp)
                            )
                        }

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
                                    .widthIn(max = 220.dp)
                                    .background(
                                        if (chat.mine) myBubble else Color.White,
                                        RoundedCornerShape(
                                            topStart = 12.dp,
                                            topEnd = 12.dp,
                                            bottomStart = if (chat.mine) 12.dp else 4.dp,
                                            bottomEnd = if (chat.mine) 4.dp else 12.dp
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
                                            .size(180.dp)
                                    )
                                } else {
                                    Text(
                                        chat.text,
                                        fontSize = 14.sp,
                                        lineHeight = 20.sp,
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
                modifier = Modifier.size(44.dp)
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
                    .defaultMinSize(minHeight = 42.dp)
                    .background(
                        Color(0xFFF5F6F8),
                        RoundedCornerShape(12.dp)
                    )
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
                decorationBox = { innerTextField ->
                    Box {
                        if (input.isEmpty()) {
                            Text(
                                "메시지를 입력하세요",
                                fontSize = 14.sp,
                                color = Color(0xFFABB1BA)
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
                        focusManager.clearFocus()
                    }
                },
                enabled = input.isNotBlank(),
                modifier = Modifier.size(42.dp)
            ) {
                Icon(
                    Icons.Default.ArrowUpward,
                    contentDescription = "메시지 전송",
                    tint = if (input.isNotBlank()) {
                        Color(0xFF477CBD)
                    } else {
                        Color(0xFFBDC3CD)
                    }
                )
            }
        }
    }
}
