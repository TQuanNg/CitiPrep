package com.wesleyng.citizenapp.domain.usecase.progress

import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import com.wesleyng.citizenapp.data.model.local.ProgressEntity
import com.wesleyng.citizenapp.data.repository.ProgressRepository
import javax.inject.Inject

/**
 * Record a writing test answer and update the mastery score
 * Writing is harder → +0.15 for correct, -0.15 for incorrect
 * Clamped to 0.0-1.0
 */
class RecordWritingAnswerUseCase @Inject constructor(
    private val progressRepository: ProgressRepository
) {

    suspend operator fun invoke(
        questionId: Int,
        version: CivicVersion,
        isCorrect: Boolean
    ) {
        val existing = progressRepository.getProgress(questionId, version)

        val updated = if (existing != null) {
            val newWritingCorrect = if (isCorrect) existing.writingCorrectCount + 1 else existing.writingCorrectCount
            val newWritingIncorrect = if (!isCorrect) existing.writingIncorrectCount + 1 else existing.writingIncorrectCount

            // Update mastery score based on this writing answer
            // Writing is harder: +0.15 for correct, -0.15 for incorrect
            val change = if (isCorrect) 0.15 else -0.15
            val newMasteryScore = (existing.masteryScore + change).coerceIn(0.0, 1.0)

            existing.copy(
                writingCorrectCount = newWritingCorrect,
                writingIncorrectCount = newWritingIncorrect,
                masteryScore = newMasteryScore,
                lastReviewedAt = System.currentTimeMillis()
            )
        } else {
            val initialMastery = if (isCorrect) 0.15 else -0.15
            ProgressEntity(
                questionId = questionId,
                version = version,
                writingCorrectCount = if (isCorrect) 1 else 0,
                writingIncorrectCount = if (!isCorrect) 1 else 0,
                masteryScore = initialMastery.coerceIn(0.0, 1.0),
                lastReviewedAt = System.currentTimeMillis()
            )
        }

        progressRepository.updateProgress(updated)
    }
}

