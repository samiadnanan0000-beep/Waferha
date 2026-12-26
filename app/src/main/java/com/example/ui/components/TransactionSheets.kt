package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.SavingsGoal
import com.example.data.model.ExpenseCategory
import com.example.data.model.GoalPreset
import com.example.domain.FinancialCalculator
import com.example.domain.PendingWithdrawalRequest
import com.example.ui.theme.CoralTertiary
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.SavingTeal
import kotlin.math.roundToInt

private fun parseAmount(raw: String): Double? {
    val normalized = raw
        .replace('٠', '0').replace('١', '1').replace('٢', '2')
        .replace('٣', '3').replace('٤', '4').replace('٥', '5')
        .replace('٦', '6').replace('٧', '7').replace('٨', '8')
        .replace('٩', '9').replace('٫', '.').replace(",", "")
        .trim()
    return normalized.toDoubleOrNull()?.takeIf { it > 0.0 }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddIncomeSheet(
    currency: String,
    goals: List<SavingsGoal>,
    defaultFunPercent: Int,
    onDismiss: () -> Unit,
    onSubmit: (
        title: String,
        amount: Double,
        category: ExpenseCategory,
        note: String,
        autoSaveAmount: Double,
        targetGoalId: Long?
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember { mutableStateOf("الراتب الشهري") }
    var amountText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(ExpenseCategory.SALARY) }
    var enableAutoSave by remember { mutableStateOf(true) }
    var savePercent by remember { mutableFloatStateOf((100 - defaultFunPercent).coerceIn(10, 90).toFloat()) }
    var selectedGoalId by remember { mutableStateOf(goals.firstOrNull { it.isPrimary }?.id ?: goals.firstOrNull()?.id) }

    val parsedAmount = parseAmount(amountText)
    val autoSaveAmount = if (enableAutoSave && parsedAmount != null) {
        (parsedAmount * savePercent / 100.0)
    } else 0.0

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Filled.ArrowUpward, contentDescription = null, tint = IncomeGreen)
                Text("تسجيل دخل / راتب جديد", style = MaterialTheme.typography.headlineSmall)
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("مصدر الدخل") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("income_title_input")
            )

            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = { Text("المبلغ ($currency)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("income_amount_input")
            )

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ExpenseCategory.incomeCategories.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = {
                            selectedCategory = cat
                            if (title.isBlank() || title in listOf("الراتب الشهري", "دخل إضافي", "مكافأة / هدية")) {
                                title = cat.labelAr
                            }
                        },
                        label = { Text(cat.labelAr) }
                    )
                }
            }

            // Smart Auto-Save Split Card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "التقسيم الذكي التلقائي",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "احجز جزءاً من دخلك للادخار فور استلامه",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                        Switch(
                            checked = enableAutoSave,
                            onCheckedChange = { enableAutoSave = it },
                            modifier = Modifier.testTag("income_autosave_switch")
                        )
                    }

                    if (enableAutoSave) {
                        Text(
                            text = "نسبة الادخار الفوري: ${savePercent.roundToInt()}%" +
                                if (parsedAmount != null) {
                                    " (${FinancialCalculator.formatMoney(autoSaveAmount, currency)})"
                                } else "",
                            style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                            color = EmeraldPrimary
                        )
                        Slider(
                            value = savePercent,
                            onValueChange = { savePercent = it },
                            valueRange = 10f..90f,
                            steps = 15,
                            colors = SliderDefaults.colors(
                                thumbColor = EmeraldPrimary,
                                activeTrackColor = EmeraldPrimary
                            )
                        )
                        if (goals.isNotEmpty()) {
                            Text(
                                text = "توجيه الادخار إلى هدف:",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                goals.forEach { goal ->
                                    FilterChip(
                                        selected = selectedGoalId == goal.id,
                                        onClick = { selectedGoalId = goal.id },
                                        label = { Text(goal.name) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("ملاحظة (اختياري)") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 2
            )

            Button(
                onClick = {
                    val amt = parsedAmount ?: return@Button
                    onSubmit(
                        title.trim().ifEmpty { selectedCategory.labelAr },
                        amt,
                        selectedCategory,
                        note.trim(),
                        autoSaveAmount,
                        selectedGoalId
                    )
                },
                enabled = parsedAmount != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("submit_income_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = IncomeGreen, contentColor = Color.White)
            ) {
                Text("حفظ الدخل", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddWithdrawalSheet(
    currency: String,
    primaryGoal: SavingsGoal?,
    onDismiss: () -> Unit,
    onRequestCheck: (PendingWithdrawalRequest) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(ExpenseCategory.FUN_SNACKS) }
    var isEssential by remember { mutableStateOf(false) }

    val parsedAmount = parseAmount(amountText)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Filled.ArrowDownward, contentDescription = null, tint = CoralTertiary)
                Text("تسجيل سحب / مصروف", style = MaterialTheme.typography.headlineSmall)
            }

            if (primaryGoal != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "حارس الأهداف نشط لحماية هدفك «${primaryGoal.name}»",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("بماذا ستسحب المبلغ؟ (مثال: شيبس، قهوة، فاتورة)") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("withdrawal_title_input")
            )

            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = { Text("المبلغ ($currency)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("withdrawal_amount_input")
            )

            Text("التصنيف", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ExpenseCategory.withdrawalCategories.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = {
                            selectedCategory = cat
                            isEssential = !cat.isFunByDefault
                        },
                        label = { Text(cat.labelAr) }
                    )
                }
            }

            // Explicit Essential vs Fun Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    onClick = { isEssential = false },
                    modifier = Modifier.weight(1f).testTag("toggle_fun_expense"),
                    shape = RoundedCornerShape(14.dp),
                    color = if (!isEssential) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                    border = if (!isEssential) BorderStroke(1.5.dp, CoralTertiary) else null
                ) {
                    Text(
                        text = "تسلية / ثانوي (قاعدة الـ 10%)",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (!isEssential) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 14.dp)
                    )
                }
                Surface(
                    onClick = { isEssential = true },
                    modifier = Modifier.weight(1f).testTag("toggle_essential_expense"),
                    shape = RoundedCornerShape(14.dp),
                    color = if (isEssential) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                    border = if (isEssential) BorderStroke(1.5.dp, EmeraldPrimary) else null
                ) {
                    Text(
                        text = "مصروف أساسي ضروري",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (isEssential) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 14.dp)
                    )
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("سبب السحب / ملاحظة") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 2
            )

            Button(
                onClick = {
                    val amt = parsedAmount ?: return@Button
                    onRequestCheck(
                        PendingWithdrawalRequest(
                            title = title.trim().ifEmpty { selectedCategory.labelAr },
                            amount = amt,
                            category = selectedCategory,
                            isEssential = isEssential,
                            note = note.trim()
                        )
                    )
                },
                enabled = parsedAmount != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("submit_withdrawal_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CoralTertiary, contentColor = Color.White)
            ) {
                Text("مراجعة السحب وتذكير الأهداف", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddSavingSheet(
    currency: String,
    goals: List<SavingsGoal>,
    preselectedGoalId: Long? = null,
    onDismiss: () -> Unit,
    onSubmit: (title: String, amount: Double, category: ExpenseCategory, goalId: Long?, note: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var amountText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(ExpenseCategory.GOAL_SAVING) }
    var selectedGoalId by remember {
        mutableStateOf(preselectedGoalId ?: goals.firstOrNull { it.isPrimary }?.id ?: goals.firstOrNull()?.id)
    }

    val parsedAmount = parseAmount(amountText)
    val selectedGoal = goals.firstOrNull { it.id == selectedGoalId }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Filled.Savings, contentDescription = null, tint = SavingTeal)
                Text("إيداع في المدخرات", style = MaterialTheme.typography.headlineSmall)
            }

            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = { Text("المبلغ المُدّخر ($currency)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("saving_amount_input")
            )

            // Quick amount chips
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(50, 100, 250, 500, 1000).forEach { quick ->
                    FilterChip(
                        selected = amountText == quick.toString(),
                        onClick = { amountText = quick.toString() },
                        label = { Text("$quick $currency") }
                    )
                }
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ExpenseCategory.savingCategories.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat.labelAr) }
                    )
                }
            }

            if (goals.isNotEmpty()) {
                Text("اختر الهدف المستفيد", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    goals.forEach { goal ->
                        FilterChip(
                            selected = selectedGoalId == goal.id,
                            onClick = { selectedGoalId = goal.id },
                            label = { Text(goal.name) }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("ملاحظة تحفيزية (اختياري)") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 2
            )

            Button(
                onClick = {
                    val amt = parsedAmount ?: return@Button
                    val title = if (selectedGoal != null) {
                        "ادخار لهدف: ${selectedGoal.name}"
                    } else {
                        selectedCategory.labelAr
                    }
                    onSubmit(title, amt, selectedCategory, selectedGoalId, note.trim())
                },
                enabled = parsedAmount != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("submit_saving_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SavingTeal, contentColor = Color.White)
            ) {
                Text("تأكيد الادخار", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddOrEditGoalSheet(
    currency: String,
    existingGoal: SavingsGoal? = null,
    initialPreset: GoalPreset = GoalPreset.CAR,
    onDismiss: () -> Unit,
    onSave: (
        id: Long,
        name: String,
        targetAmount: Double,
        initialSaved: Double,
        preset: GoalPreset,
        note: String,
        makePrimary: Boolean
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var preset by remember {
        mutableStateOf(existingGoal?.let { GoalPreset.fromKey(it.presetKey) } ?: initialPreset)
    }
    var name by remember { mutableStateOf(existingGoal?.name ?: initialPreset.labelAr) }
    var targetText by remember {
        mutableStateOf(existingGoal?.targetAmount?.toLong()?.toString() ?: "")
    }
    var savedText by remember {
        mutableStateOf(existingGoal?.savedAmount?.takeIf { it > 0 }?.toLong()?.toString() ?: "")
    }
    var note by remember { mutableStateOf(existingGoal?.note ?: "") }
    var makePrimary by remember { mutableStateOf(existingGoal?.isPrimary ?: true) }

    val parsedTarget = parseAmount(targetText)
    val parsedSaved = parseAmount(savedText) ?: 0.0

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = if (existingGoal == null) "إضافة هدف ادخار جديد" else "تعديل الهدف",
                style = MaterialTheme.typography.headlineSmall
            )

            Text("اختر نوع الهدف", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GoalPreset.entries.forEach { p ->
                    FilterChip(
                        selected = preset == p,
                        onClick = {
                            preset = p
                            if (existingGoal == null) name = p.labelAr
                        },
                        leadingIcon = {
                            Icon(goalPresetIcon(p), contentDescription = null, modifier = Modifier.size(18.dp))
                        },
                        label = { Text(p.labelAr) }
                    )
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("اسم الهدف") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("goal_name_input")
            )

            OutlinedTextField(
                value = targetText,
                onValueChange = { targetText = it },
                label = { Text("المبلغ المطلوب ($currency)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("goal_target_input")
            )

            OutlinedTextField(
                value = savedText,
                onValueChange = { savedText = it },
                label = { Text("المبلغ المتوفر حالياً (اختياري)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("لماذا هذا الهدف مهم لك؟") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 2
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.Star, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                    Column {
                        Text("اجعله الهدف الرئيسي", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "يظهر أولاً في كل تحذير قبل السحب",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Switch(checked = makePrimary, onCheckedChange = { makePrimary = it })
            }

            Button(
                onClick = {
                    val target = parsedTarget ?: return@Button
                    onSave(
                        existingGoal?.id ?: 0L,
                        name.trim().ifEmpty { preset.labelAr },
                        target,
                        parsedSaved,
                        preset,
                        note.trim(),
                        makePrimary
                    )
                },
                enabled = parsedTarget != null && name.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("submit_goal_button"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = if (existingGoal == null) "حفظ الهدف" else "تحديث الهدف",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}
