package com.friends.pigge.data.db

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface SavingGoalDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(goal: com.friends.pigge.data.entity.SavingGoal): Long

    @Query("SELECT * FROM saving_goal WHERE userEmail = :email ORDER BY createdAt DESC LIMIT 1")
    fun getActiveGoal(email: String): LiveData<com.friends.pigge.data.entity.SavingGoal?>

    /** 챌린지 완료 조건 확인처럼 한 번만 값을 읽어야 할 때 쓰는 suspend 버전. */
    @Query("SELECT * FROM saving_goal WHERE userEmail = :email ORDER BY createdAt DESC LIMIT 1")
    suspend fun getActiveGoalOnce(email: String): com.friends.pigge.data.entity.SavingGoal?

    @Query("UPDATE saving_goal SET savedAmount = savedAmount + :amount WHERE id = :goalId")
    suspend fun addToSaved(goalId: Int, amount: Long)

    @Query("DELETE FROM saving_goal WHERE id = :goalId")
    suspend fun delete(goalId: Int)
}
