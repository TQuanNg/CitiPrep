package com.wesleyng.citizenapp.domain.usecase.dashboard

import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import com.wesleyng.citizenapp.data.repository.CivicsRepository
import com.wesleyng.citizenapp.data.repository.DashboardRepository
import com.wesleyng.citizenapp.data.repository.UserPreferencesRepository
import com.wesleyng.citizenapp.domain.model.FlashcardStats
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import kotlin.math.roundToInt

/**
 * Use case to calculate flashcard statistics
 * Business Logic: Orchestrates data and calculates mastery progress
 */
class GetFlashcardStatsUseCase @Inject constructor(
    private val dashboardRepository: DashboardRepository,
    private val civicsRepository: CivicsRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) {
    suspend operator fun invoke(version: CivicVersion): FlashcardStats {
        // Fetch raw data
        val allQuestions = civicsRepository.getQuestionsByVersion(version)
        val totalCards = allQuestions.size

        val currentTime = System.currentTimeMillis()

        // Get cardsReviewedToday from UserPreferences
        val userPrefs = userPreferencesRepository.userPreferences.first()
        val cardsReviewedTodayCount = userPrefs.cardsReviewedToday

        // Get all flashcard stats
        val allFlashcardStats = dashboardRepository.getAllFlashcardStats(version)

        val dueCardsCount = dashboardRepository.getDueCardsCount(version, currentTime)

        val avgEase = dashboardRepository.getAverageEaseFactor(version) ?: 2.5
        val avgInterval = dashboardRepository.getAverageInterval(version) ?: 1.0

        // BUSINESS LOGIC: Calculate mastery progress based on card levels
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
}

