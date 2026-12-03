package com.whery.app.ui.login

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.whery.app.R
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import androidx.compose.ui.res.stringResource

@Composable
fun LoginScreen(
    loginViewModel: LoginViewModel,
    onLoginSuccess: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val webClientId = stringResource(R.string.default_web_client_id)

    val state by loginViewModel.uiState.collectAsState()

    var isSelectingAccount by remember {
        mutableStateOf(false)
    }

    val credentialManager = remember(context) {
        CredentialManager.create(context)
    }

    val blue = Color(0xFF4567DF)

    // 로그인 성공 시 화면 이동
    LaunchedEffect(state.isLoggedIn) {
        if (state.isLoggedIn) {
            onLoginSuccess()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) {
                Text("뒤로")
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = "어디갔지?",
            fontSize = 36.sp,
            fontWeight = FontWeight.Bold,
            color = blue
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "잃어버린 소중한 물건,\n함께 찾아요!",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "로그인하고 분실물 등록과 채팅 등\n다양한 기능을 이용해 보세요.",
            color = Color.Gray,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(48.dp))

        // Google 로그인 버튼
        OutlinedButton(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(12.dp),
            enabled = !state.isLoading &&
                    !state.isAuthChecking &&
                    !isSelectingAccount,

            onClick = {
                isSelectingAccount = true
                loginViewModel.clearError()

                scope.launch {
                    try {

                        // Google 로그인 옵션
                        val googleOption =
                            GetSignInWithGoogleOption.Builder(
                                webClientId
                            ).build()

                        // 계정 선택 요청
                        val request =
                            GetCredentialRequest.Builder()
                                .addCredentialOption(googleOption)
                                .build()

                        // Google 계정 선택 창 실행
                        val result =
                            credentialManager.getCredential(
                                context = context,
                                request = request
                            )

                        val credential = result.credential

                        // Google ID 토큰 추출
                        if (
                            credential is CustomCredential &&
                            credential.type ==
                            GoogleIdTokenCredential
                                .TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                        ) {
                            val googleCredential =
                                GoogleIdTokenCredential.createFrom(
                                    credential.data
                                )

                            // ViewModel에 로그인 요청
                            loginViewModel.signInWithGoogle(
                                googleCredential.idToken
                            )

                        } else {
                            loginViewModel.setError(
                                "지원하지 않는 인증 방식입니다."
                            )
                        }

                    } catch (e: GetCredentialCancellationException) {
                        // 사용자가 계정 선택을 취소한 경우

                    } catch (e: CancellationException) {
                        throw e

                    } catch (e: Exception) {
                        loginViewModel.setError(
                            e.message ?: "Google 로그인에 실패했습니다."
                        )

                    } finally {
                        isSelectingAccount = false
                    }
                }
            }
        ) {
            if (state.isLoading || isSelectingAccount) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = "Google 계정으로 계속하기",
                    color = Color.DarkGray,
                    fontSize = 16.sp
                )
            }
        }

        // 로그인 오류 메시지
        state.errorMessage?.let { message ->
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = message,
                color = MaterialTheme.colorScheme.error,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        TextButton(
            onClick = onBack
        ) {
            Text(
                text = "로그인 없이 둘러보기",
                color = Color.Gray
            )
        }

        Spacer(modifier = Modifier.weight(1f))
    }
}