package com.wesleyng.citizenapp.ui.screen.quiz

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import com.wesleyng.citizenapp.data.model.enums.LanguageCode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizQuestionScreen(
    questionCount: Int,
    version: CivicVersion = CivicVersion.VERSION_2025,
    language: LanguageCode = LanguageCode.EN,
    onNavigateToResult: (Int, Int, Int) -> Unit = { _, _, _ -> },
    onNavigateBack: () -> Unit = {},
    viewModel: QuizViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(questionCount) {
        if (!uiState.quizStarted) {
            viewModel.generateQuiz(questionCount, version, language)
        }
    }

    // Navigate to result screen when quiz is completed
    LaunchedEffect(uiState.quizCompleted) {
        if (uiState.quizCompleted) {
            onNavigateToResult(
                uiState.correctAnswers,
                uiState.incorrectAnswers,
                uiState.totalQuestions
            )
        }
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        when {
            uiState.isLoading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            uiState.error != null -> {
                ErrorView(
                    error = uiState.error ?: "Unknown error",
                    onRetry = { viewModel.generateQuiz(questionCount, version, language) }
                )
            }

            uiState.questions.isEmpty() -> {
                EmptyView()
            }

            else -> {
                QuizContent(
                    uiState = uiState,
                    onAnswerSelected = { answer -> viewModel.submitAnswer(answer) },
                    onNextQuestion = { viewModel.nextQuestion() },
                    onPreviousQuestion = { viewModel.previousQuestion() },
                    onSpeakQuestion = { viewModel.speakQuestion() },
                    onToggleTranslation = { viewModel.toggleTranslation() },
                    onSpeakAnswer = { viewModel.speakAnswer() }
                )
            }
        }
    }
}

@Composable
fun QuizContent(
    uiState: QuizUiState,
    onAnswerSelected: (String) -> Unit,
    onNextQuestion: () -> Unit,
    onPreviousQuestion: () -> Unit,
    onSpeakQuestion: () -> Unit,
    onToggleTranslation: () -> Unit,
    onSpeakAnswer: () -> Unit = {}
) {
    val currentQuestion = uiState.questions.getOrNull(uiState.currentQuestionIndex)
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Progress indicator
        LinearProgressIndicator(
            progress = { (uiState.currentQuestionIndex + 1).toFloat() / uiState.totalQuestions },
            modifier = Modifier.fillMaxWidth()
        )

        // Score display
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Correct: ${uiState.correctAnswers}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Incorrect: ${uiState.incorrectAnswers}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Question card
        if (currentQuestion != null) {
            QuestionCard(
                question = currentQuestion,
                selectedAnswer = uiState.selectedAnswer,
                showAnswer = uiState.showAnswer,
                showTranslation = uiState.showTranslation,
                onAnswerSelected = onAnswerSelected,
                onSpeakQuestion = onSpeakQuestion,
                onToggleTranslation = onToggleTranslation,
                onSpeakAnswer = onSpeakAnswer
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        // Navigation buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onPreviousQuestion,
                enabled = uiState.currentQuestionIndex > 0,
                modifier = Modifier.weight(1f)
            ) {
                Text("Previous")
            }

            Button(
                onClick = onNextQuestion,
                enabled = uiState.showAnswer,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    if (uiState.currentQuestionIndex < uiState.totalQuestions - 1) {
                        "Next"
                    } else {
                        "Finish"
                    }
                )
            }
        }
    }
}

@Composable
fun QuestionCard(
    question: com.wesleyng.citizenapp.domain.usecase.quiz.QuizQuestion,
    selectedAnswer: String?,
    showAnswer: Boolean,
    showTranslation: Boolean,
    onAnswerSelected: (String) -> Unit,
    onSpeakQuestion: () -> Unit,
    onToggleTranslation: () -> Unit,
    onSpeakAnswer: () -> Unit = {}
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Question text with sound button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = question.question,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                IconButton(onClick = onSpeakQuestion) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "Speak question"
                    )
                }
            }

            HorizontalDivider()

            // Translation toggle button and translation text
            androidx.compose.material3.TextButton(
                onClick = onToggleTranslation,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
            ) {
                Text(
                    text = if (showTranslation) "Hide Translation (VI)" else "Show Translation (VI)",
                    style = MaterialTheme.typography.labelMedium
                )
            }

            // Show translations if toggled - get Vietnamese translation from the map
            if (showTranslation) {
                val vietnameseQuestionTranslation = question.questionTranslations[
                    com.wesleyng.citizenapp.data.model.enums.LanguageCode.VI
                ] ?: question.question

                Text(
                    text = vietnameseQuestionTranslation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                )
                HorizontalDivider()
            }

            // Answer options
            question.options.forEach { option ->
                AnswerOption(
                    answer = option,
                    isSelected = selectedAnswer == option,
                    isCorrect = showAnswer && option == question.correctAnswer,
                    isIncorrect = showAnswer && selectedAnswer == option && option != question.correctAnswer,
                    enabled = !showAnswer,
                    onClick = { onAnswerSelected(option) }
                )
            }

            // Show Vietnamese translations for all answer options if translation is toggled
            if (showTranslation) {
                val vietnameseAnswerTranslations = question.optionsTranslations[
                    com.wesleyng.citizenapp.data.model.enums.LanguageCode.VI
                ] ?: question.options

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Vietnamese Translations:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 8.dp)
                )

                vietnameseAnswerTranslations.forEach { answerTranslation ->
                    Text(
                        text = "• $answerTranslation",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, top = 4.dp)
                    )
                }
            }

            // Show correct answer if answer is submitted
            if (showAnswer) {
                HorizontalDivider()

                Text(
                    text = "Correct Answer",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = question.correctAnswer,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )

                    IconButton(onClick = onSpeakAnswer) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Speak answer"
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AnswerOption(
    answer: String,
    isSelected: Boolean,
    isCorrect: Boolean,
    isIncorrect: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = when {
        isCorrect -> MaterialTheme.colorScheme.primaryContainer
        isIncorrect -> MaterialTheme.colorScheme.errorContainer
        isSelected -> MaterialTheme.colorScheme.secondaryContainer
        else -> MaterialTheme.colorScheme.surface
    }

    val borderColor = when {
        isCorrect -> MaterialTheme.colorScheme.primary
        isIncorrect -> MaterialTheme.colorScheme.error
        isSelected -> MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.outline
    }

    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = backgroundColor,
        border = androidx.compose.foundation.BorderStroke(
            width = 2.dp,
            color = borderColor
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = answer,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f)
            )

            if (isCorrect || isIncorrect) {
                Text(
                    text = if (isCorrect) "✓" else "✗",
                    style = MaterialTheme.typography.titleLarge,
                    color = if (isCorrect) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.error
                    }
                )
            }
        }
    }
}

