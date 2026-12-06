package com.whery.app.data.repository

import android.net.Uri
import com.whery.app.data.model.ChatMessage
import com.whery.app.data.model.ChatRoom
import com.whery.app.data.model.MyPost
import com.whery.app.data.model.MyProfile
import com.whery.app.data.model.Post
import com.whery.app.data.model.WheryNotification
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/**
 * UI-facing contract. Switch implementations, not Composables, when the server arrives.
 * An authenticated account is assumed for calls other than public browsing.
 */
interface WheryRepository {
    val rooms: StateFlow<List<ChatRoom>>
    val myProfile: StateFlow<MyProfile>
    val myPosts: StateFlow<List<MyPost>>

    fun observeMessages(roomId: String): Flow<List<ChatMessage>>

    /** POST /chat-rooms, idempotent by (postId, currentUser) on the server. */
    suspend fun openChatForPost(postId: String): String

    // 게시물 등록
    suspend fun createPost(post: Post): String

    // 전체 활성 게시물 조회
    fun observePosts(): Flow<List<Post>>

    // 특정 게시물 상세 조회
    suspend fun getPost(postId: String): Post?

    suspend fun markRoomAsRead(roomId: String)
    suspend fun sendTextMessage(roomId: String, text: String)
    /** Implementation should multipart-upload bytes opened via ContentResolver. */
    suspend fun sendImageMessage(roomId: String, imageUri: Uri)
    suspend fun leaveRoom(roomId: String)
    suspend fun updateNotificationPreference(enabled: Boolean)
    suspend fun completePost(postId: String)

    // 로그인 관련 함수
    suspend fun signInWithGoogle(idToken: String)

    fun signOut()

    fun observeAuthState(): Flow<Boolean>

    // 알림 목록 실시간 조회
    fun observeNotifications(): Flow<List<WheryNotification>>

    // 개별 알림 읽음 처리
    suspend fun markNotificationAsRead(notificationId: String)

    // 모든 알림 읽음 처리
    suspend fun markAllNotificationsAsRead()

    // 사용자 알림 설정 실시간 조회
    fun observeNotificationPreference(): Flow<Boolean>
}
