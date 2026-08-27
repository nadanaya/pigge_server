package com.friends.pigge.data.db

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface ChallengeProgressDao {

    @Insert
    suspend fun join(progress: com.friends.pigge.data.entity.ChallengeProgress)

    @Query("SELECT * FROM challenge_progress WHERE userEmail = :email")
    fun getAllForUser(email: String): LiveData<List<com.friends.pigge.data.entity.ChallengeProgress>>

    @Query("UPDATE challenge_progress SET completedAt = :completedAt WHERE id = :id")
    suspend fun complete(id: Int, completedAt: Long)
}
