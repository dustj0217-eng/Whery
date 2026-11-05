
package com.whery.app.ui.chat

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ChatRoomScreen(
    chatId: String,
    onBack: () -> Unit
) {
    var message by remember { mutableStateOf("") }
    var lastMessage by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Button(onClick = onBack) {
            Text("← 뒤로 가기")
        }

        Text("채팅방: $chatId")

        Text("마지막 테스트 메시지: $lastMessage")

        OutlinedTextField(
            value = message,
            onValueChange = { message = it },
            label = { Text("메시지 입력") }
        )

        Button(
            onClick = {
                lastMessage = message
                message = ""
            },
            enabled = message.isNotBlank()
        ) {
            Text("전송 (테스트)")
        }
    }
}
