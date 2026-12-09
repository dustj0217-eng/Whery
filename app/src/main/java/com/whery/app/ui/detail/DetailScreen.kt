package com.whery.app.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import coil3.compose.SubcomposeAsyncImage
import com.whery.app.ui.components.WheryStatus
import com.whery.app.ui.theme.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.whery.app.data.model.PostType
import kotlinx.coroutines.launch


// ─────────────────────────────────────────────
// Design tokens
// ─────────────────────────────────────────────

private val DetailInk = WheryInk
private val DetailSecondary = WherySecondary
private val DetailGray = WheryMuted
private val DetailLine = WheryLine

private val DetailBlue = WheryBlue
private val DetailGreen = WheryGreen

private val DetailHorizontalPadding = 20.dp


// ─────────────────────────────────────────────
// Data model
// ─────────────────────────────────────────────

data class DetailPost(
    val id: String,
    val type: PostType,
    val title: String,
    val authorName: String,
    val isStudentVerified: Boolean,
    val locationName: String,
    val occurredAtText: String,
    val relativeTimeText: String,
    val description: String,
    val tags: List<String>,
    val categoryName: String,
    val placeScopeName: String,
    val imageUrls: List<String> = emptyList(),
    val isMine: Boolean = false,
    val isCompleted: Boolean = false
)


// ─────────────────────────────────────────────
// Detail screen
// ─────────────────────────────────────────────

@Composable
fun DetailScreen(
    postId: String,
    onBack: () -> Unit,
    onChatClick: () -> Unit,
    post: DetailPost? = null,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onRetry: () -> Unit = {},
    onMoreClick: (() -> Unit)? = null,
    chatError: String? = null,
    chatLoading: Boolean = false,
    onEdit: (() -> Unit)? = null,
    onComplete: (() -> Unit)? = null,
    actionLoading: Boolean = false
) {
    var showShareSheet by rememberSaveable(postId) {
        mutableStateOf(false)
    }

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    val scope = rememberCoroutineScope()

    // 다른 게시물의 데이터가 잠깐 표시되는 것을 방지
    val currentPost = post?.takeIf {
        it.id == postId
    }

    Scaffold(
        containerColor = Color.White,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),

        snackbarHost = {
            SnackbarHost(snackbarHostState)
        },

        topBar = {
            DetailTopBar(
                onBack = onBack,
                shareEnabled = currentPost != null && !isLoading,
                onShareClick = {
                    showShareSheet = true
                },
                onMoreClick = onMoreClick
            )
        },

        bottomBar = {
            if (
                currentPost != null &&
                !isLoading &&
                errorMessage == null
            ) {
                DetailBottomBar(
                    onChatClick = onChatClick, post = currentPost,
                    chatError = chatError, chatLoading = chatLoading,
                    onEdit = onEdit, onComplete = onComplete, actionLoading = actionLoading
                )
            }
        }

    ) { innerPadding ->

        when {
            isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(28.dp),
                        color = DetailInk,
                        strokeWidth = 2.dp
                    )
                }
            }

            errorMessage != null -> {
                DetailMessage(
                    message = errorMessage,
                    onRetry = onRetry,
                    modifier = Modifier.padding(innerPadding)
                )
            }

            currentPost == null -> {
                DetailMessage(
                    message = "게시물 데이터가 아직 연결되지 않았어요.",
                    modifier = Modifier.padding(innerPadding)
                )
            }

            else -> {
                DetailContent(
                    post = currentPost,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }

    if (
        showShareSheet &&
        currentPost != null &&
        !isLoading &&
        errorMessage == null
    ) {
        PostShareSheet(
            post = currentPost,

            onDismiss = {
                showShareSheet = false
            },

            onCopied = {
                showShareSheet = false

                scope.launch {
                    snackbarHostState.showSnackbar(
                        message = "게시글을 복사했어요."
                    )
                }
            }
        )
    }
}


// ─────────────────────────────────────────────
// Top bar
// ─────────────────────────────────────────────

@Composable
private fun DetailTopBar(
    onBack: () -> Unit,
    shareEnabled: Boolean,
    onShareClick: () -> Unit,
    onMoreClick: (() -> Unit)?
) {
    Surface(
        color = Color.White
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
                .heightIn(min = 56.dp),

            verticalAlignment = Alignment.CenterVertically
        ) {
            DetailActionButton(
                icon = Icons.AutoMirrored.Outlined.ArrowBack,
                description = "뒤로 가기",
                onClick = onBack
            )

            Spacer(Modifier.weight(1f))

            DetailActionButton(
                icon = Icons.Outlined.Share,
                description = "게시글 공유",
                enabled = shareEnabled,
                onClick = onShareClick
            )

            if (onMoreClick != null) DetailActionButton(
                icon = Icons.Outlined.MoreHoriz,
                description = "더 보기",
                enabled = onMoreClick != null,
                onClick = {
                    onMoreClick?.invoke()
                }
            )
        }
    }
}


@Composable
private fun DetailActionButton(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
    enabled: Boolean = true
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,

        modifier = Modifier.size(48.dp),

        colors = IconButtonDefaults.iconButtonColors(
            contentColor = DetailInk,
            disabledContentColor = Color(0xFFC5C8CE)
        )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            modifier = Modifier.size(22.dp)
        )
    }
}


