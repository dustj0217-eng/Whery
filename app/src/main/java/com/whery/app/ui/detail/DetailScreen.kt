
package com.whery.app.ui.detail

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun DetailScreen(
    postId: String,
    onBack: () -> Unit,
    onChatClick: () -> Unit
) {
    var showShare by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Button(onClick = onBack) {
            Text("← 뒤로 가기")
        }

        Text("게시글 상세", style = MaterialTheme.typography.headlineMedium)
        Text("게시글 ID: $postId")

        Button(onClick = onChatClick) {
            Text("작성자와 채팅하기")
        }

        Button(onClick = { showShare = true }) {
            Text("게시글 공유")
        }
    }
}
