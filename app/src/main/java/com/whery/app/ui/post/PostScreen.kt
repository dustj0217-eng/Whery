
package com.whery.app.ui.post

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PostScreen(
    type: String,
    onClose: () -> Unit,
    onSubmit: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            if (type == "LOST") "분실물 등록"
            else "습득물 등록",
            style = MaterialTheme.typography.headlineMedium
        )

        Button(onClick = onClose) {
            Text("X 닫기")
        }

        Text("등록 유형: $type")

        Button(onClick = onSubmit) {
            Text("게시글 등록하기 (테스트)")
        }
    }
}
