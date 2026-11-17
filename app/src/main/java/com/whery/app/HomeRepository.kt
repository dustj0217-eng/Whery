package com.whery.app

interface HomeRepository {

    enum class PlaceScope(
        val label : String,
        val serverValue : String?

    ) {
        ALL("전체",null),
        InCAMPUS("학교","campus"),
        OUTCAMPUS("학교 외","out_campus")

    }
    enum class ItemCategory(
        val label : String,
        val serverValue : String?
    ) {
        ALL("전체 물건",null),
        AOUDIO("에어팟·이어폰","audio"),
        CARD("카드","card"),
        ID("학생증·신분증","id"),
        WALLET("지갑","wallet"),
        UMBRELLA("우산","umbrella"),
        CHARGE("충전기","charge"),
        TUMBLER("텀블러","tumbler"),
        BAG("가방","bag"),
        OTHER("+직접 추가","other")

    }
    enum class PostType(
        val label: String
    ) {
        LOST("분실"),
        FOUND("습득")
    }
    // 서버 데이터를 화면에서 사용하기 위한 모델
    data class HomePost(
        val id: String,
        val type: PostType,
        val title: String,
        val locationName: String,
        val time: Long,
        val thumbnailUrl: String? = null
    )




}