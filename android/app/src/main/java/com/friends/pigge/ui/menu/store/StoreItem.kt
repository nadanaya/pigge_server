package com.friends.pigge.ui.menu.store

/** 아이템 종류에 따라 프로필 아바타의 어느 부분에 적용되는지가 달라진다. */
enum class StoreItemCategory {
    /** 아바타 자체를 바꾼다. 한 번에 하나만 장착 가능. */
    SKIN,
    /** 아바타 옆에 작은 뱃지로 붙는다. 여러 개 동시 장착 가능. */
    BADGE,
    /** 아바타 테두리 색을 바꾼다. 한 번에 하나만 장착 가능. */
    FRAME
}

data class StoreItem(
    val key: String,
    val emoji: String,
    val name: String,
    val cost: Int,
    val category: StoreItemCategory
)

object StoreCatalog {
    val all = listOf(
        StoreItem("badge_saver", "🏅", "저축왕 뱃지", 30, StoreItemCategory.BADGE),
        StoreItem("badge_star", "🌟", "반짝이는 별 뱃지", 50, StoreItemCategory.BADGE),
        StoreItem("skin_pink_pig", "🐽", "핑크 돼지 스킨", 80, StoreItemCategory.SKIN),
        StoreItem("skin_crown_pig", "🐷👑", "왕관 쓴 돼지 스킨", 120, StoreItemCategory.SKIN),
        StoreItem("frame_gold", "🖼️", "골드 프로필 테두리", 150, StoreItemCategory.FRAME)
    )

    fun byKey(key: String) = all.first { it.key == key }

    fun keysInCategory(category: StoreItemCategory) = all.filter { it.category == category }.map { it.key }
}
