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
    val id: String = "",
    val title: String = "",
    val location: String = "",
    val type: PostType = PostType.LOST,
    val status: PostStatus = PostStatus.ACTIVE
)

data class ChatRoom(
    val id: String = "",
    val participantId: String = "",
    val participantName: String = "",
    val participantOnline: Boolean = false,
    val post: LinkedPost = LinkedPost(),
    val lastMessagePreview: String = "",
    val lastMessageAt: Long = 0L,
    val unreadCount: Int = 0,

    // 추가
    val participantIds: List<String> = emptyList()
)

data class ChatMessage(
    val id: String = "",
    val roomId: String = "",
    val senderId: String = "",
    val text: String? = null,
    val imageUrl: String? = null,
    val sentAt: Long = 0L,
    val deliveryStatus: MessageDeliveryStatus =
        MessageDeliveryStatus.SENT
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

data class Post(
    val id: String = "",
    val type: PostType = PostType.LOST,
    val status: PostStatus = PostStatus.ACTIVE,

    val title: String = "",
    val category: String = "",
    val customCategory: String = "",

    val date: String = "",
    val time: String = "",

    val place: String = "",
    val locationName: String = "",
    val detailLocation: String = "",

    val description: String = "",
    val tags: List<String> = emptyList(),
    val imageUrls: List<String> = emptyList(),

    val storageType: String = "",
    val storageLocation: String = "",

    val authorId: String = "",
    val createdAt: Long = 0L,
    val chatCount: Int = 0
)

// 알림 종류
enum class NotificationType {
    CHAT,
    LOST_ITEM
}

// 알림 데이터
data class WheryNotification(
    val id: String = "",
    val type: NotificationType = NotificationType.CHAT,
    val title: String = "",
    val message: String = "",
    val senderId: String = "",
    val roomId: String = "",
    val postId: String = "",
    val isRead: Boolean = false,
    val createdAt: Long = 0L
)
