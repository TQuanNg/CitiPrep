package com.wesleyng.citizenapp.domain.usecase.dashboard

import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import com.wesleyng.citizenapp.data.repository.CivicsRepository
import com.wesleyng.citizenapp.data.repository.DashboardRepository
import com.wesleyng.citizenapp.domain.model.CategoryMastery
import com.wesleyng.citizenapp.domain.usecase.progress.CalculateQuestionMasteryUseCase
import javax.inject.Inject

/**
 * Use case to calculate category mastery statistics
 * Business Logic: Orchestrates data and applies mastery calculation formula
 */
class GetCategoryMasteryUseCase @Inject constructor(
    private val dashboardRepository: DashboardRepository,
    private val civicsRepository: CivicsRepository,
    private val calculateQuestionMasteryUseCase: CalculateQuestionMasteryUseCase
) {
    suspend operator fun invoke(version: CivicVersion): List<CategoryMastery> {
        // Fetch raw data from repositories
        val allQuestions = civicsRepository.getQuestionsByVersion(version)
        val allProgress = dashboardRepository.getAllProgress(version)
        val allFlashcardStats = dashboardRepository.getAllFlashcardStats(version)

        // Group questions by category
        val questionsByCategory = allQuestions.groupBy { it.category }

        // Create maps for quick lookup
        val progressMap = allProgress.associateBy { it.questionId }
        val flashcardMap = allFlashcardStats.associateBy { it.questionId }

        // BUSINESS LOGIC: Calculate mastery for each category
        return questionsByCategory.map { (category, questions) ->
            val totalQuestions = questions.size
            var totalMasteryScore = 0.0
            var attemptedQuestions = 0
            var masteredQuestions = 0
            var totalCorrect = 0
            var totalIncorrect = 0
            var totalWritingCorrect = 0
            var totalWritingIncorrect = 0

            // Calculate mastery for each question in the category
            for (question in questions) {
                val progress = progressMap[question.id]
                val flashcard = flashcardMap[question.id]

                // Only include questions that have been attempted
                if (progress != null || flashcard != null) {
                    // Use business logic from CalculateQuestionMasteryUseCase
                    val questionMastery = calculateQuestionMasteryUseCase(progress, flashcard)
                    totalMasteryScore += questionMastery
                    attemptedQuestions++

                    // Track attempt stats
                    if (progress != null) {
                        totalCorrect += progress.correctCount
                        totalIncorrect += progress.incorrectCount
                        totalWritingCorrect += progress.writingCorrectCount
                        totalWritingIncorrect += progress.writingIncorrectCount

                        // Question is mastered if both score is high AND flashcard level is 4
                        if (questionMastery >= 0.8 && (flashcard?.level ?: 1) >= 4) {
                            masteredQuestions++
                        }
                    }
                }
            }

            val totalAnswers = totalCorrect + totalIncorrect

            // Overall category mastery = average of ATTEMPTED questions only
            val categoryMasteryPercentage = if (attemptedQuestions > 0) {
                (totalMasteryScore / attemptedQuestions) * 100
            } else {
                0.0
            }

            CategoryMastery(
                category = category,
                totalQuestions = totalQuestions,
                attemptedQuestions = attemptedQuestions,
                masteredQuestions = masteredQuestions,
                correctAnswers = totalCorrect,
                totalAnswers = totalAnswers,
                masteryPercentage = categoryMasteryPercentage
            )
        }.sortedByDescending { it.masteryPercentage }
    }
}

