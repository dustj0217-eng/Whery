package com.whery.app.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.whery.app.data.model.Post
import com.whery.app.data.model.PostStatus
import com.whery.app.data.model.PostType
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseWheryRepository(
    private val fallback: WheryRepository

) : WheryRepository by fallback {

    private val db = FirebaseFirestore.getInstance()
    private val posts = db.collection("posts")
    private val auth = FirebaseAuth.getInstance()

    // Google 로그인
    override suspend fun signInWithGoogle(idToken: String) {
        val credential = GoogleAuthProvider.getCredential(
            idToken,
            null
        )

        auth.signInWithCredential(credential).await()
    }

    // 로그아웃
    override fun signOut() {
        auth.signOut()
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

        if(post.type == PostType.LOST &&
            (user == null || user.isAnonymous)
        ) {
            throw IllegalStateException(
                "분실물을 등록하려면 로그인이 필요합니다."
            )
        }

        val document = posts.document()

        val newPost = post.copy(
            id = document.id,
            authorId = user?.uid ?: "",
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