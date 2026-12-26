package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.FinancialTransaction
import com.example.data.local.SavingsGoal
import com.example.data.model.GoalPreset
import com.example.domain.FinancialCalculator
import com.example.ui.WaffirhaUiState
import com.example.ui.components.AppLocalImage
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.GoalProgressMiniBar
import com.example.ui.components.OfflineStatusPill
import com.example.ui.components.QuickActionTile
import com.example.ui.components.SectionHeader
import com.example.ui.components.TransactionItemCard
import com.example.ui.components.goalPresetImageRes
import com.example.ui.theme.CoralTertiary
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldSecondary
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.SavingTeal
import kotlin.math.roundToInt

@Composable
fun DashboardScreen(
    state: WaffirhaUiState,
    onAddIncome: () -> Unit,
    onAddSaving: (Long?) -> Unit,
    onAddWithdrawal: () -> Unit,
    onOpenGoals: () -> Unit,
    onOpenLedger: () -> Unit,
    onQuickAddGoal: (GoalPreset) -> Unit,
    onDeleteTransaction: (FinancialTransaction) -> Unit,
    modifier: Modifier = Modifier
) {
    val metrics = state.metrics
    val currency = state.settings.currencySymbol
    val funLimitPct = state.settings.funBudgetPercent

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Brand Header Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "وفّرها",
                        style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "خزنتك الذكية لاستعادة الانضباط المالي",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = "حارس الأهداف",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (state.settings.guardianStrictMode) "الحارس نشط" else "تنبيه هادئ",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }

        // Hero Vault Banner Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hero_vault_card"),
                shape = RoundedCornerShape(26.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(216.dp)
                ) {
                    AppLocalImage(
                        resId = R.drawable.img_vault_hero,
                        contentDescription = "خزنة المدخرات",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    // Subtle scrim for razor-sharp contrast
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xFF063829).copy(alpha = 0.72f),
                                        Color(0xFF063829).copy(alpha = 0.45f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "إجمالي المدخرات المحفوظة",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color(0xFFD6F2E7)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = FinancialCalculator.formatMoney(metrics.totalSavedAllTime, currency),
                                    style = MaterialTheme.typography.displayMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            OfflineStatusPill()
                        }

                        // Three Mini Metrics Strip
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.Black.copy(alpha = 0.26f))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            HeroMiniStat(
                                label = "دخل الشهر",
                                value = FinancialCalculator.formatCompact(metrics.monthIncome),
                                accent = Color(0xFF7FF0C0)
                            )
                            HeroMiniStat(
                                label = "صرف الشهر",
                                value = FinancialCalculator.formatCompact(metrics.monthSpent),
                                accent = Color(0xFFFFB4A2)
                            )
                            HeroMiniStat(
                                label = "المتاح للإنفاق",
                                value = FinancialCalculator.formatCompact(metrics.availableCashBalance.coerceAtLeast(0.0)),
                                accent = Color(0xFFF6D27E)
                            )
                        }
                    }
                }
            }
        }

        // Quick Action Trio
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionTile(
                    label = "تسجيل دخل",
                    icon = Icons.Filled.ArrowUpward,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = IncomeGreen,
                    testTag = "quick_add_income",
                    onClick = onAddIncome,
                    modifier = Modifier.weight(1f)
                )
                QuickActionTile(
                    label = "ادخار لهدف",
                    icon = Icons.Filled.Savings,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    testTag = "quick_add_saving",
                    onClick = { onAddSaving(metrics.primaryGoal?.id) },
                    modifier = Modifier.weight(1f)
                )
                QuickActionTile(
                    label = "سحب / مصروف",
                    icon = Icons.Filled.ArrowDownward,
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = CoralTertiary,
                    testTag = "quick_add_withdrawal",
                    onClick = onAddWithdrawal,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Signature <10% Fun Spending Rule Gauge Card
        item {
            FunBudgetRuleCard(
                funSpent = metrics.monthFunSpent,
                funPercent = metrics.funSpendingPercent,
                limitPercent = funLimitPct,
                limitAmount = metrics.funBudgetLimitAmount,
                isOverLimit = metrics.isOverFunLimit,
                currency = currency
            )
        }

        // Resisted Temptations Victory Banner (if any)
        if (metrics.resistedCount > 0) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("victory_banner"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.78f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(GoldSecondary.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = "إنجاز",
                                tint = GoldSecondary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "قاومت ${metrics.resistedCount} عملية سحب غير ضرورية!",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = "وفّرت بذلك ${FinancialCalculator.formatMoney(metrics.totalResistedAmount, currency)} بدلاً من إنفاقها.",
                                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }
        }

        // Primary Goal Spotlight or Quick Car/Bike Preset Starter
        item {
            SectionHeader(
                title = "الهدف المحمي حالياً",
                actionLabel = "كل الأهداف",
                onActionClick = onOpenGoals
            )
            Spacer(modifier = Modifier.height(8.dp))
            val primaryGoal = metrics.primaryGoal
            if (primaryGoal != null) {
                PrimaryGoalSpotlightCard(
                    goal = primaryGoal,
                    currency = currency,
                    onDeposit = { onAddSaving(primaryGoal.id) },
                    onOpenAll = onOpenGoals
                )
            } else {
                NoGoalPresetsCard(
                    onPickCar = { onQuickAddGoal(GoalPreset.CAR) },
                    onPickBike = { onQuickAddGoal(GoalPreset.BIKE) },
                    onPickCustom = { onQuickAddGoal(GoalPreset.CUSTOM) }
                )
            }
        }

        // Recent Transactions
        item {
            SectionHeader(
                title = "آخر الحركات المالية",
                actionLabel = if (state.transactions.isNotEmpty()) "السجل الكامل" else null,
                onActionClick = if (state.transactions.isNotEmpty()) onOpenLedger else null
            )
        }

        if (state.transactions.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    EmptyStatePanel(
                        title = "ابدأ رحلة الادخار اليوم",
                        subtitle = "سجّل راتبك أو دخلك الأول، وسيقوم التطبيق بحماية أهدافك وتحذيرك تلقائياً قبل أي سحب.",
                        action = {
                            Button(
                                onClick = onAddIncome,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.testTag("empty_add_income_button")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("سجّل دخلك الأول")
                            }
                        }
                    )
                }
            }
        } else {
            items(state.transactions.take(5), key = { it.id }) { tx ->
                TransactionItemCard(
                    transaction = tx,
                    currency = currency,
                    onDelete = { onDeleteTransaction(tx) }
                )
            }
        }
    }
}

