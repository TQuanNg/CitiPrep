package com.wesleyng.citizenapp.domain.usecase.dashboard

import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import com.wesleyng.citizenapp.data.repository.CivicsRepository
import com.wesleyng.citizenapp.data.repository.DashboardRepository
import com.wesleyng.citizenapp.domain.model.QuizStats
import javax.inject.Inject

/**
 * Use case to calculate quiz statistics
 * Business Logic: Orchestrates data from multiple repositories and calculates stats
 */
class GetQuizStatsUseCase @Inject constructor(
    private val dashboardRepository: DashboardRepository,
    private val civicsRepository: CivicsRepository
) {
    suspend operator fun invoke(version: CivicVersion): QuizStats {
        // Fetch raw data from repositories
        val allQuestions = civicsRepository.getQuestionsByVersion(version)
        val totalQuestions = allQuestions.size

        val totalCorrect = dashboardRepository.getTotalCorrectAnswers(version) ?: 0
        val totalIncorrect = dashboardRepository.getTotalIncorrectAnswers(version) ?: 0
        val totalAttempts = totalCorrect + totalIncorrect

        // BUSINESS LOGIC: Calculate mastery based on quiz performance
        val masteredCount = if (totalAttempts > 0) {
            val accuracy = (totalCorrect.toDouble() / totalAttempts * 100)
            if (accuracy >= 75.0) {
                ((totalAttempts * accuracy) / 100 / totalQuestions * totalQuestions).toInt()
                    .coerceAtMost(totalQuestions)
            } else {
                0
            }
        } else {
            0
        }

        val attemptedCount = dashboardRepository.getTotalQuizzesCount(version)
            .coerceAtMost(totalQuestions)

        val accuracy = if (totalAttempts > 0) {
            (totalCorrect.toDouble() / totalAttempts * 100)
        } else {
            0.0
        }

        // Return computed result
        return QuizStats(
            totalQuestions = totalQuestions,
            attemptedQuestions = attemptedCount,
            masteredQuestions = masteredCount,
            totalCorrect = totalCorrect,
            totalIncorrect = totalIncorrect,
            overallAccuracy = accuracy,
            totalAttempts = totalAttempts
        )
    }
}

