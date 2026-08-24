package com.friends.pigge.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.friends.pigge.data.entity.SavingEntity

@Dao
interface SavingDao {

    @Insert
    suspend fun insert(saving: SavingEntity)

    @Query("SELECT IFNULL(SUM(amount),0) FROM saving_table WHERE type='deposit'")
    suspend fun totalDeposit(): Int

    @Query("SELECT IFNULL(SUM(amount),0) FROM saving_table WHERE type='withdraw'")
    suspend fun totalWithdraw(): Int

    @Query("SELECT * FROM saving_table ORDER BY date DESC")
    suspend fun getAll(): List<SavingEntity>
}
