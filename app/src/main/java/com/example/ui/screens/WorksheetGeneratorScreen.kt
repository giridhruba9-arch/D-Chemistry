package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.MainViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WorksheetGeneratorScreen(viewModel: MainViewModel) {
    val difficulty by viewModel.worksheetDifficulty.collectAsState()
    val category by viewModel.worksheetCategory.collectAsState()
    val questions by viewModel.activeWorksheet.collectAsState()
    val studentAnswers by viewModel.studentAnswers.collectAsState()
    val score by viewModel.worksheetScore.collectAsState()
    val isSubmitted by viewModel.isWorksheetSubmitted.collectAsState()
    val history by viewModel.worksheetHistory.collectAsState()

    var showHistoryOnly by remember { mutableStateOf(false) }
    var printModeEnabled by remember { mutableStateOf(false) }

    val categoriesList = listOf("Mixed", "Synthesis", "Decomposition", "Single Replacement", "Double Replacement", "Combustion")
    val difficultiesList = listOf("Any", "Easy", "Medium", "Hard")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surfaceVariant
                    )
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Section Title
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 12.dp)
        ) {
            Icon(Icons.Default.BorderColor, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Assignment Workspace",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                )
                Text(
                    text = "Automatic chemical worksheet generator & exam practicing.",
                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
                )
            }
        }

        // Horizontal toggle: Generator setup vs. Historic results
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            Button(
                onClick = { showHistoryOnly = false },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (!showHistoryOnly) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                    contentColor = if (!showHistoryOnly) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                ),
                shape = RoundedCornerShape(10.dp, 0.dp, 0.dp, 10.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
            ) {
                Text("Generate Exercises", fontSize = 12.sp)
            }
            Button(
                onClick = { showHistoryOnly = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (showHistoryOnly) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                    contentColor = if (showHistoryOnly) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                ),
                shape = RoundedCornerShape(0.dp, 10.dp, 10.dp, 0.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .testTag("worksheet_history_tab")
            ) {
                Text("Practice History", fontSize = 12.sp)
            }
        }

        if (showHistoryOnly) {
            // HISTORY VIEW PANEL
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Historical Scorecards",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 15.sp
                        )
                        if (history.isNotEmpty()) {
                            TextButton(
                                onClick = { viewModel.clearHistory() },
                                modifier = Modifier.testTag("clear_history_button")
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.error)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Clear History", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (history.isEmpty()) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp)
                        ) {
                            Icon(Icons.Default.HourglassEmpty, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f), modifier = Modifier.size(36.dp))
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("No history recorded yet.", color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f), fontSize = 13.sp)
                            Text("Complete worksheets on the adjacent tab to record scores.", color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f), fontSize = 11.sp)
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            history.forEach { ws ->
                                val dateStr = remember(ws.dateMillis) {
                                    val date = Date(ws.dateMillis)
                                    SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(date)
                                }
                                val scorePercent = ((ws.scoreObtained.toDouble() / ws.totalQuestions.toDouble()) * 100).toInt()

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.background, RoundedCornerShape(10.dp))
                                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                                        .padding(12.dp)
                                        .testTag("history_item_${ws.id}")
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = ws.title,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )

                                        Box(
                                            modifier = Modifier
                                                .background(
                                                    if (scorePercent >= 80) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f) else Color(0xFFFF9100).copy(alpha = 0.2f),
                                                    RoundedCornerShape(6.dp)
                                                )
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = "${ws.scoreObtained}/${ws.totalQuestions} ($scorePercent%)",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = if (scorePercent >= 80) MaterialTheme.colorScheme.tertiary else Color(0xFFFF9100)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Category: ${ws.category} • Difficulty: ${ws.difficulty} • $dateStr",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // EXERCISES COMPILING AND SOLVING PANEL
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Customize Generated Sheet",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // Reaction filter pills
                    Text("Reaction Category:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f), modifier = Modifier.padding(bottom = 6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                    ) {
                        categoriesList.forEach { cat ->
                            val isSelected = category == cat
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .background(
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.background,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .border(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                    .clickable { viewModel.worksheetCategory.value = cat }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                    .testTag("select_ws_cat_$cat")
                            ) {
                                Text(
                                    text = cat,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    // Difficulty selector pills
                    Text("Difficulty Threshold:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f), modifier = Modifier.padding(bottom = 6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                    ) {
                        difficultiesList.forEach { diff ->
                            val isSelected = difficulty == diff
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .background(
                                        color = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.background,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .border(1.dp, if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                    .clickable { viewModel.worksheetDifficulty.value = diff }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                                    .testTag("select_ws_diff_$diff")
                            ) {
                                Text(
                                    text = diff,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = if (isSelected) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    // Generate Workspace Action
                    Button(
                        onClick = { viewModel.generateWorksheet() },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("generate_worksheet_button")
                    ) {
                        Icon(Icons.Default.BorderColor, contentDescription = null, tint = MaterialTheme.colorScheme.onTertiary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Compile New Assignment", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onTertiary)
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // ACTIVE WORKSHEET SOLVER INTERFACE
            AnimatedVisibility(
                visible = questions.isNotEmpty(),
                enter = fadeIn() + expandVertically()
            ) {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("worksheet_solver_panel")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Active Chemistry Sheet",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            // Toggle print-friendly layout
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Format Print", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
                                Checkbox(
                                    checked = printModeEnabled,
                                    onCheckedChange = { printModeEnabled = it },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = MaterialTheme.colorScheme.primary,
                                        checkmarkColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    modifier = Modifier.testTag("format_print_checkbox")
                                )
                            }
                        }

                        Text(
                            text = "Solve on-screen by entering stoichiometric coefficients in the blanks (Type 1 or leave blank if coefficient is 1).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.82f),
                            lineHeight = 15.sp,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )

                        // Questions listing
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            questions.forEachIndexed { qIdx, question ->
                                val answers = studentAnswers[qIdx] ?: emptyList()
                                val expectedCoeffs = question.reactantCoeffs + question.productCoeffs

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            if (isSubmitted) {
                                                val isCorrect = checkQuestionCorrectness(answers, expectedCoeffs)
                                                if (isCorrect) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.08f) else MaterialTheme.colorScheme.error.copy(alpha = 0.08f)
                                            } else MaterialTheme.colorScheme.background,
                                            RoundedCornerShape(12.dp)
                                        )
                                        .border(
                                            width = 1.dp,
                                            color = if (isSubmitted) {
                                                val isCorrect = checkQuestionCorrectness(answers, expectedCoeffs)
                                                if (isCorrect) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error
                                            } else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .padding(14.dp)
                                ) {
                                    // Question Header: Category & Level
                                    Row(
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "Exercise #${qIdx + 1} (${question.category})",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                        )
                                        if (isSubmitted) {
                                            val isCorrect = checkQuestionCorrectness(answers, expectedCoeffs)
                                            Text(
                                                text = if (isCorrect) "✔ Correct" else "✘ Incorrect",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isCorrect) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error
                                            )
                                        } else {
                                            Text(
                                                text = question.difficulty,
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.secondary,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    // Chemical balancing equation editor row
                                    // A + B -> C + D
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        // Reactants
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            question.reactantFormulae.forEachIndexed { rIdx, f ->
                                                val ansIdx = rIdx
                                                CoefficientInputBox(
                                                    value = answers.getOrNull(ansIdx) ?: "",
                                                    onValueChange = { viewModel.updateStudentAnswer(qIdx, ansIdx, it) },
                                                    enabled = !isSubmitted,
                                                    expected = if (printModeEnabled && isSubmitted) expectedCoeffs[ansIdx].toString() else null,
                                                    id = "ws_q_${qIdx}_c_$ansIdx"
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(text = f, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                                if (rIdx < question.reactantFormulae.size - 1) {
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(text = "+", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                }
                                            }
                                        }

                                        // Directional arrow symbol
                                        Text(
                                            text = "➔",
                                            fontSize = 18.sp,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(vertical = 4.dp)
                                        )

                                        // Products
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            question.productFormulae.forEachIndexed { pIdx, f ->
                                                val ansIdx = question.reactantFormulae.size + pIdx
                                                CoefficientInputBox(
                                                    value = answers.getOrNull(ansIdx) ?: "",
                                                    onValueChange = { viewModel.updateStudentAnswer(qIdx, ansIdx, it) },
                                                    enabled = !isSubmitted,
                                                    expected = if (printModeEnabled && isSubmitted) expectedCoeffs[ansIdx].toString() else null,
                                                    id = "ws_q_${qIdx}_c_$ansIdx"
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(text = f, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                                if (pIdx < question.productFormulae.size - 1) {
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(text = "+", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                }
                                            }
                                        }
                                    }

                                    // Display correct answer keys on subtraction
                                    if (isSubmitted && !checkQuestionCorrectness(answers, expectedCoeffs)) {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text(
                                            text = "Correct Answer Solution: ${question.balancedAnswer}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Score Report section
                        if (isSubmitted && score != null) {
                            val total = questions.size
                            val pct = ((score!!.toDouble() / total.toDouble()) * 100).toInt()

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.background, RoundedCornerShape(12.dp))
                                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                    .padding(16.dp)
                                    .testTag("score_report_badge")
                            ) {
                                Text("ASSIGNMENT RESULT", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
                                Row(
                                    verticalAlignment = Alignment.Bottom,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "$score/$total",
                                        style = MaterialTheme.typography.headlineLarge,
                                        fontWeight = FontWeight.Black,
                                        color = if (pct >= 80) MaterialTheme.colorScheme.tertiary else Color(0xFFFF9100)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Correct", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f), fontWeight = FontWeight.SemiBold)
                                }
                                Text(
                                    text = "Your accuracy rating is $pct%. ${if (pct >= 80) "Excellent comprehension!" else "Practicing regularly boosts memorization."}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                                    textAlign = TextAlign.Center
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                        }

                        // Bottom Actions: Submit answers OR compile again
                        if (!isSubmitted) {
                            Button(
                                onClick = { viewModel.submitWorksheetAnswers() },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("submit_answers_button")
                            ) {
                                Text("Submit & Grade Assignment", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onTertiary)
                            }
                        } else {
                            Button(
                                onClick = { viewModel.generateWorksheet() },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("solve_new_worksheet_button")
                            ) {
                                Text("Load Another Set of Exercises", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CoefficientInputBox(
    value: String,
    onValueChange: (String) -> Unit,
    enabled: Boolean,
    expected: String? = null,
    id: String
) {
    Box(
        modifier = Modifier
            .width(36.dp)
            .height(36.dp)
            .background(
                if (enabled) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.surfaceVariant,
                RoundedCornerShape(6.dp)
            )
            .border(
                width = 1.dp,
                color = if (expected != null) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                shape = RoundedCornerShape(6.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        BasicTextField(
            value = value,
            onValueChange = {
                if (it.length <= 2 && (it.isEmpty() || it.all { c -> c.isDigit() })) {
                    onValueChange(it)
                }
            },
            enabled = enabled,
            textStyle = LocalTextStyle.current.copy(
                color = if (expected != null) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            ),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier
                .fillMaxWidth()
                .padding(2.dp)
                .testTag(id)
        )
        // If print/formatted & submitted, we can draw a ghost overlay check helper
        if (value.isEmpty() && !enabled) {
            Text("1", color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

fun checkQuestionCorrectness(answers: List<String>, expectedCoeffs: List<Int>): Boolean {
    var isCorrect = true
    expectedCoeffs.forEachIndexed { cIdx, expected ->
        val scoreValStr = answers.getOrNull(cIdx)?.trim() ?: ""
        val studentVal = if (scoreValStr.isEmpty()) 1 else scoreValStr.toIntOrNull() ?: 1
        if (studentVal != expected) {
            isCorrect = false
        }
    }
    return isCorrect
}
