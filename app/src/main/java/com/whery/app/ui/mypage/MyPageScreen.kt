
package com.whery.app.ui.mypage

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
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
    val darkColor = Color(0xFF252A35)
    val blueColor = Color(0xFF6688BE)

    var notificationEnabled by rememberSaveable {
        mutableStateOf(true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(22.dp)
    ) {

        // 상단 제목
        Text(
            text = "마이",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = darkColor
        )

        Spacer(modifier = Modifier.height(7.dp))

        Text(
            text = "내 활동과 계정 정보를 확인하세요.",
            fontSize = 13.sp,
            color = Color(0xFF9299A5)
        )

        Spacer(modifier = Modifier.height(26.dp))

        // 프로필 영역
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Color(0xFFF5F8FD),
                    RoundedCornerShape(20.dp)
                )
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(60.dp)
                    .background(
                        Color(0xFFE1EBFA),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Person,
                    contentDescription = null,
                    tint = blueColor,
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column {

                Text(
                    text = "김하늘",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = darkColor
                )

                Spacer(modifier = Modifier.height(7.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = blueColor,
                        modifier = Modifier.size(15.dp)
                    )

                    Spacer(modifier = Modifier.width(5.dp))

                    Text(
                        text = "재학생 인증 완료",
                        fontSize = 12.sp,
                        color = blueColor
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // 나의 활동
        Text(
            text = "나의 활동",
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = darkColor
        )

        Spacer(modifier = Modifier.height(15.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // 분실물 등록 건수
            Column(
                modifier = Modifier
                    .weight(1f)
                    .background(
                        Color(0xFFEDF3FD),
                        RoundedCornerShape(17.dp)
                    )
                    .padding(18.dp)
            ) {
                Text(
                    "분실했어요",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF7288AC)
                )

                Spacer(modifier = Modifier.height(13.dp))

                Text(
                    "2건",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = darkColor
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    "내가 등록한 분실물",
                    fontSize = 10.sp,
                    color = Color(0xFF929BAD)
                )
            }

            // 습득물 등록 건수
            Column(
                modifier = Modifier
                    .weight(1f)
                    .background(
                        Color(0xFFEDF7F2),
                        RoundedCornerShape(17.dp)
                    )
                    .padding(18.dp)
            ) {
                Text(
                    "주웠어요",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF729B88)
                )

                Spacer(modifier = Modifier.height(13.dp))

                Text(
                    "1건",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = darkColor
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    "내가 등록한 습득물",
                    fontSize = 10.sp,
                    color = Color(0xFF91A99D)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 진행 중인 채팅 바로가기
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Color(0xFFF7F8FA),
                    RoundedCornerShape(16.dp)
                )
                .clickable {
                    onChatClick()
                }
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(
                Icons.Default.Chat,
                contentDescription = null,
                tint = Color(0xFF647A9E)
            )

            Spacer(modifier = Modifier.width(14.dp))

            Text(
                text = "진행 중인 채팅",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = darkColor,
                modifier = Modifier.weight(1f)
            )

            Text(
                text = "4개",
                fontSize = 13.sp,
                color = blueColor
            )

            Spacer(modifier = Modifier.width(7.dp))

            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = Color(0xFFB0B7C1)
            )
        }

        Spacer(modifier = Modifier.height(34.dp))

        // 설정
        Text(
            text = "설정",
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = darkColor
        )

        Spacer(modifier = Modifier.height(14.dp))

        HorizontalDivider(
            color = Color(0xFFF0F2F5)
        )

        // 알림 설정
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 17.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(
                Icons.Default.Notifications,
                contentDescription = null,
                tint = Color(0xFF747E8F)
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "알림 설정",
                    fontSize = 14.sp,
                    color = darkColor
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "채팅 및 분실물 알림",
                    fontSize = 11.sp,
                    color = Color(0xFF9BA2AE)
                )
            }

            Switch(
                checked = notificationEnabled,
                onCheckedChange = {
                    notificationEnabled = it
                },
                colors = SwitchDefaults.colors(
                    checkedTrackColor = blueColor
                )
            )
        }

        HorizontalDivider(
            color = Color(0xFFF0F2F5)
        )

        // 재학생 인증 상태
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 19.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(
                Icons.Default.CheckCircle,
                contentDescription = null,
                tint = Color(0xFF747E8F)
            )

            Spacer(modifier = Modifier.width(14.dp))

            Text(
                text = "재학생 인증",
                fontSize = 14.sp,
                color = darkColor,
                modifier = Modifier.weight(1f)
            )

            Text(
                text = "인증 완료",
                fontSize = 12.sp,
                color = blueColor
            )
        }

        HorizontalDivider(
            color = Color(0xFFF0F2F5)
        )

        Spacer(modifier = Modifier.height(34.dp))

        // 하단 앱 정보
        Text(
            text = "어디갔지",
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFFADB5C1)
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "잃어버린 물건을 더 쉽게 찾는 방법",
            fontSize = 11.sp,
            color = Color(0xFFB1B7C1)
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}
