
package com.whery.app.ui.post

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.net.Uri
import android.widget.ImageView

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

import java.util.Calendar
import java.util.Locale

@Composable
fun PostScreen(
    type: String,
    onClose: () -> Unit,
    onSubmit: () -> Unit
) {
    val context = LocalContext.current

    val darkColor = Color(0xFF252A35)
    val blueColor = Color(0xFF6688BE)
    val lightBlue = Color(0xFFEDF3FC)
    val greenColor = Color(0xFF609E83)
    val grayColor = Color(0xFF9299A5)
    val fieldBackground = Color(0xFFF7F8FA)

    // 등록 유형
    var selectedType by rememberSaveable(type) {
        mutableStateOf(
            if (type == "FOUND") "FOUND" else "LOST"
        )
    }

    val isFound = selectedType == "FOUND"

    // 기본 입력값
    var category by rememberSaveable {
        mutableStateOf("")
    }

    var customCategory by rememberSaveable {
        mutableStateOf("")
    }

    var title by rememberSaveable {
        mutableStateOf("")
    }

    var selectedDate by rememberSaveable {
        mutableStateOf("")
    }

    var selectedTime by rememberSaveable {
        mutableStateOf("")
    }

    // 장소
    var locationType by rememberSaveable {
        mutableStateOf("SCHOOL")
    }

    var selectedBuilding by rememberSaveable {
        mutableStateOf("")
    }

    var customBuilding by rememberSaveable {
        mutableStateOf("")
    }

    var outsideLocation by rememberSaveable {
        mutableStateOf("")
    }

    var detailLocation by rememberSaveable {
        mutableStateOf("")
    }

    // 물품 특징
    var description by rememberSaveable {
        mutableStateOf("")
    }

    var tagInput by rememberSaveable {
        mutableStateOf("")
    }

    val tags = remember {
        mutableStateListOf<String>()
    }

    // 습득물 보관 상태
    var storageType by rememberSaveable {
        mutableStateOf("")
    }

    var storageLocation by rememberSaveable {
        mutableStateOf("")
    }

    // 사진
    val photos = remember {
        mutableStateListOf<Uri>()
    }

    val photoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { selectedUris ->
        photos.clear()
        photos.addAll(selectedUris.take(3))
    }

    val categories = listOf(
        "에어팟·이어폰",
        "카드",
        "학생증·신분증",
        "지갑",
        "우산",
        "열쇠",
        "전자기기",
        "가방",
        "직접 추가"
    )

    val buildings = listOf(
        "명신관",
        "순헌관",
        "학생회관",
        "도서관",
        "프라임관",
        "기타"
    )

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = Color(0xFFB5C8E8),
        unfocusedBorderColor = Color.Transparent,
        focusedContainerColor = fieldBackground,
        unfocusedContainerColor = fieldBackground
    )

    // 태그 추가
    fun addTag() {
        val newTag = tagInput.trim().removePrefix("#")

        if (
            newTag.isNotEmpty() &&
            newTag !in tags &&
            tags.size < 5
        ) {
            tags.add(newTag)
        }

        tagInput = ""
    }

    // 필수 항목 검사
    val actualCategory = if (category == "직접 추가") {
        customCategory.trim()
    } else {
        category
    }

    val validLocation = if (locationType == "SCHOOL") {
        selectedBuilding.isNotBlank() &&
                (
                        selectedBuilding != "기타" ||
                                customBuilding.isNotBlank()
                        )
    } else {
        outsideLocation.isNotBlank()
    }

    val validStorage = if (isFound) {
        storageType.isNotBlank() &&
                (
                        storageType == "KEEP" ||
                                storageLocation.isNotBlank()
                        )
    } else {
        true
    }

    val canSubmit =
        actualCategory.isNotBlank() &&
                title.isNotBlank() &&
                selectedDate.isNotBlank() &&
                selectedTime.isNotBlank() &&
                validLocation &&
                description.isNotBlank() &&
                validStorage

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .imePadding()
    ) {

        // =========================
        // 상단 헤더
        // =========================

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = 12.dp,
                    end = 20.dp,
                    top = 12.dp,
                    bottom = 12.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {

            IconButton(onClick = onClose) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "닫기",
                    tint = darkColor
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = if (isFound) {
                    "습득물 등록"
                } else {
                    "분실물 등록"
                },
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = darkColor
            )
        }

        HorizontalDivider(
            color = Color(0xFFF0F2F5)
        )

        // =========================
        // 스크롤 영역
        // =========================

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "등록 유형",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = darkColor
            )

            Spacer(modifier = Modifier.height(10.dp))

            // 분실 / 습득 선택
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Color(0xFFF2F3F6),
                        RoundedCornerShape(15.dp)
                    )
                    .padding(5.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            if (!isFound) {
                                Color.White
                            } else {
                                Color.Transparent
                            },
                            RoundedCornerShape(11.dp)
                        )
                        .clickable {
                            selectedType = "LOST"
                        }
                        .padding(vertical = 13.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "분실했어요",
                        fontSize = 13.sp,
                        fontWeight = if (!isFound) {
                            FontWeight.Bold
                        } else {
                            FontWeight.Medium
                        },
                        color = if (!isFound) {
                            blueColor
                        } else {
                            grayColor
                        }
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            if (isFound) {
                                Color.White
                            } else {
                                Color.Transparent
                            },
                            RoundedCornerShape(11.dp)
                        )
                        .clickable {
                            selectedType = "FOUND"
                        }
                        .padding(vertical = 13.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "주웠어요",
                        fontSize = 13.sp,
                        fontWeight = if (isFound) {
                            FontWeight.Bold
                        } else {
                            FontWeight.Medium
                        },
                        color = if (isFound) {
                            greenColor
                        } else {
                            grayColor
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = if (isFound) {
                    "주운 물건의 정보를 입력해 주세요."
                } else {
                    "잃어버린 물건의 정보를 입력해 주세요."
                },
                fontSize = 12.sp,
                color = grayColor
            )

            Spacer(modifier = Modifier.height(30.dp))

            // =========================
            // 물품 종류
            // =========================

            Text(
                text = "어떤 물건인가요?",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = darkColor
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = "가장 비슷한 물품 종류를 선택해 주세요.",
                fontSize = 12.sp,
                color = grayColor
            )

            Spacer(modifier = Modifier.height(14.dp))

            // 카테고리 첫 번째 줄
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.take(5).forEach { item ->
                    FilterChip(
                        selected = category == item,
                        onClick = {
                            category = item
                        },
                        label = {
                            Text(
                                text = item,
                                fontSize = 12.sp
                            )
                        },
                        shape = RoundedCornerShape(20.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = fieldBackground,
                            selectedContainerColor = darkColor,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            // 카테고리 두 번째 줄
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.drop(5).forEach { item ->
                    FilterChip(
                        selected = category == item,
                        onClick = {
                            category = item
                        },
                        label = {
                            Text(
                                text = item,
                                fontSize = 12.sp
                            )
                        },
                        shape = RoundedCornerShape(20.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = fieldBackground,
                            selectedContainerColor = darkColor,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            if (category == "직접 추가") {
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = customCategory,
                    onValueChange = {
                        customCategory = it
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            "물품 종류를 입력해 주세요.",
                            fontSize = 13.sp
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 게시글 제목
            Text(
                text = "게시글 제목",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = darkColor
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        if (isFound) {
                            "예: 에어팟 프로를 주웠어요"
                        } else {
                            "예: 에어팟 프로 2세대 찾습니다"
                        },
                        fontSize = 13.sp,
                        color = grayColor
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors
            )

            Spacer(modifier = Modifier.height(32.dp))

            // =========================
            // 날짜 및 시간
            // =========================

            Text(
                text = if (isFound) {
                    "언제 주우셨나요?"
                } else {
                    "언제 잃어버렸나요?"
                },
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = darkColor
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = "날짜와 시간을 선택해 주세요.",
                fontSize = 12.sp,
                color = grayColor
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                // 날짜 선택
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "날짜",
                        fontSize = 12.sp,
                        color = grayColor
                    )

                    Spacer(modifier = Modifier.height(7.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                fieldBackground,
                                RoundedCornerShape(14.dp)
                            )
                            .clickable {
                                val calendar =
                                    Calendar.getInstance()

                                DatePickerDialog(
                                    context,
                                    { _, year, month, day ->
                                        selectedDate = String.format(
                                            Locale.KOREA,
                                            "%04d-%02d-%02d",
                                            year,
                                            month + 1,
                                            day
                                        )
                                    },
                                    calendar.get(Calendar.YEAR),
                                    calendar.get(Calendar.MONTH),
                                    calendar.get(Calendar.DAY_OF_MONTH)
                                ).apply {
                                    datePicker.maxDate =
                                        System.currentTimeMillis()
                                }.show()
                            }
                            .height(54.dp)
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            text = selectedDate.ifEmpty {
                                "날짜 선택"
                            },
                            fontSize = 13.sp,
                            color = if (selectedDate.isEmpty()) {
                                grayColor
                            } else {
                                darkColor
                            }
                        )
                    }
                }

                // 시간 선택
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "시간",
                        fontSize = 12.sp,
                        color = grayColor
                    )

                    Spacer(modifier = Modifier.height(7.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                fieldBackground,
                                RoundedCornerShape(14.dp)
                            )
                            .clickable {
                                val calendar =
                                    Calendar.getInstance()

                                TimePickerDialog(
                                    context,
                                    { _, hour, minute ->
                                        selectedTime = String.format(
                                            Locale.KOREA,
                                            "%02d:%02d",
                                            hour,
                                            minute
                                        )
                                    },
                                    calendar.get(Calendar.HOUR_OF_DAY),
                                    calendar.get(Calendar.MINUTE),
                                    true
                                ).show()
                            }
                            .height(54.dp)
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            text = selectedTime.ifEmpty {
                                "시간 선택"
                            },
                            fontSize = 13.sp,
                            color = if (selectedTime.isEmpty()) {
                                grayColor
                            } else {
                                darkColor
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // =========================
            // 장소
            // =========================

            Text(
                text = if (isFound) {
                    "어디에서 주우셨나요?"
                } else {
                    "마지막으로 본 곳은 어디인가요?"
                },
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = darkColor
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = "학교 안인지 밖인지 먼저 선택해 주세요.",
                fontSize = 12.sp,
                color = grayColor
            )

            Spacer(modifier = Modifier.height(15.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                listOf(
                    "SCHOOL" to "학교 안",
                    "OUTSIDE" to "학교 밖"
                ).forEach { option ->

                    FilterChip(
                        selected = locationType == option.first,
                        onClick = {
                            locationType = option.first
                        },
                        label = {
                            Text(
                                option.second,
                                fontSize = 12.sp
                            )
                        },
                        shape = RoundedCornerShape(20.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = fieldBackground,
                            selectedContainerColor = darkColor,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (locationType == "SCHOOL") {

                // 교내 건물 선택
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    buildings.forEach { building ->

                        FilterChip(
                            selected = selectedBuilding == building,
                            onClick = {
                                selectedBuilding = building
                            },
                            label = {
                                Text(
                                    building,
                                    fontSize = 12.sp
                                )
                            },
                            shape = RoundedCornerShape(20.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = fieldBackground,
                                selectedContainerColor = lightBlue,
                                selectedLabelColor = blueColor
                            )
                        )
                    }
                }

                if (selectedBuilding == "기타") {

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = customBuilding,
                        onValueChange = {
                            customBuilding = it
                        },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text(
                                "건물 또는 장소 이름",
                                fontSize = 13.sp
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors
                    )
                }

            } else {

                OutlinedTextField(
                    value = outsideLocation,
                    onValueChange = {
                        outsideLocation = it
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            "예: 학교 정문 앞 카페",
                            fontSize = 13.sp
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "상세 위치 (선택)",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = darkColor
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = detailLocation,
                onValueChange = {
                    detailLocation = it
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        "예: 3층 308호 앞 복도",
                        fontSize = 13.sp
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors
            )

            Spacer(modifier = Modifier.height(32.dp))

            // =========================
            // 물건 특징
            // =========================

            Text(
                text = "어떤 특징이 있나요?",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = darkColor
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = if (isFound) {
                    "물건의 특징을 적되, 소유자 확인에 필요한 정보는 일부 남겨두세요."
                } else {
                    "물건을 구별할 수 있는 특징을 구체적으로 적어주세요."
                },
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = grayColor
            )

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = description,
                onValueChange = {
                    description = it
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        text = if (isFound) {
                            "예: 흰색 이어폰 케이스이고 작은 키링이 달려 있습니다."
                        } else {
                            "예: 흰색 케이스에 파란색 키링이 달려 있고, 오른쪽에 작은 흠집이 있습니다."
                        },
                        fontSize = 13.sp,
                        lineHeight = 20.sp
                    )
                },
                minLines = 4,
                maxLines = 6,
                shape = RoundedCornerShape(15.dp),
                colors = fieldColors
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "특징 태그 (선택)",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = darkColor
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                OutlinedTextField(
                    value = tagInput,
                    onValueChange = {
                        tagInput = it
                    },
                    modifier = Modifier.weight(1f),
                    placeholder = {
                        Text(
                            "예: 파란색 키링",
                            fontSize = 13.sp
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors
                )

                IconButton(
                    onClick = {
                        addTag()
                    },
                    enabled = tagInput.isNotBlank() &&
                            tags.size < 5,
                    modifier = Modifier
                        .size(48.dp)
                        .background(
                            if (
                                tagInput.isNotBlank() &&
                                tags.size < 5
                            ) {
                                darkColor
                            } else {
                                Color(0xFFE9EDF2)
                            },
                            RoundedCornerShape(14.dp)
                        )
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "태그 추가",
                        tint = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "최대 5개까지 추가할 수 있습니다.",
                fontSize = 11.sp,
                color = grayColor
            )

            if (tags.isNotEmpty()) {

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tags.forEach { tag ->

                        InputChip(
                            selected = false,
                            onClick = {
                                tags.remove(tag)
                            },
                            label = {
                                Text(
                                    "#$tag",
                                    fontSize = 11.sp
                                )
                            },
                            trailingIcon = {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "태그 삭제",
                                    modifier = Modifier.size(14.dp)
                                )
                            },
                            shape = RoundedCornerShape(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // =========================
            // 사진 첨부
            // =========================

            Text(
                text = "사진이 있다면 추가해 주세요",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = darkColor
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = "사진은 최대 3장까지 등록할 수 있습니다.",
                fontSize = 12.sp,
                color = grayColor
            )

            Spacer(modifier = Modifier.height(14.dp))

            // 습득물 사진 촬영 안내
            if (isFound) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Color(0xFFEEF7F3),
                            RoundedCornerShape(15.dp)
                        )
                        .padding(15.dp)
                ) {

                    Text(
                        text = "사진 촬영 가이드",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = greenColor
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = when (category) {
                            "카드" ->
                                "카드 번호와 이름 등 개인정보가 보이지 않도록 촬영해 주세요."

                            "학생증·신분증" ->
                                "이름, 학번, 사진 등 개인정보를 가리고 촬영해 주세요."

                            "에어팟·이어폰" ->
                                "케이스의 외형을 촬영하고, 소유자 확인에 필요한 특징은 일부 공개하지 마세요."

                            else ->
                                "개인정보가 노출되지 않도록 주의하고, 물건의 주요 특징이 보이게 촬영해 주세요."
                        },
                        fontSize = 11.sp,
                        lineHeight = 17.sp,
                        color = Color(0xFF668575)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
            }

            // 사진 선택 버튼
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .border(
                        width = 1.dp,
                        color = Color(0xFFDFE4EA),
                        shape = RoundedCornerShape(15.dp)
                    )
                    .background(
                        fieldBackground,
                        RoundedCornerShape(15.dp)
                    )
                    .clickable {
                        photoLauncher.launch("image/*")
                    },
                contentAlignment = Alignment.Center
            ) {

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "사진 선택",
                        tint = grayColor,
                        modifier = Modifier.size(25.dp)
                    )

                    Spacer(modifier = Modifier.height(5.dp))

                    Text(
                        text = "사진 추가",
                        fontSize = 12.sp,
                        color = grayColor
                    )

                    Spacer(modifier = Modifier.height(3.dp))

                    Text(
                        text = "${photos.size}/3",
                        fontSize = 11.sp,
                        color = grayColor
                    )
                }
            }

            // 선택된 사진 미리보기
            if (photos.isNotEmpty()) {

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {

                    photos.toList().forEach { uri ->

                        Box(
                            modifier = Modifier
                                .size(90.dp)
                                .clip(RoundedCornerShape(12.dp))
                        ) {

                            AndroidView(
                                factory = { viewContext ->
                                    ImageView(viewContext).apply {
                                        scaleType =
                                            ImageView.ScaleType.CENTER_CROP
                                    }
                                },
                                update = { imageView ->
                                    imageView.setImageURI(uri)
                                },
                                modifier = Modifier.fillMaxSize()
                            )

                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(4.dp)
                                    .size(24.dp)
                                    .background(
                                        Color(0xCC252A35),
                                        CircleShape
                                    )
                                    .clickable {
                                        photos.remove(uri)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "사진 삭제",
                                    tint = Color.White,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                }
            }

            // =========================
            // 습득물 전용 항목
            // =========================

            if (isFound) {

                Spacer(modifier = Modifier.height(32.dp))

                HorizontalDivider(
                    color = Color(0xFFF0F2F5)
                )

                Spacer(modifier = Modifier.height(30.dp))

                Text(
                    text = "지금 물건은 어디에 있나요?",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = darkColor
                )

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = "현재 물건의 보관 상태를 선택해 주세요.",
                    fontSize = 12.sp,
                    color = grayColor
                )

                Spacer(modifier = Modifier.height(16.dp))

                val storageOptions = listOf(
                    "LEFT" to "그 자리에 그냥 뒀어요",
                    "KEEP" to "제가 보관하고 있어요",
                    "SCHOOL" to "학교 시설에 맡겼어요",
                    "POLICE" to "경찰서·지구대 등에 맡겼어요"
                )

                storageOptions.forEach { option ->

                    val selected =
                        storageType == option.first

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 9.dp)
                            .border(
                                width = 1.dp,
                                color = if (selected) {
                                    Color(0xFFA6CDB9)
                                } else {
                                    Color(0xFFEDF0F3)
                                },
                                shape = RoundedCornerShape(15.dp)
                            )
                            .background(
                                if (selected) {
                                    Color(0xFFEEF7F3)
                                } else {
                                    fieldBackground
                                },
                                RoundedCornerShape(15.dp)
                            )
                            .clickable {
                                storageType = option.first
                            }
                            .padding(
                                horizontal = 10.dp,
                                vertical = 7.dp
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        RadioButton(
                            selected = selected,
                            onClick = {
                                storageType = option.first
                            },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = greenColor
                            )
                        )

                        Spacer(modifier = Modifier.width(6.dp))

                        Text(
                            text = option.second,
                            fontSize = 13.sp,
                            fontWeight = if (selected) {
                                FontWeight.SemiBold
                            } else {
                                FontWeight.Normal
                            },
                            color = darkColor
                        )
                    }
                }

                // 보관 상태별 위치 입력
                if (storageType.isNotEmpty()) {

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = if (storageType == "KEEP") {
                            "보관 관련 안내 (선택)"
                        } else {
                            "정확한 보관 장소"
                        },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = darkColor
                    )

                    Spacer(modifier = Modifier.height(9.dp))

                    OutlinedTextField(
                        value = storageLocation,
                        onValueChange = {
                            storageLocation = it
                        },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text(
                                text = when (storageType) {
                                    "LEFT" ->
                                        "예: 학생회관 1층 카페 테이블 위"

                                    "KEEP" ->
                                        "예: 채팅으로 시간과 장소를 정할게요"

                                    "SCHOOL" ->
                                        "예: 학생지원센터 분실물 보관함"

                                    else ->
                                        "예: 학교 근처 지구대"
                                },
                                fontSize = 13.sp
                            )
                        },
                        minLines = 2,
                        maxLines = 3,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // 안전 안내
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Color(0xFFF5F7FB),
                            RoundedCornerShape(14.dp)
                        )
                        .padding(15.dp),
                    verticalAlignment = Alignment.Top
                ) {

                    Text(
                        text = "안전한 반환 안내",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = blueColor
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = "물건을 전달하기 전, 상대방에게 소유자만 알 수 있는 특징을 확인해 주세요.",
                        fontSize = 11.sp,
                        lineHeight = 17.sp,
                        color = Color(0xFF7D8795),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(30.dp))
        }

        // =========================
        // 하단 고정 등록 버튼
        // =========================

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
        ) {

            HorizontalDivider(
                color = Color(0xFFF0F2F5)
            )

            Button(
                onClick = {
                    if (canSubmit) {
                        onSubmit()
                    }
                },
                enabled = canSubmit,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 20.dp,
                        vertical = 14.dp
                    )
                    .height(54.dp),
                shape = RoundedCornerShape(15.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = darkColor,
                    disabledContainerColor = Color(0xFFE9EBF0),
                    contentColor = Color.White,
                    disabledContentColor = Color(0xFFA9AFB9)
                )
            ) {
                Text(
                    text = if (isFound) {
                        "습득물 등록하기"
                    } else {
                        "분실물 등록하기"
                    },
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
