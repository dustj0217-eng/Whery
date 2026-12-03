package com.whery.app.data.model

// FEATURE_AUTH [NEW]: 회원 전용 모델. 기존 WheryModels.kt(채팅 모델 포함)는 수정하지 않음.
data class MemberProfile(
    val id: String = "",
    val nickname: String = "",
    val email: String = "",
    val profileImageUrl: String = "",
    val schoolName: String = "",
    val universityEmail: String = "",
    val isStudentVerified: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val createdAt: Long = 0L
)

// FEATURE_AUTH [NEW]: 게시물 작성자 표시용. 이메일 등 비공개 정보 제외.
data class PublicMemberProfile(
    val nickname: String = "",
    val isStudentVerified: Boolean = false
)
