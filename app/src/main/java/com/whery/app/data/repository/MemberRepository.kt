package com.whery.app.data.repository

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.DocumentSnapshot
import com.whery.app.data.model.MemberProfile
import com.whery.app.data.model.MyPost
import com.whery.app.data.model.Post
import com.whery.app.data.model.PublicMemberProfile
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

// FEATURE_AUTH [NEW]: 로그인/회원 데이터만 별도 관리. 채팅 Repository 및 모델 변경 최소화.
class MemberRepository {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()
    private val users = db.collection("users")
    private val publicProfiles = db.collection("publicProfiles")
    private val posts = db.collection("posts")
    private val verificationApiUrl =
        "https://script.google.com/macros/s/AKfycbyFXefICgE_nm3PQq8hT_SN2IUCS_b-kmTRD4vRmCQ0Mcl598CQE8HHyiXdDhJQRLS1/exec"


    val currentUserId: String?
        get() = auth.currentUser?.takeUnless { it.isAnonymous }?.uid

    // Boolean 대신 UID를 관찰하여 계정 전환도 감지.
    fun observeUserId(): Flow<String?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser?.takeUnless { it.isAnonymous }?.uid)
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }.distinctUntilChanged()

    suspend fun signInWithGoogle(idToken: String) {
        try {
            val result = auth.signInWithCredential(
                GoogleAuthProvider.getCredential(idToken, null)
            ).await()
            check(result.user?.isAnonymous == false) { "회원 인증에 실패했습니다." }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // 토큰/이메일 등 개인정보는 로그에 출력하지 않음.
            Log.e("WheryAuth", "Firebase Authentication failed: ${e.javaClass.simpleName}")
            throw IllegalStateException("Google 인증 실패: ${e.message ?: "다시 시도해 주세요."}", e)
        }
    }

    // 신규 가입뿐 아니라 앱 재실행/누락 회원 문서도 복구.
    // users와 publicProfiles를 같은 트랜잭션에서 생성/동기화.
    suspend fun ensureProfile(uid: String): MemberProfile {
        val user = auth.currentUser?.takeIf { !it.isAnonymous && it.uid == uid }
            ?: error("로그인이 필요합니다.")
        val userRef = users.document(uid)
        val publicRef = publicProfiles.document(uid)
        val generatedNickname = generateNickname()
        val profile = db.runTransaction { tx ->
            val snapshot = tx.get(userRef)
            val publicSnapshot = tx.get(publicRef)
            val existing = snapshot.toMemberProfile()
            val member = if (existing == null) {
                MemberProfile(
                    id = uid,
                    nickname = generatedNickname,
                    email = user.email.orEmpty(),
                    // Google 실명/프로필 사진을 신규 회원에게 자동 노출하지 않음.
                    createdAt = System.currentTimeMillis()
                ).also { tx.set(userRef, it.toFirestoreMap()) }
            } else {
                check(existing.id == uid) { "회원 문서의 ID가 일치하지 않습니다." }
                // 기존 자동 생성 실명/기본값은 최초 공개 프로필 생성 시 한 번만 교체.
                // 이미 공개 프로필을 만든 사용자의 닉네임은 재로그인 시 유지.
                val needsNickname = !publicSnapshot.exists() &&
                    (existing.nickname == user.displayName || existing.nickname == "사용자" ||
                        existing.nickname.isBlank() || existing.nickname.length > MAX_NICKNAME_LENGTH)
                if (needsNickname) {
                    tx.update(userRef, "nickname", generatedNickname)
                    existing.copy(nickname = generatedNickname)
                } else existing
            }
            val publicProfile = PublicMemberProfile(member.nickname, member.isStudentVerified)
            if (publicSnapshot.toPublicProfile() != publicProfile) {
                tx.set(publicRef, mapOf(
                    "nickname" to publicProfile.nickname,
                    "isStudentVerified" to publicProfile.isStudentVerified
                ))
            }
            member
        }.await()
        check(currentUserId == uid) { "로그인 계정이 변경되었습니다." }
        return profile
    }

    fun signOut() = auth.signOut()

    fun observeProfile(uid: String): Flow<MemberProfile> = callbackFlow {
        requireCurrentUser(uid)
        val listener = users.document(uid).addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
            } else if (currentUserId != uid) {
                close()
            } else {
                val profile = snapshot?.toMemberProfile()
                if (profile == null || profile.id != uid) close(IllegalStateException("회원 정보를 찾을 수 없습니다."))
                else trySend(profile)
            }
        }
        awaitClose { listener.remove() }
    }

    // 단일 필드 쿼리 후 로컬 정렬: 별도 복합 인덱스 불필요.
    fun observeMyPosts(uid: String): Flow<List<MyPost>> = callbackFlow {
        requireCurrentUser(uid)
        val listener = posts.whereEqualTo("authorId", uid).addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
            } else if (currentUserId != uid) {
                close()
            } else {
                val ownPosts = snapshot?.documents.orEmpty().mapNotNull { doc ->
                    doc.toObject(Post::class.java)?.let { post ->
                        MyPost(doc.id, post.title, post.type, post.status,
                            post.locationName.ifBlank { post.detailLocation }, post.createdAt, post.chatCount)
                    }
                }.sortedByDescending { it.createdAt }
                trySend(ownPosts)
            }
        }
        awaitClose { listener.remove() }
    }

    suspend fun getPublicProfile(uid: String): PublicMemberProfile? {
        if (uid.isBlank()) return null
        return publicProfiles.document(uid).get().await().toPublicProfile()
    }

    suspend fun updateProfile(uid: String, nickname: String, profileImageUrl: String) {
        requireCurrentUser(uid)
        val name = nickname.trim()
        val image = profileImageUrl.trim()
        require(name.length in 1..MAX_NICKNAME_LENGTH) { "닉네임은 1~${MAX_NICKNAME_LENGTH}자로 입력해 주세요." }
        require(image.isEmpty() || (image.startsWith("https://") && image.length in 9..2048)) {
            "프로필 사진은 HTTPS 주소를 입력하거나 비워 주세요."
        }
        val privateRef = users.document(uid)
        val publicRef = publicProfiles.document(uid)
        db.runTransaction { tx ->
            val profile = tx.get(privateRef).toMemberProfile()
                ?: error("회원 정보가 없습니다.")
            tx.update(privateRef, mapOf("nickname" to name, "profileImageUrl" to image))
            tx.set(publicRef, mapOf("nickname" to name, "isStudentVerified" to profile.isStudentVerified))
            Unit
        }.await()
    }

    suspend fun updateNotifications(uid: String, enabled: Boolean) {
        requireCurrentUser(uid)
        users.document(uid).update("notificationsEnabled", enabled).await()
    }

    // 재학생 인증번호 발송
    suspend fun sendCode(email: String) {

        requestVerification(
            action = "sendCode",
            email = email
        )
    }

    // 재학생 인증번호 검증
    suspend fun verifyCode(email: String, code: String) {

        requestVerification(
            action = "verifyCode",
            email = email,
            code = code
        )
    }

    // Apps Script 서버와 HTTP 통신
    private suspend fun requestVerification(
        action: String,
        email: String,
        code: String? = null
    ) {

        val user = auth.currentUser
            ?.takeUnless { it.isAnonymous }
            ?: error("로그인이 필요합니다.")

        // Firebase 로그인 토큰 가져오기
        val idToken = user.getIdToken(false)
            .await().token
            ?: error("로그인 정보를 확인할 수 없습니다.")

        requireCurrentUser(user.uid)

        // 서버에 전달할 JSON 데이터
        val requestBody = JSONObject().apply {
            put("action", action)
            put("idToken", idToken)
            put("email", email)

            if (code != null) {
                put("code", code)
            }
        }

        withContext(Dispatchers.IO) {

            val connection = URL(verificationApiUrl)
                .openConnection() as HttpURLConnection

            try {

                connection.requestMethod = "POST"
                connection.connectTimeout = 30000
                connection.readTimeout = 30000
                connection.instanceFollowRedirects = false
                connection.doOutput = true

                connection.setRequestProperty(
                    "Content-Type",
                    "application/json; charset=UTF-8"
                )

                // 서버로 요청 전송
                connection.outputStream.use {
                    it.write(
                        requestBody.toString()
                            .toByteArray(Charsets.UTF_8)
                    )
                }

                val status = connection.responseCode

                // Apps Script 응답 리다이렉트 처리
                val response = if (status == 302 || status == 303) {

                    val location = connection
                        .getHeaderField("Location")
                        ?: error("서버 응답을 확인할 수 없습니다.")

                    val redirectUrl = URL(location)

                    check(
                        redirectUrl.protocol == "https" &&
                                redirectUrl.host == "script.googleusercontent.com"
                    ) {
                        "올바르지 않은 서버 응답입니다."
                    }

                    val redirect = redirectUrl
                        .openConnection() as HttpURLConnection

                    try {
                        redirect.requestMethod = "GET"
                        redirect.connectTimeout = 30000
                        redirect.readTimeout = 30000
                        redirect.instanceFollowRedirects = false

                        check(redirect.responseCode == 200) {
                            "서버 응답을 불러오지 못했습니다."
                        }

                        redirect.inputStream
                            .bufferedReader(Charsets.UTF_8)
                            .use { it.readText() }

                    } finally {
                        redirect.disconnect()
                    }

                } else {

                    check(status == 200) {
                        "서버 연결에 실패했습니다. ($status)"
                    }

                    connection.inputStream
                        .bufferedReader(Charsets.UTF_8)
                        .use { it.readText() }
                }

                // 서버 응답 확인
                val result = JSONObject(response)

                if (!result.optBoolean("success", false)) {

                    throw IllegalStateException(
                        result.optString(
                            "message",
                            "인증 요청에 실패했습니다."
                        )
                    )
                }

            } finally {
                connection.disconnect()
            }
        }

        requireCurrentUser(user.uid)
    }

    private fun requireCurrentUser(uid: String) {
        check(currentUserId == uid) { "로그인 계정이 변경되었습니다." }
    }

    private fun generateNickname(): String {
        val adjectives = listOf("행복한", "용감한", "느긋한", "귀여운", "부지런한", "반짝이는", "다정한", "조용한", "포근한", "활발한")
        val animals = listOf("고양이", "수달", "토끼", "다람쥐", "펭귄", "여우", "햄스터", "판다", "고슴도치", "강아지")
        return adjectives.random() + animals.random() + (1000..9999).random()
    }

    // FEATURE_AUTH: Kotlin Boolean getter의 is- 접두사 매핑 문제를 피하기 위해 명시적으로 읽음.
    private fun DocumentSnapshot.toMemberProfile(): MemberProfile? {
        if (!exists()) return null
        return MemberProfile(
            id = getString("id").orEmpty(), nickname = getString("nickname").orEmpty(),
            email = getString("email").orEmpty(), profileImageUrl = getString("profileImageUrl").orEmpty(),
            schoolName = getString("schoolName").orEmpty(), universityEmail = getString("universityEmail").orEmpty(),
            isStudentVerified = getBoolean("isStudentVerified") ?: false,
            notificationsEnabled = getBoolean("notificationsEnabled") ?: true,
            createdAt = getLong("createdAt") ?: 0L
        )
    }

    private fun DocumentSnapshot.toPublicProfile(): PublicMemberProfile? =
        if (!exists()) null else PublicMemberProfile(
            nickname = getString("nickname").orEmpty(),
            isStudentVerified = getBoolean("isStudentVerified") ?: false
        )

    // 기존 Firestore 필드명(특히 isStudentVerified)을 정확히 유지.
    private fun MemberProfile.toFirestoreMap(): Map<String, Any> = mapOf(
        "id" to id, "nickname" to nickname, "email" to email,
        "profileImageUrl" to profileImageUrl, "schoolName" to schoolName,
        "universityEmail" to universityEmail, "isStudentVerified" to isStudentVerified,
        "notificationsEnabled" to notificationsEnabled, "createdAt" to createdAt
    )

    companion object {
        const val MAX_NICKNAME_LENGTH = 30
    }
}
