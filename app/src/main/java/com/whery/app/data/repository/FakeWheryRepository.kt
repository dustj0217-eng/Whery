package com.whery.app.data.repository

import android.net.Uri
import com.whery.app.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.UUID

/**
 * Stateful demo backend. ONE instance must be shared by all screens.
 * This fake does not persist after process death and does not contact a server.
 */
class FakeWheryRepository : WheryRepository {
    private val lock = Mutex()
    private val now = System.currentTimeMillis()
    private fun minutesAgo(value: Long) = now - value * 60_000L
    private val _isLoggedIn = MutableStateFlow(false)
    private val _notifications =
        MutableStateFlow<List<WheryNotification>>(emptyList())

    private val postAirPods = LinkedPost("post-001", "에어팟 프로 2세대", "명신관 · 3층 308호 앞", PostType.LOST)
    private val postCard = LinkedPost("post-002", "파란색 체크카드", "학생회관 · 1층", PostType.FOUND)
    private val postBottle = LinkedPost("post-003", "검정색 텀블러", "중앙도서관 · 열람실", PostType.LOST)
    private val postKey = LinkedPost("post-004", "곰돌이 키링이 달린 열쇠", "정문 버스정류장", PostType.FOUND)

    private val _rooms = MutableStateFlow(
        listOf(
            ChatRoom("chat-001", "user-kim", "김소민", true, postAirPods, "네, 케이스에 작은 흠집이 있어요.", minutesAgo(14), 2),
            ChatRoom("chat-002", "user-park", "박하늘", false, postCard, "학생회관 안내 데스크에 맡겨 두었어요.", minutesAgo(67), 0),
            ChatRoom("chat-003", "user-jung", "정다은", false, postBottle, "혹시 바닥에 스티커가 붙어 있나요?", minutesAgo(185), 1),
            ChatRoom("chat-004", "user-lee", "이서연", true, postKey, "네! 사진 한 장 더 보내드릴게요.", minutesAgo(1500), 0)
        )
    )
    override val rooms: StateFlow<List<ChatRoom>> = _rooms

    private fun msg(id: String, room: String, from: String, text: String, ago: Long) =
        ChatMessage(id, room, from, text = text, sentAt = minutesAgo(ago))

    private val _messages = MutableStateFlow(
        mapOf(
            "chat-001" to listOf(
                msg("m-001", "chat-001", "user-kim", "안녕하세요! 명신관에서 에어팟을 발견하셨나요?", 51),
                msg("m-002", "chat-001", "user-me", "네, 혹시 어떤 케이스를 사용하셨나요?", 45),
                msg("m-003", "chat-001", "user-kim", "투명 케이스에 파란 키링이 달려 있었어요.", 34),
                msg("m-004", "chat-001", "user-me", "한쪽 면에 작은 흠집이 있나요?", 22),
                msg("m-005", "chat-001", "user-kim", "네, 케이스에 작은 흠집이 있어요.", 14)
            ),
            "chat-002" to listOf(
                msg("m-006", "chat-002", "user-me", "체크카드 주인입니다. 어디서 받을 수 있을까요?", 91),
                msg("m-007", "chat-002", "user-park", "학생회관 안내 데스크에 맡겨 두었어요.", 67)
            ),
            "chat-003" to listOf(
                msg("m-008", "chat-003", "user-me", "검정색 텀블러를 찾고 있습니다.", 190),
                msg("m-009", "chat-003", "user-jung", "혹시 바닥에 스티커가 붙어 있나요?", 185)
            ),
            "chat-004" to listOf(
                msg("m-010", "chat-004", "user-lee", "키링이 달린 열쇠가 맞나요?", 1550),
                msg("m-011", "chat-004", "user-me", "사진을 확인할 수 있을까요?", 1520),
                msg("m-012", "chat-004", "user-lee", "네! 사진 한 장 더 보내드릴게요.", 1500)
            )
        )
    )

    private val _profile = MutableStateFlow(
        MyProfile(
            id = "user-me", nickname = "어디갔지 사용자", schoolName = "우리 학교",
            universityEmail = "student@univ.ac.kr", isStudentVerified = true,
            notificationsEnabled = true
        )
    )
    override val myProfile: StateFlow<MyProfile> = _profile

    private val _myPosts = MutableStateFlow(
        listOf(
            MyPost("post-my-001", "투명 카드지갑과 학생증을 찾습니다", PostType.LOST, PostStatus.ACTIVE, "순헌관 · 1층 로비", minutesAgo(225), 2),
            MyPost("post-my-002", "도서관에서 주운 무선 이어폰", PostType.FOUND, PostStatus.ACTIVE, "중앙도서관 · 2층", minutesAgo(600), 1),
            MyPost("post-my-003", "검정색 우산을 잃어버렸어요", PostType.LOST, PostStatus.COMPLETED, "학생회관 앞", minutesAgo(2800), 1),
            MyPost("post-my-004", "강의실에서 주운 USB 메모리", PostType.FOUND, PostStatus.ACTIVE, "명신관 · 301호", minutesAgo(3700), 0)
        )
    )
    override val myPosts: StateFlow<List<MyPost>> = _myPosts

