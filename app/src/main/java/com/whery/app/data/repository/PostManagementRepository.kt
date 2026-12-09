package com.whery.app.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class PostManagementRepository {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()
    private val posts = db.collection("posts")

    private suspend fun changeOwnedActivePost(postId: String, changes: Map<String, Any>) {
        val user = auth.currentUser ?: error("로그인이 필요합니다.")
        require(!user.isAnonymous) { "로그인이 필요합니다." }
        val uid = user.uid
        val ref = posts.document(postId)
        db.runTransaction { tx ->
            require(auth.currentUser?.uid == uid) { "로그인 계정이 변경되었습니다." }
            val snapshot = tx.get(ref)
            require(snapshot.exists() && snapshot.getString("authorId") == uid) { "본인 게시물만 변경할 수 있습니다." }
            require(snapshot.getString("status") == "ACTIVE") { "이미 반환이 완료된 게시물입니다." }
            tx.update(ref, changes)
        }.await()
    }

    suspend fun edit(postId: String, title: String, description: String) {
        val name = title.trim()
        val text = description.trim()
        require(name.length in 1..100 && text.length in 1..3000) { "제목 1~100자, 설명 1~3000자를 입력해 주세요." }
        changeOwnedActivePost(postId, mapOf("title" to name, "description" to text))
    }

    suspend fun complete(postId: String) {
        changeOwnedActivePost(postId, mapOf("status" to "COMPLETED"))
    }
}
