package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.local.FinancialTransaction
import com.example.data.local.ResistedTemptation
import com.example.data.local.SavingsGoal
import com.example.data.local.WaffirhaDatabase
import com.example.data.model.ExpenseCategory
import com.example.data.model.TransactionType
import com.example.data.preferences.ThemeMode
import com.example.data.preferences.UserPreferences
import com.example.data.preferences.UserSettings
import kotlinx.coroutines.flow.Flow

class WaffirhaRepository(
    private val database: WaffirhaDatabase,
    private val preferences: UserPreferences
) {
    private val transactionDao = database.transactionDao()
    private val goalDao = database.savingsGoalDao()
    private val temptationDao = database.resistedTemptationDao()

    val transactions: Flow<List<FinancialTransaction>> = transactionDao.observeAll()
    val goals: Flow<List<SavingsGoal>> = goalDao.observeAll()
    val temptations: Flow<List<ResistedTemptation>> = temptationDao.observeAll()
    val settings: Flow<UserSettings> = preferences.settings

    suspend fun addIncome(
        title: String,
        amount: Double,
        category: ExpenseCategory,
        note: String,
        autoSaveAmount: Double = 0.0,
        targetGoalId: Long? = null,
        timestamp: Long = System.currentTimeMillis()
    ) {
        database.withTransaction {
            transactionDao.insert(
                FinancialTransaction(
                    title = title,
                    amount = amount,
                    type = TransactionType.INCOME.key,
                    category = category.key,
                    isEssential = false,
                    goalId = null,
                    note = note,
                    timestamp = timestamp
                )
            )
            if (autoSaveAmount > 0.0) {
                val goal = targetGoalId?.let { goalDao.getById(it) }
                if (goal != null) {
                    goalDao.update(goal.copy(savedAmount = goal.savedAmount + autoSaveAmount))
                }
                transactionDao.insert(
                    FinancialTransaction(
                        title = if (goal != null) "ادخار تلقائي لهدف: ${goal.name}" else "ادخار تلقائي من الدخل",
                        amount = autoSaveAmount,
                        type = TransactionType.SAVING.key,
                        category = ExpenseCategory.GOAL_SAVING.key,
                        isEssential = false,
                        goalId = goal?.id,
                        note = "تقسيم ذكي عند استلام: $title",
                        timestamp = timestamp + 1L
                    )
                )
            }
        }
    }

    suspend fun addSaving(
        title: String,
        amount: Double,
        category: ExpenseCategory,
        goalId: Long?,
        note: String,
        timestamp: Long = System.currentTimeMillis()
    ) {
        database.withTransaction {
            val goal = goalId?.let { goalDao.getById(it) }
            if (goal != null) {
                goalDao.update(goal.copy(savedAmount = goal.savedAmount + amount))
            }
            transactionDao.insert(
                FinancialTransaction(
                    title = title,
                    amount = amount,
                    type = TransactionType.SAVING.key,
                    category = category.key,
                    isEssential = false,
                    goalId = goal?.id,
                    note = note,
                    timestamp = timestamp
                )
            )
        }
    }

    suspend fun addWithdrawal(
        title: String,
        amount: Double,
        category: ExpenseCategory,
        isEssential: Boolean,
        note: String,
        timestamp: Long = System.currentTimeMillis()
    ) {
        transactionDao.insert(
            FinancialTransaction(
                title = title,
                amount = amount,
                type = TransactionType.WITHDRAWAL.key,
                category = category.key,
                isEssential = isEssential,
                goalId = null,
                note = note,
                timestamp = timestamp
            )
        )
    }

    suspend fun recordResistedTemptation(
        title: String,
        amount: Double,
        category: ExpenseCategory,
        goalId: Long?,
        divertToGoal: Boolean
    ) {
        database.withTransaction {
            val goal = goalId?.let { goalDao.getById(it) }
            temptationDao.insert(
                ResistedTemptation(
                    title = title,
                    amount = amount,
                    category = category.key,
                    goalId = goal?.id,
                    divertedToGoal = divertToGoal,
                    timestamp = System.currentTimeMillis()
                )
            )
            if (divertToGoal) {
                if (goal != null) {
                    goalDao.update(goal.copy(savedAmount = goal.savedAmount + amount))
                }
                transactionDao.insert(
                    FinancialTransaction(
                        title = "تحويل بعد التراجع عن: $title",
                        amount = amount,
                        type = TransactionType.SAVING.key,
                        category = ExpenseCategory.GOAL_SAVING.key,
                        isEssential = false,
                        goalId = goal?.id,
                        note = "قرار ذكي! حُفِظ المبلغ بدلاً من صرفه",
                        timestamp = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    suspend fun deleteTransaction(transaction: FinancialTransaction) {
        database.withTransaction {
            if (transaction.type == TransactionType.SAVING.key && transaction.goalId != null) {
                val goal = goalDao.getById(transaction.goalId)
                if (goal != null) {
                    goalDao.update(
                        goal.copy(savedAmount = (goal.savedAmount - transaction.amount).coerceAtLeast(0.0))
                    )
                }
            }
            transactionDao.delete(transaction)
        }
    }

    suspend fun deleteTemptation(temptation: ResistedTemptation) {
        temptationDao.delete(temptation)
    }

    suspend fun saveGoal(goal: SavingsGoal, makePrimary: Boolean) {
        database.withTransaction {
            if (makePrimary) {
                goalDao.clearPrimaryFlags()
            }
            if (goal.id == 0L) {
                goalDao.insert(goal.copy(isPrimary = makePrimary))
            } else {
                goalDao.update(goal.copy(isPrimary = makePrimary || goal.isPrimary))
                if (makePrimary) {
                    goalDao.setPrimary(goal.id)
                }
            }
        }
    }

    suspend fun setPrimaryGoal(goalId: Long) {
        database.withTransaction {
            goalDao.clearPrimaryFlags()
            goalDao.setPrimary(goalId)
        }
    }

    suspend fun deleteGoal(goal: SavingsGoal) {
        goalDao.delete(goal)
    }

    suspend fun clearAllData() {
        database.withTransaction {
            transactionDao.clearAll()
            goalDao.clearAll()
            temptationDao.clearAll()
        }
    }

    suspend fun updateCurrency(symbol: String) = preferences.setCurrency(symbol)
    suspend fun updateFunBudgetPercent(percent: Int) = preferences.setFunBudgetPercent(percent)
    suspend fun updateStrictMode(enabled: Boolean) = preferences.setGuardianStrictMode(enabled)
    suspend fun updatePauseSeconds(seconds: Int) = preferences.setPauseSeconds(seconds)
    suspend fun updateMonthlyIncomeTarget(amount: Double) = preferences.setMonthlyIncomeTarget(amount)
    suspend fun updatePersonalMotto(motto: String) = preferences.setPersonalMotto(motto)
    suspend fun updateThemeMode(mode: ThemeMode) = preferences.setThemeMode(mode)
    suspend fun completeOnboarding() = preferences.setOnboardingCompleted(true)
}
