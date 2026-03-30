package com.wesleyng.citizenapp.ui.screen.writing

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@Composable
fun WritingTestResultScreen(
    correctAnswers: Int,
    incorrectAnswers: Int,
    totalQuestions: Int,
    onNavigateToHome: () -> Unit = {},
    onRetakeTest: () -> Unit = {}
) {
    WritingTestResultContent(
        correctAnswers = correctAnswers,
        incorrectAnswers = incorrectAnswers,
        totalQuestions = totalQuestions,
        onNavigateToHome = onNavigateToHome,
        onRetakeTest = onRetakeTest
    )
}

@Composable
fun WritingTestResultContent(
    correctAnswers: Int,
    incorrectAnswers: Int,
    totalQuestions: Int,
    onNavigateToHome: () -> Unit = {},
    onRetakeTest: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Writing Test Completed!",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold
        )

        // Score Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Your Score",
                    style = MaterialTheme.typography.titleMedium
                )

                val percentage = if (totalQuestions > 0) {
                    (correctAnswers.toDouble() / totalQuestions * 100).roundToInt()
                } else {
                    0
                }

                Text(
                    text = "$percentage%",
                    style = MaterialTheme.typography.displayLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = "$correctAnswers out of $totalQuestions correct",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        // Stats Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatRow(
                    label = "Correct Answers",
                    value = correctAnswers.toString(),
                    color = MaterialTheme.colorScheme.primary
                )

                HorizontalDivider()

                StatRow(
                    label = "Incorrect Answers",
                    value = incorrectAnswers.toString(),
                    color = MaterialTheme.colorScheme.error
                )

                HorizontalDivider()

                StatRow(
                    label = "Total Questions",
                    value = totalQuestions.toString(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Pass/Fail indicator
        val passed = if (totalQuestions > 0) {
            (correctAnswers.toDouble() / totalQuestions) >= 0.6
        } else {
            false
        }

        if (passed) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "✓ You Passed!",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "Keep Practicing",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Action buttons
        Button(
            onClick = onRetakeTest,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = "Retake Test",
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }

        OutlinedButton(
            onClick = onNavigateToHome,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = "Back to Home",
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }
    }
}

@Composable
fun StatRow(
    label: String,
    value: String,
    color: androidx.compose.ui.graphics.Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@Preview
@Composable
fun PreviewWritingTestResultScreen() {
    WritingTestResultContent(
        correctAnswers = 8,
        incorrectAnswers = 2,
        totalQuestions = 10,
        onNavigateToHome = {},
        onRetakeTest = {}
    )
}