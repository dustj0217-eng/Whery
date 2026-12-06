
package com.whery.app.ui.post

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.whery.app.data.model.Post
import com.google.firebase.auth.FirebaseAuth // FEATURE_AUTH
import com.whery.app.data.repository.WheryRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import android.net.Uri
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.MultipartBody
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import org.json.JSONObject
import java.util.concurrent.TimeUnit

// 게시물 등록 상태
data class PostUiState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val postId: String? = null,
    val errorMessage: String? = null
)

class PostViewModel(
    private val repository: WheryRepository,
    application: Application
) : AndroidViewModel(application) {

    // 클라우디너리
    private val cloudName = "rpvpmjfz"
    private val uploadPreset = "whery_posts"
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .callTimeout(120, TimeUnit.SECONDS)
        .build()

    // 게시물 등록 상태
    private val _uiState = MutableStateFlow(PostUiState())
    val uiState = _uiState.asStateFlow()

    // 전체 게시물 목록
    private val _posts = MutableStateFlow<List<Post>>(emptyList())
    val posts = _posts.asStateFlow()

    // 상세 게시물
    private val _selectedPost = MutableStateFlow<Post?>(null)
    val selectedPost = _selectedPost.asStateFlow()

    // 검색 결과
    private val _searchResults = MutableStateFlow<List<Post>>(emptyList())
    val searchResults = _searchResults.asStateFlow()

    // 조회 오류
    private val _queryError = MutableStateFlow<String?>(null)
    val queryError = _queryError.asStateFlow()

    // 게시물 목록 조회 상태
    private val _isPostsLoading = MutableStateFlow(true)
    val isPostsLoading = _isPostsLoading.asStateFlow()

    private var observeJob: Job? = null
    private var detailJob: Job? = null
    private var currentKeyword = ""

    // 1. 게시물 등록
    fun createPost(
        post: Post,
        photos: List<Uri> = emptyList()
    ) {

        if (_uiState.value.isLoading) return

        // FEATURE_AUTH [NEW]: Cloudinary에 사진을 전송하기 전에 로그인 여부 확인.
        val authorId = FirebaseAuth.getInstance().currentUser
            ?.takeUnless { it.isAnonymous }?.uid
        if (authorId == null) {
            _uiState.value = PostUiState(errorMessage = "게시물을 등록하려면 로그인이 필요합니다.")
            return
        }
        _uiState.value = PostUiState(isLoading = true)

        val selectedPhotos = photos.toList()

        viewModelScope.launch {
            try {
                require(
                    selectedPhotos.size + post.imageUrls.size <= 3
                ) {
                    "사진은 최대 3장까지 등록할 수 있습니다."
                }

                // Firebase Storage에 사진 업로드
                val imageUrls = uploadPhotos(selectedPhotos)

                // 게시물에 사진 URL 추가
                // FEATURE_AUTH: 업로드 중 로그아웃/계정 변경 시 다른 계정으로 등록되지 않도록 차단.
                check(FirebaseAuth.getInstance().currentUser?.takeUnless { it.isAnonymous }?.uid == authorId) {
                    "로그인 계정이 변경되었습니다. 다시 등록해 주세요."
                }
                val finalPost = post.copy(
                    imageUrls = post.imageUrls + imageUrls,
                    authorId = authorId
                )

                // Firestore에 게시물 저장
                val postId = repository.createPost(finalPost)

                _uiState.value = PostUiState(
                    isSuccess = true,
                    postId = postId
                )

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                _uiState.value = PostUiState(
                    errorMessage = e.message
                        ?: "게시물 등록에 실패했습니다."
                )
            }
        }
    }

    // Firebase Storage 사진 업로드

    private suspend fun uploadPhotos(
        photos: List<Uri>
    ): List<String> = withContext(Dispatchers.IO) {

        val resolver = getApplication<Application>().contentResolver

        photos.mapIndexed { index, uri ->

            val mimeType = resolver.getType(uri) ?: "image/jpeg"

            // 사진 파일 읽기 (최대 5MB)
            val maxBytes = 5 * 1024 * 1024

            val imageBytes = resolver.openInputStream(uri)?.use { stream ->
                val output = java.io.ByteArrayOutputStream()
                val buffer = ByteArray(8192)
                var total = 0

                while (true) {
                    val count = stream.read(buffer)
                    if (count == -1) break

                    total += count

                    require(total <= maxBytes) {
                        "사진 한 장의 크기는 5MB 이하여야 합니다."
                    }

                    output.write(buffer, 0, count)
                }

                output.toByteArray()
            } ?: error("사진 파일을 읽을 수 없습니다.")

            val extension = when (mimeType) {
                "image/png" -> "png"
                "image/webp" -> "webp"
                "image/jpeg" -> "jpg"
                else -> error("JPG, PNG, WEBP 사진만 등록할 수 있습니다.")
            }

            val requestBody = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart(
                    "upload_preset",
                    uploadPreset
                )
                .addFormDataPart(
                    "file",
                    "image_$index.$extension",
                    imageBytes.toRequestBody(
                        mimeType.toMediaTypeOrNull()
                    )
                )
                .build()

            val request = Request.Builder()
                .url(
                    "https://api.cloudinary.com/v1_1/$cloudName/image/upload"
                )
                .post(requestBody)
                .build()

            httpClient.newCall(request).execute().use { response ->

                val result = response.body?.string().orEmpty()

                if (!response.isSuccessful) {
                    val message = runCatching {
                        JSONObject(result)
                            .getJSONObject("error")
                            .getString("message")
                    }.getOrDefault("HTTP ${response.code}")

                    error("사진 업로드 실패: $message")
                }

                JSONObject(result).getString("secure_url")
            }
        }
    }

    // 2. 전체 게시물 실시간 조회
    fun loadPosts() {

        if (observeJob?.isActive == true) return

        _isPostsLoading.value = true
        _queryError.value = null

        observeJob = viewModelScope.launch {
            try {
                repository.observePosts().collect { postList ->
                    _posts.value = postList

                    searchPosts(currentKeyword)

                    _isPostsLoading.value = false
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                _queryError.value = e.message
                    ?: "게시물 조회에 실패했습니다."

            } finally {
                _isPostsLoading.value = false
            }
        }
    }

    // 3. 특정 게시물 상세 조회
    fun loadPost(postId: String) {

        detailJob?.cancel()

        _selectedPost.value = null

        detailJob = viewModelScope.launch {
            try {
                _queryError.value = null

                _selectedPost.value = repository.getPost(postId)

                if (_selectedPost.value == null) {
                    _queryError.value = "게시물이 존재하지 않습니다."
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                _queryError.value = e.message
                    ?: "게시물 상세 조회에 실패했습니다."
            }
        }
    }

    // 4. 게시물 검색
    fun searchPosts(keyword: String) {

        currentKeyword = keyword

        val query = keyword.trim()

        _searchResults.value = if (query.isBlank()) {
            _posts.value
        } else {
            _posts.value.filter { post ->

                post.title.contains(query, ignoreCase = true) ||
                        post.locationName.contains(query, ignoreCase = true) ||
                        post.detailLocation.contains(query, ignoreCase = true) ||
                        post.description.contains(query, ignoreCase = true) ||
                        post.tags.any {
                            it.contains(query, ignoreCase = true)
                        }
            }
        }
    }

    // 5. 등록 상태 초기화
    fun resetPostState() {
        if (!_uiState.value.isLoading) {
            _uiState.value = PostUiState()
        }
    }
}
