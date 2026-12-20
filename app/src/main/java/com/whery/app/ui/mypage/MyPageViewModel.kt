package com.whery.app.ui.mypage

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.whery.app.data.model.MemberProfile
import com.whery.app.data.model.MyPost
import com.whery.app.data.repository.MemberRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// FEATURE_AUTH [NEW]: 마이페이지 전용 ViewModel. 채팅 데이터/리스너는 직접 관리하지 않음.
data class MyPageUiState(
    val profile: MemberProfile? = null,
    val posts: List<MyPost>? = null,
    val profileError: String? = null,
    val postsError: String? = null,
    val actionError: String? = null,
    val isSaving: Boolean = false
)

class MyPageViewModel(
    private val repository: MemberRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(MyPageUiState())
    val uiState = _uiState.asStateFlow()
    private var uid: String? = null
    private var profileJob: Job? = null
    private var postsJob: Job? = null
    private var actionJob: Job? = null

    // 회원이 변경되거나 로그아웃하면 기존 사용자 데이터/리스너를 즉시 제거.
    fun bindUser(userId: String?) {
        if (uid == userId) return
        stopJobs()
        uid = userId
        _uiState.value = MyPageUiState()
        if (userId != null) startObservers(userId)
    }

    fun retry() {
        val userId = uid ?: return
        if (_uiState.value.isSaving) return
        stopJobs()
        _uiState.value = MyPageUiState()
        startObservers(userId)
    }

    private fun startObservers(userId: String) {
        profileJob = viewModelScope.launch {
            try {
                repository.observeProfile(userId).collect { profile ->
                    if (uid == userId) _uiState.value = _uiState.value.copy(profile = profile, profileError = null)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (uid == userId) _uiState.value = _uiState.value.copy(profileError = e.message ?: "회원 정보를 불러오지 못했습니다.")
            }
        }
        postsJob = viewModelScope.launch {
            try {
                repository.observeMyPosts(userId).collect { posts ->
                    if (uid == userId) _uiState.value = _uiState.value.copy(posts = posts, postsError = null)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (uid == userId) _uiState.value = _uiState.value.copy(postsError = e.message ?: "등록 게시물을 불러오지 못했습니다.")
            }
        }
    }

    fun saveProfile(nickname: String, profileImageUrl: String, onSaved: () -> Unit) {
        runAction(onSaved) { userId -> repository.updateProfile(userId, nickname, profileImageUrl) }
    }

    fun setNotifications(enabled: Boolean) {
        runAction({}) { userId -> repository.updateNotifications(userId, enabled) }
    }

    fun clearActionError() {
        _uiState.value = _uiState.value.copy(actionError = null)
    }

    private fun runAction(onSaved: () -> Unit, action: suspend (String) -> Unit) {
        val userId = uid ?: return
        if (_uiState.value.isSaving) return
        _uiState.value = _uiState.value.copy(isSaving = true, actionError = null)
        actionJob = viewModelScope.launch {
            try {
                action(userId)
                if (uid == userId) onSaved()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (uid == userId) _uiState.value = _uiState.value.copy(actionError = e.message ?: "저장에 실패했습니다.")
            } finally {
                if (uid == userId) _uiState.value = _uiState.value.copy(isSaving = false)
            }
        }
    }

    private fun stopJobs() {
        profileJob?.cancel()
        postsJob?.cancel()
        actionJob?.cancel()
    }
}
