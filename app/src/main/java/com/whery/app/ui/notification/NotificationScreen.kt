package com.whery.app.ui.notification

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.whery.app.ui.components.WheryEmpty
import com.whery.app.ui.theme.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class Notice(val id: String, val title: String, val message: String,
    val roomId: String, val isRead: Boolean, val createdAt: Long)

@Composable
fun NotificationScreen(userId: String, onBack: () -> Unit, onChatClick: (String) -> Unit) {
    val db = remember { FirebaseFirestore.getInstance() }
    val ref = remember(userId) { db.collection("users").document(userId).collection("notifications") }
    val scope = rememberCoroutineScope()
    var notices by remember(userId) { mutableStateOf<List<Notice>>(emptyList()) }
    var loading by remember(userId) { mutableStateOf(true) }
    var error by remember(userId) { mutableStateOf<String?>(null) }
    var retry by remember(userId) { mutableStateOf(0) }
    var saving by remember(userId) { mutableStateOf(false) }
    DisposableEffect(userId, retry) {
        loading = true; error = null
        val listener = ref.orderBy("createdAt", Query.Direction.DESCENDING).addSnapshotListener { snapshot, failure ->
            if (FirebaseAuth.getInstance().currentUser?.uid != userId) return@addSnapshotListener
            loading = false
            if (failure != null) error = "알림을 불러오지 못했어요."
            else {
                error = null
                notices = snapshot?.documents.orEmpty().map { d -> Notice(d.id,
                    d.getString("title").orEmpty(), d.getString("message").orEmpty(),
                    d.getString("roomId").orEmpty(), d.getBoolean("isRead") ?: false,
                    d.getLong("createdAt") ?: 0L) }
            }
        }
        onDispose { listener.remove() }
    }
    fun readNotice(notice: Notice) {
        if (saving) return
        scope.launch {
            saving = true
            try {
                if (FirebaseAuth.getInstance().currentUser?.uid != userId) return@launch
                if (!notice.isRead) ref.document(notice.id).update("isRead", true).await()
                if (notice.roomId.isNotBlank()) onChatClick(notice.roomId)
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { error = "알림을 읽음 처리하지 못했어요." }
            finally { saving = false }
        }
    }
    Column(Modifier.fillMaxSize().background(WheryBackground)) {
        Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "뒤로 가기") }
            Text("알림", Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
            TextButton(enabled = !saving && notices.any { !it.isRead }, onClick = {
                scope.launch {
                    saving = true
                    try {
                        if (FirebaseAuth.getInstance().currentUser?.uid != userId) return@launch
                        notices.filter { !it.isRead }.chunked(400).forEach { chunk ->
                            val batch = db.batch(); chunk.forEach { batch.update(ref.document(it.id), "isRead", true) }; batch.commit().await()
                        }
                    } catch (e: CancellationException) { throw e }
                    catch (e: Exception) { error = "알림을 읽음 처리하지 못했어요." }
                    finally { saving = false }
                }
            }) { Text("모두 읽음") }
        }
        HorizontalDivider(color = WheryLine)
        when {
            loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            error != null -> WheryEmpty("알림을 확인할 수 없어요", error.orEmpty(), action = "다시 시도", onAction = { retry++ })
            notices.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                WheryEmpty("아직 알림이 없어요", "새로운 채팅이 도착하면 여기에 표시돼요.", icon = Icons.Outlined.NotificationsNone)
            }
            else -> LazyColumn {
                items(notices, key = { it.id }) { notice ->
                    Row(Modifier.fillMaxWidth().background(if (notice.isRead) WheryBackground else WheryBlueSoft)
                        .clickable(enabled = !saving) { readNotice(notice) }.padding(horizontal = 20.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(44.dp).background(WherySoft, CircleShape), contentAlignment = Alignment.Center) { Icon(Icons.Outlined.NotificationsNone, null, tint = WheryBlue) }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(notice.title, fontWeight = FontWeight.SemiBold, color = WheryInk)
                            Text(notice.message, style = MaterialTheme.typography.bodyMedium, color = WherySecondary)
                            if (notice.createdAt > 0) Text(SimpleDateFormat("M월 d일 HH:mm", Locale.KOREAN).format(Date(notice.createdAt)), fontSize = 12.sp, color = WheryMuted)
                        }
                    }
                    HorizontalDivider(color = WheryLine)
                }
            }
        }
    }
}
