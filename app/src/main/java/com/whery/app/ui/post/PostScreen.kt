package com.whery.app.ui.post

import com.whery.app.ui.theme.*
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.net.Uri
import android.widget.ImageView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.whery.app.data.model.Post
import com.whery.app.data.model.PostType
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PostScreen(
    type: String,
    postViewModel: PostViewModel,
    onClose: () -> Unit,
    onSubmit: (String) -> Unit
) {
    val context = LocalContext.current
    val ink = WheryInk
    val muted = WheryMuted
    val blue = WheryBlue
    val green = WheryGreen

    val uiState by postViewModel.uiState.collectAsState()
    var submitAttempted by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            uiState.postId?.let { postId ->
                postViewModel.resetPostState()
                onSubmit(postId)
            }
        }
    }

    var selectedType by rememberSaveable(type) {
        mutableStateOf(if (type == "FOUND") "FOUND" else "LOST")
    }
    val isFound = selectedType == "FOUND"

    var category by rememberSaveable { mutableStateOf("") }
    var customCategory by rememberSaveable { mutableStateOf("") }
    var title by rememberSaveable { mutableStateOf("") }
    var date by rememberSaveable { mutableStateOf("") }
    var time by rememberSaveable { mutableStateOf("") }

    var locationType by rememberSaveable { mutableStateOf("SCHOOL") }
    var building by rememberSaveable { mutableStateOf("") }
    var customBuilding by rememberSaveable { mutableStateOf("") }
    var outsideLocation by rememberSaveable { mutableStateOf("") }
    var detailLocation by rememberSaveable { mutableStateOf("") }

    var description by rememberSaveable { mutableStateOf("") }
    var tagInput by rememberSaveable { mutableStateOf("") }
    val tags = remember { mutableStateListOf<String>() }

    var storageType by rememberSaveable { mutableStateOf("") }
    var storageLocation by rememberSaveable { mutableStateOf("") }

    val photos = remember { mutableStateListOf<Uri>() }

    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        val newPhotos = uris.filterNot { it in photos }
        photos.addAll(newPhotos.take(3 - photos.size))
    }

    val categories = listOf(
        "이어폰", "카드", "학생증", "지갑",
        "우산", "열쇠", "전자기기", "가방", "기타"
    )

    val buildings = listOf(
        "명신관", "순헌관", "학생회관",
        "도서관", "프라임관", "기타"
    )

    val actualCategory = if (category == "기타") {
        customCategory.trim()
    } else {
        category
    }

    val locationValid = if (locationType == "SCHOOL") {
        building.isNotBlank() &&
                (building != "기타" || customBuilding.isNotBlank())
    } else {
        outsideLocation.isNotBlank()
    }

    val storageValid = !isFound || (
            storageType.isNotBlank() &&
                    (storageType == "KEEP" || storageLocation.isNotBlank())
            )

    val canSubmit = actualCategory.isNotBlank() &&
            title.isNotBlank() &&
            date.isNotBlank() &&
            time.isNotBlank() &&
            locationValid &&
            description.isNotBlank() &&
            storageValid

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .imePadding()
    ) {

        // 상단
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(start = 8.dp, end = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onClose, enabled = !uiState.isLoading) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = "닫기",
                    tint = ink
                )
            }

            Spacer(Modifier.width(6.dp))

            Text(
                if (isFound) "습득물 등록" else "분실물 등록",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = ink
            )
        }

        HorizontalDivider(
            color = WheryLine,
            thickness = 0.5.dp
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {

            Spacer(Modifier.height(18.dp))

            Text("* 필수 입력 · 사진과 태그는 선택이에요.", color = WheryMuted, fontSize = 13.sp)
            Spacer(Modifier.height(16.dp))
            // 등록 유형
            Text(
                "등록 유형",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = ink
            )

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectableGroup()
                    .border(1.dp, WheryBorder, RoundedCornerShape(12.dp))
                    .padding(3.dp)
            ) {
                listOf(
                    "LOST" to "분실했어요",
                    "FOUND" to "주웠어요"
                ).forEach { option ->
                    val selected = selectedType == option.first

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) (if (option.first == "FOUND") green else blue) else Color.Transparent)
                            .selectable(
                                selected = selected,
                                role = Role.Tab,
                                onClick = { selectedType = option.first }
                            )
                            .heightIn(min = 48.dp)
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            option.second,
                            fontSize = 13.sp,
                            fontWeight = if (selected) {
                                FontWeight.SemiBold
                            } else {
                                FontWeight.Normal
                            },
                            color = if (selected) Color.White else muted
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // 물품 정보
            Text(
                "물품 정보",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = ink
            )

            Spacer(Modifier.height(12.dp))

            Text(
                "물품 종류 *",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = ink
            )

            Spacer(Modifier.height(10.dp))

            // 화면 너비에 맞춰 모든 선택지를 표시
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                categories.forEach { item ->
                    PostChoice(
                        text = item,
                        selected = category == item,
                        onClick = { category = item }
                    )
                }
            }

            if (category == "기타") {
                Spacer(Modifier.height(4.dp))
                PostInput(
                    value = customCategory,
                    onValueChange = { customCategory = it },
                    placeholder = "물품 종류를 입력해 주세요"
                )
            }

            if (submitAttempted && actualCategory.isBlank()) {
                PostError("물품 종류를 선택하거나 입력해 주세요.")
            }

            Spacer(Modifier.height(18.dp))

            Text(
                "물건 이름 *",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = ink
            )

            Spacer(Modifier.height(9.dp))

            PostInput(
                value = title,
                onValueChange = { title = it.take(100) },
                placeholder = if (isFound) {
                    "예: 에어팟을 주웠어요"
                } else {
                    "예: 에어팟 프로를 찾습니다"
                }
            )

            if (submitAttempted && title.isBlank()) {
                PostError("제목을 입력해 주세요.")
            }

            Spacer(Modifier.height(20.dp))

            HorizontalDivider(color = WheryLine)

            Spacer(Modifier.height(20.dp))

            // 날짜 및 시간
            Text(
                if (isFound) "습득 날짜와 시간 *" else "분실 날짜와 시간 *",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = ink
            )

            Spacer(Modifier.height(14.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, WheryBorder, RoundedCornerShape(12.dp))
                        .clickable {
                            val calendar = Calendar.getInstance()

                            DatePickerDialog(
                                context,
                                { _, year, month, day ->
                                    date = String.format(
                                        Locale.KOREA,
                                        "%04d-%02d-%02d",
                                        year, month + 1, day
                                    )
                                },
                                calendar.get(Calendar.YEAR),
                                calendar.get(Calendar.MONTH),
                                calendar.get(Calendar.DAY_OF_MONTH)
                            ).apply {
                                datePicker.maxDate = System.currentTimeMillis()
                            }.show()
                        }
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(date.ifEmpty { "날짜 선택" }, Modifier.weight(1f),
                            fontSize = 14.sp, color = if (date.isEmpty()) muted else ink)
                        Icon(Icons.Default.DateRange, null, tint = muted, modifier = Modifier.size(18.dp))
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, WheryBorder, RoundedCornerShape(12.dp))
                        .clickable {
                            val calendar = Calendar.getInstance()

                            TimePickerDialog(
                                context,
                                { _, hour, minute ->
                                    time = String.format(
                                        Locale.KOREA,
                                        "%02d:%02d",
                                        hour, minute
                                    )
                                },
                                calendar.get(Calendar.HOUR_OF_DAY),
                                calendar.get(Calendar.MINUTE),
                                true
                            ).show()
                        }
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(time.ifEmpty { "시간 선택" }, Modifier.weight(1f),
                            fontSize = 14.sp, color = if (time.isEmpty()) muted else ink)
                        Icon(Icons.Default.Schedule, null, tint = muted, modifier = Modifier.size(18.dp))
                    }
                }
            }

            if (submitAttempted && date.isBlank()) {
                PostError("날짜를 선택해 주세요.")
            }
            if (submitAttempted && time.isBlank()) {
                PostError("시간을 선택해 주세요.")
            }

            Spacer(Modifier.height(20.dp))

            HorizontalDivider(color = WheryLine)

            Spacer(Modifier.height(20.dp))

            // 장소
            Text(
                if (isFound) "습득 장소 *" else "분실 장소 *",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = ink
            )

            Spacer(Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PostChoice(
                    "학교 안",
                    locationType == "SCHOOL",
                    { locationType = "SCHOOL" }
                )
                PostChoice(
                    "학교 밖",
                    locationType == "OUTSIDE",
                    { locationType = "OUTSIDE" }
                )
            }

            Spacer(Modifier.height(12.dp))

            if (locationType == "SCHOOL") {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    buildings.forEach { item ->
                        PostChoice(
                            item,
                            building == item,
                            { building = item }
                        )
                    }
                }

                if (building == "기타") {
                    Spacer(Modifier.height(10.dp))
                    PostInput(
                        customBuilding,
                        { customBuilding = it },
                        "건물 또는 장소 이름"
                    )
                }
            } else {
                PostInput(
                    outsideLocation,
                    { outsideLocation = it },
                    "예: 학교 정문 앞 카페"
                )
            }

            if (submitAttempted && !locationValid) {
                PostError("장소를 선택하거나 입력해 주세요.")
            }

            Spacer(Modifier.height(14.dp))

            Text(
                "상세 위치 (선택)",
                fontSize = 13.sp,
                color = ink
            )

            Spacer(Modifier.height(9.dp))

            PostInput(
                detailLocation,
                { detailLocation = it },
                "예: 1층 카페 앞 테이블"
            )

            Spacer(Modifier.height(20.dp))

            HorizontalDivider(color = WheryLine)

            Spacer(Modifier.height(20.dp))

            // 상세 특징
            Text(
                "물건의 특징 *",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = ink
            )

            Spacer(Modifier.height(7.dp))

            Text(
                if (isFound) {
                    "소유자 확인에 필요한 정보는 일부 공개하지 마세요."
                } else {
                    "색상, 키링, 흠집 등 구별되는 특징을 적어주세요."
                },
                fontSize = 12.sp,
                color = muted,
                lineHeight = 18.sp
            )

            Spacer(Modifier.height(12.dp))

            PostInput(
                description,
                { description = it.take(3000) },
                "물건의 특징을 입력해 주세요",
                lines = 4
            )

            if (submitAttempted && description.isBlank()) {
                PostError("물건의 특징을 입력해 주세요.")
            }

            Spacer(Modifier.height(18.dp))

            Text(
                "특징 태그 (선택)",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = ink
            )

            Spacer(Modifier.height(9.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                PostInput(
                    value = tagInput,
                    onValueChange = { tagInput = it },
                    placeholder = "예: 파란색 키링",
                    modifier = Modifier.weight(1f)
                )

                Spacer(Modifier.width(8.dp))

                IconButton(
                    onClick = {
                        val tag = tagInput.trim().removePrefix("#")
                        if (tag.isNotEmpty() && tag !in tags && tags.size < 5) {
                            tags.add(tag)
                        }
                        tagInput = ""
                    },
                    enabled = tagInput.isNotBlank() && tags.size < 5,
                    modifier = Modifier
                        .size(48.dp)
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = "태그 추가",
                        tint = if (tagInput.isNotBlank()) blue else muted
                    )
                }
            }

            if (tags.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    tags.toList().forEach { tag ->
                        Row(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clickable { tags.remove(tag) }
                                .padding(horizontal = 4.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "#$tag",
                                color = blue,
                                fontSize = 12.sp
                            )
                            Spacer(Modifier.width(5.dp))
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "태그 삭제",
                                tint = blue,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            HorizontalDivider(color = WheryLine)

            Spacer(Modifier.height(20.dp))

            // 사진
            Text(
                "사진 첨부 (선택)",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = ink
            )

            Spacer(Modifier.height(6.dp))

            Text(
                "최대 3장까지 첨부할 수 있습니다.",
                fontSize = 12.sp,
                color = muted
            )

            if (isFound) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "학생증, 카드 등의 개인정보는 반드시 가리고 촬영해 주세요.",
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    color = green
                )
            }

            Spacer(Modifier.height(14.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (photos.size < 3) {
                    Column(
                        modifier = Modifier
                            .size(82.dp)
                            .border(
                                1.dp,
                                Color(0xFFE1E5EB),
                                RoundedCornerShape(10.dp)
                            )
                            .clickable {
                                photoPicker.launch("image/*")
                            },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "사진 선택",
                            tint = muted
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "${photos.size}/3",
                            fontSize = 11.sp,
                            color = muted
                        )
                    }
                }

                photos.toList().forEach { uri ->
                    Box(
                        modifier = Modifier.size(82.dp)
                    ) {
                        AndroidView(
                            factory = { viewContext ->
                                ImageView(viewContext).apply {
                                    scaleType =
                                        ImageView.ScaleType.CENTER_CROP
                                }
                            },
                            update = { it.setImageURI(uri) },
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(10.dp))
                        )

                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(3.dp)
                                .size(22.dp)
                                .background(
                                    Color(0xCC252932),
                                    RoundedCornerShape(11.dp)
                                )
                                .clickable { photos.remove(uri) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "사진 삭제",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }

            // 습득물 추가 입력
            if (isFound) {
                Spacer(Modifier.height(24.dp))

                HorizontalDivider(color = WheryLine)

                Spacer(Modifier.height(20.dp))

                Text(
                    "현재 보관 상태 *",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ink
                )

                Spacer(Modifier.height(12.dp))

                listOf(
                    "LEFT" to "그 자리에 그냥 뒀어요",
                    "KEEP" to "제가 보관하고 있어요",
                    "SCHOOL" to "학교 시설에 맡겼어요",
                    "POLICE" to "경찰서·지구대 등에 맡겼어요"
                ).forEach { option ->

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                storageType = option.first
                            }
                            .heightIn(min = 54.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = storageType == option.first,
                            onClick = {
                                storageType = option.first
                            },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = blue
                            )
                        )

                        Spacer(Modifier.width(5.dp))

                        Text(
                            option.second,
                            fontSize = 13.sp,
                            color = ink
                        )
                    }
                }

                if (submitAttempted && storageType.isBlank()) {
                    PostError("보관 상태를 선택해 주세요.")
                }

                if (storageType.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))

                    Text(
                        if (storageType == "KEEP") {
                            "보관 관련 안내 (선택)"
                        } else {
                            "정확한 보관 장소"
                        },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = ink
                    )

                    Spacer(Modifier.height(9.dp))

                    PostInput(
                        storageLocation,
                        { storageLocation = it },
                        when (storageType) {
                            "LEFT" -> "예: 카페 테이블 위"
                            "KEEP" -> "예: 채팅으로 전달 장소를 정할게요"
                            "SCHOOL" -> "예: 학생지원센터 분실물 보관함"
                            else -> "예: 학교 근처 지구대"
                        },
                        lines = 2
                    )
                    if (submitAttempted && !storageValid) {
                        PostError("정확한 보관 장소를 입력해 주세요.")
                    }
                }

                Spacer(Modifier.height(14.dp))

                Text(
                    "반환 전에는 소유자만 아는 물건의 특징을 확인해 주세요.",
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    color = muted
                )
            }

            Spacer(Modifier.height(24.dp))
        }
        uiState.errorMessage?.let { message ->
            Text(
                text = message,
                color = WheryError,
                fontSize = 12.sp,
                modifier = Modifier.padding(16.dp)
            )
        }
        if (submitAttempted && !canSubmit) {
            Box(Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
                PostError("빨간 느낌표가 표시된 필수 항목을 확인해 주세요.")
            }
        }

        // 하단 등록 버튼
        HorizontalDivider(
            thickness = 0.5.dp,
            color = WheryLine
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Button(
                onClick = {
                    submitAttempted = true
                    if (!canSubmit || uiState.isLoading) return@Button

                    val post = Post(
                        type = if (selectedType == "LOST") {
                            PostType.LOST
                        } else {
                            PostType.FOUND
                        },
                        title = title.trim(),
                        category = when (category) {
                            "이어폰" -> "audio"
                            "카드" -> "card"
                            "학생증" -> "id"
                            "지갑" -> "wallet"
                            "우산" -> "umbrella"
                            "열쇠" -> "key"
                            "전자기기" -> "electronics"
                            "가방" -> "bag"
                            else -> "other"
                        },
                        customCategory = customCategory.trim(),
                        date = date,
                        time = time,
                        place = if (locationType == "SCHOOL") {
                            "campus"
                        } else {
                            "out_campus"
                        },
                        locationName = when {
                            locationType != "SCHOOL" -> outsideLocation
                            building == "기타" -> customBuilding
                            else -> building
                        },
                        detailLocation = detailLocation,
                        description = description,
                        tags = tags.toList(),
                        storageType = storageType,
                        storageLocation = storageLocation
                    )

                    postViewModel.createPost(post, photos.toList())
                },
                enabled = !uiState.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isFound) green else blue,
                    disabledContainerColor = Color(0xFFE8EAEE),
                    disabledContentColor = Color(0xFFA6ACB6)
                )
            ) {
                Text(
                    when {
                        uiState.isLoading -> "등록 중..."
                        isFound -> "습득물 등록하기"
                        else -> "분실물 등록하기"
                    },
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

// 이 파일 안에서만 사용하는 간단한 입력창
@Composable
private fun PostInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    lines: Int = 1,
    modifier: Modifier = Modifier
) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(
                minHeight = if (lines == 1) 48.dp else 100.dp
            )
            .border(1.dp, WheryBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 12.dp),
        cursorBrush = SolidColor(WheryBlue),
        textStyle = TextStyle(
            fontSize = 14.sp,
            lineHeight = 20.sp,
            color = WheryInk
        ),
        singleLine = lines == 1,
        minLines = lines,
        maxLines = if (lines == 1) 1 else 6,
        decorationBox = { innerTextField ->
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.CenterStart
            ) {
                if (value.isEmpty()) {
                    Text(
                        placeholder,
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        color = WheryMuted
                    )
                }
                innerTextField()
            }
        }
    )
}

// 이 파일 안에서만 사용하는 작은 선택 버튼
@Composable
private fun PostChoice(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(if (selected) WheryBlue else WherySoft)
                .border(1.dp, if (selected) WheryBlue else WherySoft, RoundedCornerShape(10.dp))
                .padding(horizontal = 12.dp, vertical = 9.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                fontSize = 13.sp,
                fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                color = if (selected) Color.White else WherySecondary
            )
        }
    }
}

@Composable
private fun PostError(message: String) {
    Row(
        modifier = Modifier.padding(top = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.ErrorOutline,
            contentDescription = "필수 입력 오류",
            tint = Color(0xFFDC2626),
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(5.dp))
        Text(message, color = Color(0xFFDC2626), fontSize = 12.sp)
    }
}