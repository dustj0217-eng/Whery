package com.whery.app.ui.mypage

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val MyInk = Color(0xFF17191D)
private val MySecondary = Color(0xFF505660)
private val MyGray = Color(0xFF707680)
private val MyBlue = Color(0xFF3865FF)
private val MyLine = Color(0xFFECEEF1)
private val MySurface = Color(0xFFF1F2F4)
private val MyPadding = 20.dp

@Composable
fun MyPageScreen(
    onChatClick: () -> Unit = {}
) {
    var notificationsEnabled by rememberSaveable { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
    ) {
        Box(
            modifier = Modifier.fillMaxWidth()
                .heightIn(min = 56.dp)
                .padding(horizontal = MyPadding, vertical = 12.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text("마이", fontSize = 24.sp, lineHeight = 32.sp,
                fontWeight = FontWeight.SemiBold, color = MyInk)
        }

        MyProfile()
        MyDivider()
        Spacer(Modifier.height(22.dp))
        MySectionTitle("나의 활동")
        Spacer(Modifier.height(16.dp))

        // 기존 등록 건수 유지. 별도 카드 없이 한 영역으로 배치.
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = MyPadding, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MyActivityCount("2", "분실 등록", Modifier.weight(1f))
            Box(Modifier.width(1.dp).height(40.dp).background(MyLine))
            MyActivityCount("1", "습득 등록", Modifier.weight(1f).padding(start = 20.dp))
        }
        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth()
                .clickable(onClick = onChatClick)
                .heightIn(min = 52.dp)
                .padding(horizontal = MyPadding, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MyMenuIcon(Icons.Outlined.ChatBubbleOutline)
            Spacer(Modifier.width(12.dp))
            Text("진행 중인 채팅", Modifier.weight(1f), color = MyInk,
                fontSize = 14.sp, lineHeight = 20.sp)
            Text("4개", color = MyGray, fontSize = 13.sp)
            Spacer(Modifier.width(8.dp))
            Icon(Icons.Outlined.ChevronRight, contentDescription = null,
                tint = MyGray, modifier = Modifier.size(18.dp))
        }

        Spacer(Modifier.height(12.dp))
        MyDivider()
        Spacer(Modifier.height(22.dp))
        MySectionTitle("설정")
        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth()
                .heightIn(min = 64.dp)
                .padding(horizontal = MyPadding, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MyMenuIcon(Icons.Outlined.Notifications)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("알림 설정", color = MyInk, fontSize = 14.sp, lineHeight = 20.sp)
                Text("채팅 및 분실물 알림", color = MyGray, fontSize = 12.sp, lineHeight = 18.sp)
            }
            Spacer(Modifier.width(8.dp))
            Switch(
                checked = notificationsEnabled,
                onCheckedChange = { notificationsEnabled = it },
                colors = SwitchDefaults.colors(
                    checkedTrackColor = MyInk,
                    checkedThumbColor = Color.White,
                    uncheckedTrackColor = MySurface,
                    uncheckedBorderColor = Color(0xFFD5D8DE),
                    uncheckedThumbColor = MyGray
                )
            )
        }
        HorizontalDivider(Modifier.padding(start = 52.dp, end = MyPadding), color = MyLine)

        Row(
            modifier = Modifier.fillMaxWidth()
                .heightIn(min = 52.dp)
                .padding(horizontal = MyPadding, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MyMenuIcon(Icons.Outlined.CheckCircle)
            Spacer(Modifier.width(12.dp))
            Text("재학생 인증", Modifier.weight(1f), color = MyInk,
                fontSize = 14.sp, lineHeight = 20.sp)
            Text("인증 완료", color = MyBlue, fontSize = 12.sp,
                fontWeight = FontWeight.Medium)
        }
        MyDivider()
        Spacer(Modifier.height(32.dp))

        Column(
            modifier = Modifier.padding(horizontal = MyPadding),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text("어디갔지", color = MySecondary, fontSize = 12.sp,
                fontWeight = FontWeight.Medium)
            Text("잃어버린 물건을 더 쉽게 찾는 방법", color = MyGray,
                fontSize = 12.sp, lineHeight = 18.sp)
        }
        Spacer(Modifier.height(28.dp))
    }
}

@Composable
private fun MyProfile() {
    Row(
        modifier = Modifier.fillMaxWidth()
            .padding(start = MyPadding, end = MyPadding, top = 12.dp, bottom = 24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(48.dp).background(MySurface, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Outlined.Person, contentDescription = null,
                modifier = Modifier.size(24.dp), tint = MySecondary)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text("김하늘", fontSize = 18.sp, lineHeight = 24.sp,
                fontWeight = FontWeight.SemiBold, color = MyInk)
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(Icons.Outlined.CheckCircle, contentDescription = null,
                    modifier = Modifier.size(14.dp), tint = MyBlue)
                Text("재학생 인증 완료", fontSize = 12.sp, lineHeight = 18.sp, color = MyGray)
            }
        }
    }
}

@Composable
private fun MyActivityCount(count: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(label, color = MyGray, fontSize = 13.sp, lineHeight = 18.sp)
        Text(count, color = MyInk, fontSize = 24.sp, lineHeight = 30.sp,
            fontWeight = FontWeight.SemiBold, letterSpacing = (-0.5).sp)
    }
}

@Composable
private fun MySectionTitle(title: String) {
    Text(title, modifier = Modifier.padding(horizontal = MyPadding),
        color = MyInk, fontSize = 16.sp, lineHeight = 22.sp,
        fontWeight = FontWeight.SemiBold)
}

@Composable
private fun MyMenuIcon(icon: ImageVector) {
    Icon(icon, contentDescription = null, tint = MyGray, modifier = Modifier.size(20.dp))
}

@Composable
private fun MyDivider() {
    HorizontalDivider(Modifier.padding(horizontal = MyPadding), color = MyLine)
}
