package com.whery.app.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.whery.app.data.model.Post
import com.whery.app.data.model.PostStatus
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseWheryRepository(
    private val fallback: WheryRepository
) : WheryRepository by fallback {

    private val db = FirebaseFirestore.getInstance()
    private val posts = db.collection("posts")

    // 게시물 등록
    override suspend fun createPost(post: Post): String {

        val document = posts.document()

        val newPost = post.copy(
            id = document.id,
            authorId = "",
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
}