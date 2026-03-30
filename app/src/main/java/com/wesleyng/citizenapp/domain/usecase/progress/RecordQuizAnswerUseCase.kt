package com.wesleyng.citizenapp.domain.usecase.progress

import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import com.wesleyng.citizenapp.data.model.local.ProgressEntity
import com.wesleyng.citizenapp.data.repository.ProgressRepository
import javax.inject.Inject

/**
 * Record a quiz answer and update the mastery score
 * Correct: +0.1 to mastery
 * Incorrect: -0.1 from mastery
 * Clamped to 0.0-1.0
 */
class RecordQuizAnswerUseCase @Inject constructor(
    private val progressRepository: ProgressRepository
) {

    suspend operator fun invoke(
        questionId: Int,
        version: CivicVersion,
        isCorrect: Boolean
    ) {
        val existing = progressRepository.getProgress(questionId, version)

        val updated = if (existing != null) {
            val newCorrectCount = if (isCorrect) existing.correctCount + 1 else existing.correctCount
            val newIncorrectCount = if (!isCorrect) existing.incorrectCount + 1 else existing.incorrectCount

            // Update mastery score based on this answer
            val change = if (isCorrect) 0.1 else -0.1
            val newMasteryScore = (existing.masteryScore + change).coerceIn(0.0, 1.0)

            existing.copy(
                correctCount = newCorrectCount,
                incorrectCount = newIncorrectCount,
                masteryScore = newMasteryScore,
                lastReviewedAt = System.currentTimeMillis()
            )
        } else {
            val initialMastery = if (isCorrect) 0.1 else -0.1
            ProgressEntity(
                questionId = questionId,
                version = version,
                correctCount = if (isCorrect) 1 else 0,
                incorrectCount = if (!isCorrect) 1 else 0,
                masteryScore = initialMastery.coerceIn(0.0, 1.0),
                lastReviewedAt = System.currentTimeMillis()
            )
        }

        progressRepository.updateProgress(updated)
    }
}

