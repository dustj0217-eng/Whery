package com.whery.app.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import com.whery.app.data.model.ChatMessage
import com.whery.app.data.model.ChatRoom
import com.whery.app.data.model.LinkedPost
import com.whery.app.data.model.Post
import com.whery.app.data.model.PostStatus
import com.whery.app.data.model.WheryNotification
import com.whery.app.data.model.PostType
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlin.collections.mapNotNull

class FirebaseWheryRepository(
    private val fallback: WheryRepository

) : WheryRepository by fallback {

    private val db = FirebaseFirestore.getInstance()
    private val posts = db.collection("posts")
    private val auth = FirebaseAuth.getInstance()
    private val chatRooms = db.collection("chatRooms")
    // FEATURE_AUTH: 회원 전용 Repository. 기존 채팅 관련 필드/메서드는 유지.
    val memberRepository = MemberRepository()

    private val users = db.collection("users")

    // 실제 채팅방 목록 상태
    private val _rooms =
        MutableStateFlow<List<ChatRoom>>(emptyList())

    override val rooms: StateFlow<List<ChatRoom>> =
        _rooms.asStateFlow()

    // 실시간 채팅방 조회 리스너
    private var roomsListener: ListenerRegistration? = null
    private var observingRooms = false

    private val authListener = FirebaseAuth.AuthStateListener {
        observeChatRooms()
    }

    // ChatViewModel의 수명 동안만 인증/채팅방 리스너 유지
    fun startChatObservation() {
        if (observingRooms) return
        observingRooms = true
        auth.addAuthStateListener(authListener)
    }

    fun stopChatObservation() {
        observingRooms = false
        auth.removeAuthStateListener(authListener)
        roomsListener?.remove()
        roomsListener = null
        _rooms.value = emptyList()
    }

    // FEATURE_AUTH [CHANGED]: 기존 WheryRepository 인터페이스 호환용.
    // 실제 로그인 화면은 memberRepository에서 인증/회원 준비 상태를 분리하여 처리.
    override suspend fun signInWithGoogle(idToken: String) {
        memberRepository.signInWithGoogle(idToken)
        val uid = memberRepository.currentUserId ?: error("사용자 정보를 가져올 수 없습니다.")
        memberRepository.ensureProfile(uid)
    }

    // 로그아웃
    override fun signOut() {
        // FEATURE_AUTH: Firebase 세션 종료. 채팅 리스너 정책은 동료 작업에 맡김.
        memberRepository.signOut()
    }

    // 로그인 상태 실시간 확인
    override fun observeAuthState(): Flow<Boolean> = callbackFlow {

        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            val user = firebaseAuth.currentUser

            trySend(user != null && !user.isAnonymous)
        }

        auth.addAuthStateListener(listener)

        awaitClose {
            auth.removeAuthStateListener(listener)
        }
    }

    // 게시물 등록
    override suspend fun createPost(post: Post): String {

        val user = auth.currentUser

        // FEATURE_AUTH [CHANGED]: LOST/FOUND 모두 비익명 로그인 필수.
        if (user == null || user.isAnonymous) {
            throw IllegalStateException("게시물을 등록하려면 로그인이 필요합니다.")
        }
        // FEATURE_AUTH: 업로드 시작 시점의 계정과 저장 시점의 계정이 달라지면 차단.
        require(post.authorId.isBlank() || post.authorId == user.uid) {
            "로그인 계정이 변경되었습니다. 다시 등록해 주세요."
        }

        val document = posts.document()

        val newPost = post.copy(
            id = document.id,
            authorId = user.uid, // FEATURE_AUTH: 익명/빈 작성자 ID 신규 등록 금지
            createdAt = System.currentTimeMillis(),
            status = PostStatus.ACTIVE
        )

        document.set(newPost).await()

        return document.id
    }

    // 전체 활성 게시물 실시간 조회
    override fun observePosts(): Flow<List<Post>> = callbackFlow {

        val listener = posts
            .whereEqualTo("status", "ACTIVE")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val postList = snapshot?.documents?.mapNotNull {
                    it.toObject(Post::class.java)
                        ?.copy(id = it.id)
                } ?: emptyList()

                trySend(postList)
            }

        awaitClose {
            listener.remove()
        }
    }

    // 특정 게시물 상세 조회
    override suspend fun getPost(postId: String): Post? {

        val document = posts
            .document(postId)
            .get()
            .await()

        return document.toObject(Post::class.java)
            ?.copy(id = document.id)
    }


    // 게시물 기반 1:1 채팅방 생성 및 조회
    override suspend fun openChatForPost(postId: String): String {

        val user = auth.currentUser

        // 로그인 여부 확인
        if (user == null || user.isAnonymous) {
            throw IllegalStateException(
                "채팅하려면 로그인이 필요합니다."
            )
        }

        val myId = user.uid

        // 게시물 조회
        val post = getPost(postId)
            ?: throw IllegalStateException(
                "게시물이 존재하지 않습니다."
            )

        val authorId = post.authorId

        // 작성자 정보 확인
        if (authorId.isBlank()) {
            throw IllegalStateException(
                "작성자 정보가 없어 채팅할 수 없습니다."
            )
        }

        // 본인 게시물인지 확인
        if (myId == authorId) {
            throw IllegalStateException(
                "본인의 게시물에서는 채팅할 수 없습니다."
            )
        }

        // 채팅 참여자
        val participantIds = listOf(myId, authorId).sorted()

        // 동일 게시물, 동일 참여자는 동일 채팅방 사용
        val roomId = "${postId}_${participantIds.joinToString("_")}"

        val roomDocument = chatRooms.document(roomId)

        // 채팅방 중복 생성 방지
        db.runTransaction { transaction ->

            val snapshot = transaction.get(roomDocument)

            if (!snapshot.exists()) {

                val roomData = mapOf(
                    "id" to roomId,
                    "postId" to postId,
                    "participantIds" to participantIds,

                    "post" to mapOf(
                        "id" to post.id,
                        "title" to post.title,
                        "location" to post.locationName,
                        "type" to post.type.name,
                        "status" to post.status.name
                    ),

                    "lastMessagePreview" to "",
                    "lastMessageAt" to 0L,
                    "lastMessageId" to "",
                    "createdAt" to System.currentTimeMillis(),

                    "unreadCounts" to mapOf(
                        myId to 0,
                        authorId to 0
                    )
                )

                transaction.set(roomDocument, roomData)
            }
        }.await()

        return roomId
    }

    // 채팅 메시지 실시간 조회
    override fun observeMessages(
        roomId: String
    ): Flow<List<ChatMessage>> = callbackFlow {

        val listener = chatRooms
            .document(roomId)
            .collection("messages")
            .orderBy("sentAt", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val messages = snapshot?.documents
                    ?.mapNotNull { document ->
                        document.toObject(ChatMessage::class.java)
                            ?.copy(
                                id = document.id,
                                roomId = roomId
                            )
                    } ?: emptyList()

                trySend(messages)
            }

        awaitClose {
            listener.remove()
        }
    }

    // 텍스트 메시지 전송
    override suspend fun sendTextMessage(
        roomId: String,
        text: String
    ) {

        val user = auth.currentUser

        if (user == null || user.isAnonymous) {
            throw IllegalStateException(
                "로그인이 필요합니다."
            )
        }

        val myId = user.uid
        val messageText = text.trim()

        // 빈 메시지 전송 방지
        if (messageText.isBlank()) return
        require(messageText.length <= 4000) { "메시지는 4000자 이하로 입력해 주세요." }

        val roomDocument = chatRooms.document(roomId)

        val messageDocument = roomDocument
            .collection("messages")
            .document()

        val sentAt = System.currentTimeMillis()

        val message = mapOf(
            "id" to messageDocument.id,
            "roomId" to roomId,
            "senderId" to myId,
            "text" to messageText,
            "imageUrl" to null,
            "sentAt" to sentAt,
            "deliveryStatus" to "SENT"
        )

        db.runTransaction { transaction ->

            val roomSnapshot = transaction.get(roomDocument)

            if (!roomSnapshot.exists()) {
                throw IllegalStateException(
                    "채팅방이 존재하지 않습니다."
                )
            }

            val participantIds =
                (roomSnapshot.get("participantIds") as? List<*>)
                    ?.filterIsInstance<String>()
                    ?: emptyList()

            // 채팅방 참여자 확인
            if (participantIds.size != 2 ||
                myId !in participantIds
            ) {
                throw IllegalStateException(
                    "채팅방 접근 권한이 없습니다."
                )
            }

            val otherId = participantIds.firstOrNull {
                it != myId
            } ?: throw IllegalStateException(
                "채팅 상대방이 존재하지 않습니다."
            )

            // 상대방의 알림 저장 경로
            val notificationDocument = users.document(otherId)
                .collection("notifications")
                .document(messageDocument.id)

            // 채팅 알림 데이터 생성
            // Boolean getter의 직렬화 이름 차이를 피하기 위해 명시적인 필드 사용
            val notification = mapOf(
                "id" to notificationDocument.id,
                "type" to "CHAT",
                "title" to "새로운 채팅이 도착했어요",
                "message" to messageText,
                "senderId" to myId,
                "roomId" to roomId,
                "postId" to (roomSnapshot.getString("postId") ?: ""),
                "isRead" to false,
                "createdAt" to sentAt
            )

            // 메시지 저장
            transaction.set(messageDocument, message)
            //상대방 알림 저장
            transaction.set(notificationDocument, notification)

            // 채팅방 마지막 메시지 정보 갱신
            transaction.update(
                roomDocument,
                mapOf(
                    "lastMessagePreview" to messageText,
                    "lastMessageAt" to sentAt,
                    "lastMessageId" to messageDocument.id,
                    "unreadCounts.$otherId" to
                            FieldValue.increment(1L)
                )
            )

        }.await()
    }

    // 로그인한 사용자의 채팅방 실시간 조회
    private fun observeChatRooms() {
        if (!observingRooms) return

        // 기존 리스너 제거
        roomsListener?.remove()
        roomsListener = null

        // 기존 사용자의 채팅 목록 초기화
        _rooms.value = emptyList()

        val user = auth.currentUser ?: return

        if (user.isAnonymous) return

        val myId = user.uid

        roomsListener = chatRooms
            .whereArrayContains("participantIds", myId)
            .addSnapshotListener { snapshot, error ->

                if (!observingRooms || auth.currentUser?.uid != myId || auth.currentUser?.isAnonymous != false) {
                    return@addSnapshotListener
                }

                if (error != null) {
                    android.util.Log.e("WheryChat", "채팅방 목록 조회 실패", error)
                    _rooms.value = emptyList()
                    return@addSnapshotListener
                }

                val roomList = snapshot?.documents
                    ?.mapNotNull { document ->

                        val participantIds =
                            (document.get("participantIds") as? List<*>)
                                ?.filterIsInstance<String>()
                                ?: emptyList()

                        val otherId = participantIds.firstOrNull {
                            it != myId
                        } ?: return@mapNotNull null

                        val linkedPost = document
                            .get("post", LinkedPost::class.java)
                            ?: return@mapNotNull null

                        val unreadCounts =
                            document.get("unreadCounts") as? Map<*, *>

                        val unreadCount =
                            (unreadCounts?.get(myId) as? Number)
                                ?.toInt() ?: 0

                        ChatRoom(
                            id = document.id,
                            participantId = otherId,
                            participantName = "어디갔지 사용자",
                            participantOnline = false,
                            post = linkedPost,
                            lastMessagePreview =
                                document.getString("lastMessagePreview")
                                    ?: "",
                            lastMessageAt =
                                document.getLong("lastMessageAt")
                                    ?: 0L,
                            unreadCount = unreadCount
                        )
                    } ?: emptyList()

                _rooms.value = roomList.sortedByDescending {
                    it.lastMessageAt
                }
            }
    }

    // 채팅방 읽음 처리
    override suspend fun markRoomAsRead(roomId: String) {

        val user = auth.currentUser ?: return

        if (user.isAnonymous) return

        val myId = user.uid

        val roomDocument = chatRooms.document(roomId)

        db.runTransaction { transaction ->

            val snapshot = transaction.get(roomDocument)

            if (!snapshot.exists()) {
                throw IllegalStateException(
                    "채팅방이 존재하지 않습니다."
                )
            }

            val participantIds =
                (snapshot.get("participantIds") as? List<*>)
                    ?.filterIsInstance<String>()
                    ?: emptyList()

            // 채팅방 참여자 확인
            if (myId !in participantIds) {
                throw IllegalStateException(
                    "채팅방 접근 권한이 없습니다."
                )
            }

            // 현재 사용자의 읽지 않은 메시지 개수 초기화
            transaction.update(
                roomDocument,
                "unreadCounts.$myId",
                0L
            )

        }.await()

        // 상대방이 보낸 읽지 않은 메시지 조회
        val unreadMessages = roomDocument
            .collection("messages")
            .whereEqualTo("deliveryStatus", "SENT")
            .get()
            .await()

        // 상대방이 보낸 메시지만 읽음 처리
        val messagesToRead = unreadMessages.documents
            .filter {
                it.getString("senderId") != myId
            }

        // 읽지 않은 메시지가 있을 때만 업데이트
        messagesToRead.chunked(400).forEach { messages ->
            val batch = db.batch()

            messages.forEach { message ->
                batch.update(
                    message.reference,
                    "deliveryStatus",
                    "READ"
                )
            }

            batch.commit().await()
        }
    }

    override suspend fun updateNotificationPreference(
        enabled: Boolean
    ) {
        val user = auth.currentUser
            ?: throw IllegalStateException("사용자 정보가 없습니다.")

        users.document(user.uid)
            .set(
                mapOf("notificationsEnabled" to enabled),
                SetOptions.merge()
            )
            .await()
    }

    override fun observeNotificationPreference(): Flow<Boolean> =
        callbackFlow {
            val user = auth.currentUser

            if (user == null) {
                close(IllegalStateException("사용자 정보가 없습니다."))
                return@callbackFlow
            }

            val listener = users.document(user.uid)
                .addSnapshotListener { snapshot, error ->

                    if (error != null) {
                        close(error)
                        return@addSnapshotListener
                    }

                    val enabled =
                        snapshot?.getBoolean("notificationsEnabled")
                            ?: true

                    trySend(enabled)
                }

            awaitClose {
                listener.remove()
            }
        }

    override fun observeNotifications(): Flow<List<WheryNotification>> =
        callbackFlow {
            val user = auth.currentUser

            if (user == null) {
                close(IllegalStateException("사용자 정보가 없습니다."))
                return@callbackFlow
            }

            val listener = users.document(user.uid)
                .collection("notifications")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener { snapshot, error ->

                    if (error != null) {
                        close(error)
                        return@addSnapshotListener
                    }

                    val notifications = snapshot?.documents
                        ?.mapNotNull { document ->
                            document.toObject(
                                WheryNotification::class.java
                            )?.copy(
                                id = document.id,
                                isRead = document.getBoolean("isRead") ?: false
                            )
                        }
                        ?: emptyList()

                    trySend(notifications)
                }

            awaitClose {
                listener.remove()
            }
        }

    //개별 알림 읽음 처리
    override suspend fun markNotificationAsRead(
        notificationId: String
    ) {
        val user = auth.currentUser
            ?: throw IllegalStateException("사용자 정보가 없습니다.")

        users.document(user.uid)
            .collection("notifications")
            .document(notificationId)
            .update("isRead", true)
            .await()
    }

    //모든 알림 읽음 처리
    override suspend fun markAllNotificationsAsRead() {
        val user = auth.currentUser
            ?: throw IllegalStateException("사용자 정보가 없습니다.")

        val snapshot = users.document(user.uid)
            .collection("notifications")
            .whereEqualTo("isRead", false)
            .get()
            .await()

        snapshot.documents.chunked(500).forEach { documents ->
            val batch = db.batch()

            documents.forEach { document ->
                batch.update(document.reference, "isRead", true)
            }

            batch.commit().await()
        }
    }
}
