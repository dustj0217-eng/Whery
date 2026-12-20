package com.whery.app.ui.verification

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun VerificationScreen(
    onBack: () -> Unit,
    verificationViewModel: VerificationViewModel =
        viewModel()
) {

    val vm = verificationViewModel
    val blue = Color(0xFF3974D9)

    LaunchedEffect(vm.isVerified) {
        if (vm.isVerified) {
            onBack()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {

        TextButton(onClick = onBack) {
            Text("← 돌아가기", color = blue)
        }

        Spacer(Modifier.height(20.dp))

        Text(
            text = "재학생 인증",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(12.dp))

        Text(
            text = "숙명여자대학교 학교 이메일을 인증해 주세요.",
            fontSize = 14.sp,
            color = Color.Gray
        )

        Spacer(Modifier.height(32.dp))

        OutlinedTextField(
            value = vm.email,
            onValueChange = vm::updateEmail,
            label = { Text("학교 이메일") },
            placeholder = {
                Text("example@sookmyung.ac.kr")
            },
            singleLine = true,
            enabled = !vm.isLoading,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = vm::sendCode,
            enabled = !vm.isLoading &&
                    vm.email.isNotBlank(),
            colors = ButtonDefaults.buttonColors(
                containerColor = blue
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text(
                if (vm.isCodeSent)
                    "인증번호 재발송"
                else
                    "인증번호 발송"
            )
        }

        if (vm.isCodeSent) {

            Spacer(Modifier.height(24.dp))

            OutlinedTextField(
                value = vm.code,
                onValueChange = vm::updateCode,
                label = { Text("인증번호 6자리") },
                singleLine = true,
                enabled = !vm.isLoading,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "인증번호 유효시간: 발송 후 5분",
                fontSize = 12.sp,
                color = Color.Gray
            )

            Spacer(Modifier.height(12.dp))

            Button(
                onClick = vm::verifyCode,
                enabled = !vm.isLoading &&
                        vm.code.length == 6,
                colors = ButtonDefaults.buttonColors(
                    containerColor = blue
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("인증하기")
            }
        }

        if (vm.isLoading) {
            Spacer(Modifier.height(16.dp))
            CircularProgressIndicator(color = blue)
        }

        if (vm.message.isNotBlank()) {
            Spacer(Modifier.height(16.dp))

            Text(
                text = vm.message,
                fontSize = 13.sp
            )
        }
    }
}