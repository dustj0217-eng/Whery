package com.whery.app.ui.login

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.whery.app.data.repository.MemberRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

// FEATURE_AUTH [CHANGED]: Firebase 인증만 성공한 상태와 회원 정보 준비 완료를 구분.
data class LoginUiState(
    val isLoggedIn: Boolean = false,
    val isLoading: Boolean = false,
    val isAuthChecking: Boolean = true,
    val errorMessage: String? = null,
    val userId: String? = null
)

class LoginViewModel(
    private val repository: MemberRepository // FEATURE_AUTH: 채팅과 분리된 회원 전용 Repository
) : ViewModel() {
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState = _uiState.asStateFlow()
    private val profileRetry = MutableStateFlow(0)

    init {
        // FEATURE_AUTH: 신규 로그인, 앱 재실행, 계정 변경 시 모두 회원 문서 확인.
        viewModelScope.launch {
            repository.observeUserId().combine(profileRetry) { uid, _ -> uid }
                .collectLatest { uid ->
                    if (uid == null) {
                        _uiState.value = _uiState.value.copy(
                            userId = null, isLoggedIn = false, isAuthChecking = false
                        )
                        return@collectLatest
                    }
                    _uiState.value = _uiState.value.copy(
                        userId = uid, isLoggedIn = false, isAuthChecking = true, errorMessage = null
                    )
                    try {
                        repository.ensureProfile(uid)
                        if (repository.currentUserId == uid) {
                            _uiState.value = _uiState.value.copy(isLoggedIn = true, isAuthChecking = false)
                        }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        if (repository.currentUserId == uid) {
                            Log.e("WheryAuth", "Firestore profile preparation failed: ${e.javaClass.simpleName}")
                            // FEATURE_AUTH: Firestore 오류라고 Firebase 인증까지 강제 로그아웃하지 않음.
                            _uiState.value = _uiState.value.copy(
                                isLoggedIn = false, isAuthChecking = false,
                                errorMessage = "회원 정보 준비 실패: ${e.message ?: "다시 시도해 주세요."}"
                            )
                        }
                    }
                }
        }
    }

    fun signInWithGoogle(idToken: String) {
        if (_uiState.value.isLoading || _uiState.value.isAuthChecking) return
        _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
        viewModelScope.launch {
            try {
                // FEATURE_AUTH: 인증까지만 요청하고, 회원 문서 준비는 위 UID 관찰 흐름에서 처리.
                repository.signInWithGoogle(idToken)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                setError(e.message ?: "로그인에 실패했습니다.")
            } finally {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    // FEATURE_AUTH [NEW]: 인증된 계정의 Firestore 문서 생성/조회만 재시도.
    fun retryProfile() {
        if (repository.currentUserId == null || _uiState.value.isAuthChecking || _uiState.value.isLoading) return
        _uiState.value = _uiState.value.copy(isAuthChecking = true, errorMessage = null)
        profileRetry.value += 1
    }

    fun signOut() {
        repository.signOut()
        _uiState.value = LoginUiState(isAuthChecking = false)
    }

    fun setError(message: String) {
        _uiState.value = _uiState.value.copy(errorMessage = message)
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}