// ─────────────────────────────────────────────
// Bottom bar
// ─────────────────────────────────────────────

@Composable
private fun DetailBottomBar(onChatClick: () -> Unit, post: DetailPost, chatError: String?,
    chatLoading: Boolean, onEdit: (() -> Unit)?, onComplete: (() -> Unit)?, actionLoading: Boolean) {
    Surface(color = WheryBackground) {
        Column(Modifier.fillMaxWidth()) {
            HorizontalDivider(color = WheryLine)
            Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!chatError.isNullOrBlank()) Text(chatError, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                if (post.isCompleted) {
                    Text("반환이 완료된 물건이에요.", color = WheryGreen, modifier = Modifier.padding(vertical = 10.dp))
                } else if (post.isMine) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = { onEdit?.invoke() }, enabled = !actionLoading && onEdit != null,
                            modifier = Modifier.weight(1f).heightIn(min = 52.dp), shape = RoundedCornerShape(12.dp)) { Text("수정하기") }
                        Button(onClick = { onComplete?.invoke() }, enabled = !actionLoading && onComplete != null,
                            modifier = Modifier.weight(1f).heightIn(min = 52.dp), shape = RoundedCornerShape(12.dp)) { Text(if (actionLoading) "처리 중…" else "반환 완료") }
                    }
                } else {
                    Button(onClick = onChatClick, enabled = !chatLoading, modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
                        shape = RoundedCornerShape(12.dp)) {
                        if (chatLoading) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                        else { Icon(Icons.Outlined.ChatBubbleOutline, null); Spacer(Modifier.width(8.dp)); Text("채팅하기") }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────
// Main content
// ─────────────────────────────────────────────

@Composable
private fun DetailContent(
    post: DetailPost,
    modifier: Modifier = Modifier
) {
    val isLost = post.type == PostType.LOST

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = DetailHorizontalPadding)
    ) {
        Spacer(Modifier.height(12.dp))

        if (post.imageUrls.isNotEmpty()) {
            DetailPhotos(post.imageUrls)
            Spacer(Modifier.height(20.dp))
        }
        // 게시글 상태, 제목, 작성자
        DetailHeader(
            post = post,
            isLost = isLost
        )

        Spacer(Modifier.height(24.dp))

        DetailDivider()

        Spacer(Modifier.height(18.dp))

        // 위치 및 시간 정보
        DetailMetadata(
            post = post,
            isLost = isLost
        )

        Spacer(Modifier.height(18.dp))

        DetailDivider()

        Spacer(Modifier.height(24.dp))

        // 상세 특징
        DetailDescription(
            description = post.description
        )

        // 태그
        if (post.tags.isNotEmpty()) {
            Spacer(Modifier.height(18.dp))

            DetailTags(
                tags = post.tags
            )
        }

        Spacer(Modifier.height(24.dp))

        DetailDivider()

        Spacer(Modifier.height(18.dp))

        // 유사 게시물 매칭 기준
        DetailMatchingInfo(
            post = post
        )

        Spacer(Modifier.height(32.dp))
    }
}


// ─────────────────────────────────────────────
// Header
// ─────────────────────────────────────────────

@Composable
private fun DetailHeader(
    post: DetailPost,
    isLost: Boolean
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            WheryStatus(if (post.isCompleted) "반환 완료" else if (isLost) "분실" else "습득", found = post.isCompleted || !isLost)
            if (post.relativeTimeText.isNotBlank()) Text(post.relativeTimeText, color = DetailGray, style = MaterialTheme.typography.bodySmall)
        }

        Spacer(Modifier.height(10.dp))

        // 화면에서 가장 높은 시각적 위계
        Text(
            text = post.title,
            color = DetailInk,
            fontSize = 24.sp,
            lineHeight = 32.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = (-0.6).sp
        )

        Spacer(Modifier.height(12.dp))

        DetailAuthor(
            authorName = post.authorName,
            isStudentVerified = post.isStudentVerified
        )
    }
}


// ─────────────────────────────────────────────
// Author
// ─────────────────────────────────────────────

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DetailAuthor(
    authorName: String,
    isStudentVerified: Boolean
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.AccountCircle,
                contentDescription = null,
                tint = DetailGray,
                modifier = Modifier.size(16.dp)
            )

            Text(
                text = authorName,
                color = DetailSecondary,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.Normal
            )
        }

        if (isStudentVerified) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = null,
                    tint = DetailBlue,
                    modifier = Modifier.size(14.dp)
                )

                Text(
                    text = "재학생 인증",
                    color = DetailBlue,
                    fontSize = 11.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}


// ─────────────────────────────────────────────
// Metadata
// ─────────────────────────────────────────────

@Composable
private fun DetailMetadata(
    post: DetailPost,
    isLost: Boolean
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        DetailInfoRow(
            icon = Icons.Outlined.LocationOn,

            title = if (isLost) {
                "마지막 위치"
            } else {
                "발견 위치"
            },

            value = post.locationName
        )

        DetailInfoRow(
            icon = Icons.Outlined.Schedule,

            title = if (isLost) {
                "분실 시점"
            } else {
                "습득 시점"
            },

            value = post.occurredAtText
        )
    }
}


