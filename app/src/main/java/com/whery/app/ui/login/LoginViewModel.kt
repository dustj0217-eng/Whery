package com.whery.app.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.whery.app.data.repository.WheryRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class LoginUiState(
    val isLoggedIn: Boolean = false,
    val isLoading: Boolean = false,
    val isAuthChecking: Boolean = true,
    val errorMessage: String? = null
)

class LoginViewModel(
    private val repository: WheryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState = _uiState.asStateFlow()

    init {
        observeAuthState()
    }

    // 로그인 상태 실시간 확인
    private fun observeAuthState() {
        viewModelScope.launch {
            repository.observeAuthState().collect { isLoggedIn ->
                _uiState.value = _uiState.value.copy(
                    isLoggedIn = isLoggedIn,
                    isAuthChecking = false
                )
            }
        }
    }

    // Google 로그인
    fun signInWithGoogle(idToken: String) {

        if (_uiState.value.isLoading) return

        _uiState.value = _uiState.value.copy(
            isLoading = true,
            errorMessage = null
        )

        viewModelScope.launch {
            try {
                repository.signInWithGoogle(idToken)

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = e.message
                        ?: "로그인에 실패했습니다."
                )

            } finally {
                _uiState.value = _uiState.value.copy(
                    isLoading = false
                )
            }
        }
    }

    // 로그아웃
    fun signOut() {
        repository.signOut()
        clearError()
    }

    // 오류 메시지 설정
    fun setError(message: String) {
        _uiState.value = _uiState.value.copy(
            errorMessage = message
        )
    }

    // 오류 메시지 초기화
    fun clearError() {
        _uiState.value = _uiState.value.copy(
            errorMessage = null
        )
    }
}