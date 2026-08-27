package com.friends.pigge.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

import com.friends.pigge.data.User
import com.friends.pigge.data.TransactionLog
import com.friends.pigge.data.ChatMessage
import com.friends.pigge.data.entity.SavingGoal
import com.friends.pigge.data.entity.ChallengeProgress
import com.friends.pigge.data.entity.PurchasedItem

import com.friends.pigge.data.UserDao
import com.friends.pigge.data.TransactionDao
import com.friends.pigge.data.ChatMessageDao

import com.friends.pigge.data.Converters

@Database(
    entities = [
        User::class,
        TransactionLog::class,
        ChatMessage::class,
        SavingGoal::class,
        ChallengeProgress::class,
        PurchasedItem::class
    ],
    version = 10,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun transactionDao(): TransactionDao
    abstract fun chatMessageDao(): ChatMessageDao
    abstract fun savingGoalDao(): SavingGoalDao
    abstract fun challengeProgressDao(): ChallengeProgressDao
    abstract fun purchasedItemDao(): PurchasedItemDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "piggy_friends_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
    }
}
