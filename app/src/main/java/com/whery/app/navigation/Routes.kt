package com.whery.app.navigation

object Routes {
    const val HOME = "home"
    const val LOGIN = "login"
    const val SEARCH = "search"
    const val POST = "post/{type}"
    const val DETAIL = "detail/{postId}"
    const val CHAT_LIST = "chatList"
    const val CHAT_ROOM = "chat/{chatId}"
    const val NOTIFICATIONS = "notifications"
    const val MYPAGE = "mypage"

    const val STUDENT_VERIFICATION = "studentVerification"

    fun post(type: String) = "post/$type"
    fun detail(postId: String) = "detail/$postId"
    fun chatRoom(chatId: String) = "chat/$chatId"
}
