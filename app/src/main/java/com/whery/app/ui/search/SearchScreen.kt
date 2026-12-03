package com.whery.app.ui.search

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.whery.app.ui.home.HomePost

// 기존 HomePostCard를 재사용
import com.whery.app.ui.home.HomePostCard
import com.whery.app.ui.home.ItemCategory
import com.whery.app.ui.home.PlaceScope
import com.whery.app.ui.post.PostViewModel

private val SearchInk = Color(0xFF17191D)
private val SearchGray = Color(0xFF707680)
private val SearchLine = Color(0xFFE1E4E9)

enum class SearchSort(val label: String) {
    LATEST("최신순"),
    OLDEST("오래된순")
}

// 서버에 전달할 검색 조건
data class SearchQuery(
    val keyword: String = "",
    val place: PlaceScope = PlaceScope.ALL,
    val category: ItemCategory = ItemCategory.ALL,
    val sort: SearchSort = SearchSort.LATEST
)

@Composable
fun SearchScreen(
    onPostClick: (String) -> Unit,
    postViewModel: PostViewModel
) {
    var keyword by rememberSaveable { mutableStateOf("") }
    var place by rememberSaveable { mutableStateOf(PlaceScope.ALL) }
    var category by rememberSaveable { mutableStateOf(ItemCategory.ALL) }
    var sort by rememberSaveable { mutableStateOf(SearchSort.LATEST) }

    val focusManager = LocalFocusManager.current

    // Firebase 게시물 조회
    val searchResults by postViewModel.searchResults.collectAsState()

    val errorMessage by postViewModel.queryError.collectAsState()

    val isLoading by postViewModel.isPostsLoading.collectAsState()

// 검색 화면에 진입하면 게시물 조회
    LaunchedEffect(Unit) {
        postViewModel.loadPosts()
    }

// 검색어가 변경되면 검색 결과 갱신
    LaunchedEffect(keyword) {
        postViewModel.searchPosts(keyword)
    }

// 장소 및 카테고리 필터링
    val filteredPosts = searchResults.filter { post ->

        val placeMatch =
            place == PlaceScope.ALL ||
                    post.place == place.serverValue

        val categoryMatch =
            category == ItemCategory.ALL ||
                    post.category == category.serverValue

        placeMatch && categoryMatch
    }

// 최신순, 오래된순 정렬
    val sortedPosts = when (sort) {
        SearchSort.LATEST ->
            filteredPosts.sortedByDescending { it.createdAt }

        SearchSort.OLDEST ->
            filteredPosts.sortedBy { it.createdAt }
    }

// Post를 기존 HomePostCard에서 사용할 수 있도록 변환
    val posts = sortedPosts.map { post ->
        HomePost(
            id = post.id,
            type = com.whery.app.ui.home.PostType.valueOf(
                post.type.name
            ),
            title = post.title,
            locationName = post.locationName,
            time = post.createdAt,
            thumbnailUrl = post.imageUrls.firstOrNull()
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        contentPadding = PaddingValues(
            top = 16.dp,
            bottom = 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "title") {
            Text(
                text = "검색",
                modifier = Modifier.padding(horizontal = 20.dp),
                fontSize = 24.sp,
                fontWeight = FontWeight.SemiBold,
                color = SearchInk
            )
        }

        item(key = "search_field") {
            SearchInput(
                keyword = keyword,
                onKeywordChange = { keyword = it },
                onSearch = { focusManager.clearFocus() },
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }

        item(key = "places") {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = PlaceScope.entries.toList(),
                    key = { it.name }
                ) { option ->
                    SearchChip(
                        text = option.label,
                        selected = place == option,
                        onClick = { place = option }
                    )
                }
            }
        }

        item(key = "categories") {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = ItemCategory.entries.toList(),
                    key = { it.name }
                ) { option ->
                    SearchChip(
                        text = option.label,
                        selected = category == option,
                        onClick = { category = option }
                    )
                }
            }
        }

        item(key = "result_header") {
            HorizontalDivider(Modifier.padding(horizontal = 20.dp), color = Color(0xFFECEEF1))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = when {
                        isLoading -> "검색 중…"
                        errorMessage != null -> "검색 결과"
                        else -> "검색 결과 ${posts.size}개"
                    },
                    color = Color(0xFF666E7A),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Normal
                )

                SearchSortMenu(
                    selectedSort = sort,
                    onSortChange = { sort = it }
                )
            }
        }

        when {
            isLoading -> {
                item(key = "loading") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(28.dp),
                            strokeWidth = 2.dp,
                            color = SearchInk
                        )
                    }
                }
            }

            errorMessage != null -> {
                item(key = "error") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = errorMessage ?: "게시물 조회에 실패했습니다.",
                            color = SearchGray
                        )

                        TextButton(onClick = {postViewModel.loadPosts()}) {
                            Text("다시 시도")
                        }
                    }
                }
            }

            posts.isEmpty() -> {
                item(key = "empty") {
                    Text(
                        text = "검색 결과가 없어요.",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = 20.dp,
                                vertical = 48.dp
                            ),
                        color = SearchGray,
                        fontSize = 14.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }

            else -> {
                items(
                    items = posts,
                    key = { "post:${it.id}" }
                ) { post ->
                    Box(
                        modifier = Modifier.padding(horizontal = 20.dp)
                    ) {
                        HomePostCard(
                            post = post,
                            onClick = { onPostClick(post.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchInput(
    keyword: String,
    onKeywordChange: (String) -> Unit,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = keyword,
        onValueChange = onKeywordChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = {
            Text(
                text = "에어팟, 명신관, 토끼 키링...",
                color = SearchGray,
                fontSize = 14.sp
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = null,
                tint = Color(0xFF777F8B)
            )
        },
        singleLine = true,
        shape = RoundedCornerShape(8.dp),
        textStyle = androidx.compose.ui.text.TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
        trailingIcon = {
            if (keyword.isNotEmpty()) {
                IconButton(onClick = { onKeywordChange("") }) {
                    Icon(Icons.Outlined.Close, contentDescription = "검색어 지우기", tint = SearchGray)
                }
            }
        },
        keyboardOptions = KeyboardOptions(
            imeAction = ImeAction.Search
        ),
        keyboardActions = KeyboardActions(
            onSearch = { onSearch() }
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedBorderColor = SearchInk,
            unfocusedBorderColor = SearchLine,
            focusedTextColor = SearchInk,
            unfocusedTextColor = SearchInk,
            cursorColor = SearchInk
        )
    )
}

@Composable
private fun SearchChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        selected = selected,
        onClick = onClick,
        shape = RoundedCornerShape(6.dp),
        color = if (selected) SearchInk else Color.White,
        border = BorderStroke(1.dp, if (selected) SearchInk else SearchLine),
        contentColor = if (selected) Color.White else SearchGray
    ) {
        Box(
            modifier = Modifier.heightIn(min = 36.dp).padding(horizontal = 12.dp, vertical = 7.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal
            )
        }
    }
}

@Composable
private fun SearchSortMenu(
    selectedSort: SearchSort,
    onSortChange: (SearchSort) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        TextButton(
            onClick = { expanded = true },
            contentPadding = PaddingValues(horizontal = 4.dp)
        ) {
            Text(
                text = selectedSort.label,
                color = Color(0xFF69717D),
                fontSize = 13.sp
            )

            Spacer(Modifier.width(4.dp))

            Icon(
                imageVector = Icons.Outlined.KeyboardArrowDown,
                contentDescription = "정렬 선택",
                modifier = Modifier.size(18.dp),
                tint = Color(0xFF69717D)
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            SearchSort.entries.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option.label) },
                    onClick = {
                        onSortChange(option)
                        expanded = false
                    },
                    trailingIcon = {
                        if (selectedSort == option) {
                            Icon(
                                imageVector = Icons.Outlined.Check,
                                contentDescription = "선택됨"
                            )
                        }
                    }
                )
            }
        }
    }
}
