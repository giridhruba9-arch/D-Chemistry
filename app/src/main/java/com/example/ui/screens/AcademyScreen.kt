package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.MainViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Simple enum to represent active view state in Academy screen
enum class AcademyView {
    DASHBOARD,
    ELEMENT_QUIZ,
    EQUATION_BALANCER,
    REACTION_MATCHER
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AcademyScreen(viewModel: MainViewModel) {
    var activeView by remember { mutableStateOf(AcademyView.DASHBOARD) }
    val isDarkTheme by viewModel.isDarkTheme.collectAsState()
    val gameScores by viewModel.gameScores.collectAsState()
    
    // Gradient backgrounds based on theme
    val scaffoldBg = if (isDarkTheme) {
        Brush.verticalGradient(
            colors = listOf(
                MaterialTheme.colorScheme.background,
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                MaterialTheme.colorScheme.background,
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f)
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(scaffoldBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Screen Header & Back Action
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                if (activeView != AcademyView.DASHBOARD) {
                    IconButton(
                        onClick = { activeView = AcademyView.DASHBOARD },
                        modifier = Modifier
                            .testTag("academy_back_btn")
                            .minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back to Academy Dashboard",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                } else {
                    Icon(
                        imageVector = Icons.Default.School,
                        contentDescription = "Academy Logo",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                }

                Column {
                    Text(
                        text = when (activeView) {
                            AcademyView.DASHBOARD -> "D Academy"
                            AcademyView.ELEMENT_QUIZ -> "Element Trivia"
                            AcademyView.EQUATION_BALANCER -> "Equation Balancing Arcade"
                            AcademyView.REACTION_MATCHER -> "Reaction Predictor"
                        },
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    )
                    Text(
                        text = when (activeView) {
                            AcademyView.DASHBOARD -> "Gamified chemical learning hub & statistics"
                            AcademyView.ELEMENT_QUIZ -> "Test atomic weight, categories & symbols"
                            AcademyView.EQUATION_BALANCER -> "Interact with molecular stoichiometric coefficients"
                            AcademyView.REACTION_MATCHER -> "Predict products & identify chemical categories"
                        },
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    )
                }
            }

            Divider(
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f),
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Screen content switcher
            when (activeView) {
                AcademyView.DASHBOARD -> {
                    AcademyDashboardView(
                        viewModel = viewModel,
                        scores = gameScores,
                        isDarkTheme = isDarkTheme,
                        onNavigate = { view ->
                            activeView = view
                            when (view) {
                                AcademyView.ELEMENT_QUIZ -> viewModel.startNewElementQuiz()
                                AcademyView.EQUATION_BALANCER -> viewModel.startNewEquationChallenge()
                                AcademyView.REACTION_MATCHER -> viewModel.startNewReactionChallenge()
                                else -> {}
                            }
                        }
                    )
                }
                AcademyView.ELEMENT_QUIZ -> {
                    ElementQuizView(viewModel = viewModel)
                }
                AcademyView.EQUATION_BALANCER -> {
                    EquationBalancerGameView(viewModel = viewModel)
                }
                AcademyView.REACTION_MATCHER -> {
                    ReactionGameView(viewModel = viewModel)
                }
            }
        }
    }
}

// ==========================================
// 1. DASHBOARD AND PROGRESS TRACKER
// ==========================================
@Composable
fun AcademyDashboardView(
    viewModel: MainViewModel,
    scores: List<com.example.db.GameScore>,
    isDarkTheme: Boolean,
    onNavigate: (AcademyView) -> Unit
) {
    // Basic stats calculation
    val elementScores = scores.filter { it.gameType == "ELEMENTS" }
    val equationScores = scores.filter { it.gameType == "EQUATIONS" }
    val reactionScores = scores.filter { it.gameType == "REACTIONS" }

    val totalPoints = scores.sumOf { it.score }
    val totalAnswered = scores.sumOf { it.totalQuestions }
    val globalAccuracy = if (totalAnswered > 0) (totalPoints * 100) / totalAnswered else 0

    // Visual Trophy/Rank designation based on custom points system
    val userRank = when {
        totalPoints >= 15 -> "Stellar Alchemist 🧪"
        totalPoints >= 8 -> "Stoichiometry Hero ⚛️"
        totalPoints >= 3 -> "Hydrogen Novice 🎈"
        else -> "Chemistry Apprentice 🔬"
    }

    // Top Level Summary Stats
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = "Trophy Rank",
                    tint = Color(0xFFFFCA28),
                    modifier = Modifier.size(36.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = userRank,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Current Academic Grade",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Text(
                        text = "$totalPoints",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Score Pool",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${scores.size}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "Challenges",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Text(
                        text = "$globalAccuracy%",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                    Text(
                        text = "Accuracy",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    // THEME SWITCH SETTING OPTION
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
            .testTag("setting_theme_card")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (isDarkTheme) Icons.Default.DarkMode else Icons.Default.LightMode,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Visual Aesthetic Mode",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isDarkTheme) "Glowing Cosmic Dark Theme" else "Pristine Elemental Light Theme",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
            }
            Switch(
                checked = isDarkTheme,
                onCheckedChange = { viewModel.toggleTheme() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.primary,
                    checkedTrackColor = MaterialTheme.colorScheme.primaryContainer
                ),
                modifier = Modifier.testTag("theme_setting_switch")
            )
        }
    }

    // LIST OF GAMIFIED LEARNING MODULES
    Text(
        text = "Select Gamified Module",
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(bottom = 12.dp)
    )

    // Module Card 1: Element Properties
    GameModuleCard(
        title = "Element Properties Trivia",
        description = "Dynamic questions testing your knowledge of chemical symbols, atomic numbers, element families, and STP states of matter.",
        pointsText = "Infinite Quiz • 5 per round",
        icon = Icons.Default.Science,
        iconTint = MaterialTheme.colorScheme.primary,
        testTag = "start_elements_quiz_card",
        onClick = { onNavigate(AcademyView.ELEMENT_QUIZ) }
    )

    // Module Card 2: Equation Balancing
    GameModuleCard(
        title = "Stoichiometric Balancing",
        description = "Interactive stoichiometry challenge. Play with coefficient dials to align reactants & products in perfectly balanced reactions.",
        pointsText = "Equation Arcade • 1 point per match",
        icon = Icons.Default.Settings,
        iconTint = MaterialTheme.colorScheme.secondary,
        testTag = "start_equations_arcade_card",
        onClick = { onNavigate(AcademyView.EQUATION_BALANCER) }
    )

    // Module Card 3: Reaction Predictor
    GameModuleCard(
        title = "Reaction Path Matcher",
        description = "Analyze mixed chemicals, predict final product combinations, and identify reaction classes dynamically.",
        pointsText = "Color Lab Matcher • 1 point per match",
        icon = Icons.Default.FlashOn,
        iconTint = MaterialTheme.colorScheme.tertiary,
        testTag = "start_reactions_game_card",
        onClick = { onNavigate(AcademyView.REACTION_MATCHER) }
    )

    // Clear Score button at the bottom
    if (scores.isNotEmpty()) {
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = { viewModel.clearGameScores() },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.1f), contentColor = MaterialTheme.colorScheme.error),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("clear_academy_scores_btn")
        ) {
            Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Reset Academy Scores & History", fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun GameModuleCard(
    title: String,
    description: String,
    pointsText: String,
    icon: ImageVector,
    iconTint: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
            .clickable { onClick() }
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .background(iconTint.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Start game module",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = pointsText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = iconTint
                )
            }
        }
    }
}


