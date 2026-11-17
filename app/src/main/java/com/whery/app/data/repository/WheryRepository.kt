package com.whery.app.data.repository

import android.net.Uri
import com.whery.app.data.model.ChatMessage
import com.whery.app.data.model.ChatRoom
import com.whery.app.data.model.MyPost
import com.whery.app.data.model.MyProfile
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

    suspend fun markRoomAsRead(roomId: String)
    suspend fun sendTextMessage(roomId: String, text: String)
    /** Implementation should multipart-upload bytes opened via ContentResolver. */
    suspend fun sendImageMessage(roomId: String, imageUri: Uri)
    suspend fun leaveRoom(roomId: String)
    suspend fun updateNotificationPreference(enabled: Boolean)
    suspend fun completePost(postId: String)
}
