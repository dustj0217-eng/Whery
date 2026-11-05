
package com.whery.app.ui.search

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SearchScreen(
    onPostClick: (String) -> Unit
) {
    var keyword by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("게시글 검색", style = MaterialTheme.typography.headlineMedium)

        OutlinedTextField(
            value = keyword,
            onValueChange = { keyword = it },
            label = { Text("검색어 입력") }
        )

        Button(onClick = { keyword = "" }) {
            Text("검색어 지우기")
        }

        Text("게시글 목록")

        Button(onClick = { onPostClick("test-post-1") }) {
            Text("테스트 게시글 1 → 상세 보기")
        }
    }
}
