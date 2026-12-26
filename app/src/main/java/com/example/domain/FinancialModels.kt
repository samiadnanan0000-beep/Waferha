package com.example.domain

import com.example.data.local.FinancialTransaction
import com.example.data.local.ResistedTemptation
import com.example.data.local.SavingsGoal
import com.example.data.model.ExpenseCategory
import com.example.data.model.TransactionType
import com.example.data.preferences.UserSettings
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.roundToInt

data class MonthSummary(
    val label: String,
    val yearMonthKey: Int,
    val income: Double,
    val saved: Double,
    val spent: Double
)

data class CategoryBreakdown(
    val category: ExpenseCategory,
    val amount: Double,
    val percentage: Float
)

data class PendingWithdrawalRequest(
    val title: String,
    val amount: Double,
    val category: ExpenseCategory,
    val isEssential: Boolean,
    val note: String
)

data class GuardianWarningAnalysis(
    val request: PendingWithdrawalRequest,
    val targetGoal: SavingsGoal?,
    val percentOfGoalRemaining: Float,
    val estimatedDelayDays: Int?,
    val percentOfMonthlyIncome: Float,
    val currentFunSpentThisMonth: Double,
    val projectedFunPercent: Float,
    val funBudgetLimitPercent: Int,
    val willExceedFunLimit: Boolean,
    val equivalentSnacksCount: Int,
    val severity: WarningSeverity,
    val headline: String,
    val bodyMessage: String
)

enum class WarningSeverity {
    GENTLE,
    CAUTION,
    CRITICAL
}

data class DashboardMetrics(
    val totalIncomeAllTime: Double = 0.0,
    val totalSavedAllTime: Double = 0.0,
    val totalSpentAllTime: Double = 0.0,
    val availableCashBalance: Double = 0.0,
    val monthIncome: Double = 0.0,
    val monthSaved: Double = 0.0,
    val monthSpent: Double = 0.0,
    val monthFunSpent: Double = 0.0,
    val monthEssentialSpent: Double = 0.0,
    val savingsRatePercent: Float = 0f,
    val funSpendingPercent: Float = 0f,
    val funBudgetLimitAmount: Double = 0.0,
    val isOverFunLimit: Boolean = false,
    val totalResistedAmount: Double = 0.0,
    val resistedCount: Int = 0,
    val primaryGoal: SavingsGoal? = null,
    val totalGoalSaved: Double = 0.0,
    val totalGoalTarget: Double = 0.0,
    val disciplineScore: Int = 0,
    val lastSixMonths: List<MonthSummary> = emptyList(),
    val categoryBreakdown: List<CategoryBreakdown> = emptyList()
)

object FinancialCalculator {

    private val numberFormat = DecimalFormat("#,##0.##", DecimalFormatSymbols(Locale.US))
    private val wholeNumberFormat = DecimalFormat("#,##0", DecimalFormatSymbols(Locale.US))
    private val dateFormat = SimpleDateFormat("dd MMM yyyy • HH:mm", Locale.forLanguageTag("ar"))
    private val shortDateFormat = SimpleDateFormat("dd MMM", Locale.forLanguageTag("ar"))
    private val monthNamesAr = arrayOf(
        "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
        "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
    )

    fun formatMoney(amount: Double, currency: String): String {
        val clean = if (kotlin.math.abs(amount - amount.roundToInt()) < 0.01) {
            wholeNumberFormat.format(amount)
        } else {
            numberFormat.format(amount)
        }
        return "$clean $currency"
    }

    fun formatCompact(amount: Double): String {
        return when {
            amount >= 1_000_000 -> "${numberFormat.format(amount / 1_000_000.0)}م"
            amount >= 10_000 -> "${numberFormat.format(amount / 1_000.0)}ألف"
            else -> wholeNumberFormat.format(amount)
        }
    }

    fun formatDateTime(timestamp: Long): String = dateFormat.format(Date(timestamp))
    fun formatShortDate(timestamp: Long): String = shortDateFormat.format(Date(timestamp))

    private fun monthKey(timestamp: Long): Int {
        val cal = Calendar.getInstance().apply { timeInMillis = timestamp }
        return cal.get(Calendar.YEAR) * 100 + cal.get(Calendar.MONTH)
    }