@Composable
private fun DetailInfoRow(
    icon: ImageVector,
    title: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = DetailGray,

            modifier = Modifier
                .padding(top = 2.dp)
                .size(18.dp)
        )

        Spacer(Modifier.width(8.dp))

        Text(
            text = title,
            color = DetailGray,
            fontSize = 13.sp,
            lineHeight = 22.sp,
            fontWeight = FontWeight.Normal,

            modifier = Modifier.weight(0.85f)
        )

        Spacer(Modifier.width(12.dp))

        Text(
            text = value,
            color = DetailInk,
            fontSize = 14.sp,
            lineHeight = 22.sp,
            fontWeight = FontWeight.Medium,

            modifier = Modifier.weight(1.5f)
        )
    }
}


// ─────────────────────────────────────────────
// Description
// ─────────────────────────────────────────────

@Composable
private fun DetailDescription(
    description: String
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "상세 특징",
            color = DetailInk,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Medium
        )

        Spacer(Modifier.height(12.dp))

        Text(
            text = description,
            color = DetailSecondary,
            fontSize = 16.sp,
            lineHeight = 25.sp,
            fontWeight = FontWeight.Normal,
            letterSpacing = (-0.1).sp
        )
    }
}


// ─────────────────────────────────────────────
// Tags
// ─────────────────────────────────────────────

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DetailTags(
    tags: List<String>
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),

        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        tags.forEach { tag ->
            Text(
                text = "#${tag.removePrefix("#")}",
                color = DetailGray,
                fontSize = 13.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Normal
            )
        }
    }
}


// ─────────────────────────────────────────────
// Matching information
// ─────────────────────────────────────────────

@Composable
private fun DetailMatchingInfo(
    post: DetailPost
) {
    val matchingText = listOf(
        post.categoryName,
        post.placeScopeName,
        post.locationName
    )
        .filter { it.isNotBlank() }
        .joinToString(" · ")

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "비슷한 게시물을 찾는 기준",
            color = DetailGray,
            fontSize = 12.sp,
            lineHeight = 18.sp,
            fontWeight = FontWeight.Normal
        )

        Text(
            text = matchingText,
            color = DetailSecondary,
            fontSize = 13.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Normal
        )
    }
}


// ─────────────────────────────────────────────
// Divider
// ─────────────────────────────────────────────

@Composable
private fun DetailDivider() {
    HorizontalDivider(
        modifier = Modifier.fillMaxWidth(),
        thickness = 1.dp,
        color = DetailLine
    )
}


// ─────────────────────────────────────────────
// Error / empty state
// ─────────────────────────────────────────────

@Composable
private fun DetailMessage(
    message: String,
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),

        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = message,
            color = DetailGray,
            fontSize = 14.sp,
            lineHeight = 22.sp,
            fontWeight = FontWeight.Normal,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )

        if (onRetry != null) {
            Spacer(Modifier.height(10.dp))

            TextButton(
                onClick = onRetry,

                colors = ButtonDefaults.textButtonColors(
                    contentColor = DetailInk
                )
            ) {
                Text(
                    text = "다시 시도",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
@Composable
private fun DetailPhotos(urls: List<String>) {
    var selected by rememberSaveable { mutableStateOf(0) }
    var expanded by rememberSaveable { mutableStateOf(false) }
    val safeUrls = urls.filter { it.isNotBlank() }
    if (safeUrls.isEmpty()) return
    val index = selected.coerceIn(safeUrls.indices)
    Surface(onClick = { expanded = true }, shape = RoundedCornerShape(16.dp), color = WherySoft) {
        SubcomposeAsyncImage(model = safeUrls[index], contentDescription = "물건 사진 ${index + 1}",
            contentScale = ContentScale.Crop, modifier = Modifier.fillMaxWidth().aspectRatio(1.25f),
            loading = { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() } },
            error = { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("사진을 불러오지 못했어요", color = WheryMuted) } })
    }
    if (safeUrls.size > 1) LazyRow(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        itemsIndexed(safeUrls) { i, url ->
            Surface(onClick = { selected = i }, color = WherySoft, shape = RoundedCornerShape(10.dp),
                border = if (i == index) androidx.compose.foundation.BorderStroke(2.dp, WheryBlue) else null) {
                SubcomposeAsyncImage(model = url, contentDescription = "사진 ${i + 1}", modifier = Modifier.size(62.dp), contentScale = ContentScale.Crop)
            }
        }
    }
    if (expanded) AlertDialog(onDismissRequest = { expanded = false }, title = { Text("사진 ${index + 1}/${safeUrls.size}") },
        text = { SubcomposeAsyncImage(model = safeUrls[index], contentDescription = "확대 사진", modifier = Modifier.fillMaxWidth().heightIn(min = 160.dp, max = 440.dp), contentScale = ContentScale.Fit) },
        confirmButton = { TextButton(onClick = { expanded = false }) { Text("닫기") } })
}