// ==========================================
// 2. MODULE 1: ELEMENT PROPERTIES QUIZ SCREEN
// ==========================================
@Composable
fun ElementQuizView(viewModel: MainViewModel) {
    val qIdx by viewModel.quizCurrentIndex.collectAsState()
    val score by viewModel.quizScore.collectAsState()
    val questions by viewModel.quizQuestions.collectAsState()
    val chosenIdx by viewModel.quizSelectedAnswer.collectAsState()
    val finished by viewModel.quizIsFinished.collectAsState()

    if (questions.isEmpty()) {
        Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    if (finished) {
        // Completion Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth().testTag("quiz_complete_card")
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(24.dp).fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = null,
                    tint = Color(0xFF4ADE80),
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Quiz Terminated!",
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "You scored $score out of ${questions.size} on Element Properties",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(16.dp))
                
                // Feedback text
                val percentage = (score * 100) / questions.size
                Text(
                    text = when {
                        percentage >= 80 -> "Outstanding achievement! You possess stellar elemental memory. 🎓"
                        percentage >= 60 -> "Valiant performance! A little chemical study will make you a molecular master. 👍"
                        else -> "Keep studying! Element states of matter and symbols become second nature with practice. 📚"
                    },
                    textAlign = TextAlign.Center,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                )

                Spacer(modifier = Modifier.height(24.dp))
                
                Button(
                    onClick = { viewModel.startNewElementQuiz() },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("restart_quiz_btn")
                ) {
                    Text("Retake Board Quiz", fontWeight = FontWeight.Bold)
                }
            }
        }
    } else {
        val currentQuestion = questions.getOrNull(qIdx) ?: return
        
        Column(modifier = Modifier.fillMaxWidth()) {
            // Status bar progress indicator
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
            ) {
                Text(
                    text = "Question ${qIdx + 1} of ${questions.size}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Points: $score",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }

            LinearProgressIndicator(
                progress = (qIdx + 1).toFloat() / questions.size,
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f),
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)).padding(bottom = 16.dp)
            )

            // Prompt Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)),
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
            ) {
                Text(
                    text = currentQuestion.prompt,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(20.dp),
                    lineHeight = 20.sp
                )
            }

            // Options List
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                currentQuestion.options.forEachIndexed { optIdx, optionText ->
                    val isChosen = chosenIdx == optIdx
                    val isCorrect = optIdx == currentQuestion.correctIndex
                    val isSubmitted = chosenIdx != null

                    // Option card background styling
                    val containerColor = when {
                        !isSubmitted -> MaterialTheme.colorScheme.surface
                        isChosen && isCorrect -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f)
                        isChosen && !isCorrect -> MaterialTheme.colorScheme.error.copy(alpha = 0.12f)
                        isCorrect -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f)
                        else -> MaterialTheme.colorScheme.surface
                    }

                    val borderColor = when {
                        !isSubmitted -> if (isChosen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                        isChosen && isCorrect -> MaterialTheme.colorScheme.tertiary
                        isChosen && !isCorrect -> MaterialTheme.colorScheme.error
                        isCorrect -> MaterialTheme.colorScheme.tertiary
                        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                    }

                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = containerColor),
                        border = BorderStroke(1.5.dp, borderColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !isSubmitted) { viewModel.selectQuizAnswer(optIdx) }
                            .testTag("quiz_option_$optIdx")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(14.dp)
                        ) {
                            Text(
                                text = listOf("A", "B", "C", "D")[optIdx],
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp,
                                color = if (isSubmitted && isCorrect) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .size(24.dp)
                                    .background(
                                        color = if (isSubmitted && isCorrect) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                        shape = RoundedCornerShape(6.dp)
                                    )
                                    .wrapContentSize(Alignment.Center)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = optionText,
                                fontSize = 13.sp,
                                fontWeight = if (isChosen) FontWeight.SemiBold else FontWeight.Normal,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Review / Next step block
            AnimatedVisibility(
                visible = chosenIdx != null,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
                    val wasCorrect = chosenIdx == currentQuestion.correctIndex
                    
                    // Explanation panel
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = if (wasCorrect) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.08f) else MaterialTheme.colorScheme.error.copy(alpha = 0.04f)),
                        border = BorderStroke(1.dp, if (wasCorrect) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.error.copy(alpha = 0.15f)),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = if (wasCorrect) "✔ Correct Answer!" else "✘ Incorrect prediction.",
                                fontWeight = FontWeight.Bold,
                                color = if (wasCorrect) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error,
                                fontSize = 13.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = currentQuestion.explanation,
                                fontSize = 11.sp,
                                lineHeight = 15.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f)
                            )
                        }
                    }

                    Button(
                        onClick = { viewModel.nextQuizQuestion() },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("next_quiz_btn")
                    ) {
                        Text(
                            text = if (qIdx == questions.size - 1) "Finish Quiz" else "Next Question",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}


// ==========================================
// 3. MODULE 2: INTERACTIVE EQUATION BALANCER
// ==========================================
@Composable
fun EquationBalancerGameView(viewModel: MainViewModel) {
    val challengeFlow by viewModel.equationCurrentChallenge.collectAsState()
    val coefficients by viewModel.equationCurrentCoefficients.collectAsState()
    val isEvaluated by viewModel.equationChecked.collectAsState()
    val isCorrect by viewModel.equationIsCorrect.collectAsState()
    val streakScore by viewModel.equationScore.collectAsState()

    val challenge = challengeFlow
    if (challenge == null) {
        Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Level: ${challenge.difficulty}",
                        fontWeight = FontWeight.Bold,
                        color = when (challenge.difficulty) {
                            "Easy" -> MaterialTheme.colorScheme.tertiary
                            "Medium" -> MaterialTheme.colorScheme.secondary
                            else -> MaterialTheme.colorScheme.error
                        },
                        fontSize = 11.sp
                    )
                    Text(
                        text = "Score Pool: $streakScore",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 11.sp
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Dials stoichiometry of coefficients using controls below to satisfy conservation of atomic species on both reactents and products sides.",
                    lineHeight = 15.sp,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                )
            }
        }

        // The interactive Equation balance board
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, if (isEvaluated && isCorrect) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp).testTag("equation_game_board")
        ) {
            Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Chemical Equation Balance",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // Layout elements beautifully in a scrollable Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Render reactents
                    challenge.reactants.forEachIndexed { rIdx, sub ->
                        val coeffIdx = rIdx
                        val coeffVal = coefficients.getOrNull(coeffIdx) ?: 1

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(4.dp)
                        ) {
                            CoefficientGamepadInput(
                                value = coeffVal,
                                enabled = !isEvaluated,
                                onIncrease = { viewModel.updateEquationCoefficient(coeffIdx, true) },
                                onDecrease = { viewModel.updateEquationCoefficient(coeffIdx, false) },
                                testTag = "eq_reactant_$rIdx"
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = sub,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (rIdx < challenge.reactants.size - 1) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "+",
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                        }
                    }

                    // Separation yield arrow
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "➔",
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }

                    // Render products
                    challenge.products.forEachIndexed { pIdx, sub ->
                        val coeffIdx = challenge.reactants.size + pIdx
                        val coeffVal = coefficients.getOrNull(coeffIdx) ?: 1

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(4.dp)
                        ) {
                            CoefficientGamepadInput(
                                value = coeffVal,
                                enabled = !isEvaluated,
                                onIncrease = { viewModel.updateEquationCoefficient(coeffIdx, true) },
                                onDecrease = { viewModel.updateEquationCoefficient(coeffIdx, false) },
                                testTag = "eq_product_$pIdx"
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = sub,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                            if (pIdx < challenge.products.size - 1) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "+",
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                        }
                    }
                }
            }
        }

        // Actions panel
        if (!isEvaluated) {
            Button(
                onClick = { viewModel.checkEquationAnswer() },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("eq_verify_btn")
            ) {
                Text("Verify Coefficients Match", fontWeight = FontWeight.Bold)
            }
        } else {
            Column(modifier = Modifier.fillMaxWidth()) {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = if (isCorrect) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.12f) else MaterialTheme.colorScheme.error.copy(alpha = 0.08f)),
                    border = BorderStroke(1.dp, if (isCorrect) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = if (isCorrect) "✔ Match Confirmed! Stoichiometry Perfect." else "✘ Imbalance Detected.",
                            fontWeight = FontWeight.Bold,
                            color = if (isCorrect) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error,
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isCorrect) "Splendid work. Both sides have an equal quantity of atoms representing conservation of matter." else "Keep toggling the coefficient numbers! Compare the total count of atomic elements on reactant left vs product right sides.",
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f)
                        )
                    }
                }

                Button(
                    onClick = { viewModel.startNewEquationChallenge() },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("eq_next_btn")
                ) {
                    Text("Load Another Challenge", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun CoefficientGamepadInput(
    value: Int,
    enabled: Boolean,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit,
    testTag: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .background(if (enabled && value > 1) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else Color.Transparent, RoundedCornerShape(8.dp, 0.dp, 0.dp, 8.dp))
                .clickable(enabled = enabled && value > 1) { onDecrease() },
            contentAlignment = Alignment.Center
        ) {
            Text("-", color = if (enabled && value > 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
        }
        Text(
            text = "$value",
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = if (value > 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
        Box(
            modifier = Modifier
                .size(24.dp)
                .background(if (enabled) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else Color.Transparent, RoundedCornerShape(0.dp, 8.dp, 8.dp, 0.dp))
                .clickable(enabled = enabled) { onIncrease() },
            contentAlignment = Alignment.Center
        ) {
            Text("+", color = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
        }
    }
}


// ==========================================
// 4. MODULE 3: CHEMICAL REACTION MATCHER SCREEN
// ==========================================
@Composable
fun ReactionGameView(viewModel: MainViewModel) {
    val challengeFlow by viewModel.reactionCurrentChallenge.collectAsState()
    val chosenOption by viewModel.reactionSelectedAnswer.collectAsState()
    val isEvaluated by viewModel.reactionIsChecked.collectAsState()
    val isCorrect by viewModel.reactionIsCorrect.collectAsState()
    val statsScore by viewModel.reactionScore.collectAsState()

    val item = challengeFlow
    if (item == null) {
        Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Reaction Module Matcher",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 11.sp
                    )
                    Text(
                        text = "Score Pool: $statsScore",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.tertiary,
                        fontSize = 11.sp
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "A chemical reactant formulation is proposed on the reaction card. Predict the correct resulting chemical product combination and review its reaction type.",
                    lineHeight = 15.sp,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                )
            }
        }

        // Active Lab Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp).testTag("reaction_challenge_board")
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Reaction Type: ${item.reactionType}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
                
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = item.equationLeft,
                        fontWeight = FontWeight.Black,
                        fontSize = 20.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "➔",
                        fontWeight = FontWeight.Black,
                        fontSize = 22.sp,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = if (isEvaluated) item.correctRight else "? ? ?",
                        fontWeight = FontWeight.Black,
                        fontSize = 20.sp,
                        color = if (isEvaluated) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                    )
                }
            }
        }

        // Option Choices
        Text(
            text = "Select Product Mix Solution:",
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item.options.forEachIndexed { optIdx, optionText ->
                val isChosen = chosenOption == optIdx
                val isCorrectAnswer = optionText == item.correctRight
                
                val itemBg = when {
                    !isEvaluated -> if (isChosen) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                    isChosen && isCorrectAnswer -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f)
                    isChosen && !isCorrectAnswer -> MaterialTheme.colorScheme.error.copy(alpha = 0.12f)
                    isCorrectAnswer -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f)
                    else -> MaterialTheme.colorScheme.surface
                }

                val itemBorder = when {
                    !isEvaluated -> if (isChosen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    isChosen && isCorrectAnswer -> MaterialTheme.colorScheme.tertiary
                    isChosen && !isCorrectAnswer -> MaterialTheme.colorScheme.error
                    isCorrectAnswer -> MaterialTheme.colorScheme.tertiary
                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                }

                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = itemBg),
                    border = BorderStroke(1.5.dp, itemBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !isEvaluated) { viewModel.selectReactionAnswer(optIdx) }
                        .testTag("reaction_option_$optIdx")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = isChosen,
                            onClick = { viewModel.selectReactionAnswer(optIdx) },
                            enabled = !isEvaluated,
                            modifier = Modifier.testTag("reaction_radio_$optIdx")
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = optionText,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Evaluation Action
        if (!isEvaluated) {
            Button(
                onClick = { viewModel.checkReactionAnswer() },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                enabled = chosenOption != null,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("reaction_submit_btn")
            ) {
                Text("Confirm Chemistry Reaction", fontWeight = FontWeight.Bold)
            }
        } else {
            Column(modifier = Modifier.fillMaxWidth()) {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = if (isCorrect) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.12f) else MaterialTheme.colorScheme.error.copy(alpha = 0.08f)),
                    border = BorderStroke(1.dp, if (isCorrect) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = if (isCorrect) "✔ Synthesis Prediction Perfect!" else "✘ Erroneous Mixture.",
                            fontWeight = FontWeight.Bold,
                            color = if (isCorrect) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error,
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = item.description,
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f)
                        )
                    }
                }

                Button(
                    onClick = { viewModel.startNewReactionChallenge() },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("reaction_next_btn")
                ) {
                    Text("Load Next Reaction Match", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
