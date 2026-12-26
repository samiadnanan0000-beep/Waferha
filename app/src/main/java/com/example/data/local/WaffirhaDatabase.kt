package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        FinancialTransaction::class,
        SavingsGoal::class,
        ResistedTemptation::class
    ],
    version = 1,
    exportSchema = false
)
abstract class WaffirhaDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun savingsGoalDao(): SavingsGoalDao
    abstract fun resistedTemptationDao(): ResistedTemptationDao

    companion object {
        @Volatile
        private var INSTANCE: WaffirhaDatabase? = null

        fun getInstance(context: Context): WaffirhaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    WaffirhaDatabase::class.java,
                    "waffirha_offline.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
