package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.CategoryBreakdown
import com.example.domain.FinancialCalculator
import com.example.domain.MonthSummary
import com.example.ui.WaffirhaUiState
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.categoryColor
import com.example.ui.theme.CoralTertiary
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldSecondary
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.SavingTeal
import kotlin.math.roundToInt

@Composable
fun InsightsScreen(
    state: WaffirhaUiState,
    modifier: Modifier = Modifier
) {
    val metrics = state.metrics
    val currency = state.settings.currencySymbol

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "التحليل والعادات المالية",
                    style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "تقييم فوري لمدى عودتك لأسلوبك الاقتصادي",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Frugal Discipline Score Ring Card
        item {
            DisciplineScoreCard(
                score = metrics.disciplineScore,
                savingsRate = metrics.savingsRatePercent,
                funPercent = metrics.funSpendingPercent,
                funLimit = state.settings.funBudgetPercent,
                resistedCount = metrics.resistedCount
            )
        }

        // Smart Arabic Coaching Tip Card
        item {
            val coachingText = when {
                state.transactions.isEmpty() ->
                    "ابدأ بتسجيل راتبك الأول وأي صرفية حتى لو كانت صغيرة مثل الشيبس أو القهوة، لتظهر لك صورة حقيقية ومقنعة عن أين تذهب أموالك."
                metrics.isOverFunLimit ->
                    "صرفك على التسلية وصل إلى ${metrics.funSpendingPercent.roundToInt()}% وهو أعلى من حدّك الاقتصادي (${state.settings.funBudgetPercent}%). فعّل الحارس الصارم وحاول التراجع عن أول عمليتي صرف ثانويتين هذا الأسبوع."
                metrics.savingsRatePercent >= 50f ->
                    "أداء مذهل! تدّخر أكثر من نصف دخلك وتحافظ على صرف التسلية ضمن الحدود الآمنة. استمر بهذا الزخم لتصل لأهدافك أسرع مما تتوقع."
                metrics.monthIncome > 0.0 && metrics.monthSaved == 0.0 ->
                    "استلمت دخلاً هذا الشهر ولم تدّخر منه بعد. جرّب استخدام ميزة «التقسيم الذكي التلقائي» أو حوّل مبلغاً الآن إلى هدفك الرئيسي."
                else ->
                    "أنت على الطريق الصحيح! التزم بقاعدة الـ ${state.settings.funBudgetPercent}% للتسلية واجعل كل تراجع عن سحب غير ضروري يُحوَّل مباشرةً لهدفك."
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lightbulb,
                        contentDescription = null,
                        tint = GoldSecondary,
                        modifier = Modifier.size(24.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "خلاصة الانضباط",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = coachingText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
        }

        // 6-Month Comparison Bar Chart
        item {
            MonthlyComparisonChartCard(
                months = metrics.lastSixMonths,
                currency = currency
            )
        }

        // Expense Category Donut Breakdown
        item {
            if (metrics.categoryBreakdown.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    EmptyStatePanel(
                        title = "لا توجد مصاريف هذا الشهر",
                        subtitle = "رائع! أو عند تسجيل أول سحب ستظهر هنا خريطة دقيقة لتوزيع مصاريفك."
                    )
                }
            } else {
                CategoryBreakdownCard(
                    breakdown = metrics.categoryBreakdown,
                    totalSpent = metrics.monthSpent,
                    currency = currency
                )
            }
        }
    }
}

