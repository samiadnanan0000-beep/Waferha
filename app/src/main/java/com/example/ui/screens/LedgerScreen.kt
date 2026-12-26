package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.FinancialTransaction
import com.example.data.local.ResistedTemptation
import com.example.data.model.ExpenseCategory
import com.example.data.model.TransactionType
import com.example.domain.FinancialCalculator
import com.example.ui.WaffirhaUiState
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.TransactionItemCard
import com.example.ui.theme.CoralTertiary
import com.example.ui.theme.GoldSecondary
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.SavingTeal

private enum class LedgerFilter(val labelAr: String) {
    ALL("الكل"),
    INCOME("الدخل"),
    SAVING("المدخرات"),
    WITHDRAWAL("السحوبات"),
    FUN("تسلية فقط"),
    RESISTED("إغراءات قاومتها")
}

@Composable
fun LedgerScreen(
    state: WaffirhaUiState,
    onDeleteTransaction: (FinancialTransaction) -> Unit,
    onDeleteTemptation: (ResistedTemptation) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(LedgerFilter.ALL) }
    val currency = state.settings.currencySymbol

    val filteredTransactions = remember(state.transactions, searchQuery, selectedFilter) {
        if (selectedFilter == LedgerFilter.RESISTED) {
            emptyList()
        } else {
            state.transactions.filter { tx ->
                val matchesFilter = when (selectedFilter) {
                    LedgerFilter.ALL -> true
                    LedgerFilter.INCOME -> tx.type == TransactionType.INCOME.key
                    LedgerFilter.SAVING -> tx.type == TransactionType.SAVING.key
                    LedgerFilter.WITHDRAWAL -> tx.type == TransactionType.WITHDRAWAL.key
                    LedgerFilter.FUN -> tx.type == TransactionType.WITHDRAWAL.key && !tx.isEssential
                    LedgerFilter.RESISTED -> false
                }
                val q = searchQuery.trim()
                val matchesQuery = q.isEmpty() ||
                    tx.title.contains(q, ignoreCase = true) ||
                    tx.note.contains(q, ignoreCase = true) ||
                    ExpenseCategory.fromKey(tx.category).labelAr.contains(q, ignoreCase = true)
                matchesFilter && matchesQuery
            }
        }
    }

    val filteredTemptations = remember(state.temptations, searchQuery, selectedFilter) {
        if (selectedFilter != LedgerFilter.RESISTED) {
            emptyList()
        } else {
            val q = searchQuery.trim()
            state.temptations.filter { t ->
                q.isEmpty() || t.title.contains(q, ignoreCase = true)
            }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text(
                    text = "سجل الأموال الكامل",
                    style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "كل ما استلمته وادّخرته وسحبته مع تفاصيله",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Totals Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LedgerStatPill(
                    label = "الدخل الكلي",
                    value = FinancialCalculator.formatCompact(state.metrics.totalIncomeAllTime),
                    accent = IncomeGreen,
                    modifier = Modifier.weight(1f)
                )
                LedgerStatPill(
                    label = "المدخر الكلي",
                    value = FinancialCalculator.formatCompact(state.metrics.totalSavedAllTime),
                    accent = SavingTeal,
                    modifier = Modifier.weight(1f)
                )
                LedgerStatPill(
                    label = "المسحوب الكلي",
                    value = FinancialCalculator.formatCompact(state.metrics.totalSpentAllTime),
                    accent = CoralTertiary,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Search Field
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("ابحث بالسبب أو التصنيف (مثال: شيبس، راتب)...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = "مسح البحث")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ledger_search_input")
            )
        }

        // Filter Chips
        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LedgerFilter.entries.forEach { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter.labelAr) },
                        modifier = Modifier.testTag("ledger_filter_${filter.name.lowercase()}")
                    )
                }
            }
        }

        if (selectedFilter == LedgerFilter.RESISTED) {
            if (filteredTemptations.isEmpty()) {
                item {
                    EmptyStatePanel(
                        title = "لا توجد إغراءات مُسجّلة بعد",
                        subtitle = "في كل مرة تتراجع عن سحب غير ضروري بعد تحذير حارس الأهداف، ستُوثّق انتصاراتك هنا!"
                    )
                }
            } else {
                items(filteredTemptations, key = { it.id }) { item ->
                    ResistedTemptationCard(
                        item = item,
                        currency = currency,
                        onDelete = { onDeleteTemptation(item) }
                    )
                }
            }
        } else {
            if (filteredTransactions.isEmpty()) {
                item {
                    EmptyStatePanel(
                        title = "لا توجد عمليات مطابقة",
                        subtitle = "جرّب تغيير الفلتر أو إضافة عملية دخل أو ادخار أو سحب من الصفحة الرئيسية."
                    )
                }
            } else {
                items(filteredTransactions, key = { it.id }) { tx ->
                    TransactionItemCard(
                        transaction = tx,
                        currency = currency,
                        onDelete = { onDeleteTransaction(tx) }
                    )
                }
            }
        }
    }
}

@Composable
private fun LedgerStatPill(
    label: String,
    value: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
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
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ResistedTemptationCard(
    item: ResistedTemptation,
    currency: String,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f))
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
                    .background(GoldSecondary.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = "انتصار",
                    tint = GoldSecondary
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "تراجعت عن: ${item.title}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (item.divertedToGoal) "تم تحويل المبلغ للادخار والهدف" else "أُلغي السحب وبقي في الرصيد",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                )
                Text(
                    text = FinancialCalculator.formatDateTime(item.timestamp),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.65f)
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = FinancialCalculator.formatMoney(item.amount, currency),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = GoldSecondary
                )
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "حذف السجل",
                        tint = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
