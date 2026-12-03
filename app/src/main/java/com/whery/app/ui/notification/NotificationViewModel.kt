package com.whery.app.ui.notification

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.whery.app.data.model.WheryNotification
import com.whery.app.data.repository.WheryRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class NotificationViewModel(
    private val repository: WheryRepository
) : ViewModel() {

    // 알림 목록
    private val _notifications =
        MutableStateFlow<List<WheryNotification>>(emptyList())

    val notifications = _notifications.asStateFlow()

    // 읽지 않은 알림 개수
    private val _unreadCount = MutableStateFlow(0)
    val unreadCount = _unreadCount.asStateFlow()

    // 알림 설정 ON/OFF
    private val _notificationsEnabled = MutableStateFlow(true)
    val notificationsEnabled = _notificationsEnabled.asStateFlow()

    // 로딩 상태
    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    // 오류 메시지
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage = _errorMessage.asStateFlow()

    private val auth = FirebaseAuth.getInstance()

    private var notificationJob: Job? = null
    private var preferenceJob: Job? = null

    private var currentUserId: String? = null

    // 로그인 계정 변경 감지
    private val authListener = FirebaseAuth.AuthStateListener {
        val user = it.currentUser

        val userId = user
            ?.takeUnless { account -> account.isAnonymous }
            ?.uid

        if (currentUserId != userId) {
            currentUserId = userId

            notificationJob?.cancel()
            preferenceJob?.cancel()

            _notifications.value = emptyList()
            _unreadCount.value = 0
            _notificationsEnabled.value = true
            _errorMessage.value = null
            _isLoading.value = false

            if (userId != null) {
                loadNotifications()
                loadNotificationPreference()
            }
        }
    }

    init {
        auth.addAuthStateListener(authListener)
    }

    // 알림 목록 실시간 조회
    fun loadNotifications() {
        if (currentUserId == null) return

        notificationJob?.cancel()

        notificationJob = viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                repository.observeNotifications().collect { list ->
                    _notifications.value = list

                    _unreadCount.value = list.count {
                        !it.isRead
                    }

                    _isLoading.value = false
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _errorMessage.value =
                    e.message ?: "알림을 불러오지 못했습니다."

                _isLoading.value = false
            }
        }
    }

    // 개별 알림 읽음 처리
    fun markAsRead(notificationId: String) {
        if (currentUserId == null) return

        viewModelScope.launch {
            try {
                repository.markNotificationAsRead(notificationId)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _errorMessage.value =
                    e.message ?: "읽음 처리에 실패했습니다."
            }
        }
    }

    // 모든 알림 읽음 처리
    fun markAllAsRead() {
        if (currentUserId == null) return

        viewModelScope.launch {
            try {
                repository.markAllNotificationsAsRead()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _errorMessage.value =
                    e.message ?: "전체 읽음 처리에 실패했습니다."
            }
        }
    }

    // 알림 설정 조회
    fun loadNotificationPreference() {
        if (currentUserId == null) return

        preferenceJob?.cancel()

        preferenceJob = viewModelScope.launch {
            try {
                repository.observeNotificationPreference()
                    .collect { enabled ->
                        _notificationsEnabled.value = enabled
                    }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _errorMessage.value =
                    e.message ?: "알림 설정을 불러오지 못했습니다."
            }
        }
    }

    // 알림 설정 변경
    fun updateNotificationPreference(enabled: Boolean) {
        if (currentUserId == null) return

        viewModelScope.launch {
            try {
                repository.updateNotificationPreference(enabled)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _errorMessage.value =
                    e.message ?: "알림 설정 변경에 실패했습니다."
            }
        }
    }

    // 오류 메시지 초기화
    fun clearError() {
        _errorMessage.value = null
    }

    override fun onCleared() {
        auth.removeAuthStateListener(authListener)
        notificationJob?.cancel()
        preferenceJob?.cancel()
        super.onCleared()
    }
}