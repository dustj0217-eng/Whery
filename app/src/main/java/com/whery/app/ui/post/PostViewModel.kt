package com.whery.app.ui.post

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.whery.app.data.model.Post
import com.whery.app.data.repository.WheryRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// 게시물 등록 상태
data class PostUiState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val postId: String? = null,
    val errorMessage: String? = null
)

class PostViewModel(
    private val repository: WheryRepository
) : ViewModel() {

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
    fun createPost(post: Post) {

        if (_uiState.value.isLoading) return

        _uiState.value = PostUiState(isLoading = true)

        viewModelScope.launch {
            try {
                val postId = repository.createPost(post)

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