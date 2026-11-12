
package com.whery.app.ui.mypage

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MyPageScreen(
    onChatClick: () -> Unit = {}
) {
    val ink = Color(0xFF252932)
    val muted = Color(0xFF9299A4)
    val accent = Color(0xFF477CBD)

    var notificationsEnabled by rememberSaveable {
        mutableStateOf(true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
    ) {

        // 상단 제목
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                "마이",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = ink
            )
        }

        // 프로필
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = 20.dp,
                    end = 20.dp,
                    top = 14.dp,
                    bottom = 24.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(
                        Color(0xFFE7EDF5),
                        RoundedCornerShape(19.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Person,
                    contentDescription = null,
                    modifier = Modifier.size(30.dp),
                    tint = Color(0xFF71849D)
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    "김하늘",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ink
                )

                Spacer(Modifier.height(5.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = accent
                    )

                    Spacer(Modifier.width(5.dp))

                    Text(
                        "재학생 인증 완료",
                        fontSize = 12.sp,
                        color = muted
                    )
                }
            }
        }

        HorizontalDivider(
            color = Color(0xFFF0F1F3),
            thickness = 0.5.dp
        )

        Spacer(Modifier.height(26.dp))

        // 나의 활동
        Text(
            "나의 활동",
            modifier = Modifier.padding(horizontal = 20.dp),
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = ink
        )

        Spacer(Modifier.height(16.dp))

        // 두 개의 요약 수치만 한 영역으로 묶음
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .background(
                    Color(0xFFF5F6F8),
                    RoundedCornerShape(12.dp)
                )
                .padding(vertical = 19.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "2",
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold,
                    color = ink
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    "분실 등록",
                    fontSize = 12.sp,
                    color = muted
                )
            }

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(38.dp)
                    .background(Color(0xFFE0E4E9))
            )

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "1",
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold,
                    color = ink
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    "습득 등록",
                    fontSize = 12.sp,
                    color = muted
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        // 진행 중인 채팅
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onChatClick() }
                .heightIn(min = 56.dp)
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Chat,
                contentDescription = null,
                modifier = Modifier.size(21.dp),
                tint = Color(0xFF77818F)
            )

            Spacer(Modifier.width(14.dp))

            Text(
                "진행 중인 채팅",
                fontSize = 14.sp,
                color = ink,
                modifier = Modifier.weight(1f)
            )

            Text(
                "4개",
                fontSize = 12.sp,
                color = muted
            )

            Spacer(Modifier.width(7.dp))

            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                modifier = Modifier.size(19.dp),
                tint = Color(0xFFAEB5BE)
            )
        }

        Spacer(Modifier.height(16.dp))

        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 20.dp),
            color = Color(0xFFEDEFF2)
        )

        Spacer(Modifier.height(26.dp))

        // 설정
        Text(
            "설정",
            modifier = Modifier.padding(horizontal = 20.dp),
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = ink
        )

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Notifications,
                contentDescription = null,
                modifier = Modifier.size(21.dp),
                tint = Color(0xFF77818F)
            )

            Spacer(Modifier.width(14.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    "알림 설정",
                    fontSize = 14.sp,
                    color = ink
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    "채팅 및 분실물 알림",
                    fontSize = 11.sp,
                    color = muted
                )
            }

            Switch(
                checked = notificationsEnabled,
                onCheckedChange = {
                    notificationsEnabled = it
                },
                modifier = Modifier.height(32.dp),
                colors = SwitchDefaults.colors(
                    checkedTrackColor = accent
                )
            )
        }

        HorizontalDivider(
            modifier = Modifier.padding(start = 55.dp, end = 20.dp),
            color = Color(0xFFF0F1F3),
            thickness = 0.5.dp
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.CheckCircle,
                contentDescription = null,
                modifier = Modifier.size(21.dp),
                tint = Color(0xFF77818F)
            )

            Spacer(Modifier.width(14.dp))

            Text(
                "재학생 인증",
                modifier = Modifier.weight(1f),
                fontSize = 14.sp,
                color = ink
            )

            Text(
                "인증 완료",
                fontSize = 12.sp,
                color = accent
            )
        }

        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 20.dp),
            color = Color(0xFFF0F1F3),
            thickness = 0.5.dp
        )

        Spacer(Modifier.height(44.dp))

        Text(
            "어디갔지",
            modifier = Modifier.padding(horizontal = 20.dp),
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFFACB3BC)
        )

        Spacer(Modifier.height(6.dp))

        Text(
            "잃어버린 물건을 더 쉽게 찾는 방법",
            modifier = Modifier.padding(horizontal = 20.dp),
            fontSize = 11.sp,
            color = Color(0xFFB0B6BF)
        )

        Spacer(Modifier.height(28.dp))
    }
}
