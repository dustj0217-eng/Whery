package com.whery.app.ui.theme
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.whery.app.BackendNotConfiguredException
import com.whery.app.HomePost
import com.whery.app.HomeQuery
import com.whery.app.HomeRepository
import com.whery.app.ItemCategory
import com.whery.app.PlaceScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

    sealed interface HomeFeed {

        data object Loading : HomeFeed

        data class Content(
            val posts: List<HomePost>
        ) : HomeFeed

        data class Error(
            val message: String
        ) : HomeFeed
    }

    data class HomeUiState(
        val query: HomeQuery = HomeQuery(),
        val feed: HomeFeed = HomeFeed.Loading
    )

    @OptIn(ExperimentalCoroutinesApi::class)
    class HomeViewModel(
        private val repository: HomeRepository,
        private val savedStateHandle: SavedStateHandle
    ) : ViewModel() {

        private val selectedPlace = savedStateHandle.getStateFlow(
            "home.place",
            PlaceScope.ALL.name
        )

        private val selectedCategory = savedStateHandle.getStateFlow(
            "home.category",
            ItemCategory.ALL.name
        )

        private val refreshVersion = MutableStateFlow(0L)

        private val query = combine(
            selectedPlace,
            selectedCategory
        ) { placeName, categoryName ->

            HomeQuery(
                place = PlaceScope.entries.firstOrNull {
                    it.name == placeName
                } ?: PlaceScope.ALL,

                category = ItemCategory.entries.firstOrNull {
                    it.name == categoryName
                } ?: ItemCategory.ALL
            )
        }.distinctUntilChanged()

        val uiState: StateFlow<HomeUiState> = combine(
            query,
            refreshVersion
        ) { currentQuery, _ ->
            currentQuery
        }.flatMapLatest { currentQuery ->

            // 필터가 바뀌면 이전 조회를 취소하고 새 조건으로 조회
            flow {
                emit(
                    HomeUiState(
                        query = currentQuery,
                        feed = HomeFeed.Loading
                    )
                )

                emitAll(
                    repository.observeRecentPosts(currentQuery)
                        .map { posts ->
                            HomeUiState(
                                query = currentQuery,
                                feed = HomeFeed.Content(posts)
                            )
                        }
                )
            }.catch { error ->

                val message = if (
                    error is BackendNotConfiguredException
                ) {
                    "서버 연결 준비 중이에요.\n연결 후 게시물이 표시됩니다."
                } else {
                    "게시물을 불러오지 못했어요.\n잠시 후 다시 시도해 주세요."
                }

                emit(
                    HomeUiState(
                        query = currentQuery,
                        feed = HomeFeed.Error(message)
                    )
                )
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeUiState()
        )

        fun selectPlace(place: PlaceScope) {
            savedStateHandle["home.place"] = place.name
        }

        fun selectCategory(category: ItemCategory) {
            savedStateHandle["home.category"] = category.name
        }

        fun retry() {
            refreshVersion.update { it + 1 }
        }

        companion object {

            fun factory(
                repository: HomeRepository
            ) = viewModelFactory {

                initializer {
                    HomeViewModel(
                        repository = repository,
                        savedStateHandle = createSavedStateHandle()
                    )
                }
            }
        }
    }
