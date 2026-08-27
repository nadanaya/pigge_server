package com.friends.pigge.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 상점에서 구매한 아이템. itemKey는 StoreCatalog의 고정 아이템 목록과 매칭된다.
 * equipped가 true인 아이템이 프로필 화면 아바타에 실제로 적용된다.
 */
@Entity(tableName = "purchased_item")
data class PurchasedItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userEmail: String,
    val itemKey: String,
    val purchasedAt: Long = System.currentTimeMillis(),
    val equipped: Boolean = false
)
