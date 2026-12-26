package com.example.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "waffirha_settings")

enum class ThemeMode(val key: String, val labelAr: String) {
    SYSTEM("SYSTEM", "تلقائي"),
    LIGHT("LIGHT", "فاتح"),
    DARK("DARK", "داكن");

    companion object {
        fun fromKey(key: String): ThemeMode =
            entries.firstOrNull { it.key == key } ?: SYSTEM
    }
}

data class UserSettings(
    val currencySymbol: String = "ر.س",
    val funBudgetPercent: Int = 10,
    val guardianStrictMode: Boolean = true,
    val pauseSeconds: Int = 8,
    val monthlyIncomeTarget: Double = 0.0,
    val personalMotto: String = "تذكّر أيامك الاقتصادية: 90% لمستقبلك وأقل من 10% للتسلية فقط",
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val hasCompletedOnboarding: Boolean = false
)

class UserPreferences(private val context: Context) {

    private object Keys {
        val CURRENCY = stringPreferencesKey("currency_symbol")
        val FUN_PERCENT = intPreferencesKey("fun_budget_percent")
        val STRICT_MODE = booleanPreferencesKey("guardian_strict_mode")
        val PAUSE_SECONDS = intPreferencesKey("pause_seconds")
        val INCOME_TARGET = doublePreferencesKey("monthly_income_target")
        val MOTTO = stringPreferencesKey("personal_motto")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
    }

    val settings: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            currencySymbol = prefs[Keys.CURRENCY] ?: "ر.س",
            funBudgetPercent = prefs[Keys.FUN_PERCENT] ?: 10,
            guardianStrictMode = prefs[Keys.STRICT_MODE] ?: true,
            pauseSeconds = prefs[Keys.PAUSE_SECONDS] ?: 8,
            monthlyIncomeTarget = prefs[Keys.INCOME_TARGET] ?: 0.0,
            personalMotto = prefs[Keys.MOTTO]
                ?: "تذكّر أيامك الاقتصادية: 90% لمستقبلك وأقل من 10% للتسلية فقط",
            themeMode = ThemeMode.fromKey(prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.key),
            hasCompletedOnboarding = prefs[Keys.ONBOARDING_DONE] ?: false
        )
    }

    suspend fun setCurrency(symbol: String) {
        context.dataStore.edit { it[Keys.CURRENCY] = symbol }
    }

    suspend fun setFunBudgetPercent(percent: Int) {
        context.dataStore.edit { it[Keys.FUN_PERCENT] = percent.coerceIn(5, 35) }
    }

    suspend fun setGuardianStrictMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.STRICT_MODE] = enabled }
    }

    suspend fun setPauseSeconds(seconds: Int) {
        context.dataStore.edit { it[Keys.PAUSE_SECONDS] = seconds.coerceIn(0, 20) }
    }

    suspend fun setMonthlyIncomeTarget(amount: Double) {
        context.dataStore.edit { it[Keys.INCOME_TARGET] = amount.coerceAtLeast(0.0) }
    }

    suspend fun setPersonalMotto(motto: String) {
        context.dataStore.edit { it[Keys.MOTTO] = motto.trim() }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.key }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDING_DONE] = completed }
    }
}
