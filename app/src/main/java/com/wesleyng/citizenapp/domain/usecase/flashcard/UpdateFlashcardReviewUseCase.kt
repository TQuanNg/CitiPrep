package com.wesleyng.citizenapp.domain.usecase.flashcard

import com.wesleyng.citizenapp.data.model.local.FlashcardStats
import com.wesleyng.citizenapp.data.model.enums.ReviewQuality
import javax.inject.Inject

class UpdateFlashcardReviewUseCase @Inject constructor(
    private val calculateQuestionMastery: com.wesleyng.citizenapp.domain.usecase.progress.CalculateQuestionMasteryUseCase
) {

    operator fun invoke(
        stats: FlashcardStats,
        quality: ReviewQuality,
        progressEntity: com.wesleyng.citizenapp.data.model.local.ProgressEntity? = null
    ): FlashcardStats {

        val now = System.currentTimeMillis()

        var ease = stats.easeFactor
        var interval = stats.intervalDays
        var newLevel = stats.level

        when (quality) {

            ReviewQuality.AGAIN -> {
                ease -= 0.25
                interval = 1
                // Decrease level on "again"
                newLevel = maxOf(1, newLevel - 1)
            }

            ReviewQuality.HARD -> {
                ease -= 0.15
                interval = 1
            }

            ReviewQuality.GOOD -> {
                interval = (interval * ease).toInt().coerceAtLeast(1)
                // Increase level on "good"
                newLevel = minOf(4, newLevel + 1)
            }

            ReviewQuality.EASY -> {
                ease += 0.15
                interval = (interval * ease * 1.3).toInt().coerceAtLeast(1)
                // Increase level on "easy"
                newLevel = minOf(4, newLevel + 1)
            }
        }

        // safety rules
        if (ease < 1.3) ease = 1.3

        val nextReview = now + interval * 24L * 60 * 60 * 1000

        // Calculate new mastery score based on updated level
        val newMasteryScore = calculateMasteryFromLevel(newLevel, progressEntity)

        return stats.copy(
            easeFactor = ease,
            intervalDays = interval,
            nextReviewAt = nextReview,
            reviewCount = stats.reviewCount + 1,
            level = newLevel,
            masteryScore = newMasteryScore
        )
    }

    /**
     * Calculate mastery score from flashcard level
     * Level 1 → 0.25
     * Level 2 → 0.5
     * Level 3 → 0.75
     * Level 4 → 1.0
     */
    private fun calculateMasteryFromLevel(
        level: Int,
        progress: com.wesleyng.citizenapp.data.model.local.ProgressEntity?
    ): Double {
        val levelScore = when (level) {
            1 -> 0.25
            2 -> 0.5
            3 -> 0.75
            4 -> 1.0
            else -> 0.0
        }

        // If progress exists, also factor in quiz and writing performance
        return if (progress != null) {
            val quizComponent = if (progress.correctCount + progress.incorrectCount > 0) {
                progress.correctCount.toDouble() / (progress.correctCount + progress.incorrectCount)
            } else {
                0.0
            }

            val writingComponent = if (progress.writingCorrectCount + progress.writingIncorrectCount > 0) {
                progress.writingCorrectCount.toDouble() / (progress.writingCorrectCount + progress.writingIncorrectCount)
            } else {
                0.0
            }

            // Weighted: 50% flashcard, 30% quiz, 20% writing
            (levelScore * 0.5) + (quizComponent * 0.3) + (writingComponent * 0.2)
        } else {
            levelScore * 0.5 // Only flashcard component if no progress
        }
    }
}

