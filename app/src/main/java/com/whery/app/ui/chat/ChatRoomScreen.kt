package com.whery.app.ui.chat

import com.whery.app.data.repository.MemberRepository
import com.whery.app.data.model.PublicMemberProfile
import com.whery.app.data.model.Post
import androidx.compose.ui.layout.ContentScale
import coil3.compose.SubcomposeAsyncImage
import kotlinx.coroutines.CancellationException
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import com.whery.app.ui.theme.*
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
import com.whery.app.data.model.MessageDeliveryStatus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class RoomInfo(
    val name: String,
    val item: String,
    val location: String,
    val postId: String,
    val type: String
)

private data class RoomMessage(
    val id: String,
    val text: String = "",
    val mine: Boolean,
    val time: String,
    val day: String,
    val imageUri: Uri? = null,
    val isRead: Boolean = false
)

@Composable
fun ChatRoomScreen(
    chatId: String,
    chatViewModel: ChatViewModel,
    onBack: () -> Unit,
    onPostClick: (String) -> Unit = {},
    postLoader: (suspend (String) -> Post?)? = null
) {
    val ink = WheryInk
    val muted = WheryMuted
    val background = Color(0xFFFFFFFF)
    val myBubble = WheryBlue

    val memberRepo = remember { MemberRepository() }
    // Firebase 채팅방 목록
    val rooms by chatViewModel.rooms.collectAsState()

// ViewModel 상태
    val isLoading by chatViewModel.isLoading.collectAsState()
    val isSending by chatViewModel.isSending.collectAsState()
    val errorMessage by chatViewModel.errorMessage.collectAsState()

// 현재 채팅방 찾기
    val currentRoom = rooms.find {
        it.id == chatId
    }

// 기존 UI 모델로 변환
    val otherId = currentRoom?.participantId.orEmpty()
    var otherProfile by remember(otherId) { mutableStateOf<PublicMemberProfile?>(null) }
    LaunchedEffect(otherId) {
        if (otherId.isNotBlank()) try { otherProfile = memberRepo.getPublicProfile(otherId) }
        catch (e: CancellationException) { throw e } catch (_: Exception) { }
    }
    val linkedId = currentRoom?.post?.id.orEmpty()
    var livePost by remember(linkedId) { mutableStateOf<Post?>(null) }
    LaunchedEffect(linkedId) {
        if (linkedId.isNotBlank()) try { livePost = postLoader?.invoke(linkedId) }
        catch (e: CancellationException) { throw e } catch (_: Exception) { }
    }
    val room = RoomInfo(
        name = otherProfile?.nickname?.takeIf { it.isNotBlank() } ?: currentRoom?.participantName ?: "불러오는 중...",
        item = livePost?.title ?: currentRoom?.post?.title ?: "",
        location = livePost?.locationName ?: currentRoom?.post?.location ?: "",
        postId = currentRoom?.post?.id ?: "",
        type = currentRoom?.post?.type?.displayName ?: ""
    )

    var input by remember(chatId) { mutableStateOf("") }
    var menuExpanded by remember { mutableStateOf(false) }

    // Firebase 실시간 메시지 목록
    val firebaseMessages by
    chatViewModel.messages.collectAsState()

// 현재 로그인한 사용자
    val myId = chatViewModel.currentUserId
    val canSend = input.isNotBlank() && !isSending &&
        currentRoom != null && myId.isNotBlank()

// 기존 UI 모델로 변환
    val messages = firebaseMessages
        .filter { it.roomId == chatId }
        .map { message ->

            RoomMessage(
                id = message.id,
                text = message.text ?: "",
                mine = message.senderId == myId,
                time = SimpleDateFormat(
                    "HH:mm",
                    Locale.KOREAN
                ).format(Date(message.sentAt)),
                day = SimpleDateFormat("yyyy년 M월 d일", Locale.KOREAN).format(Date(message.sentAt)),
                imageUri = null,
                isRead = message.deliveryStatus ==
                        MessageDeliveryStatus.READ

            )
        }

// 채팅방 입장 시 메시지 조회 시작
    LaunchedEffect(chatId) {
        chatViewModel.loadMessages(chatId)
    }

// 채팅방을 벗어날 때 조회 종료
    DisposableEffect(chatId) {
        onDispose {
            chatViewModel.stopObservingMessages(chatId)
        }
    }

    val listState = rememberLazyListState()

    LaunchedEffect(chatId, messages.size) {
        if (messages.isNotEmpty()) {
            listState.scrollToItem(messages.lastIndex.coerceAtLeast(0))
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(if (otherProfile?.isStudentVerified == true) "재학생 인증 · 1:1 채팅" else "1:1 채팅", fontSize = 11.sp, color = muted)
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
                            if (room.postId.isNotBlank()) onPostClick(room.postId)
                        }
                    )
                }
            }
        }

        HorizontalDivider(color = WheryLine)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .clickable(enabled = room.postId.isNotBlank()) { onPostClick(room.postId) }
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val thumbnail = livePost?.imageUrls?.firstOrNull { it.isNotBlank() }
            Box(Modifier.size(48.dp).clip(RoundedCornerShape(10.dp)).background(WherySoft), contentAlignment = Alignment.Center) {
                if (thumbnail == null) Icon(Icons.Default.Inventory2, null, tint = muted)
                else SubcomposeAsyncImage(model = thumbnail, contentDescription = "연결된 물건 사진", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop,
                    error = { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Icon(Icons.Default.Inventory2, null, tint = muted) } })
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        room.type, fontSize = 12.sp, fontWeight = FontWeight.Medium,
                        color = if (room.type == "분실") WheryBlue else WheryGreen
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        room.item, modifier = Modifier.weight(1f), fontSize = 14.sp,
                        fontWeight = FontWeight.Medium, color = ink,
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    room.location, fontSize = 12.sp, color = muted,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            Icon(
                Icons.Default.ChevronRight, contentDescription = "게시글 보기",
                tint = muted, modifier = Modifier.size(18.dp)
            )
        }
        HorizontalDivider(color = WheryLine)

        if (isLoading && messages.isEmpty()) LinearProgressIndicator(Modifier.fillMaxWidth())
        if (!isLoading && messages.isEmpty() && errorMessage == null) {
            Text("물건에 대해 궁금한 점을 물어보세요.", color = muted, fontSize = 13.sp,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp))
        }
        // 대화 목록
        BoxWithConstraints(Modifier
            .weight(1f)
            .fillMaxWidth()) {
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
                itemsIndexed(
                    items = messages,
                    key = { _, message -> message.id }
                ) { index, chat ->
                    val newDay = index == 0 || messages[index - 1].day != chat.day
                    if (newDay) Box(Modifier.fillMaxWidth().padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center) {
                        Text(chat.day, color = muted, fontSize = 12.sp)
                    }
                    val grouped = !newDay && index > 0 && messages[index - 1].mine == chat.mine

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
                                            WherySoft,
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        room.name.take(1),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = WherySecondary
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
                                    Column(
                                        horizontalAlignment = Alignment.End,
                                        modifier = Modifier.padding(
                                            end = 5.dp,
                                            bottom = 2.dp
                                        )
                                    ) {
                                        if (!chat.isRead) {
                                            Text(
                                                text = "1",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = WheryBlue
                                            )
                                        }

                                        Text(
                                            text = chat.time,
                                            fontSize = 10.sp,
                                            color = muted
                                        )
                                    }
                                }

                                Column(
                                    modifier = Modifier
                                        .widthIn(max = bubbleMaxWidth)
                                        .background(
                                            if (chat.mine) myBubble else WherySoft,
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
                                            color = if (chat.mine) Color.White else ink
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

        HorizontalDivider(color = WheryLine)
        // 전송 / 조회 오류를 사용자에게 표시
        errorMessage?.let { error ->
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                fontSize = 12.sp,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
        if (currentRoom != null && messages.isEmpty() && !isLoading) {
            LazyRow(contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("아직 보관 중이신가요?", "어디에서 찾으셨나요?", "어디에서 만나면 될까요?")) { suggestion ->
                    AssistChip(onClick = { input = suggestion }, label = { Text(suggestion) })
                }
            }
        }
        // 하단 입력창
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = 9.dp,
                    bottom = 10.dp
                ),
            verticalAlignment = Alignment.Bottom
        ) {
            BasicTextField(
                value = input,
                onValueChange = { input = it.take(4000) },
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .background(WherySoft, RoundedCornerShape(16.dp))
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
                cursorBrush = SolidColor(WheryBlue),
                decorationBox = { innerTextField ->
                    Box {
                        if (input.isEmpty()) {
                            Text(
                                "메시지 입력",
                                fontSize = 14.sp,
                                color = WheryMuted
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
                        chatViewModel.sendMessage(
                            roomId = chatId,
                            text = text,
                            onSuccess = {
                                if (input.trim() == text) {
                                    input = ""
                                }
                            }
                        )
                    }
                },
                enabled = canSend,

                modifier = Modifier.size(48.dp)
            ) {
                Box(
                    Modifier
                        .size(36.dp)
                        .background(
                            if (canSend) WheryBlue else WherySoft,
                            RoundedCornerShape(12.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.ArrowUpward,
                        contentDescription = "메시지 전송",
                        tint = if (canSend) {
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
