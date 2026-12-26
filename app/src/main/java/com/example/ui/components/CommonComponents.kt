package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Laptop
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.FinancialTransaction
import com.example.data.local.SavingsGoal
import com.example.data.model.ExpenseCategory
import com.example.data.model.GoalPreset
import com.example.data.model.TransactionType
import com.example.domain.FinancialCalculator
import com.example.ui.theme.ChartOlive
import com.example.ui.theme.ChartPlum
import com.example.ui.theme.ChartSlate
import com.example.ui.theme.CoralTertiary
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldSecondary
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.SavingTeal
import com.example.ui.theme.WarningAmber

fun categoryIcon(category: ExpenseCategory): ImageVector = when (category) {
    ExpenseCategory.SALARY -> Icons.Filled.AccountBalanceWallet
    ExpenseCategory.SIDE_INCOME -> Icons.AutoMirrored.Filled.TrendingUp
    ExpenseCategory.GIFT -> Icons.Filled.CardGiftcard
    ExpenseCategory.GOAL_SAVING -> Icons.Filled.Savings
    ExpenseCategory.EMERGENCY_SAVING -> Icons.Filled.HealthAndSafety
    ExpenseCategory.ESSENTIAL -> Icons.Filled.Home
    ExpenseCategory.BILLS -> Icons.Filled.Receipt
    ExpenseCategory.TRANSPORT -> Icons.Filled.DirectionsCar
    ExpenseCategory.GROCERIES -> Icons.Filled.ShoppingCart
    ExpenseCategory.FUN_SNACKS -> Icons.Filled.Fastfood
    ExpenseCategory.CAFE_FOOD -> Icons.Filled.LocalCafe
    ExpenseCategory.ENTERTAINMENT -> Icons.Filled.SportsEsports
    ExpenseCategory.SHOPPING -> Icons.Filled.ShoppingBag
    ExpenseCategory.OTHER -> Icons.Filled.MoreHoriz
}

fun categoryColor(category: ExpenseCategory): Color = when (category) {
    ExpenseCategory.SALARY, ExpenseCategory.SIDE_INCOME, ExpenseCategory.GIFT -> IncomeGreen
    ExpenseCategory.GOAL_SAVING, ExpenseCategory.EMERGENCY_SAVING -> SavingTeal
    ExpenseCategory.FUN_SNACKS -> CoralTertiary
    ExpenseCategory.CAFE_FOOD -> WarningAmber
    ExpenseCategory.SHOPPING -> ChartPlum
    ExpenseCategory.ENTERTAINMENT -> Color(0xFFB3541E)
    ExpenseCategory.TRANSPORT -> ChartSlate
    ExpenseCategory.GROCERIES -> ChartOlive
    ExpenseCategory.BILLS -> Color(0xFF456268)
    ExpenseCategory.ESSENTIAL -> EmeraldPrimary
    ExpenseCategory.OTHER -> Color(0xFF6B7B75)
}

fun goalPresetIcon(preset: GoalPreset): ImageVector = when (preset) {
    GoalPreset.CAR -> Icons.Filled.DirectionsCar
    GoalPreset.BIKE -> Icons.Filled.TwoWheeler
    GoalPreset.EMERGENCY -> Icons.Filled.Shield
    GoalPreset.LAPTOP -> Icons.Filled.Laptop
    GoalPreset.TRAVEL -> Icons.Filled.FlightTakeoff
    GoalPreset.HOME -> Icons.Filled.Home
    GoalPreset.PROJECT -> Icons.Filled.BusinessCenter
    GoalPreset.CUSTOM -> Icons.Filled.Star
}

fun goalPresetImageRes(preset: GoalPreset): Int? = when (preset) {
    GoalPreset.CAR -> R.drawable.img_goal_car
    GoalPreset.BIKE -> R.drawable.img_goal_bike
    else -> null
}

