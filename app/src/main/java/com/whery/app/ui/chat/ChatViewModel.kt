package com.whery.app.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.whery.app.data.model.ChatMessage
import com.whery.app.data.repository.WheryRepository
import com.whery.app.data.repository.FirebaseWheryRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ChatViewModel(
    private val repository: WheryRepository
) : ViewModel() {

    // 실시간 채팅방 목록
    val rooms = repository.rooms

    // 현재 채팅방의 메시지 목록
    private val _messages =
        MutableStateFlow<List<ChatMessage>>(emptyList())

    val messages = _messages.asStateFlow()

    // 로딩 상태
    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    // 메시지 전송 상태
    private val _isSending = MutableStateFlow(false)
    val isSending = _isSending.asStateFlow()

    // 오류 메시지
    private val _errorMessage =
        MutableStateFlow<String?>(null)

    val errorMessage = _errorMessage.asStateFlow()

    // 현재 로그인한 사용자의 UID
    val currentUserId: String
        get() = FirebaseAuth.getInstance()
            .currentUser?.uid ?: ""

    // 메시지 실시간 조회 작업
    private var messageJob: Job? = null

    // 현재 입장한 채팅방
    private var currentRoomId: String? = null

    init {
        (repository as? FirebaseWheryRepository)?.startChatObservation()
    }

    override fun onCleared() {
        messageJob?.cancel()
        (repository as? FirebaseWheryRepository)?.stopChatObservation()
        super.onCleared()
    }

    // 게시물에서 채팅방 생성 및 입장
    fun openChatForPost(
        postId: String,
        onSuccess: (String) -> Unit
    ) {
        if (_isLoading.value) return

        viewModelScope.launch {

            _isLoading.value = true
            _errorMessage.value = null

            try {
                val roomId =
                    repository.openChatForPost(postId)

                onSuccess(roomId)

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                android.util.Log.e("WheryChat", "채팅방 생성에 실패했습니다.", e)
                _errorMessage.value =
                    e.message ?: "채팅방 생성에 실패했습니다."

            } finally {
                _isLoading.value = false
            }
        }
    }

    // 채팅방 메시지 실시간 조회
    fun loadMessages(roomId: String) {

        messageJob?.cancel()

        currentRoomId = roomId
        _messages.value = emptyList()
        _errorMessage.value = null

        messageJob = viewModelScope.launch {

            _isLoading.value = true

            try {
                repository.observeMessages(roomId)
                    .collect { messageList ->

                        _messages.value = messageList
                        _isLoading.value = false

                        // 채팅방에 있는 동안 읽음 처리
                        try {
                            repository.markRoomAsRead(roomId)

                        } catch (e: CancellationException) {
                            throw e

                        } catch (e: Exception) {
                            android.util.Log.e("WheryChat", "읽음 처리에 실패했습니다.", e)
                            _errorMessage.value =
                                e.message ?: "읽음 처리에 실패했습니다."
                        }
                    }

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                android.util.Log.e("WheryChat", "메시지 조회에 실패했습니다.", e)
                _errorMessage.value =
                    e.message ?: "메시지 조회에 실패했습니다."

            } finally {
                _isLoading.value = false
            }
        }
    }

    // 텍스트 메시지 전송
    fun sendMessage(
        roomId: String,
        text: String,
        onSuccess: () -> Unit = {}
    ) {

        if (text.isBlank() || _isSending.value) return

        viewModelScope.launch {

            _isSending.value = true
            _errorMessage.value = null

            try {
                repository.sendTextMessage(
                    roomId = roomId,
                    text = text.trim()
                )

                onSuccess()

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                android.util.Log.e("WheryChat", "메시지 전송에 실패했습니다.", e)
                _errorMessage.value =
                    e.message ?: "메시지 전송에 실패했습니다."

            } finally {
                _isSending.value = false
            }
        }
    }

    // 채팅방 화면을 벗어날 때 실시간 조회 종료
    fun stopObservingMessages(roomId: String) {

        if (currentRoomId != roomId) return

        messageJob?.cancel()
        messageJob = null

        currentRoomId = null
        _messages.value = emptyList()
        _isLoading.value = false
    }

    // 오류 메시지 초기화
    fun clearError() {
        _errorMessage.value = null
    }
}
