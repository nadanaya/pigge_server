package com.friends.pigge.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saving_table")
data class SavingEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val amount: Int,
    val type: String, // deposit / withdraw
    val date: Long
)
