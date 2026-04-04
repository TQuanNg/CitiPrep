package com.wesleyng.citizenapp.data.repository

import com.wesleyng.citizenapp.data.dao.FlashcardStatsDao
import com.wesleyng.citizenapp.data.dao.ProgressDao
import com.wesleyng.citizenapp.data.dao.QuizResultDao
import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import com.wesleyng.citizenapp.domain.model.CategoryMastery
import com.wesleyng.citizenapp.domain.model.DashboardData
import com.wesleyng.citizenapp.domain.model.FlashcardStats
import com.wesleyng.citizenapp.domain.model.QuizStats
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.roundToInt

@Singleton
class DashboardRepositoryImpl @Inject constructor(
    private val progressDao: ProgressDao,
    private val flashcardStatsDao: FlashcardStatsDao,
    private val quizResultDao: QuizResultDao,
    private val civicsRepository: CivicsRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : DashboardRepository {

    override suspend fun getDashboardData(version: CivicVersion): DashboardData {
        return DashboardData(
            quizStats = getQuizStats(version),
            flashcardStats = getFlashcardStats(version),
            categoryMastery = getCategoryMastery(version)
        )
    }

    override suspend fun getQuizStats(version: CivicVersion): QuizStats {
        val allQuestions = civicsRepository.getQuestionsByVersion(version)
        val totalQuestions = allQuestions.size

        // Get quiz results from QuizResultDao
        val totalCorrect = quizResultDao.getTotalCorrectAnswers(version) ?: 0
        val totalIncorrect = quizResultDao.getTotalIncorrectAnswers(version) ?: 0
        val totalAttempts = totalCorrect + totalIncorrect

        // Calculate mastery based on quiz performance
        // Mastered = questions with good quiz performance (75%+ accuracy)
        val masteredCount = if (totalAttempts > 0) {
            val accuracy = (totalCorrect.toDouble() / totalAttempts * 100)
            if (accuracy >= 75.0) {
                // Estimate: if overall accuracy is 75%+, assume ~75% of attempted questions are mastered
                ((totalAttempts * accuracy) / 100 / totalQuestions * totalQuestions).toInt().coerceAtMost(totalQuestions)
            } else {
                0
            }
        } else {
            0
        }

        // Attempted count = number of quiz attempts (from quiz results)
        val attemptedCount = quizResultDao.getTotalQuizzesCount(version).coerceAtMost(totalQuestions)

        val accuracy = if (totalAttempts > 0) {
            (totalCorrect.toDouble() / totalAttempts * 100)
        } else {
            0.0
        }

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

    override suspend fun getFlashcardStats(version: CivicVersion): FlashcardStats {
        val allQuestions = civicsRepository.getQuestionsByVersion(version)
        val totalCards = allQuestions.size

        val currentTime = System.currentTimeMillis()

        // Get cardsReviewedToday from UserPreferences (resets daily)
        val userPrefs = userPreferencesRepository.userPreferences.first()
        val cardsReviewedTodayCount = userPrefs.cardsReviewedToday

        // Get all flashcard stats for mastery calculation
        val allFlashcardStats = flashcardStatsDao.getAllStats(version)

        val dueCardsCount = flashcardStatsDao.getDueCardsCount(version, currentTime)

        val avgEase = flashcardStatsDao.getAverageEaseFactor(version) ?: 2.5
        val avgInterval = flashcardStatsDao.getAverageInterval(version) ?: 1.0

        // Mastery progress based on card levels (better calculation)
        // Level 1 = 0.25, Level 2 = 0.5, Level 3 = 0.75, Level 4 = 1.0
        val masteryProgress = if (totalCards > 0) {
            val totalMasteryScore = allFlashcardStats.sumOf { stat ->
                when (stat.level) {
                    1 -> 0.25
                    2 -> 0.5
                    3 -> 0.75
                    4 -> 1.0
                    else -> 0.0
                }
            }
            (totalMasteryScore / totalCards) * 100
        } else {
            0.0
        }

        return FlashcardStats(
            totalCards = totalCards,
            dueCards = dueCardsCount,
            reviewedCards = cardsReviewedTodayCount,
            masteryProgress = masteryProgress,
            averageEaseFactor = avgEase,
            averageIntervalDays = avgInterval.roundToInt()
        )
    }

    override suspend fun getCategoryMastery(version: CivicVersion): List<CategoryMastery> {
        val allQuestions = civicsRepository.getQuestionsByVersion(version)
        val allProgress = progressDao.getAllProgressByVersion(version)
        val allFlashcardStats = flashcardStatsDao.getAllStats(version)

        // Group questions by category
        val questionsByCategory = allQuestions.groupBy { it.category }

        // Create maps for quick lookup
        val progressMap = allProgress.associateBy { it.questionId }
        val flashcardMap = allFlashcardStats.associateBy { it.questionId }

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
                    // Calculate per-question mastery using new formula
                    val questionMastery = calculateQuestionMastery(progress, flashcard)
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

    /**
     * Calculate mastery score for a single question
     * Weighted: 50% Flashcard + 30% Quiz + 20% Writing
     */
    private fun calculateQuestionMastery(
        progress: com.wesleyng.citizenapp.data.model.local.ProgressEntity?,
        flashcard: com.wesleyng.citizenapp.data.model.local.FlashcardStats?
    ): Double {
        if (progress == null && flashcard == null) return 0.0

        // Flashcard component (50% weight)
        val flashcardComponent = when (flashcard?.level ?: 1) {
            1 -> 0.25
            2 -> 0.5
            3 -> 0.75
            4 -> 1.0
            else -> 0.0
        }

        // Quiz component (30% weight)
        val quizComponent = if (progress != null) {
            val quizTotal = progress.correctCount + progress.incorrectCount
            if (quizTotal > 0) {
                progress.correctCount.toDouble() / quizTotal
            } else {
                0.0
            }
        } else {
            0.0
        }

        // Writing component (20% weight)
        val writingComponent = if (progress != null) {
            val writingTotal = progress.writingCorrectCount + progress.writingIncorrectCount
            if (writingTotal > 0) {
                progress.writingCorrectCount.toDouble() / writingTotal
            } else {
                0.0
            }
        } else {
            0.0
        }

        // Weighted average
        val mastery = (flashcardComponent * 0.5) + (quizComponent * 0.3) + (writingComponent * 0.2)

        // Clamp to 0.0-1.0
        return mastery.coerceIn(0.0, 1.0)
    }

    override fun observeDashboardData(version: CivicVersion): Flow<DashboardData> {
        // Combine progress, flashcard stats, and quiz results to trigger updates on any change
        return kotlinx.coroutines.flow.combine(
            progressDao.observeAllProgress(),
            flashcardStatsDao.observeAllStats(version),
            quizResultDao.observeAllResults(version)
        ) { _, _, _ ->
            // Trigger re-computation of dashboard data when any source changes
            getDashboardData(version)
        }
    }
}

