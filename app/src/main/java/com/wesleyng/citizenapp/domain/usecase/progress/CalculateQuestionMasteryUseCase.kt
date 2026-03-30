package com.wesleyng.citizenapp.domain.usecase.progress

import com.wesleyng.citizenapp.data.model.local.FlashcardStats
import com.wesleyng.citizenapp.data.model.local.ProgressEntity
import javax.inject.Inject
import kotlin.math.max
import kotlin.math.min

/**
 * Calculate mastery score for a single question based on:
 * - 50% Flashcard level/confidence
 * - 30% Quiz performance
 * - 20% Writing test performance
 *
 * Result: 0.0 (never seen) → 1.0 (mastered)
 */
class CalculateQuestionMasteryUseCase @Inject constructor() {

    operator fun invoke(
        progress: ProgressEntity?,
        flashcardStats: FlashcardStats?
    ): Double {
        // Default: if nothing tracked, return 0
        if (progress == null && flashcardStats == null) return 0.0

        // Calculate flashcard component (50% weight): 0.0 → 1.0
        val flashcardComponent = calculateFlashcardComponent(flashcardStats)

        // Calculate quiz component (30% weight): 0.0 → 1.0
        val quizComponent = calculateQuizComponent(progress)

        // Calculate writing component (20% weight): 0.0 → 1.0
        val writingComponent = calculateWritingComponent(progress)

        // Weighted average
        val mastery = (flashcardComponent * 0.5) + (quizComponent * 0.3) + (writingComponent * 0.2)

        // Clamp between 0.0 and 1.0
        return max(0.0, min(1.0, mastery))
    }

    /**
     * Flashcard component: map level (1-4) to mastery (0.25 → 1.0)
     * Level 1 → 0.25
     * Level 2 → 0.5
     * Level 3 → 0.75
     * Level 4 → 1.0
     */
    private fun calculateFlashcardComponent(flashcardStats: FlashcardStats?): Double {
        if (flashcardStats == null) return 0.0

        return when (flashcardStats.level) {
            1 -> 0.25
            2 -> 0.5
            3 -> 0.75
            4 -> 1.0
            else -> 0.0
        }
    }

    /**
     * Quiz component: based on correct/incorrect answer ratio
     * Perfect (all correct) → 1.0
     * Never answered → 0.0
     * Formula: correct / (correct + incorrect)
     */
    private fun calculateQuizComponent(progress: ProgressEntity?): Double {
        if (progress == null) return 0.0

        val totalAnswers = progress.correctCount + progress.incorrectCount
        if (totalAnswers == 0) return 0.0

        return progress.correctCount.toDouble() / totalAnswers
    }

    /**
     * Writing component: based on writing test performance
     * Writing is harder → each correct is worth more
     * Perfect → 1.0
     * Never attempted → 0.0
     * Formula: correct / (correct + incorrect)
     */
    private fun calculateWritingComponent(progress: ProgressEntity?): Double {
        if (progress == null) return 0.0

        val totalWriting = progress.writingCorrectCount + progress.writingIncorrectCount
        if (totalWriting == 0) return 0.0

        return progress.writingCorrectCount.toDouble() / totalWriting
    }
}