    fun computeMetrics(
        transactions: List<FinancialTransaction>,
        goals: List<SavingsGoal>,
        temptations: List<ResistedTemptation>,
        settings: UserSettings
    ): DashboardMetrics {
        val nowKey = monthKey(System.currentTimeMillis())

        var totalIncome = 0.0
        var totalSaved = 0.0
        var totalSpent = 0.0
        var monthIncome = 0.0
        var monthSaved = 0.0
        var monthSpent = 0.0
        var monthFunSpent = 0.0
        var monthEssentialSpent = 0.0

        val categoryTotals = mutableMapOf<ExpenseCategory, Double>()

        for (tx in transactions) {
            val isThisMonth = monthKey(tx.timestamp) == nowKey
            when (TransactionType.fromKey(tx.type)) {
                TransactionType.INCOME -> {
                    totalIncome += tx.amount
                    if (isThisMonth) monthIncome += tx.amount
                }
                TransactionType.SAVING -> {
                    totalSaved += tx.amount
                    if (isThisMonth) monthSaved += tx.amount
                }
                TransactionType.WITHDRAWAL -> {
                    totalSpent += tx.amount
                    if (isThisMonth) {
                        monthSpent += tx.amount
                        if (tx.isEssential) {
                            monthEssentialSpent += tx.amount
                        } else {
                            monthFunSpent += tx.amount
                        }
                        val cat = ExpenseCategory.fromKey(tx.category)
                        categoryTotals[cat] = (categoryTotals[cat] ?: 0.0) + tx.amount
                    }
                }
            }
        }

        val referenceIncome = if (monthIncome > 0.0) monthIncome else settings.monthlyIncomeTarget
        val savingsRate = if (referenceIncome > 0.0) {
            ((monthSaved / referenceIncome) * 100.0).toFloat().coerceIn(0f, 100f)
        } else 0f

        val funLimitAmount = referenceIncome * (settings.funBudgetPercent / 100.0)
        val funSpendingPct = if (referenceIncome > 0.0) {
            ((monthFunSpent / referenceIncome) * 100.0).toFloat()
        } else 0f

        val isOverFun = if (referenceIncome > 0.0) {
            monthFunSpent > funLimitAmount
        } else monthFunSpent > 0.0

        val primaryGoal = goals.firstOrNull { it.isPrimary } ?: goals.firstOrNull()
        val totalGoalSaved = goals.sumOf { it.savedAmount }
        val totalGoalTarget = goals.sumOf { it.targetAmount }
        val totalResisted = temptations.sumOf { it.amount }

        // Discipline score (0..100)
        val disciplineScore = if (transactions.isEmpty() && temptations.isEmpty()) {
            0
        } else {
            val savingPoints = (savingsRate / 50f * 45f).coerceIn(0f, 45f)
            val funRulePoints = if (referenceIncome <= 0.0 && monthFunSpent == 0.0) {
                35f
            } else if (funSpendingPct <= settings.funBudgetPercent) {
                40f
            } else {
                val excess = (funSpendingPct - settings.funBudgetPercent).coerceAtMost(40f)
                (40f - excess).coerceAtLeast(0f)
            }
            val resistBonus = (temptations.size * 5f).coerceAtMost(15f)
            (savingPoints + funRulePoints + resistBonus).roundToInt().coerceIn(0, 100)
        }

        // Last 6 months summaries
        val lastSix = mutableListOf<MonthSummary>()
        val cal = Calendar.getInstance()
        for (i in 5 downTo 0) {
            val mCal = (cal.clone() as Calendar).apply {
                set(Calendar.DAY_OF_MONTH, 1)
                add(Calendar.MONTH, -i)
            }
            val key = mCal.get(Calendar.YEAR) * 100 + mCal.get(Calendar.MONTH)
            val label = monthNamesAr[mCal.get(Calendar.MONTH)]
            val monthTxs = transactions.filter { monthKey(it.timestamp) == key }
            lastSix.add(
                MonthSummary(
                    label = label,
                    yearMonthKey = key,
                    income = monthTxs.filter { it.type == TransactionType.INCOME.key }.sumOf { it.amount },
                    saved = monthTxs.filter { it.type == TransactionType.SAVING.key }.sumOf { it.amount },
                    spent = monthTxs.filter { it.type == TransactionType.WITHDRAWAL.key }.sumOf { it.amount }
                )
            )
        }

        val breakdown = if (monthSpent > 0.0) {
            categoryTotals.entries
                .sortedByDescending { it.value }
                .map { (cat, amt) ->
                    CategoryBreakdown(
                        category = cat,
                        amount = amt,
                        percentage = ((amt / monthSpent) * 100.0).toFloat()
                    )
                }
        } else {
            emptyList()
        }

        val cashBalance = totalIncome - totalSaved - totalSpent

        return DashboardMetrics(
            totalIncomeAllTime = totalIncome,
            totalSavedAllTime = totalSaved,
            totalSpentAllTime = totalSpent,
            availableCashBalance = cashBalance,
            monthIncome = monthIncome,
            monthSaved = monthSaved,
            monthSpent = monthSpent,
            monthFunSpent = monthFunSpent,
            monthEssentialSpent = monthEssentialSpent,
            savingsRatePercent = savingsRate,
            funSpendingPercent = funSpendingPct,
            funBudgetLimitAmount = funLimitAmount,
            isOverFunLimit = isOverFun,
            totalResistedAmount = totalResisted,
            resistedCount = temptations.size,
            primaryGoal = primaryGoal,
            totalGoalSaved = totalGoalSaved,
            totalGoalTarget = totalGoalTarget,
            disciplineScore = disciplineScore,
            lastSixMonths = lastSix,
            categoryBreakdown = breakdown
        )
    }