    override fun observeMessages(roomId: String): Flow<List<ChatMessage>> =
        _messages.map { it[roomId].orEmpty() }.distinctUntilChanged()

    override suspend fun openChatForPost(postId: String): String = lock.withLock {
        _rooms.value.firstOrNull { it.post.id == postId }?.let { return@withLock it.id }
        val ownPost = _myPosts.value.firstOrNull { it.id == postId }
        val post = ownPost?.let { LinkedPost(it.id, it.title, it.location, it.type, it.status) }
            ?: LinkedPost(postId, "연결된 분실물 게시글", "장소 정보 확인", PostType.LOST)
        val newRoom = ChatRoom(
            id = "chat-${UUID.randomUUID()}", participantId = "user-post-author",
            participantName = "게시글 작성자", participantOnline = false,
            post = post, lastMessagePreview = "아직 메시지가 없습니다.",
            lastMessageAt = System.currentTimeMillis(), unreadCount = 0
        )
        _rooms.value = listOf(newRoom) + _rooms.value
        _messages.value = _messages.value + (newRoom.id to emptyList())
        newRoom.id
    }

    override suspend fun markRoomAsRead(roomId: String) = lock.withLock {
        _rooms.value = _rooms.value.map { if (it.id == roomId) it.copy(unreadCount = 0) else it }
    }

    override suspend fun sendTextMessage(roomId: String, text: String) {
        require(text.isNotBlank()) { "빈 메시지는 전송할 수 없습니다." }
        sendMessage(roomId, text.trim(), null, text.trim())
    }

    override suspend fun sendImageMessage(roomId: String, imageUri: Uri) {
        sendMessage(roomId, null, imageUri.toString(), "사진을 보냈습니다.")
    }

    private suspend fun sendMessage(roomId: String, text: String?, imageUrl: String?, preview: String) = lock.withLock {
        check(_rooms.value.any { it.id == roomId }) { "채팅방을 찾을 수 없습니다." }
        val whenSent = System.currentTimeMillis()
        val message = ChatMessage(
            id = "msg-${UUID.randomUUID()}", roomId = roomId,
            senderId = _profile.value.id, text = text, imageUrl = imageUrl,
            sentAt = whenSent, deliveryStatus = MessageDeliveryStatus.SENT
        )
        _messages.value = _messages.value + (roomId to (_messages.value[roomId].orEmpty() + message))
        _rooms.value = _rooms.value.map {
            if (it.id == roomId) it.copy(lastMessagePreview = preview, lastMessageAt = whenSent)
            else it
        }.sortedByDescending { it.lastMessageAt }
    }

    override suspend fun leaveRoom(roomId: String) = lock.withLock {
        _rooms.value = _rooms.value.filterNot { it.id == roomId }
        _messages.value = _messages.value - roomId
    }

    override suspend fun updateNotificationPreference(enabled: Boolean) = lock.withLock {
        _profile.value = _profile.value.copy(notificationsEnabled = enabled)
    }

    override suspend fun completePost(postId: String) = lock.withLock {
        check(_myPosts.value.any { it.id == postId }) { "게시글을 찾을 수 없습니다." }
        _myPosts.value = _myPosts.value.map {
            if (it.id == postId) it.copy(status = PostStatus.COMPLETED) else it
        }
        _rooms.value = _rooms.value.map { room ->
            if (room.post.id == postId) room.copy(post = room.post.copy(status = PostStatus.COMPLETED))
            else room
        }
    }
    override suspend fun createPost(post: Post): String {
        throw UnsupportedOperationException(
            "Firebase 연결이 필요합니다."
        )
    }

    override fun observePosts(): Flow<List<Post>> =
        flowOf(emptyList())

    override suspend fun getPost(postId: String): Post? {
        return null
    }

    // 테스트용 Google 로그인
    override suspend fun signInWithGoogle(idToken: String) {
        _isLoggedIn.value = true
    }

    // 테스트용 로그아웃
    override fun signOut() {
        _isLoggedIn.value = false
    }

    // 테스트용 로그인 상태 조회
    override fun observeAuthState(): Flow<Boolean> {
        return _isLoggedIn
    }

    // 알림 목록 조회
    override fun observeNotifications(): Flow<List<WheryNotification>> {
        return _notifications
    }

    // 개별 알림 읽음 처리
    override suspend fun markNotificationAsRead(
        notificationId: String
    ) = lock.withLock {
        _notifications.value = _notifications.value.map {
            if (it.id == notificationId) {
                it.copy(isRead = true)
            } else {
                it
            }
        }
    }

    // 모든 알림 읽음 처리
    override suspend fun markAllNotificationsAsRead() = lock.withLock {
        _notifications.value = _notifications.value.map {
            it.copy(isRead = true)
        }
    }

    // 알림 설정 조회
    override fun observeNotificationPreference(): Flow<Boolean> {
        return _profile.map {
            it.notificationsEnabled
        }.distinctUntilChanged()
    }
}
