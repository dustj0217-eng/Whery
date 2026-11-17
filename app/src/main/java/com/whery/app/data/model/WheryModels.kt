package com.whery.app.data.model

/** IDs and timestamps are intentionally server-shaped: String IDs, UTC epoch millis. */
enum class PostType(val displayName: String) {
    LOST("분실"), FOUND("습득")
}

enum class PostStatus(val displayName: String) {
    ACTIVE("진행 중"), COMPLETED("완료")
}

enum class MessageDeliveryStatus {
    SENDING, SENT, READ
}

data class LinkedPost(
    val id: String,
    val title: String,
    val location: String,
    val type: PostType,
    val status: PostStatus = PostStatus.ACTIVE
)

data class ChatRoom(
    val id: String,
    val participantId: String,
    val participantName: String,
    val participantOnline: Boolean,
    val post: LinkedPost,
    val lastMessagePreview: String,
    val lastMessageAt: Long,
    val unreadCount: Int
)

data class ChatMessage(
    val id: String,
    val roomId: String,
    val senderId: String,
    val text: String? = null,
    /** content:// Uri in demo; HTTPS object-storage URL once uploaded by the backend. */
    val imageUrl: String? = null,
    val sentAt: Long,
    val deliveryStatus: MessageDeliveryStatus = MessageDeliveryStatus.SENT
)

data class MyProfile(
    val id: String,
    val nickname: String,
    val schoolName: String,
    val universityEmail: String,
    val isStudentVerified: Boolean,
    val notificationsEnabled: Boolean
)

data class MyPost(
    val id: String,
    val title: String,
    val type: PostType,
    val status: PostStatus,
    val location: String,
    val createdAt: Long,
    val chatCount: Int
)