@Composable
fun OfflineStatusPill(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = Color.White.copy(alpha = 0.14f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.WifiOff,
                contentDescription = "يعمل بدون إنترنت",
                tint = Color(0xFFE8F7F0),
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = "بدون إنترنت",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFE8F7F0)
            )
        }
    }
}

@Composable
fun AppLocalImage(
    resId: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(resId)
    } else {
        null
    }
    AsyncImage(
        model = resId,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        modifier = modifier,
        contentScale = contentScale
    )
}

@Composable
fun SectionHeader(
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        if (actionLabel != null && onActionClick != null) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = actionLabel,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun GoalThumbnail(
    preset: GoalPreset,
    size: Dp = 64.dp,
    modifier: Modifier = Modifier
) {
    val imageRes = goalPresetImageRes(preset)
    if (imageRes != null) {
        AppLocalImage(
            resId = imageRes,
            contentDescription = preset.labelAr,
            modifier = modifier
                .size(size)
                .clip(RoundedCornerShape(16.dp))
        )
    } else {
        Box(
            modifier = modifier
                .size(size)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.linearGradient(
                        listOf(
                            MaterialTheme.colorScheme.primaryContainer,
                            MaterialTheme.colorScheme.secondaryContainer
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = goalPresetIcon(preset),
                contentDescription = preset.labelAr,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(size * 0.48f)
            )
        }
    }
}

@Composable
fun TransactionItemCard(
    transaction: FinancialTransaction,
    currency: String,
    onDelete: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val type = TransactionType.fromKey(transaction.type)
    val category = ExpenseCategory.fromKey(transaction.category)
    val accent = when (type) {
        TransactionType.INCOME -> IncomeGreen
        TransactionType.SAVING -> SavingTeal
        TransactionType.WITHDRAWAL -> if (transaction.isEssential) ChartSlate else CoralTertiary
    }
    val prefix = when (type) {
        TransactionType.INCOME -> "+"
        TransactionType.SAVING -> "↗ "
        TransactionType.WITHDRAWAL -> "-"
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = categoryIcon(category),
                    contentDescription = category.labelAr,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = transaction.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = category.labelAr,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (type == TransactionType.WITHDRAWAL && !transaction.isEssential) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer
                        ) {
                            Text(
                                text = "تسلية",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = FinancialCalculator.formatDateTime(transaction.timestamp),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "$prefix${FinancialCalculator.formatMoney(transaction.amount, currency)}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = accent
                )
                if (onDelete != null) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_tx_${transaction.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "حذف العملية",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyStatePanel(
    title: String,
    subtitle: String,
    imageRes: Int = R.drawable.img_empty_ledger,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AppLocalImage(
            resId = imageRes,
            contentDescription = title,
            modifier = Modifier
                .size(132.dp)
                .clip(RoundedCornerShape(28.dp))
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (action != null) {
            Spacer(modifier = Modifier.height(14.dp))
            action()
        }
    }
}

@Composable
fun GoalProgressMiniBar(
    goal: SavingsGoal,
    currency: String,
    modifier: Modifier = Modifier
) {
    val progressTarget = if (goal.targetAmount > 0.0) {
        (goal.savedAmount / goal.targetAmount).toFloat().coerceIn(0f, 1f)
    } else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = progressTarget,
        animationSpec = tween(durationMillis = 550),
        label = "goal_progress"
    )
    val percentInt = (progressTarget * 100).toInt()
    val preset = GoalPreset.fromKey(goal.presetKey)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GoalThumbnail(preset = preset, size = 54.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = goal.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (goal.isPrimary) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "هدف رئيسي",
                            tint = GoldSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Text(
                    text = "${FinancialCalculator.formatMoney(goal.savedAmount, currency)} من ${FinancialCalculator.formatMoney(goal.targetAmount, currency)}",
                    style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = "$percentInt%",
                    style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape),
            color = if (percentInt >= 100) IncomeGreen else MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            strokeCap = StrokeCap.Round
        )
    }
}

@Composable
fun QuickActionTile(
    label: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(82.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(20.dp),
        color = containerColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(contentColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = contentColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}
