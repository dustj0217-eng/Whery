package com.whery.app.ui.verification

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.whery.app.data.repository.MemberRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class VerificationViewModel : ViewModel() {

    private val repository = MemberRepository()

    var email by mutableStateOf("")
        private set

    var code by mutableStateOf("")
        private set

    var isCodeSent by mutableStateOf(false)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var isVerified by mutableStateOf(false)
        private set

    var message by mutableStateOf("")
        private set

    // 이메일 입력
    fun updateEmail(value: String) {
        email = value
        isCodeSent = false
        code = ""
        message = ""
    }

    // 인증번호 입력
    fun updateCode(value: String) {
        code = value.filter { it in '0'..'9' }.take(6)
    }

    // 학교 이메일 주소 정리
    private fun normalizedEmail(): String {
        return email.trim().lowercase()
            .replace("@sm.ac.kr", "@sookmyung.ac.kr")
    }

    // 인증번호 발송
    fun sendCode() {

        if (isLoading || isVerified) return

        val address = normalizedEmail()

        val pattern = Regex(
            """^[a-z0-9._-]+@sookmyung\.ac\.kr$"""
        )

        if (!pattern.matches(address)) {
            message = "숙명여대 학교 이메일을 입력해 주세요."
            return
        }

        isLoading = true

        viewModelScope.launch {
            try {
                repository.sendCode(address)

                isCodeSent = true
                code = ""
                message = "인증번호를 발송했습니다."

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                message = e.message ?: "인증번호 발송 실패"
            } finally {
                isLoading = false
            }
        }
    }

    // 인증번호 검증
    fun verifyCode() {

        if (isLoading || !isCodeSent || isVerified) return

        if (code.length != 6) {
            message = "인증번호 6자리를 입력해 주세요."
            return
        }

        isLoading = true

        viewModelScope.launch {
            try {
                repository.verifyCode(
                    normalizedEmail(),
                    code
                )

                isVerified = true
                message = "인증이 완료되었습니다."

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                message = e.message ?: "인증에 실패했습니다."
            } finally {
                isLoading = false
            }
        }
    }
}