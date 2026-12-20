package com.whery.app.ui.mypage

import com.whery.app.ui.components.WheryChip
import com.whery.app.ui.components.WheryEmpty
import com.whery.app.ui.theme.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
// FEATURE_AUTH: 실제 회원/게시물 모델 및 기존 프로젝트의 Coil3 사용.
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import coil3.compose.SubcomposeAsyncImage
import com.whery.app.data.model.MemberProfile
import com.whery.app.data.model.PostType
import com.whery.app.data.repository.MemberRepository
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val MyInk = WheryInk
private val MySecondary = WherySecondary
private val MyGray = WheryMuted
private val MyBlue = WheryBlue
private val MyLine = WheryLine
private val MySurface = WherySoft
private val MyPadding = 20.dp

@Composable
fun MyPageScreen(
    userId: String, // FEATURE_AUTH: 계정 전환 시 이전 회원 데이터 표시 방지
    myPageViewModel: MyPageViewModel,
    onChatClick: () -> Unit = {},
    onPostClick: (String) -> Unit = {},
    onLogout: () -> Unit = {},
    chatCount: Int? = null,
    onStudentVerificationClick: () -> Unit = {}
) {
    // FEATURE_AUTH [CHANGED]: 하드코딩 제거 및 Firestore 상태 구독.
    val state by myPageViewModel.uiState.collectAsState()
    val profile = state.profile?.takeIf { it.id == userId }
    var showEdit by rememberSaveable(userId) { mutableStateOf(false) }
    var showPosts by rememberSaveable(userId) { mutableStateOf(true) }
    var completedOnly by rememberSaveable(userId) { mutableStateOf(false) }
    var showLogout by rememberSaveable(userId) { mutableStateOf(false) }

    if (profile == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            if (state.profileError == null) {
                CircularProgressIndicator()
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(MyPadding)) {
                    Text(state.profileError.orEmpty(), color = MaterialTheme.colorScheme.error)
                    TextButton(onClick = myPageViewModel::retry) { Text("다시 시도") }
                    TextButton(onClick = onLogout) { Text("로그아웃") }
                }
            }
        }
        return
    }

    if (showEdit) {
        EditMemberProfileDialog(
            profile = profile, isSaving = state.isSaving, errorMessage = state.actionError,
            onDismiss = { if (!state.isSaving) { showEdit = false; myPageViewModel.clearActionError() } },
            onSave = { nickname, imageUrl ->
                myPageViewModel.saveProfile(nickname, imageUrl) { showEdit = false }
            }
        )
    }

    if (showLogout) {
        AlertDialog(
            onDismissRequest = { showLogout = false },
            title = { Text("로그아웃") },
            text = { Text("로그아웃하시겠습니까? 홈과 검색은 계속 이용할 수 있습니다.") },
            confirmButton = { TextButton(onClick = { showLogout = false; onLogout() }) { Text("로그아웃") } },
            dismissButton = { TextButton(onClick = { showLogout = false }) { Text("취소") } }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
    ) {
        Box(
            modifier = Modifier.fillMaxWidth()
                .heightIn(min = 56.dp)
                .padding(horizontal = MyPadding, vertical = 12.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text("마이", fontSize = 24.sp, lineHeight = 32.sp,
                fontWeight = FontWeight.SemiBold, color = MyInk)
        }

        // FEATURE_AUTH: 기존 프로필 UI에 실제 닉네임/인증 상태 연결.
        MyProfile(profile = profile, onEditClick = {
            myPageViewModel.clearActionError()
            showEdit = true
        })
        MyDivider()
        Spacer(Modifier.height(22.dp))
        MySectionTitle("나의 활동")
        Spacer(Modifier.height(16.dp))

        // FEATURE_AUTH: 전체 내 게시물(완료 포함) 기반 실제 등록 건수.
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = MyPadding, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MyActivityCount(state.posts?.count { it.type == PostType.LOST }?.toString() ?: "–", "분실 등록", Modifier.weight(1f))
            Box(Modifier.width(1.dp).height(40.dp).background(MyLine))
            MyActivityCount(state.posts?.count { it.type == PostType.FOUND }?.toString() ?: "–", "습득 등록", Modifier.weight(1f).padding(start = 20.dp))
        }
        Spacer(Modifier.height(16.dp))

        // FEATURE_AUTH [NEW]: 내 등록 게시물 목록(채팅 수/완료 처리 기능은 변경하지 않음).
        Row(
            modifier = Modifier.fillMaxWidth().clickable { showPosts = !showPosts }
                .heightIn(min = 52.dp).padding(horizontal = MyPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("내 등록 게시물", Modifier.weight(1f), color = MyInk, fontSize = 14.sp)
            Text(if (showPosts) "접기" else "보기", color = MyGray, fontSize = 13.sp)
            Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = MyGray)
        }
        if (state.postsError != null) {
            Text(state.postsError.orEmpty(), Modifier.padding(horizontal = MyPadding), color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
            TextButton(onClick = myPageViewModel::retry) { Text("다시 시도") }
        } else if (showPosts) {
            Row(Modifier.fillMaxWidth().padding(horizontal = MyPadding), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                WheryChip("진행 중", !completedOnly) { completedOnly = false }
                WheryChip("반환 완료", completedOnly) { completedOnly = true }
            }
            val ownPosts = state.posts?.filter { (it.status.name == "COMPLETED") == completedOnly }
            when {
                ownPosts == null -> CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally).size(24.dp))
                ownPosts.isEmpty() -> Text(if (completedOnly) "반환 완료된 물건이 없어요." else "진행 중인 물건이 없어요.", Modifier.padding(MyPadding), color = MyGray, fontSize = 13.sp)
                else -> ownPosts.forEach { post ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { onPostClick(post.id) }
                            .padding(horizontal = MyPadding, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(post.title, color = MyInk, fontWeight = FontWeight.Medium)
                            Text("${post.type.displayName} · ${post.status.displayName} · ${post.location}", color = MyGray, fontSize = 12.sp)
                        }
                        Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = MyGray)
                    }
                    MyDivider()
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth()
                .clickable(onClick = onChatClick)
                .heightIn(min = 52.dp)
                .padding(horizontal = MyPadding, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MyMenuIcon(Icons.Outlined.ChatBubbleOutline)
            Spacer(Modifier.width(12.dp))
            Text("진행 중인 채팅", Modifier.weight(1f), color = MyInk,
                fontSize = 14.sp, lineHeight = 20.sp)
            if (chatCount != null) Text("${chatCount}개", fontSize = 13.sp, color = MyBlue)
            Spacer(Modifier.width(8.dp))
            Icon(Icons.Outlined.ChevronRight, contentDescription = null,
                tint = MyGray, modifier = Modifier.size(18.dp))
        }

        Spacer(Modifier.height(12.dp))
        MyDivider()
        Spacer(Modifier.height(22.dp))
        MySectionTitle("설정")
        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth()
                .heightIn(min = 64.dp)
                .padding(horizontal = MyPadding, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MyMenuIcon(Icons.Outlined.Notifications)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("알림 설정", color = MyInk, fontSize = 14.sp, lineHeight = 20.sp)
                Text("알림 수신 환경설정", color = MyGray, fontSize = 12.sp, lineHeight = 18.sp)
            }
            Spacer(Modifier.width(8.dp))
            Switch(
                // FEATURE_AUTH: 로컬 토글 대신 실제 회원 정보 업데이트.
                checked = profile.notificationsEnabled,
                onCheckedChange = myPageViewModel::setNotifications,
                enabled = !state.isSaving,
                colors = SwitchDefaults.colors(
                    checkedTrackColor = MyBlue,
                    checkedThumbColor = Color.White,
                    uncheckedTrackColor = MySurface,
                    uncheckedBorderColor = Color(0xFFD5D8DE),
                    uncheckedThumbColor = MyGray
                )
            )
        }
        HorizontalDivider(Modifier.padding(start = 52.dp, end = MyPadding), color = MyLine)

        Row(
            modifier = Modifier.fillMaxWidth()
                .heightIn(min = 52.dp)
                .clickable(
                    enabled = !profile.isStudentVerified,
                    onClick = onStudentVerificationClick
                )
                .padding(horizontal = MyPadding, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MyMenuIcon(Icons.Outlined.CheckCircle)
            Spacer(Modifier.width(12.dp))
            Text("재학생 인증", Modifier.weight(1f), color = MyInk,
                fontSize = 14.sp, lineHeight = 20.sp)
            // FEATURE_AUTH: 인증 완료 하드코딩 제거. 인증 수행 기능은 별도 구현 예정.
            Text(if (profile.isStudentVerified) "인증 완료" else "미인증",
                color = if (profile.isStudentVerified) MyBlue else MyGray, fontSize = 12.sp,
                fontWeight = FontWeight.Medium)
        }
        // FEATURE_AUTH [NEW]: 실제 로그아웃 및 저장 오류 안내.
        HorizontalDivider(Modifier.padding(start = 52.dp, end = MyPadding), color = MyLine)
        Row(
            modifier = Modifier.fillMaxWidth().clickable(enabled = !state.isSaving) { showLogout = true }
                .heightIn(min = 52.dp).padding(horizontal = MyPadding, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MyMenuIcon(Icons.Outlined.ExitToApp)
            Spacer(Modifier.width(12.dp))
            Text("로그아웃", Modifier.weight(1f), color = MyInk, fontSize = 14.sp)
            Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = MyGray)
        }
        if (!showEdit && state.actionError != null) {
            Text(state.actionError.orEmpty(), Modifier.padding(horizontal = MyPadding), color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
        }
        MyDivider()
        Spacer(Modifier.height(32.dp))

        Column(
            modifier = Modifier.padding(horizontal = MyPadding),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text("어디갔지", color = MySecondary, fontSize = 12.sp,
                fontWeight = FontWeight.Medium)
            Text("잃어버린 물건을 더 쉽게 찾는 방법", color = MyGray,
                fontSize = 12.sp, lineHeight = 18.sp)
        }
        Spacer(Modifier.height(28.dp))
    }
}

@Composable
private fun MyProfile(profile: MemberProfile, onEditClick: () -> Unit) { // FEATURE_AUTH
    Row(
        modifier = Modifier.fillMaxWidth()
            .padding(start = MyPadding, end = MyPadding, top = 12.dp, bottom = 24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(48.dp).background(MySurface, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            // FEATURE_AUTH: 저장된 프로필 사진이 없거나 로드에 실패하면 기본 아이콘.
            if (profile.profileImageUrl.startsWith("https://")) {
                SubcomposeAsyncImage(
                    model = profile.profileImageUrl, contentDescription = "프로필 사진",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                    loading = { DefaultProfileIcon() }, error = { DefaultProfileIcon() }
                )
            } else DefaultProfileIcon()
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(profile.nickname, fontSize = 18.sp, lineHeight = 24.sp, // FEATURE_AUTH
                fontWeight = FontWeight.SemiBold, color = MyInk)
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (profile.isStudentVerified) {
                    Icon(Icons.Outlined.CheckCircle, contentDescription = null,
                        modifier = Modifier.size(14.dp), tint = MyBlue)
                }
                Text(if (profile.isStudentVerified) "재학생 인증 완료" else "재학생 미인증",
                    fontSize = 12.sp, lineHeight = 18.sp, color = MyGray)
            }
        }
        TextButton(onClick = onEditClick) { Text("프로필 편집") } // FEATURE_AUTH
    }
}

// FEATURE_AUTH [NEW]: 최초 가입 시 입력 강제 없이 나중에 프로필 편집.
@Composable
private fun DefaultProfileIcon() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Icon(Icons.Outlined.Person, contentDescription = null,
            modifier = Modifier.size(24.dp), tint = MySecondary)
    }
}

