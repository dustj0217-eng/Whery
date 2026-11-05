
package com.whery.app.ui.chat

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ChatListScreen(
    onChatClick: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("채팅 목록", style = MaterialTheme.typography.headlineMedium)

        Button(onClick = { onChatClick("test-chat-1") }) {
            Text("테스트 채팅방 입장")
        }
    }
}