    fun analyzeWithdrawal(
        request: PendingWithdrawalRequest,
        metrics: DashboardMetrics,
        settings: UserSettings
    ): GuardianWarningAnalysis {
        val goal = metrics.primaryGoal
        val remaining = goal?.let { (it.targetAmount - it.savedAmount).coerceAtLeast(0.0) } ?: 0.0
        val pctOfGoal = if (goal != null && goal.targetAmount > 0.0) {
            ((request.amount / goal.targetAmount) * 100.0).toFloat()
        } else 0f

        val referenceIncome = if (metrics.monthIncome > 0.0) metrics.monthIncome else settings.monthlyIncomeTarget
        val pctOfIncome = if (referenceIncome > 0.0) {
            ((request.amount / referenceIncome) * 100.0).toFloat()
        } else 0f

        val dailySavingPace = if (metrics.monthSaved > 0.0) {
            metrics.monthSaved / 30.0
        } else if (referenceIncome > 0.0) {
            (referenceIncome * 0.5) / 30.0
        } else 0.0

        val delayDays = if (dailySavingPace > 0.0 && !request.isEssential) {
            ceil(request.amount / dailySavingPace).toInt().coerceAtLeast(1)
        } else null

        val projectedFunTotal = metrics.monthFunSpent + if (request.isEssential) 0.0 else request.amount
        val projectedFunPct = if (referenceIncome > 0.0) {
            ((projectedFunTotal / referenceIncome) * 100.0).toFloat()
        } else 0f

        val willExceedFun = !request.isEssential &&
            referenceIncome > 0.0 &&
            projectedFunPct > settings.funBudgetPercent

        val severity = when {
            !request.isEssential && (willExceedFun || pctOfGoal >= 2f || pctOfIncome >= 10f) -> WarningSeverity.CRITICAL
            !request.isEssential || pctOfIncome >= 15f -> WarningSeverity.CAUTION
            else -> WarningSeverity.GENTLE
        }

        val headline = when (severity) {
            WarningSeverity.CRITICAL -> when {
                goal != null -> "توقّف! هدفك «${goal.name}» ينتظرك"
                willExceedFun -> "تحذير! تجاوزت قاعدة الـ ${settings.funBudgetPercent}%"
                else -> "مهلاً! هل تستحق هذه الصرفية؟"
            }
            WarningSeverity.CAUTION -> when {
                goal != null -> "تذكير سريع بهدفك «${goal.name}»"
                else -> "فكّر قبل أن تصرف هذا المبلغ"
            }
            WarningSeverity.GENTLE -> "تأكيد مصروف أساسي"
        }

        val body = buildString {
            if (!request.isEssential) {
                append("صنّفت هذا السحب كمصروف ثانوي / تسلية. ")
            } else {
                append("هذا السحب مُسجّل كمصروف أساسي. ")
            }
            if (goal != null && remaining > 0.0) {
                append("المتبقي للوصول إلى «${goal.name}» هو ${formatMoney(remaining, settings.currencySymbol)}. ")
                if (delayDays != null) {
                    append("صرف هذا المبلغ قد يؤخّر تحقيق هدفك نحو $delayDays يوم تقريباً.")
                }
            } else if (willExceedFun) {
                append("بهذا السحب ستصل مصاريف التسلية إلى ${projectedFunPct.roundToInt()}% من دخلك، متجاوزةً حدّك الاقتصادي (${settings.funBudgetPercent}%).")
            } else {
                append("كل مبلغ تحفظه اليوم يقرّبك خطوة حقيقية من الاستقرار المالي.")
            }
        }

        return GuardianWarningAnalysis(
            request = request,
            targetGoal = goal,
            percentOfGoalRemaining = pctOfGoal,
            estimatedDelayDays = delayDays,
            percentOfMonthlyIncome = pctOfIncome,
            currentFunSpentThisMonth = metrics.monthFunSpent,
            projectedFunPercent = projectedFunPct,
            funBudgetLimitPercent = settings.funBudgetPercent,
            willExceedFunLimit = willExceedFun,
            equivalentSnacksCount = (request.amount / 10.0).roundToInt(),
            severity = severity,
            headline = headline,
            bodyMessage = body
        )
    }
}