@Composable
private fun EditMemberProfileDialog(
    profile: MemberProfile,
    isSaving: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var nickname by rememberSaveable(profile.id) { mutableStateOf(profile.nickname) }
    var photoUrl by rememberSaveable(profile.id) { mutableStateOf(profile.profileImageUrl) }
    val validNickname = nickname.trim().length in 1..MemberRepository.MAX_NICKNAME_LENGTH
    val validPhoto = photoUrl.trim().let { it.isEmpty() || (it.startsWith("https://") && it.length in 9..2048) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("프로필 편집") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = nickname, onValueChange = { nickname = it },
                    label = { Text("닉네임") }, singleLine = true, enabled = !isSaving,
                    isError = !validNickname, supportingText = { Text("1~30자 · 게시물에 공개됩니다.") })
                OutlinedTextField(value = photoUrl, onValueChange = { photoUrl = it },
                    label = { Text("프로필 사진 주소 (선택)") }, enabled = !isSaving,
                    singleLine = true, isError = !validPhoto,
                    supportingText = { Text("HTTPS 이미지 주소 · 비우면 기본 사진") })
                TextButton(onClick = { photoUrl = "" }, enabled = !isSaving) { Text("기본 사진으로 변경") }
                errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(nickname, photoUrl) }, enabled = validNickname && validPhoto && !isSaving) {
                Text(if (isSaving) "저장 중..." else "저장")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !isSaving) { Text("취소") } }
    )
}

@Composable
private fun MyActivityCount(count: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(label, color = MyGray, fontSize = 13.sp, lineHeight = 18.sp)
        Text(count, color = MyInk, fontSize = 24.sp, lineHeight = 30.sp,
            fontWeight = FontWeight.SemiBold, letterSpacing = (-0.5).sp)
    }
}

@Composable
private fun MySectionTitle(title: String) {
    Text(title, modifier = Modifier.padding(horizontal = MyPadding),
        color = MyInk, fontSize = 16.sp, lineHeight = 22.sp,
        fontWeight = FontWeight.SemiBold)
}

@Composable
private fun MyMenuIcon(icon: ImageVector) {
    Icon(icon, contentDescription = null, tint = MyGray, modifier = Modifier.size(20.dp))
}

@Composable
private fun MyDivider() {
    HorizontalDivider(Modifier.padding(horizontal = MyPadding), color = MyLine)
}
