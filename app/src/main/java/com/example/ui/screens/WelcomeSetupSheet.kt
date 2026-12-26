package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.model.GoalPreset
import com.example.data.model.SUPPORTED_CURRENCIES
import com.example.ui.components.AppLocalImage
import com.example.ui.components.OfflineStatusPill
import com.example.ui.components.goalPresetIcon
import kotlin.math.roundToInt

@Composable
fun WelcomeSetupDialog(
    onComplete: (
        currency: String,
        monthlyIncome: Double,
        funPercent: Int,
        goalPreset: GoalPreset?,
        goalName: String,
        goalTarget: Double
    ) -> Unit,
    onSkip: () -> Unit
) {
    var currency by remember { mutableStateOf("ر.س") }
    var incomeText by remember { mutableStateOf("") }
    var funPercent by remember { mutableFloatStateOf(10f) }
    var selectedPreset by remember { mutableStateOf(GoalPreset.CAR) }
    var goalName by remember { mutableStateOf("سيارتي القادمة") }
    var goalTargetText by remember { mutableStateOf("") }

    Dialog(
        onDismissRequest = onSkip,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 7.5f)
                ) {
                    AppLocalImage(
                        resId = R.drawable.img_vault_hero,
                        contentDescription = "أهلاً بك في وفّرها",
                        modifier = Modifier.fillMaxWidth().aspectRatio(16f / 7.5f)
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color(0xFF063829).copy(alpha = 0.45f),
                                        Color(0xFF063829).copy(alpha = 0.85f)
                                    )
                                )
                            )
                    )
                    OfflineStatusPill(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(14.dp)
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(18.dp)
                    ) {
                        Text(
                            text = "أهلاً بك في وفّرها",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = "اضبط قواعدك في ثوانٍ لتعود اقتصادياً وتحقّق أهدافك",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFD6F2E7)
                        )
                    }
                }

                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("اختر عملتك", style = MaterialTheme.typography.titleSmall)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SUPPORTED_CURRENCIES.take(6).forEach { opt ->
                            FilterChip(
                                selected = currency == opt.symbol,
                                onClick = { currency = opt.symbol },
                                label = { Text("${opt.symbol} ${opt.labelAr}") }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = incomeText,
                        onValueChange = { incomeText = it },
                        label = { Text("راتبك / دخلك الشهري ($currency) - اختياري") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Column {
                        Text(
                            text = "سقف التسلية والكماليات: ${funPercent.roundToInt()}%",
                            style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum")
                        )
                        Slider(
                            value = funPercent,
                            onValueChange = { funPercent = it },
                            valueRange = 5f..25f,
                            steps = 19
                        )
                    }

                    Text("أهم هدف تريد حماية أموالك لأجله", style = MaterialTheme.typography.titleSmall)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(GoalPreset.CAR, GoalPreset.BIKE, GoalPreset.EMERGENCY, GoalPreset.TRAVEL, GoalPreset.CUSTOM).forEach { p ->
                            FilterChip(
                                selected = selectedPreset == p,
                                onClick = {
                                    selectedPreset = p
                                    goalName = when (p) {
                                        GoalPreset.CAR -> "سيارتي القادمة"
                                        GoalPreset.BIKE -> "دراجتي الجديدة"
                                        else -> p.labelAr
                                    }
                                },
                                leadingIcon = { Icon(goalPresetIcon(p), contentDescription = null, modifier = Modifier.size(16.dp)) },
                                label = { Text(p.labelAr) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = goalName,
                        onValueChange = { goalName = it },
                        label = { Text("اسم الهدف") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = goalTargetText,
                        onValueChange = { goalTargetText = it },
                        label = { Text("سعر الهدف ($currency) - اختياري") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = {
                            val income = incomeText.replace(",", "").toDoubleOrNull() ?: 0.0
                            val target = goalTargetText.replace(",", "").toDoubleOrNull() ?: 0.0
                            onComplete(
                                currency,
                                income,
                                funPercent.roundToInt(),
                                if (target > 0.0) selectedPreset else null,
                                goalName,
                                target
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("onboarding_start_button"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("ابدأ رحلة التوفير", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                    }
                    TextButton(
                        onClick = onSkip,
                        modifier = Modifier.fillMaxWidth().testTag("onboarding_skip_button")
                    ) {
                        Text("تخطي والبدء مباشرةً")
                    }
                }
            }
        }
    }
}
