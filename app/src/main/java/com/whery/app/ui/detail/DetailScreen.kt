package com.whery.app.ui.detail

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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


private val DetailInk = Color(0xFF17191D)
private val DetailGray = Color(0xFF838A96)
private val DetailSurface = Color(0xFFF5F6F8)
private val DetailBlue = Color(0xFF3865FF)
private val DetailGreen = Color(0xFF198D68)

// 서버 데이터를 상세 화면에서 사용하기 위한 모델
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
    val placeScopeName: String
)

@Composable
fun DetailScreen(
    postId: String,
    onBack: () -> Unit,
    onChatClick: () -> Unit,
    post: DetailPost? = null,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onRetry: () -> Unit = {},
    onMoreClick: (() -> Unit)? = null
) {
    var showShareSheet by rememberSaveable(postId) {
        mutableStateOf(false)
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // 다른 게시물의 데이터가 잠깐 표시되는 것을 방지
    val currentPost = post?.takeIf { it.id == postId }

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
                onShareClick = { showShareSheet = true },
                onMoreClick = onMoreClick
            )
        },
        bottomBar = {
            if (currentPost != null && !isLoading && errorMessage == null) {
                Surface(color = Color.White) {
                    Button(
                        onClick = onChatClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(
                                horizontal = 24.dp,
                                vertical = 12.dp
                            )
                            .heightIn(min = 58.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DetailInk,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ChatBubbleOutline,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )

                        Spacer(Modifier.width(10.dp))

                        Text(
                            text = "작성자와 채팅하기",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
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
                    CircularProgressIndicator(color = DetailInk)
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
            onDismiss = { showShareSheet = false },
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

@Composable
private fun DetailTopBar(
    onBack: () -> Unit,
    shareEnabled: Boolean,
    onShareClick: () -> Unit,
    onMoreClick: (() -> Unit)?
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(
                horizontal = 24.dp,
                vertical = 8.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        DetailRoundButton(
            icon = Icons.AutoMirrored.Outlined.ArrowBack,
            description = "뒤로 가기",
            onClick = onBack
        )

        Spacer(Modifier.weight(1f))

        DetailRoundButton(
            icon = Icons.Outlined.Share,
            description = "게시글 공유",
            enabled = shareEnabled,
            onClick = onShareClick
        )

        Spacer(Modifier.width(10.dp))

        DetailRoundButton(
            icon = Icons.Outlined.MoreHoriz,
            description = "더 보기",
            enabled = onMoreClick != null,
            onClick = { onMoreClick?.invoke() }
        )
    }
}

@Composable
private fun DetailRoundButton(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
    enabled: Boolean = true
) {
    FilledIconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.size(44.dp),
        shape = CircleShape,
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = DetailSurface,
            contentColor = DetailInk,
            disabledContainerColor = DetailSurface,
            disabledContentColor = DetailGray
        )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            modifier = Modifier.size(22.dp)
        )
    }
}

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
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Spacer(Modifier.height(2.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = if (isLost) {
                    Color(0xFFEAF0FF)
                } else {
                    Color(0xFFE8F6EF)
                }
            ) {
                Text(
                    text = if (isLost) "분실" else "습득",
                    modifier = Modifier.padding(
                        horizontal = 12.dp,
                        vertical = 7.dp
                    ),
                    color = if (isLost) DetailBlue else DetailGreen,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = post.relativeTimeText,
                color = DetailGray,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Text(
            text = post.title,
            color = DetailInk,
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.AccountCircle,
                contentDescription = null,
                tint = DetailGray,
                modifier = Modifier.size(20.dp)
            )

            Text(
                text = post.authorName,
                color = Color(0xFF586170),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )

            if (post.isStudentVerified) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFFEEF4FF)
                ) {
                    Text(
                        text = "재학생 인증",
                        modifier = Modifier.padding(
                            horizontal = 10.dp,
                            vertical = 6.dp
                        ),
                        color = DetailBlue,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DetailInfoCard(
                title = if (isLost) "마지막 위치" else "발견 위치",
                value = post.locationName,
                icon = Icons.Outlined.LocationOn,
                modifier = Modifier.weight(1f)
            )

            DetailInfoCard(
                title = if (isLost) "분실 시점" else "습득 시점",
                value = post.occurredAtText,
                icon = Icons.Outlined.Schedule,
                modifier = Modifier.weight(1f)
            )
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "상세 특징",
                color = DetailGray,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = post.description,
                color = DetailInk,
                fontSize = 16.sp,
                lineHeight = 28.sp
            )
        }

        if (post.tags.isNotEmpty()) {
            DetailTags(tags = post.tags)
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = DetailSurface
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "비슷한 게시물을 찾는 기준",
                    color = DetailGray,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = listOf(
                        post.categoryName,
                        post.placeScopeName,
                        post.locationName
                    ).filter { it.isNotBlank() }
                        .joinToString(" · "),
                    color = DetailInk,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun DetailInfoCard(
    title: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = DetailSurface
    ) {
        Column(
            modifier = Modifier
                .heightIn(min = 112.dp)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = DetailGray
                )

                Text(
                    text = title,
                    color = DetailGray,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Text(
                text = value,
                color = DetailInk,
                fontSize = 14.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DetailTags(tags: List<String>) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        tags.forEach { tag ->
            Surface(
                shape = RoundedCornerShape(50),
                color = DetailSurface
            ) {
                Text(
                    text = "#${tag.removePrefix("#")}",
                    modifier = Modifier.padding(
                        horizontal = 12.dp,
                        vertical = 8.dp
                    ),
                    color = Color(0xFF626B78),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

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
            color = DetailGray
        )

        if (onRetry != null) {
            TextButton(onClick = onRetry) {
                Text("다시 시도")
            }
        }
    }
}

