package com.whery.app.ui.home

import androidx.compose.runtime.staticCompositionLocalOf
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow


enum class PlaceScope(
    val label: String,
    val serverValue: String?

) {
    ALL("전체", null),
    InCAMPUS("학교", "campus"),
    OUTCAMPUS("학교 외", "out_campus")

}

enum class ItemCategory(
    val label: String,
    val serverValue: String?
) {
    ALL("전체 물건", null),
    AOUDIO("에어팟·이어폰", "audio"),
    CARD("카드", "card"),
    ID("학생증·신분증", "id"),
    WALLET("지갑", "wallet"),
    UMBRELLA("우산", "umbrella"),
    CHARGE("충전기", "charge"),
    TUMBLER("텀블러", "tumbler"),
    BAG("가방", "bag"),
    KEY("열쇠", "key"),
    ELECTRONICS("전자기기", "electronics"),
    OTHER("기타", "other")

}

enum class PostType(
    val label: String
) {
    LOST("분실"),
    FOUND("습득")
}

// 서버에 전달할 조회 조건
data class HomeQuery(
    val place: PlaceScope = PlaceScope.ALL,
    val category: ItemCategory = ItemCategory.ALL,
    val limit: Int = 20
)

// 서버 데이터를 화면에서 사용하기 위한 모델
data class HomePost(
    val id: String,
    val type: PostType,
    val title: String,
    val locationName: String,
    val time: Long,
    val thumbnailUrl: String? = null,
    val category: String = ""
)

interface HomeRepository {
    /*
       * 실제 서버 구현 시 적용할 조건
       *
       * 1. 활성 게시물만 조회
       * 2. place.serverValue가 null이 아니면 장소 필터 적용
       * 3. category.serverValue가 null이 아니면 카테고리 필터 적용
       * 4. 등록 시각 내림차순, ID 내림차순 정렬
       * 5. query.limit개까지 조회
       *
       * 서버 데이터를 HomePost로 변환해서 반환
       */
    fun observeRecentPosts(
        query: HomeQuery
    ): Flow<List<HomePost>>
}

class BackendNotConfiguredException : IllegalStateException(
    "홈 화면 서버가 연결되지 않았습니다."
)

// 서버 결정 전 사용하는 구현
// 임의의 게시물을 만들지 않고 서버 미연결 상태를 전달
object UnconfiguredHomeRepository : HomeRepository {

    override fun observeRecentPosts(
        query: HomeQuery
    ): Flow<List<HomePost>> = flow {
        throw BackendNotConfiguredException()
    }
}

// 기존 Navigation을 수정하지 않고 Repository를 전달하기 위한 주입 지점
val LocalHomeRepository = staticCompositionLocalOf<HomeRepository> {
    UnconfiguredHomeRepository
}

