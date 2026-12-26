package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.GoalPreset
import com.example.data.preferences.UserSettings
import com.example.domain.FinancialCalculator
import com.example.domain.GuardianWarningAnalysis
import com.example.domain.WarningSeverity
import com.example.ui.theme.CoralTertiary
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldSecondary
import com.example.ui.theme.WarningAmber
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/**
 * The signature Goal-Guardian Interception Dialog.
 * Interrupts every withdrawal/expense attempt to remind the user of their
 * active savings goals, their <10% fun budget rule, and the real delay cost.
 */
@Composable
fun GoalGuardianDialog(
    analysis: GuardianWarningAnalysis,
    settings: UserSettings,
    onDismiss: () -> Unit,
    onCancelAndSave: (divertToGoal: Boolean) -> Unit,
    onConfirmWithdrawal: () -> Unit
) {
    val initialPause = if (settings.guardianStrictMode && !analysis.request.isEssential) {
        settings.pauseSeconds
    } else if (settings.guardianStrictMode) {
        (settings.pauseSeconds / 2).coerceAtMost(4)
    } else {
        0
    }

    var remainingSeconds by remember(analysis) { mutableIntStateOf(initialPause) }

    LaunchedEffect(analysis, initialPause) {
        while (remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds--
        }
    }

    val bannerColor = when (analysis.severity) {
        WarningSeverity.CRITICAL -> CoralTertiary
        WarningSeverity.CAUTION -> WarningAmber
        WarningSeverity.GENTLE -> EmeraldPrimary
    }

    val bannerGradient = when (analysis.severity) {
        WarningSeverity.CRITICAL -> listOf(Color(0xFF9F2F1B), Color(0xFFC84B31))
        WarningSeverity.CAUTION -> listOf(Color(0xFF9E5F06), Color(0xFFD98A1A))
        WarningSeverity.GENTLE -> listOf(Color(0xFF074C38), Color(0xFF0B6B4F))
    }

    val goal = analysis.targetGoal
    val goalProgress = if (goal != null && goal.targetAmount > 0.0) {
        (goal.savedAmount / goal.targetAmount).toFloat().coerceIn(0f, 1f)
    } else 0f
    val animatedGoalProgress by animateFloatAsState(
        targetValue = goalProgress,
        animationSpec = tween(600),
        label = "guardian_goal_progress"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // Dramatic Alert Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(bannerGradient))
                        .padding(start = 20.dp, end = 12.dp, top = 16.dp, bottom = 20.dp)
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .testTag("guardian_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "إغلاق",
                            tint = Color.White
                        )
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 36.dp),
                        horizontalAlignment = Alignment.Start
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.2f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (analysis.severity == WarningSeverity.GENTLE) {
                                        Icons.Filled.Shield
                                    } else {
                                        Icons.Filled.WarningAmber
                                    },
                                    contentDescription = "حارس الأهداف",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "حارس الأهداف",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = analysis.headline,
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "محاولة سحب: ${FinancialCalculator.formatMoney(analysis.request.amount, settings.currencySymbol)} • ${analysis.request.title}",
                            style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                            color = Color.White.copy(alpha = 0.92f)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Main explanatory warning
                    Text(
                        text = analysis.bodyMessage,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    // Impact Stat Pills
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (analysis.estimatedDelayDays != null) {
                            ImpactStatChip(
                                title = "تأخير الهدف",
                                value = "+${analysis.estimatedDelayDays} يوم",
                                accent = CoralTertiary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (analysis.percentOfMonthlyIncome > 0f) {
                            ImpactStatChip(
                                title = "من دخلك الشهري",
                                value = "${analysis.percentOfMonthlyIncome.roundToInt()}%",
                                accent = if (analysis.percentOfMonthlyIncome >= 10f) CoralTertiary else GoldSecondary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        ImpactStatChip(
                            title = "حد التسلية",
                            value = "${analysis.projectedFunPercent.roundToInt()}% / ${analysis.funBudgetLimitPercent}%",
                            accent = if (analysis.willExceedFunLimit) CoralTertiary else EmeraldPrimary,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Active Goal Spotlight Card
                    if (goal != null) {
                        val preset = GoalPreset.fromKey(goal.presetKey)
                        val remaining = (goal.targetAmount - goal.savedAmount).coerceAtLeast(0.0)
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    GoalThumbnail(preset = preset, size = 58.dp)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "هدفك الأهم: ${goal.name}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "المتبقي: ${FinancialCalculator.formatMoney(remaining, settings.currencySymbol)}",
                                            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        if (analysis.percentOfGoalRemaining >= 0.5f) {
                                            Text(
                                                text = "هذا السحب يساوي ${"%.1f".format(analysis.percentOfGoalRemaining)}% من قيمة هدفك!",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = bannerColor
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                LinearProgressIndicator(
                                    progress = { animatedGoalProgress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(CircleShape),
                                    color = EmeraldPrimary,
                                    trackColor = MaterialTheme.colorScheme.surface,
                                    strokeCap = StrokeCap.Round
                                )
                            }
                        }
                    }

                    // Personal Motto Reminder
                    if (settings.personalMotto.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                        ) {
                            Text(
                                text = "«${settings.personalMotto}»",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }

                    // Fun Rule Over-Limit Alert
                    if (analysis.willExceedFunLimit) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer
                        ) {
                            Text(
                                text = "تنبيه قاعدة الـ ${analysis.funBudgetLimitPercent}%: هذا السحب سيتجاوز الميزانية المخصصة للتسلية والكماليات لهذا الشهر!",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    // Big Hero Decision Button: Save instead of spend!
                    Button(
                        onClick = { onCancelAndSave(true) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("guardian_save_instead_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldPrimary,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Savings,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (goal != null) {
                                "تراجع وحوّل المبلغ لـ «${goal.name}»"
                            } else {
                                "تراجع وادّخر هذا المبلغ"
                            },
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    // Cancel without diverting
                    TextButton(
                        onClick = { onCancelAndSave(false) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("guardian_cancel_only_button")
                    ) {
                        Text(
                            text = "ألغِ السحب فقط (أبقِ المبلغ في رصيدي)",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    // Conscious Confirmation Button with Countdown Pause
                    OutlinedButton(
                        onClick = onConfirmWithdrawal,
                        enabled = remainingSeconds == 0,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("guardian_confirm_withdrawal_button"),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            1.dp,
                            if (remainingSeconds == 0) bannerColor.copy(alpha = 0.6f)
                            else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        if (remainingSeconds > 0) {
                            Icon(
                                imageVector = Icons.Filled.HourglassTop,
                                contentDescription = "لحظة تفكير",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "فكّر بهدوء... يتاح التأكيد بعد $remainingSeconds ث",
                                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum")
                            )
                        } else {
                            Text(
                                text = "أحتاجه فعلاً — تأكيد السحب",
                                style = MaterialTheme.typography.labelLarge,
                                color = bannerColor
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ImpactStatChip(
    title: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = accent.copy(alpha = 0.1f)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum"
                ),
                color = accent,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
        }
    }
}
