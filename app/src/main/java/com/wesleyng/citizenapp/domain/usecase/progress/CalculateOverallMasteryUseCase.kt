package com.wesleyng.citizenapp.domain.usecase.progress

import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import com.wesleyng.citizenapp.data.repository.CivicsRepository
import com.wesleyng.citizenapp.data.repository.ProgressRepository
import com.wesleyng.citizenapp.data.dao.FlashcardStatsDao
import javax.inject.Inject

/**
 * Calculate overall mastery percentage for all questions
 * Formula: sum(all_question_mastery) / total_questions * 100
 */
class CalculateOverallMasteryUseCase @Inject constructor(
    private val civicsRepository: CivicsRepository,
    private val progressRepository: ProgressRepository,
    private val flashcardStatsDao: FlashcardStatsDao,
    private val calculateQuestionMastery: CalculateQuestionMasteryUseCase
) {

    suspend operator fun invoke(version: CivicVersion): Double {
        // Get all questions for this version
        val allQuestions = civicsRepository.getQuestionsByVersion(version)
        if (allQuestions.isEmpty()) return 0.0

        var totalMastery = 0.0

        // Calculate mastery for each question
        for (question in allQuestions) {
            val progress = progressRepository.getProgress(question.id, version)
            val flashcardStats = flashcardStatsDao.getStats(question.id, version)

            val questionMastery = calculateQuestionMastery(progress, flashcardStats)
            totalMastery += questionMastery
        }

        // Average across all questions and convert to percentage
        val masterPercentage = (totalMastery / allQuestions.size) * 100

        return masterPercentage
    }
}

