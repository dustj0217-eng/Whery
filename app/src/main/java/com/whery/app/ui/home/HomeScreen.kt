package com.whery.app.ui.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen(
    onLostClick: () -> Unit,
    onFoundClick: () -> Unit,
    onSearchClick: () -> Unit,
    onChatClick: () -> Unit,
    onPostClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("어디갔지", style = MaterialTheme.typography.headlineLarge)

        Button(onClick = onSearchClick) {
            Text("분실물 검색")
        }

        Button(onClick = onLostClick) {
            Text("분실했어요")
        }

        Button(onClick = onFoundClick) {
            Text("주웠어요")
        }

        Button(onClick = onPostClick) {
            Text("+ 글 등록")
        }

        Button(onClick = onChatClick) {
            Text("채팅 목록")
        }

        Text("최근 등록된 게시글")
    }
}
