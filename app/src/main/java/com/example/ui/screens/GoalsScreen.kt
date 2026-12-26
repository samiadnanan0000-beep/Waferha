package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.SavingsGoal
import com.example.data.model.GoalPreset
import com.example.domain.FinancialCalculator
import com.example.ui.WaffirhaUiState
import com.example.ui.components.AppLocalImage
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.GoalProgressMiniBar
import com.example.ui.components.goalPresetIcon
import com.example.ui.components.goalPresetImageRes
import com.example.ui.theme.GoldSecondary
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.SavingTeal

@Composable
fun GoalsScreen(
    state: WaffirhaUiState,
    onAddGoal: (GoalPreset) -> Unit,
    onEditGoal: (SavingsGoal) -> Unit,
    onDepositToGoal: (Long) -> Unit,
    onSetPrimary: (Long) -> Unit,
    onDeleteGoal: (SavingsGoal) -> Unit,
    modifier: Modifier = Modifier
) {
    val currency = state.settings.currencySymbol
    val totalSaved = state.metrics.totalGoalSaved
    val totalTarget = state.metrics.totalGoalTarget
    val overallProgress = if (totalTarget > 0.0) (totalSaved / totalTarget).toFloat().coerceIn(0f, 1f) else 0f

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = "أهدافي الادخارية",
                    style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "كل هدف هنا يذكّرك التطبيق به عند محاولة أي سحب",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Overall Summary Card
        if (state.goals.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "إجمالي التقدم نحو جميع الأهداف",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "${(overallProgress * 100).toInt()}%",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        LinearProgressIndicator(
                            progress = { overallProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(50)),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                            strokeCap = StrokeCap.Round
                        )
                        Text(
                            text = "${FinancialCalculator.formatMoney(totalSaved, currency)} من أصل ${FinancialCalculator.formatMoney(totalTarget, currency)}",
                            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }

        // Quick Template Chips
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "إضافة سريعة لهدف جديد",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        GoalPreset.CAR,
                        GoalPreset.BIKE,
                        GoalPreset.EMERGENCY,
                        GoalPreset.LAPTOP,
                        GoalPreset.TRAVEL,
                        GoalPreset.CUSTOM
                    ).forEach { preset ->
                        FilterChip(
                            selected = false,
                            onClick = { onAddGoal(preset) },
                            leadingIcon = {
                                Icon(goalPresetIcon(preset), contentDescription = null, modifier = Modifier.size(18.dp))
                            },
                            label = { Text(preset.labelAr) }
                        )
                    }
                }
            }
        }

        if (state.goals.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    EmptyStatePanel(
                        title = "لا توجد أهداف بعد",
                        subtitle = "أضف هدفاً مثل سيارة أو دراجة أو صندوق طوارئ حتى يحميه التطبيق لك قبل أي عملية صرف.",
                        action = {
                            Button(
                                onClick = { onAddGoal(GoalPreset.CAR) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.testTag("empty_add_goal_button")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("أضف هدفك الأول")
                            }
                        }
                    )
                }
            }
        } else {
            items(state.goals, key = { it.id }) { goal ->
                GoalFullCard(
                    goal = goal,
                    currency = currency,
                    onDeposit = { onDepositToGoal(goal.id) },
                    onSetPrimary = { onSetPrimary(goal.id) },
                    onEdit = { onEditGoal(goal) },
                    onDelete = { onDeleteGoal(goal) }
                )
            }
        }
    }
}

@Composable
private fun GoalFullCard(
    goal: SavingsGoal,
    currency: String,
    onDeposit: () -> Unit,
    onSetPrimary: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val preset = GoalPreset.fromKey(goal.presetKey)
    val imageRes = goalPresetImageRes(preset)
    val remaining = (goal.targetAmount - goal.savedAmount).coerceAtLeast(0.0)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = if (goal.isPrimary) BorderStroke(1.5.dp, GoldSecondary.copy(alpha = 0.7f)) else null,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            if (imageRes != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 7.5f)
                ) {
                    AppLocalImage(
                        resId = imageRes,
                        contentDescription = goal.name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    if (goal.isPrimary) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = GoldSecondary,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(10.dp)
                        ) {
                            Text(
                                text = "الهدف الرئيسي",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                GoalProgressMiniBar(goal = goal, currency = currency)

                if (goal.note.isNotBlank()) {
                    Text(
                        text = goal.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = if (remaining > 0.0) {
                        "المتبقي لتحقيق الهدف: ${FinancialCalculator.formatMoney(remaining, currency)}"
                    } else {
                        "أحسنت! اكتمل هذا الهدف بنجاح"
                    },
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = if (remaining > 0.0) MaterialTheme.colorScheme.primary else IncomeGreen
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onDeposit,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SavingTeal, contentColor = Color.White),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("goal_deposit_${goal.id}")
                    ) {
                        Icon(Icons.Filled.Savings, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("إيداع", style = MaterialTheme.typography.labelMedium)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onSetPrimary, modifier = Modifier.testTag("goal_primary_${goal.id}")) {
                            Icon(
                                imageVector = if (goal.isPrimary) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                contentDescription = "تعيين كهدف رئيسي",
                                tint = if (goal.isPrimary) GoldSecondary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = onEdit, modifier = Modifier.testTag("goal_edit_${goal.id}")) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = "تعديل الهدف",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = onDelete, modifier = Modifier.testTag("goal_delete_${goal.id}")) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "حذف الهدف",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}
