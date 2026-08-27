package com.friends.pigge.data.db

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface PurchasedItemDao {

    @Insert
    suspend fun purchase(item: com.friends.pigge.data.entity.PurchasedItem)

    @Query("SELECT * FROM purchased_item WHERE userEmail = :email")
    fun getAllForUser(email: String): LiveData<List<com.friends.pigge.data.entity.PurchasedItem>>

    /** 같은 카테고리(예: 스킨)의 아이템은 하나만 장착할 수 있으므로, 지정한 키들을 먼저 전부 해제한다. */
    @Query("UPDATE purchased_item SET equipped = 0 WHERE userEmail = :email AND itemKey IN (:itemKeys)")
    suspend fun unequipKeys(email: String, itemKeys: List<String>)

    @Query("UPDATE purchased_item SET equipped = :equipped WHERE userEmail = :email AND itemKey = :itemKey")
    suspend fun setEquipped(email: String, itemKey: String, equipped: Boolean)
}
