package com.whery.app.ui.login

import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import com.whery.app.ui.theme.*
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
import androidx.credentials.ClearCredentialStateRequest
import android.util.Log
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    loginViewModel: LoginViewModel,
    onLoginSuccess: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    // FEATURE_AUTH [CHANGED]: 하드코딩 제거. google-services.json이 생성한 Web Client ID 사용.
    // 리소스가 없어도 컴파일은 가능하도록 런타임에 설정 오류를 명시적으로 안내.
    val clientIdRes = remember(context) {
        context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
    }
    val webClientId = if (clientIdRes != 0) context.getString(clientIdRes) else ""

    val state by loginViewModel.uiState.collectAsState()

    var isSelectingAccount by remember {
        mutableStateOf(false)
    }

    val credentialManager = remember(context) {
        CredentialManager.create(context)
    }

    val blue = WheryBlue

    // 로그인 성공 시 화면 이동
    LaunchedEffect(
        state.isLoggedIn,
        state.isLoading,
        state.isAuthChecking, // FEATURE_AUTH: 회원 준비가 완료되어야 이동
        state.errorMessage
    ) {
        if (
            state.isLoggedIn &&
            !state.isLoading &&
            !state.isAuthChecking &&
            state.errorMessage == null
        ) {
            onLoginSuccess()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WheryBackground)
            .verticalScroll(rememberScrollState())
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

        Spacer(modifier = Modifier.height(48.dp))

        Box(Modifier.size(84.dp).background(WheryBlueSoft, CircleShape), contentAlignment = Alignment.Center) {
            Icon(Icons.Outlined.Search, null, tint = WheryBlue, modifier = Modifier.size(38.dp))
        }
        Spacer(Modifier.height(16.dp))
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
            color = WheryMuted,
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
                    !isSelectingAccount && state.userId == null, // FEATURE_AUTH: 회원 정보 실패 시 아래 재시도 사용

            onClick = {
                // FEATURE_AUTH: Firebase 설정이 없으면 계정 선택 전에 원인을 표시.
                if (webClientId.isBlank()) {
                    loginViewModel.setError("default_web_client_id가 없습니다. Firebase Google 로그인 설정 및 google-services.json을 확인해 주세요.")
                    return@OutlinedButton
                }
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
                        // FEATURE_AUTH: Credential Manager 오류와 Firebase 오류를 구분.
                        Log.e("WheryAuth", "Credential Manager failed: ${e.javaClass.simpleName}")
                        loginViewModel.setError(
                            "Google 계정 선택/토큰 처리 실패: ${e.message ?: "다시 시도해 주세요."}"
                        )

                    } finally {
                        isSelectingAccount = false
                    }
                }
            }
        ) {
            if (state.isLoading || state.isAuthChecking || isSelectingAccount) {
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

        // FEATURE_AUTH [NEW]: 인증은 됐으나 Firestore 문서 준비에 실패한 경우.
        if (state.userId != null && !state.isLoggedIn && !state.isAuthChecking && !state.isLoading) {
            TextButton(onClick = loginViewModel::retryProfile) { Text("회원 정보 다시 불러오기") }
            TextButton(onClick = {
                isSelectingAccount = true
                loginViewModel.signOut()
                scope.launch {
                    try {
                        credentialManager.clearCredentialState(ClearCredentialStateRequest())
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        Log.w("WheryAuth", "Credential state clear failed: ${e.javaClass.simpleName}")
                    } finally {
                        isSelectingAccount = false
                    }
                }
            }) { Text("다른 Google 계정으로 로그인") }
        }

        Spacer(modifier = Modifier.height(12.dp))

        TextButton(
            onClick = onBack
        ) {
            Text(
                text = "로그인 없이 둘러보기",
                color = WheryMuted
            )
        }

        Spacer(modifier = Modifier.height(48.dp))
    }
}