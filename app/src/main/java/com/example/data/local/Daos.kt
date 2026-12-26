package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<FinancialTransaction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: FinancialTransaction): Long

    @Delete
    suspend fun delete(transaction: FinancialTransaction)

    @Query("DELETE FROM transactions")
    suspend fun clearAll()
}

@Dao
interface SavingsGoalDao {
    @Query("SELECT * FROM savings_goals ORDER BY isPrimary DESC, createdAt DESC")
    fun observeAll(): Flow<List<SavingsGoal>>

    @Query("SELECT * FROM savings_goals WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): SavingsGoal?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(goal: SavingsGoal): Long

    @Update
    suspend fun update(goal: SavingsGoal)

    @Delete
    suspend fun delete(goal: SavingsGoal)

    @Query("UPDATE savings_goals SET isPrimary = 0")
    suspend fun clearPrimaryFlags()

    @Query("UPDATE savings_goals SET isPrimary = 1 WHERE id = :id")
    suspend fun setPrimary(id: Long)

    @Query("DELETE FROM savings_goals")
    suspend fun clearAll()
}

@Dao
interface ResistedTemptationDao {
    @Query("SELECT * FROM resisted_temptations ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<ResistedTemptation>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(temptation: ResistedTemptation): Long

    @Delete
    suspend fun delete(temptation: ResistedTemptation)

    @Query("DELETE FROM resisted_temptations")
    suspend fun clearAll()
}