@Composable
private fun HeroMiniStat(
    label: String,
    value: String,
    accent: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.78f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum"
            ),
            color = accent
        )
    }
}

@Composable
private fun FunBudgetRuleCard(
    funSpent: Double,
    funPercent: Float,
    limitPercent: Int,
    limitAmount: Double,
    isOverLimit: Boolean,
    currency: String
) {
    val barTarget = (funPercent / limitPercent.coerceAtLeast(1)).coerceIn(0f, 1f)
    val animatedBar by animateFloatAsState(
        targetValue = barTarget,
        animationSpec = tween(550),
        label = "fun_rule_bar"
    )
    val accent = if (isOverLimit) CoralTertiary else EmeraldPrimary

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("fun_rule_card"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = if (isOverLimit) BorderStroke(1.2.dp, CoralTertiary.copy(alpha = 0.45f)) else null
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (isOverLimit) Icons.Filled.WarningAmber else Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "قاعدة الـ $limitPercent% للتسلية والشيبس",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isOverLimit) {
                                "انتبه! تجاوزت حدّك الاقتصادي هذا الشهر"
                            } else {
                                "ممتاز! أنت ضمن أسلوبك الاقتصادي الأصلي"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isOverLimit) CoralTertiary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = accent.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = "${funPercent.roundToInt()}%",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = accent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            LinearProgressIndicator(
                progress = { animatedBar },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(CircleShape),
                color = accent,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                strokeCap = StrokeCap.Round
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "صرف التسلية: ${FinancialCalculator.formatMoney(funSpent, currency)}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = if (limitAmount > 0.0) {
                        "الحد الأقصى: ${FinancialCalculator.formatMoney(limitAmount, currency)}"
                    } else {
                        "سجّل دخلك ليُحسب الحد"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun PrimaryGoalSpotlightCard(
    goal: SavingsGoal,
    currency: String,
    onDeposit: () -> Unit,
    onOpenAll: () -> Unit
) {
    val preset = GoalPreset.fromKey(goal.presetKey)
    val bannerRes = goalPresetImageRes(preset)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenAll),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            if (bannerRes != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 8f)
                ) {
                    AppLocalImage(
                        resId = bannerRes,
                        contentDescription = goal.name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color.Black.copy(alpha = 0.55f),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "محمي بحارس الأهداف",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GoalProgressMiniBar(goal = goal, currency = currency)
                val remaining = (goal.targetAmount - goal.savedAmount).coerceAtLeast(0.0)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (remaining > 0.0) {
                            "المتبقي: ${FinancialCalculator.formatMoney(remaining, currency)}"
                        } else {
                            "مبروك! حققت هذا الهدف بالكامل"
                        },
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = if (remaining > 0.0) MaterialTheme.colorScheme.onSurfaceVariant else IncomeGreen
                    )
                    Button(
                        onClick = onDeposit,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SavingTeal, contentColor = Color.White),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("spotlight_deposit_button")
                    ) {
                        Text("ادّخر الآن", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun NoGoalPresetsCard(
    onPickCar: () -> Unit,
    onPickBike: () -> Unit,
    onPickCustom: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "اختر هدفاً يذكّرك التطبيق به عند كل سحب",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PresetMiniCard(
                    title = "سيارة",
                    imageRes = R.drawable.img_goal_car,
                    onClick = onPickCar,
                    modifier = Modifier.weight(1f)
                )
                PresetMiniCard(
                    title = "دراجة",
                    imageRes = R.drawable.img_goal_bike,
                    onClick = onPickBike,
                    modifier = Modifier.weight(1f)
                )
            }
            Button(
                onClick = onPickCustom,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("إنشاء هدف مخصص")
            }
        }
    }
}

@Composable
private fun PresetMiniCard(
    title: String,
    imageRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
    ) {
        Column {
            AppLocalImage(
                resId = imageRes,
                contentDescription = title,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
            )
            Text(
                text = "هدف: $title",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
            )
        }
    }
}