@Composable
private fun DisciplineScoreCard(
    score: Int,
    savingsRate: Float,
    funPercent: Float,
    funLimit: Int,
    resistedCount: Int
) {
    val animatedSweep by animateFloatAsState(
        targetValue = (score / 100f) * 360f,
        animationSpec = tween(750),
        label = "discipline_sweep"
    )
    val accent = when {
        score >= 75 -> IncomeGreen
        score >= 45 -> GoldSecondary
        else -> CoralTertiary
    }
    val gradeLabel = when {
        score == 0 -> "بانتظار البيانات"
        score >= 80 -> "اقتصادي متميز"
        score >= 60 -> "منضبط جداً"
        score >= 40 -> "جيد ويحتاج تركيزاً"
        else -> "انتبه لصرفك"
    }
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(116.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = 12.dp.toPx()
                    drawArc(
                        color = trackColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(stroke / 2, stroke / 2),
                        size = Size(size.width - stroke, size.height - stroke),
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = accent,
                        startAngle = -90f,
                        sweepAngle = animatedSweep,
                        useCenter = false,
                        topLeft = Offset(stroke / 2, stroke / 2),
                        size = Size(size.width - stroke, size.height - stroke),
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$score",
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = accent
                    )
                    Text(
                        text = "من 100",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.width(18.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "مؤشر الانضباط المالي",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = accent.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = gradeLabel,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = accent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = "معدل الادخار: ${savingsRate.roundToInt()}%",
                    style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "نسبة التسلية: ${funPercent.roundToInt()}% (الحد $funLimit%)",
                    style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "سحوبات تراجعت عنها: $resistedCount",
                    style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun MonthlyComparisonChartCard(
    months: List<MonthSummary>,
    currency: String
) {
    val maxVal = months.maxOfOrNull { maxOf(it.income, it.saved, it.spent) } ?: 0.0
    val safeMax = if (maxVal <= 0.0) 1.0 else maxVal
    val incomeColor = IncomeGreen
    val savingColor = SavingTeal
    val spentColor = CoralTertiary
    val gridColor = MaterialTheme.colorScheme.outlineVariant

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "الدخل مقابل الادخار والصرف (آخر 6 أشهر)",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                LegendDot("الدخل", incomeColor)
                LegendDot("الادخار", savingColor)
                LegendDot("السحب", spentColor)
            }
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
            ) {
                val baseY = size.height - 6.dp.toPx()
                val usableHeight = size.height - 16.dp.toPx()
                // Baseline + mid guide
                drawLine(gridColor, Offset(0f, baseY), Offset(size.width, baseY), strokeWidth = 1.dp.toPx())
                drawLine(gridColor.copy(alpha = 0.5f), Offset(0f, baseY - usableHeight * 0.5f), Offset(size.width, baseY - usableHeight * 0.5f), strokeWidth = 1.dp.toPx())

                if (months.isNotEmpty()) {
                    val slotW = size.width / months.size
                    val barW = (slotW * 0.22f).coerceAtMost(14.dp.toPx())
                    val gap = 2.dp.toPx()
                    months.forEachIndexed { idx, m ->
                        val centerX = slotW * idx + slotW / 2f
                        val hIncome = ((m.income / safeMax) * usableHeight).toFloat()
                        val hSaved = ((m.saved / safeMax) * usableHeight).toFloat()
                        val hSpent = ((m.spent / safeMax) * usableHeight).toFloat()
                        val r = CornerRadius(4.dp.toPx(), 4.dp.toPx())

                        if (hIncome > 1f) {
                            drawRoundRect(incomeColor, Offset(centerX - barW * 1.5f - gap, baseY - hIncome), Size(barW, hIncome), r)
                        }
                        if (hSaved > 1f) {
                            drawRoundRect(savingColor, Offset(centerX - barW * 0.5f, baseY - hSaved), Size(barW, hSaved), r)
                        }
                        if (hSpent > 1f) {
                            drawRoundRect(spentColor, Offset(centerX + barW * 0.5f + gap, baseY - hSpent), Size(barW, hSpent), r)
                        }
                    }
                }
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                months.forEach { m ->
                    Text(
                        text = m.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                        maxLines = 1
                    )
                }
            }
            if (maxVal > 0.0) {
                Text(
                    text = "أعلى قيمة شهرية: ${FinancialCalculator.formatMoney(maxVal, currency)}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun CategoryBreakdownCard(
    breakdown: List<CategoryBreakdown>,
    totalSpent: Double,
    currency: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(
                text = "توزيع سحوبات هذا الشهر",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(126.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stroke = 20.dp.toPx()
                        var startAngle = -90f
                        breakdown.forEach { item ->
                            val sweep = (item.percentage / 100f) * 360f
                            drawArc(
                                color = categoryColor(item.category),
                                startAngle = startAngle,
                                sweepAngle = (sweep - 2f).coerceAtLeast(1f),
                                useCenter = false,
                                topLeft = Offset(stroke / 2, stroke / 2),
                                size = Size(size.width - stroke, size.height - stroke),
                                style = Stroke(width = stroke, cap = StrokeCap.Butt)
                            )
                            startAngle += sweep
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = FinancialCalculator.formatCompact(totalSpent),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = currency,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    breakdown.take(5).forEach { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(categoryColor(item.category))
                                )
                                Text(
                                    text = item.category.labelAr,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                            }
                            Text(
                                text = "${item.percentage.roundToInt()}%",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
