package com.gtavi.companion.ui.earn

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gtavi.companion.ui.components.*
import com.gtavi.companion.ui.theme.*

@Composable
fun QuizScreen(
    onFinished: (score: Int, total: Int, coinsEarned: Int) -> Unit,
    onBack: () -> Unit,
    viewModel: QuizViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.phase) {
        if (state.phase == QuizPhase.COMPLETE) {
            onFinished(state.score, state.questions.size, state.coinsEarned)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        // Top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = OnBackground)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "QUIZ",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = OnBackground
                )
                if (state.questions.isNotEmpty()) {
                    Text(
                        state.questions.getOrNull(state.currentIndex)?.category?.uppercase() ?: "",
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonPink
                    )
                }
            }
            CoinBalancePill(balance = state.coinsEarned.toLong())
        }

        when (state.phase) {
            QuizPhase.LOADING -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = NeonPink)
                }
            }
            QuizPhase.ANSWERING, QuizPhase.ANSWERED -> {
                val question = state.questions.getOrNull(state.currentIndex)
                if (question != null) {
                    QuizContent(
                        question = question,
                        questionNumber = state.currentIndex + 1,
                        total = state.questions.size,
                        selectedAnswer = state.selectedAnswer,
                        onAnswerSelected = viewModel::selectAnswer,
                        onNext = viewModel::nextQuestion,
                        phase = state.phase
                    )
                }
            }
            QuizPhase.COMPLETE -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = NeonPink)
                }
            }
        }
    }
}

@Composable
private fun QuizContent(
    question: com.gtavi.companion.core.data.model.QuizQuestion,
    questionNumber: Int,
    total: Int,
    selectedAnswer: Int?,
    onAnswerSelected: (Int) -> Unit,
    onNext: () -> Unit,
    phase: QuizPhase
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Progress bar
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Question $questionNumber/$total",
                    style = MaterialTheme.typography.labelMedium,
                    color = OnSurfaceMuted
                )
            }
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { questionNumber.toFloat() / total.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = NeonPink,
                trackColor = SurfaceVariant
            )
        }

        // Question card
        GradientCard(
            modifier = Modifier.fillMaxWidth(),
            brush = Brush.linearGradient(listOf(Color(0xFF1A0030), Surface))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = question.question,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    ),
                    color = OnBackground
                )
            }
        }

        // Answer buttons
        question.options.forEachIndexed { index, option ->
            AnswerButton(
                text = option,
                index = index,
                selectedAnswer = selectedAnswer,
                correctIndex = question.correctIndex,
                phase = phase,
                onClick = { onAnswerSelected(index) }
            )
        }

        // Post-answer CTAs
        AnimatedVisibility(
            visible = phase == QuizPhase.ANSWERED,
            enter = fadeIn() + expandVertically()
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                GradientButton(
                    text = if (questionNumber < total) "Next Question →" else "See Results",
                    onClick = onNext,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun AnswerButton(
    text: String,
    index: Int,
    selectedAnswer: Int?,
    correctIndex: Int,
    phase: QuizPhase,
    onClick: () -> Unit
) {
    val isAnswered = phase == QuizPhase.ANSWERED
    val isSelected = selectedAnswer == index
    val isCorrect = index == correctIndex

    val backgroundColor = when {
        !isAnswered -> SurfaceVariant
        isCorrect -> CorrectGreen.copy(alpha = 0.3f)
        isSelected && !isCorrect -> WrongRed.copy(alpha = 0.3f)
        else -> SurfaceVariant
    }
    val borderColor = when {
        !isAnswered -> Color.Transparent
        isCorrect -> CorrectGreen
        isSelected && !isCorrect -> WrongRed
        else -> Color.Transparent
    }
    val textColor = when {
        isAnswered && isCorrect -> CorrectGreen
        isAnswered && isSelected && !isCorrect -> WrongRed
        else -> OnSurface
    }

    val prefixes = listOf("A", "B", "C", "D")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(backgroundColor)
            .border(2.dp, borderColor, RoundedCornerShape(12.dp))
            .clickable(enabled = !isAnswered, onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(if (isAnswered && isCorrect) CorrectGreen else if (isAnswered && isSelected) WrongRed else Surface),
            contentAlignment = Alignment.Center
        ) {
            Text(
                prefixes[index],
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = if (isAnswered && (isCorrect || isSelected)) OnBackground else OnSurfaceMuted
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = textColor,
            modifier = Modifier.weight(1f)
        )
        if (isAnswered) {
            Icon(
                imageVector = if (isCorrect) Icons.Filled.CheckCircle else if (isSelected) Icons.Filled.Cancel else Icons.Filled.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (isCorrect) CorrectGreen else if (isSelected) WrongRed else Color.Transparent,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

// ── Quiz Result Screen ────────────────────────────────────────────────────────

@Composable
fun QuizResultScreen(
    score: Int,
    total: Int,
    coinsEarned: Int,
    onPlayAgain: () -> Unit = {},
    onBack: () -> Unit
) {
    val percentage = if (total > 0) score.toFloat() / total.toFloat() else 0f
    val emoji = when {
        percentage >= 0.9f -> "🏆"
        percentage >= 0.7f -> "⭐"
        percentage >= 0.5f -> "👍"
        else -> "💪"
    }
    val message = when {
        percentage >= 0.9f -> "Outstanding! You really know your GTA VI lore!"
        percentage >= 0.7f -> "Great score! Keep it up!"
        percentage >= 0.5f -> "Not bad — practice makes perfect!"
        else -> "Keep studying — you'll nail it next time!"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(emoji, fontSize = 72.sp)
        Spacer(Modifier.height(16.dp))
        Text(
            "Quiz Complete!",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = OnBackground
        )
        Spacer(Modifier.height(8.dp))
        Text(
            message,
            style = MaterialTheme.typography.bodyLarge,
            color = OnSurfaceMuted,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(32.dp))

        // Score card
        GradientCard(
            modifier = Modifier.fillMaxWidth(),
            brush = GTAVIGradients.brandDiagonal
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ResultStat(label = "Correct", value = "$score/$total")
                ResultStat(label = "Accuracy", value = "${(percentage * 100).toInt()}%")
                ResultStat(label = "Coins Earned", value = "🪙 $coinsEarned")
            }
        }
        Spacer(Modifier.height(24.dp))
        GradientButton(
            text = "Play Again (New Questions) 🔄",
            onClick = onPlayAgain,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, SurfaceVariant),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = OnSurface)
        ) {
            Text("Back to Quiz Center", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun ResultStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            value,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
            color = OnBackground
        )
        Text(label, style = MaterialTheme.typography.labelSmall, color = OnBackground.copy(alpha = 0.8f))
    }
}
