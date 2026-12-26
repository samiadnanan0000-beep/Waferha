package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.FinancialTransaction
import com.example.data.local.ResistedTemptation
import com.example.data.local.SavingsGoal
import com.example.data.local.WaffirhaDatabase
import com.example.data.model.ExpenseCategory
import com.example.data.model.GoalPreset
import com.example.data.preferences.ThemeMode
import com.example.data.preferences.UserPreferences
import com.example.data.preferences.UserSettings
import com.example.data.repository.WaffirhaRepository
import com.example.domain.DashboardMetrics
import com.example.domain.FinancialCalculator
import com.example.domain.GuardianWarningAnalysis
import com.example.domain.PendingWithdrawalRequest
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class WaffirhaUiState(
    val isLoading: Boolean = true,
    val transactions: List<FinancialTransaction> = emptyList(),
    val goals: List<SavingsGoal> = emptyList(),
    val temptations: List<ResistedTemptation> = emptyList(),
    val settings: UserSettings = UserSettings(),
    val metrics: DashboardMetrics = DashboardMetrics()
)

class WaffirhaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = WaffirhaRepository(
        database = WaffirhaDatabase.getInstance(application),
        preferences = UserPreferences(application)
    )

    val uiState: StateFlow<WaffirhaUiState> = combine(
        repository.transactions,
        repository.goals,
        repository.temptations,
        repository.settings
    ) { transactions, goals, temptations, settings ->
        val metrics = FinancialCalculator.computeMetrics(transactions, goals, temptations, settings)
        WaffirhaUiState(
            isLoading = false,
            transactions = transactions,
            goals = goals,
            temptations = temptations,
            settings = settings,
            metrics = metrics
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = WaffirhaUiState()
    )

    private val _guardianAnalysis = MutableStateFlow<GuardianWarningAnalysis?>(null)
    val guardianAnalysis: StateFlow<GuardianWarningAnalysis?> = _guardianAnalysis.asStateFlow()

    private val _feedbackMessage = MutableSharedFlow<String>()
    val feedbackMessage: SharedFlow<String> = _feedbackMessage.asSharedFlow()

    fun requestWithdrawalCheck(request: PendingWithdrawalRequest) {
        val current = uiState.value
        val analysis = FinancialCalculator.analyzeWithdrawal(
            request = request,
            metrics = current.metrics,
            settings = current.settings
        )
        _guardianAnalysis.value = analysis
    }

    fun dismissGuardian() {
        _guardianAnalysis.value = null
    }

    fun confirmGuardianWithdrawal() {
        val analysis = _guardianAnalysis.value ?: return
        _guardianAnalysis.value = null
        val req = analysis.request
        viewModelScope.launch {
            repository.addWithdrawal(
                title = req.title,
                amount = req.amount,
                category = req.category,
                isEssential = req.isEssential,
                note = req.note
            )
            _feedbackMessage.emit("تم تسجيل السحب: ${req.title}")
        }
    }

    fun cancelAndSaveInstead(divertToGoal: Boolean) {
        val analysis = _guardianAnalysis.value ?: return
        _guardianAnalysis.value = null
        val req = analysis.request
        viewModelScope.launch {
            repository.recordResistedTemptation(
                title = req.title,
                amount = req.amount,
                category = req.category,
                goalId = analysis.targetGoal?.id,
                divertToGoal = divertToGoal
            )
            val msg = if (divertToGoal && analysis.targetGoal != null) {
                "أحسنت! حُوِّل المبلغ مباشرةً إلى «${analysis.targetGoal.name}»"
            } else if (divertToGoal) {
                "قرار رائع! أُضيف المبلغ إلى مدخراتك"
            } else {
                "بطل! قاومت الإغراء ووفّرت المبلغ لنفسك"
            }
            _feedbackMessage.emit(msg)
        }
    }

    fun addIncome(
        title: String,
        amount: Double,
        category: ExpenseCategory,
        note: String,
        autoSaveAmount: Double,
        targetGoalId: Long?
    ) {
        viewModelScope.launch {
            repository.addIncome(
                title = title,
                amount = amount,
                category = category,
                note = note,
                autoSaveAmount = autoSaveAmount,
                targetGoalId = targetGoalId
            )
            val msg = if (autoSaveAmount > 0.0) {
                "تم تسجيل الدخل مع ادخار تلقائي ذكي"
            } else {
                "تم تسجيل الدخل بنجاح"
            }
            _feedbackMessage.emit(msg)
        }
    }

    fun addSaving(
        title: String,
        amount: Double,
        category: ExpenseCategory,
        goalId: Long?,
        note: String
    ) {
        viewModelScope.launch {
            repository.addSaving(
                title = title,
                amount = amount,
                category = category,
                goalId = goalId,
                note = note
            )
            _feedbackMessage.emit("رائع! زادت مدخراتك واقتربت من هدفك")
        }
    }

    fun deleteTransaction(tx: FinancialTransaction) {
        viewModelScope.launch {
            repository.deleteTransaction(tx)
            _feedbackMessage.emit("تم حذف العملية")
        }
    }

    fun deleteTemptation(item: ResistedTemptation) {
        viewModelScope.launch {
            repository.deleteTemptation(item)
            _feedbackMessage.emit("تم حذف السجل")
        }
    }

    fun saveGoal(
        id: Long = 0L,
        name: String,
        targetAmount: Double,
        initialSaved: Double,
        preset: GoalPreset,
        note: String,
        makePrimary: Boolean
    ) {
        viewModelScope.launch {
            val isFirstGoal = uiState.value.goals.isEmpty()
            repository.saveGoal(
                goal = SavingsGoal(
                    id = id,
                    name = name,
                    targetAmount = targetAmount,
                    savedAmount = initialSaved,
                    presetKey = preset.key,
                    isPrimary = makePrimary || isFirstGoal,
                    note = note
                ),
                makePrimary = makePrimary || isFirstGoal
            )
            _feedbackMessage.emit(if (id == 0L) "تمت إضافة الهدف «$name»" else "تم تحديث الهدف")
        }
    }

    fun setPrimaryGoal(goalId: Long) {
        viewModelScope.launch {
            repository.setPrimaryGoal(goalId)
            _feedbackMessage.emit("تم تعيينه كهدف رئيسي يحميه التطبيق")
        }
    }

    fun deleteGoal(goal: SavingsGoal) {
        viewModelScope.launch {
            repository.deleteGoal(goal)
            _feedbackMessage.emit("تم حذف الهدف «${goal.name}»")
        }
    }

    fun completeOnboardingSetup(
        currency: String,
        monthlyIncome: Double,
        funPercent: Int,
        goalPreset: GoalPreset?,
        goalName: String,
        goalTarget: Double
    ) {
        viewModelScope.launch {
            repository.updateCurrency(currency)
            repository.updateFunBudgetPercent(funPercent)
            if (monthlyIncome > 0.0) {
                repository.updateMonthlyIncomeTarget(monthlyIncome)
            }
            if (goalPreset != null && goalName.isNotBlank() && goalTarget > 0.0) {
                repository.saveGoal(
                    goal = SavingsGoal(
                        name = goalName.trim(),
                        targetAmount = goalTarget,
                        savedAmount = 0.0,
                        presetKey = goalPreset.key,
                        isPrimary = true
                    ),
                    makePrimary = true
                )
            }
            repository.completeOnboarding()
            _feedbackMessage.emit("أهلاً بك في وفّرها! كل بياناتك محفوظة بأمان بدون إنترنت")
        }
    }

    fun skipOnboarding() {
        viewModelScope.launch {
            repository.completeOnboarding()
        }
    }

    fun updateCurrency(symbol: String) = viewModelScope.launch { repository.updateCurrency(symbol) }
    fun updateFunBudgetPercent(percent: Int) = viewModelScope.launch { repository.updateFunBudgetPercent(percent) }
    fun updateStrictMode(enabled: Boolean) = viewModelScope.launch { repository.updateStrictMode(enabled) }
    fun updatePauseSeconds(seconds: Int) = viewModelScope.launch { repository.updatePauseSeconds(seconds) }
    fun updateMonthlyIncomeTarget(amount: Double) = viewModelScope.launch {
        repository.updateMonthlyIncomeTarget(amount)
        _feedbackMessage.emit("تم تحديث هدف الدخل الشهري")
    }
    fun updatePersonalMotto(motto: String) = viewModelScope.launch {
        repository.updatePersonalMotto(motto)
        _feedbackMessage.emit("تم حفظ رسالتك التحفيزية")
    }
    fun updateThemeMode(mode: ThemeMode) = viewModelScope.launch { repository.updateThemeMode(mode) }

    fun clearAllData() = viewModelScope.launch {
        repository.clearAllData()
        _feedbackMessage.emit("تم مسح جميع البيانات المحلية بنجاح")
    }
}