@Composable
fun ErrorView(
    error: String,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Error",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.error
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = error,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onRetry) {
            Text("Retry")
        }
    }
}

@Composable
fun EmptyView() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "No questions available",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Preview(showBackground = true)
@Composable
fun QuizScreenPreview() {
    QuizContent(
        uiState = QuizUiState(
            isLoading = false,
            error = null,
            quizStarted = true,
            quizCompleted = false,
            totalQuestions = 3,
            currentQuestionIndex = 0,
            correctAnswers = 1,
            incorrectAnswers = 1,
            showAnswer = false,
            questions = listOf(
                com.wesleyng.citizenapp.domain.usecase.quiz.QuizQuestion(
                    id = 1,
                    question = "What is the capital of France?",
                    questionTranslations = mapOf(
                        com.wesleyng.citizenapp.data.model.enums.LanguageCode.EN to "What is the capital of France?",
                        com.wesleyng.citizenapp.data.model.enums.LanguageCode.VI to "Thủ đô của Pháp là gì?"
                    ),
                    options = listOf("Berlin", "Madrid", "Paris", "Rome"),
                    optionsTranslations = mapOf(
                        com.wesleyng.citizenapp.data.model.enums.LanguageCode.VI to listOf("Berlin", "Madrid", "Paris", "Rome")
                    ),
                    correctAnswer = "Paris",
                    correctAnswerTranslations = mapOf(
                        com.wesleyng.citizenapp.data.model.enums.LanguageCode.VI to "Paris"
                    ),
                    category = "Geography"
                ),
                com.wesleyng.citizenapp.domain.usecase.quiz.QuizQuestion(
                    id = 2,
                    question = "What is 2 + 2?",
                    questionTranslations = mapOf(
                        com.wesleyng.citizenapp.data.model.enums.LanguageCode.EN to "What is 2 + 2?",
                        com.wesleyng.citizenapp.data.model.enums.LanguageCode.VI to "2 + 2 bằng bao nhiêu?"
                    ),
                    options = listOf("3", "4", "5", "22"),
                    optionsTranslations = mapOf(
                        com.wesleyng.citizenapp.data.model.enums.LanguageCode.VI to listOf("3", "4", "5", "22")
                    ),
                    correctAnswer = "4",
                    correctAnswerTranslations = mapOf(
                        com.wesleyng.citizenapp.data.model.enums.LanguageCode.VI to "4"
                    ),
                    category = "Math"
                ),
                com.wesleyng.citizenapp.domain.usecase.quiz.QuizQuestion(
                    id = 3,
                    question = "What is the capital of Germany?",
                    questionTranslations = mapOf(
                        com.wesleyng.citizenapp.data.model.enums.LanguageCode.EN to "What is the capital of Germany?",
                        com.wesleyng.citizenapp.data.model.enums.LanguageCode.VI to "Thủ đô của Đức là gì?"
                    ),
                    options = listOf("Berlin", "Madrid", "Paris", "Rome"),
                    optionsTranslations = mapOf(
                        com.wesleyng.citizenapp.data.model.enums.LanguageCode.VI to listOf("Berlin", "Madrid", "Paris", "Rome")
                    ),
                    correctAnswer = "Berlin",
                    correctAnswerTranslations = mapOf(
                        com.wesleyng.citizenapp.data.model.enums.LanguageCode.VI to "Berlin"
                    ),
                    category = "Geography"
                )
            ),
            userAnswers = mapOf(
                1 to "Paris",
                2 to "4"
            )
        ),
        onAnswerSelected = {},
        onNextQuestion = {},
        onPreviousQuestion = {},
        onSpeakQuestion = {},
        onToggleTranslation = {},
        onSpeakAnswer = {}
    )
}