package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.LanguageMode
import com.example.util.CalculatorEvaluator
import com.example.util.CalculatorPreferences
import com.example.util.LanguageHelper
import java.util.Locale

@Composable
fun PopupCalculatorDialog(
    initialValue: Double = 0.0,
    percentageBaseAmount: Double? = null,
    languageMode: LanguageMode,
    onDismiss: () -> Unit,
    onValueConfirmed: (Double) -> Unit
) {
    val context = LocalContext.current
    val calculatorPrefs = remember { CalculatorPreferences.getInstance(context) }
    val frequentPercentages by calculatorPrefs.frequentPercentages.collectAsState()

    val baseAmountStr = remember(percentageBaseAmount) {
        if (percentageBaseAmount != null && percentageBaseAmount > 0) {
            if (percentageBaseAmount % 1.0 == 0.0) percentageBaseAmount.toLong().toString() else percentageBaseAmount.toString()
        } else null
    }

    var expression by remember {
        mutableStateOf(
            if (initialValue > 0) {
                if (initialValue % 1.0 == 0.0) initialValue.toLong().toString() else initialValue.toString()
            } else ""
        )
    }
    var previewResult by remember { mutableStateOf<Double?>(if (initialValue > 0) initialValue else null) }
    var hasError by remember { mutableStateOf(false) }
    var isInitialAmountPendingOverwrite by remember { mutableStateOf(initialValue > 0) }

    fun checkAndSavePercentage(expr: String) {
        val match = Regex("""(\d+(?:\.\d+)?)%""").find(expr)
        if (match != null) {
            val pctStr = match.groupValues[1]
            calculatorPrefs.addFrequentPercentage(pctStr)
        }
    }

    fun updateExpression(newExpr: String) {
        expression = newExpr
        if (newExpr.isBlank()) {
            previewResult = 0.0
            hasError = false
        } else {
            val eval = CalculatorEvaluator.evaluate(newExpr)
            if (eval.isSuccess) {
                previewResult = eval.getOrNull()
                hasError = false
                checkAndSavePercentage(newExpr)
            } else {
                hasError = true
            }
        }
    }

    fun append(char: String) {
        val isDigit = char.length == 1 && char[0] in '0'..'9'
        if (isInitialAmountPendingOverwrite) {
            isInitialAmountPendingOverwrite = false
            if (isDigit) {
                updateExpression(char)
                return
            }
        }
        if (hasError && (char == "+" || char == "−" || char == "×" || char == "÷")) {
            return
        }
        if (char == "%") {
            if (expression.isBlank()) {
                if (baseAmountStr != null) {
                    updateExpression("$baseAmountStr×")
                }
                return
            }
            val hasBinaryOperator = expression.contains("+") ||
                    expression.contains("−") ||
                    expression.contains("-") ||
                    expression.contains("×") ||
                    expression.contains("÷")
            if (!hasBinaryOperator && baseAmountStr != null) {
                updateExpression("$baseAmountStr×$expression%")
                return
            }
        }
        // Prevent consecutive duplicate operators
        val operators = listOf("+", "−", "-", "×", "÷", "%")
        if (expression.isNotEmpty() && char in operators && expression.takeLast(1) in operators) {
            updateExpression(expression.dropLast(1) + char)
            return
        }
        updateExpression(expression + char)
    }

    fun applyPercentageSuggestion(pctString: String) {
        isInitialAmountPendingOverwrite = false
        val pctValue = pctString.trim()
        val formattedPct = if (pctValue.endsWith("%")) pctValue else "$pctValue%"
        val isInitialState = expression.isBlank() || (initialValue > 0 && (expression == (if (initialValue % 1.0 == 0.0) initialValue.toLong().toString() else initialValue.toString())))
        if (isInitialState) {
            if (baseAmountStr != null) {
                updateExpression("$baseAmountStr×$formattedPct")
            } else {
                updateExpression("0×$formattedPct")
            }
        } else {
            val lastChar = expression.takeLast(1)
            if (lastChar == "+" || lastChar == "−" || lastChar == "-" || lastChar == "×" || lastChar == "÷") {
                updateExpression(expression + formattedPct)
            } else if (lastChar == "%") {
                updateExpression(expression + "×$formattedPct")
            } else {
                updateExpression("$expression×$formattedPct")
            }
        }
        calculatorPrefs.addFrequentPercentage(formattedPct)
    }

    fun backspace() {
        isInitialAmountPendingOverwrite = false
        if (expression.isNotEmpty()) {
            updateExpression(expression.dropLast(1))
        }
    }

    fun clear() {
        isInitialAmountPendingOverwrite = false
        updateExpression("")
    }

    fun addPreset(amount: Double) {
        isInitialAmountPendingOverwrite = false
        val current = previewResult ?: 0.0
        val sum = current + amount
        val formatted = if (sum % 1.0 == 0.0) sum.toLong().toString() else String.format(Locale.US, "%.2f", sum).trimEnd('0').trimEnd('.')
        updateExpression(formatted)
    }

    val isDarkTheme = isSystemInDarkTheme() || MaterialTheme.colorScheme.surface.luminance() < 0.5f

    // Theme-Aware Color Palette
    val dialogBg = if (isDarkTheme) Color(0xFF1E281E) else Color(0xFFF6FAF6)
    val handleColor = if (isDarkTheme) Color(0xFF5A725D) else Color(0xFFB0C4B1)
    val presetChipBg = if (isDarkTheme) Color(0xFF2B4D36) else Color(0xFFE2EFE2)
    val presetChipLabel = if (isDarkTheme) Color(0xFFC8E6C9) else Color(0xFF1B5E20)
    val screenBg = if (isDarkTheme) Color(0xFF264E36) else Color(0xFFE8F5E9)
    val formulaTextColor = if (isDarkTheme) Color(0xFFA5D6A7) else Color(0xFF2E7D32)
    val mainResultTextColor = if (hasError) (if (isDarkTheme) Color(0xFFFF8A80) else Color(0xFFD32F2F))
                              else (if (isDarkTheme) Color(0xFFF1F8E9) else Color(0xFF1B5E20))
    val percentIconBg = if (isDarkTheme) Color(0xFF33573A) else Color(0xFFDCEDDC)
    val percentIconTint = if (isDarkTheme) Color(0xFFC8E6C9) else Color(0xFF1B5E20)
    val percentChipBg = if (isDarkTheme) Color(0xFF2C4C34) else Color(0xFFE2EFE2)
    val percentChipText = if (isDarkTheme) Color(0xFFE8F5E9) else Color(0xFF1B5E20)

    // Keypad Button Colors
    val numBgColor = if (isDarkTheme) Color(0xFFBCE0B8) else Color(0xFFFFFFFF)
    val numTextColor = if (isDarkTheme) Color(0xFF1E281E) else Color(0xFF1C311E)
    val opBgColor = if (isDarkTheme) Color(0xFFCCE4A8) else Color(0xFFD7ECD5)
    val opTextColor = if (isDarkTheme) Color(0xFF1E281E) else Color(0xFF1B5E20)
    val clearBgColor = if (isDarkTheme) Color(0xFFE55A2B) else Color(0xFFFF7043)
    val clearTextColor = Color.White
    val okBgColor = if (isDarkTheme) Color(0xFF43A047) else Color(0xFF2E7D32)
    val okTextColor = Color.White

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = dialogBg,
            tonalElevation = 8.dp,
            shadowElevation = 10.dp,
            border = if (!isDarkTheme) androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFD0E4D0)) else null,
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .testTag("popup_calculator_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Handle Pill
                Box(
                    modifier = Modifier
                        .width(36.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(handleColor)
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Quick Add Amount Presets (+10, +50, +100, +500, +1000)
                val presets = listOf(10.0, 50.0, 100.0, 500.0, 1000.0)
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(presets) { preset ->
                        AssistChip(
                            onClick = { addPreset(preset) },
                            label = {
                                Text(
                                    text = "+${preset.toInt()}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = presetChipBg,
                                labelColor = presetChipLabel
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(28.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // If percentageBaseAmount is available, display a subtle helper badge
                if (percentageBaseAmount != null && percentageBaseAmount > 0) {
                    val baseFmt = LanguageHelper.formatCurrency(percentageBaseAmount, languageMode)
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = if (languageMode == LanguageMode.BANGLA) "মূল ট্রান্সফার পরিমাণ: $baseFmt" else "Transfer Amount: $baseFmt",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                // Display Screen
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = screenBg,
                    border = if (!isDarkTheme) androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC8E6C9)) else null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        val hasOperator = expression.contains("+") ||
                                expression.contains("−") ||
                                expression.contains("-") ||
                                expression.contains("×") ||
                                expression.contains("÷") ||
                                expression.contains("%")

                        // Formula / Sub-expression if operator or % is used
                        if (hasOperator) {
                            Text(
                                text = expression,
                                fontSize = 16.sp,
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Medium,
                                color = formulaTextColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                        }

                        // Main Big Value Display (Lively calculated result)
                        val displayValue = when {
                            hasError -> "Error"
                            expression.isEmpty() -> "0"
                            !hasOperator -> expression
                            previewResult != null -> {
                                val res = previewResult!!
                                if (res % 1.0 == 0.0) {
                                    res.toLong().toString()
                                } else {
                                    String.format(Locale.US, "%.2f", res)
                                }
                            }
                            else -> expression
                        }

                        Text(
                            text = displayValue,
                            fontSize = 38.sp,
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Bold,
                            color = mainResultTextColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Frequent Percentage Suggestions Row (Between amount screen and keypad buttons)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .height(30.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(percentIconBg)
                            .padding(horizontal = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Percent,
                                contentDescription = "Percent",
                                tint = percentIconTint,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    LazyRow(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        items(frequentPercentages) { pct ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = percentChipBg,
                                border = if (!isDarkTheme) androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC8E6C9)) else null,
                                modifier = Modifier
                                    .height(30.dp)
                                    .clickable { applyPercentageSuggestion(pct) }
                                    .testTag("pct_chip_$pct")
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = pct,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = percentChipText
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 5x4 Keypad matching layout

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Row 1: 7, 8, 9, ÷
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CalcButton(text = "7", bg = numBgColor, textColor = numTextColor, modifier = Modifier.weight(1f)) { append("7") }
                        CalcButton(text = "8", bg = numBgColor, textColor = numTextColor, modifier = Modifier.weight(1f)) { append("8") }
                        CalcButton(text = "9", bg = numBgColor, textColor = numTextColor, modifier = Modifier.weight(1f)) { append("9") }
                        CalcButton(text = "÷", bg = opBgColor, textColor = opTextColor, modifier = Modifier.weight(1f)) { append("÷") }
                    }

                    // Row 2: 4, 5, 6, ×
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CalcButton(text = "4", bg = numBgColor, textColor = numTextColor, modifier = Modifier.weight(1f)) { append("4") }
                        CalcButton(text = "5", bg = numBgColor, textColor = numTextColor, modifier = Modifier.weight(1f)) { append("5") }
                        CalcButton(text = "6", bg = numBgColor, textColor = numTextColor, modifier = Modifier.weight(1f)) { append("6") }
                        CalcButton(text = "×", bg = opBgColor, textColor = opTextColor, modifier = Modifier.weight(1f)) { append("×") }
                    }

                    // Row 3: 1, 2, 3, −
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CalcButton(text = "1", bg = numBgColor, textColor = numTextColor, modifier = Modifier.weight(1f)) { append("1") }
                        CalcButton(text = "2", bg = numBgColor, textColor = numTextColor, modifier = Modifier.weight(1f)) { append("2") }
                        CalcButton(text = "3", bg = numBgColor, textColor = numTextColor, modifier = Modifier.weight(1f)) { append("3") }
                        CalcButton(text = "−", bg = opBgColor, textColor = opTextColor, modifier = Modifier.weight(1f)) { append("−") }
                    }

                    // Row 4: ., 0, %, +
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CalcButton(text = ".", bg = numBgColor, textColor = numTextColor, modifier = Modifier.weight(1f)) { append(".") }
                        CalcButton(text = "0", bg = numBgColor, textColor = numTextColor, modifier = Modifier.weight(1f)) { append("0") }
                        CalcButton(text = "%", bg = numBgColor, textColor = numTextColor, modifier = Modifier.weight(1f)) { append("%") }
                        CalcButton(text = "+", bg = opBgColor, textColor = opTextColor, modifier = Modifier.weight(1f)) { append("+") }
                    }

                    // Row 5: C, OK (2 columns width), ⌫
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Clear Button (C)
                        CalcButton(
                            text = "C",
                            bg = clearBgColor,
                            textColor = clearTextColor,
                            modifier = Modifier.weight(1f),
                            onClick = { clear() }
                        )

                        // OK Confirm Button (spans 2 columns)
                        Box(
                            modifier = Modifier
                                .weight(2f)
                                .height(56.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(okBgColor)
                                .clickable {
                                    val finalVal = previewResult ?: 0.0
                                    onValueConfirmed(finalVal)
                                    onDismiss()
                                }
                                .testTag("calculator_ok_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "OK",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = okTextColor,
                                textAlign = TextAlign.Center
                            )
                        }

                        // Backspace Button (⌫)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(opBgColor)
                                .clickable { backspace() }
                                .testTag("calculator_backspace_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Backspace,
                                contentDescription = "Backspace",
                                tint = opTextColor,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalcButton(
    text: String,
    bg: Color,
    textColor: Color,
    modifier: Modifier = Modifier,
    border: androidx.compose.foundation.BorderStroke? = null,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(56.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .then(if (border != null) Modifier.border(border, RoundedCornerShape(14.dp)) else Modifier)
            .clickable(onClick = onClick)
            .testTag("calc_btn_$text"),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = if (text == "−" || text == "+" || text == "×" || text == "÷") 26.sp else 24.sp,
            fontWeight = FontWeight.Bold,
            color = textColor,
            textAlign = TextAlign.Center
        )
    }
}
