
package com.whery.app.ui.chat

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class ChatMessage(
    val id: Int,
    val text: String,
    val isMine: Boolean,
    val time: String
)

private data class ChatRoomInfo(
    val name: String,
    val item: String,
    val location: String,
    val type: String,
    val postId: String
)

@Composable
fun ChatRoomScreen(
    chatId: String,
    onBack: () -> Unit,
    onPostClick: (String) -> Unit = {}
) {
    val darkColor = Color(0xFF252A35)
    val blueColor = Color(0xFF6688BE)

    val room = when (chatId) {
        "test-chat-2" -> ChatRoomInfo(
            "박하늘",
            "파란색 체크카드",
            "학생회관 · 1층",
            "습득",
            "test-post-2"
        )
        "test-chat-3" -> ChatRoomInfo(
            "정다은",
            "검정색 필통",
            "도서관 · 2층",
            "습득",
            "test-post-3"
        )
        "test-chat-4" -> ChatRoomInfo(
            "이서연",
            "투명 카드지갑",
            "순헌관 · 1층 로비",
            "분실",
            "test-post-4"
        )
        else -> ChatRoomInfo(
            "김소연",
            "에어팟 프로 2세대",
            "학생회관 · 1층 카페 앞",
            "분실",
            "test-post-1"
        )
    }

    var message by remember(chatId) {
        mutableStateOf("")
    }

    var showMenu by remember {
        mutableStateOf(false)
    }

    // 채팅방별 화면 확인용 임시 메시지
    val messages = remember(chatId) {
        val initialMessages = when (chatId) {
            "test-chat-2" -> listOf(
                ChatMessage(1, "안녕하세요. 체크카드를 주우셨나요?", true, "12:40"),
                ChatMessage(2, "네! 학생회관에서 발견했어요.", false, "12:43"),
                ChatMessage(3, "학생회관에 맡겨두었습니다.", false, "12:47")
            )
            "test-chat-3" -> listOf(
                ChatMessage(1, "혹시 검정색 필통 주인이신가요?", false, "16:20"),
                ChatMessage(2, "네, 맞는 것 같아요.", true, "16:22"),
                ChatMessage(3, "혹시 사진도 확인 가능할까요?", false, "16:25")
            )
            "test-chat-4" -> listOf(
                ChatMessage(1, "카드지갑을 찾으신 것 같아요!", false, "13:10"),
                ChatMessage(2, "네, 정말 제 지갑이에요.", true, "13:12"),
                ChatMessage(3, "정말 감사합니다!", false, "13:15")
            )
            else -> listOf(
                ChatMessage(1, "안녕하세요. 올리신 에어팟을 보고 연락드렸어요!", false, "14:10"),
                ChatMessage(2, "혹시 어디에서 발견하셨나요?", true, "14:11"),
                ChatMessage(3, "학생회관 1층 카페 앞에서 발견했어요.", false, "14:15"),
                ChatMessage(4, "제 에어팟인 것 같아요!", true, "14:16"),
                ChatMessage(5, "네, 제가 가지고 있어요!", false, "14:18")
            )
        }

        mutableStateListOf<ChatMessage>().apply {
            addAll(initialMessages)
        }
    }

    val listState = rememberLazyListState()

    LaunchedEffect(chatId, messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(
                messages.lastIndex
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F9FD))
            .imePadding()
    ) {

        // 상단 헤더
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(
                    horizontal = 10.dp,
                    vertical = 10.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {

            IconButton(onClick = onBack) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "뒤로 가기",
                    tint = darkColor
                )
            }

            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(
                        Color(0xFFEBF1FC),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = room.name.take(1),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = blueColor
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = room.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = darkColor
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "재학생 인증",
                    fontSize = 11.sp,
                    color = blueColor
                )
            }

            Box {
                IconButton(
                    onClick = {
                        showMenu = true
                    }
                ) {
                    Icon(
                        Icons.Default.MoreVert,
                        contentDescription = "더보기",
                        tint = darkColor
                    )
                }

                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = {
                        showMenu = false
                    }
                ) {
                    DropdownMenuItem(
                        text = {
                            Text("연결된 게시글 보기")
                        },
                        onClick = {
                            showMenu = false
                            onPostClick(room.postId)
                        }
                    )
                }
            }
        }

        // 연결된 분실물 게시글
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 16.dp,
                    vertical = 12.dp
                ),
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            shadowElevation = 1.dp
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onPostClick(room.postId)
                    }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .background(
                            Color(0xFFEDF3FE),
                            RoundedCornerShape(12.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = null,
                        tint = blueColor
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = room.type,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = blueColor
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = room.item,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = darkColor
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = room.location,
                        fontSize = 11.sp,
                        color = Color(0xFF9299A5)
                    )
                }

                Icon(
                    Icons.Default.ChevronRight,
                    contentDescription = "게시글 보기",
                    tint = Color(0xFFADB3BE)
                )
            }
        }

        // 날짜 표시
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "오늘",
                fontSize = 11.sp,
                color = Color(0xFF9299A5),
                modifier = Modifier
                    .background(
                        Color(0xFFEDF0F5),
                        RoundedCornerShape(20.dp)
                    )
                    .padding(
                        horizontal = 14.dp,
                        vertical = 6.dp
                    )
            )
        }

        // 대화 목록
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            state = listState,
            contentPadding = PaddingValues(
                horizontal = 16.dp,
                vertical = 12.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(
                items = messages,
                key = { it.id }
            ) { chat ->

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (chat.isMine) {
                        Arrangement.End
                    } else {
                        Arrangement.Start
                    }
                ) {

                    Column(
                        horizontalAlignment = if (chat.isMine) {
                            Alignment.End
                        } else {
                            Alignment.Start
                        }
                    ) {

                        Box(
                            modifier = Modifier
                                .widthIn(max = 270.dp)
                                .background(
                                    color = if (chat.isMine) {
                                        darkColor
                                    } else {
                                        Color.White
                                    },
                                    shape = RoundedCornerShape(
                                        topStart = 16.dp,
                                        topEnd = 16.dp,
                                        bottomStart = if (chat.isMine) {
                                            16.dp
                                        } else {
                                            4.dp
                                        },
                                        bottomEnd = if (chat.isMine) {
                                            4.dp
                                        } else {
                                            16.dp
                                        }
                                    )
                                )
                                .padding(
                                    horizontal = 15.dp,
                                    vertical = 12.dp
                                )
                        ) {
                            Text(
                                text = chat.text,
                                fontSize = 13.sp,
                                lineHeight = 20.sp,
                                color = if (chat.isMine) {
                                    Color.White
                                } else {
                                    Color(0xFF343944)
                                }
                            )
                        }

                        Spacer(modifier = Modifier.height(5.dp))

                        Text(
                            text = chat.time,
                            fontSize = 10.sp,
                            color = Color(0xFFA3A9B3)
                        )
                    }
                }
            }
        }

        // 메시지 입력창
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(
                    horizontal = 12.dp,
                    vertical = 10.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {

            // 사진 첨부는 서버 및 파일 처리 연결 전 디자인만 표시
            Box(
                modifier = Modifier
                    .size(38.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "사진 첨부 예정",
                    tint = Color(0xFF9DA6B4),
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            OutlinedTextField(
                value = message,
                onValueChange = {
                    message = it
                },
                modifier = Modifier.weight(1f),
                placeholder = {
                    Text(
                        "메시지 보내기",
                        fontSize = 13.sp,
                        color = Color(0xFFA1A8B2)
                    )
                },
                maxLines = 3,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFFF6F7F9),
                    unfocusedContainerColor = Color(0xFFF6F7F9),
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent
                )
            )

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = {
                    val text = message.trim()

                    if (text.isNotEmpty()) {
                        messages.add(
                            ChatMessage(
                                id = (messages.maxOfOrNull { it.id } ?: 0) + 1,
                                text = text,
                                isMine = true,
                                time = "방금"
                            )
                        )
                        message = ""
                    }
                },
                enabled = message.isNotBlank(),
                modifier = Modifier
                    .size(42.dp)
                    .background(
                        if (message.isNotBlank()) {
                            darkColor
                        } else {
                            Color(0xFFE9EDF2)
                        },
                        CircleShape
                    )
            ) {
                Icon(
                    Icons.Default.Send,
                    contentDescription = "메시지 전송",
                    tint = if (message.isNotBlank()) {
                        Color.White
                    } else {
                        Color(0xFF9FA7B4)
                    },
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}
