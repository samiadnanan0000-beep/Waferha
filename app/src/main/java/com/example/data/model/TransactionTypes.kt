package com.example.data.model

enum class TransactionType(val key: String, val labelAr: String) {
    INCOME("INCOME", "دخل"),
    SAVING("SAVING", "ادخار"),
    WITHDRAWAL("WITHDRAWAL", "سحب / مصروف");

    companion object {
        fun fromKey(key: String): TransactionType =
            entries.firstOrNull { it.key == key } ?: WITHDRAWAL
    }
}

enum class ExpenseCategory(
    val key: String,
    val labelAr: String,
    val isFunByDefault: Boolean
) {
    SALARY("SALARY", "راتب شهري", false),
    SIDE_INCOME("SIDE_INCOME", "دخل إضافي", false),
    GIFT("GIFT", "مكافأة / هدية", false),
    GOAL_SAVING("GOAL_SAVING", "ادخار لهدف", false),
    EMERGENCY_SAVING("EMERGENCY_SAVING", "صندوق طوارئ", false),
    ESSENTIAL("ESSENTIAL", "ضروريات وأساسيات", false),
    BILLS("BILLS", "فواتير والتزامات", false),
    TRANSPORT("TRANSPORT", "مواصلات ووقود", false),
    GROCERIES("GROCERIES", "بقالة وطعام أساسي", false),
    FUN_SNACKS("FUN_SNACKS", "شيبس وتسالي جانبية", true),
    CAFE_FOOD("CAFE_FOOD", "مطاعم ومقاهي", true),
    ENTERTAINMENT("ENTERTAINMENT", "ترفيه واشتراكات", true),
    SHOPPING("SHOPPING", "تسوق غير ضروري", true),
    OTHER("OTHER", "مصاريف أخرى", true);

    companion object {
        fun fromKey(key: String): ExpenseCategory =
            entries.firstOrNull { it.key == key } ?: OTHER

        val incomeCategories = listOf(SALARY, SIDE_INCOME, GIFT)
        val savingCategories = listOf(GOAL_SAVING, EMERGENCY_SAVING)
        val withdrawalCategories = listOf(
            FUN_SNACKS,
            CAFE_FOOD,
            SHOPPING,
            ENTERTAINMENT,
            ESSENTIAL,
            GROCERIES,
            TRANSPORT,
            BILLS,
            OTHER
        )
    }
}

enum class GoalPreset(
    val key: String,
    val labelAr: String,
    val suggestedAmount: Double
) {
    CAR("CAR", "سيارة", 80000.0),
    BIKE("BIKE", "دراجة", 12000.0),
    EMERGENCY("EMERGENCY", "صندوق طوارئ", 15000.0),
    LAPTOP("LAPTOP", "حاسوب / جهاز", 5000.0),
    TRAVEL("TRAVEL", "رحلة سفر", 8000.0),
    HOME("HOME", "منزل / أثاث", 50000.0),
    PROJECT("PROJECT", "مشروع خاص", 25000.0),
    CUSTOM("CUSTOM", "هدف مخصص", 3000.0);

    companion object {
        fun fromKey(key: String): GoalPreset =
            entries.firstOrNull { it.key == key } ?: CUSTOM
    }
}

data class CurrencyOption(val symbol: String, val labelAr: String)

val SUPPORTED_CURRENCIES = listOf(
    CurrencyOption("ر.س", "ريال سعودي"),
    CurrencyOption("د.إ", "درهم إماراتي"),
    CurrencyOption("د.ك", "دينار كويتي"),
    CurrencyOption("ج.م", "جنيه مصري"),
    CurrencyOption("د.أ", "دينار أردني"),
    CurrencyOption("د.ع", "دينار عراقي"),
    CurrencyOption("د.م", "درهم مغربي"),
    CurrencyOption("$", "دولار أمريكي"),
    CurrencyOption("€", "يورو")
)
