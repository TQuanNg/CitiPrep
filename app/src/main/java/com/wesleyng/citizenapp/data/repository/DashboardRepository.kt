package com.wesleyng.citizenapp.data.repository

import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import com.wesleyng.citizenapp.data.model.local.FlashcardStats
import com.wesleyng.citizenapp.data.model.local.ProgressEntity
import kotlinx.coroutines.flow.Flow

interface DashboardRepository {
    // Raw data access methods for use cases to orchestrate

    /**
     * Get total correct answers for a version
     */
    suspend fun getTotalCorrectAnswers(version: CivicVersion): Int?

    /**
     * Get total incorrect answers for a version
     */
    suspend fun getTotalIncorrectAnswers(version: CivicVersion): Int?

    /**
     * Get total quiz attempts count for a version
     */
    suspend fun getTotalQuizzesCount(version: CivicVersion): Int

    /**
     * Get all progress records for a version
     */
    suspend fun getAllProgress(version: CivicVersion): List<ProgressEntity>

    /**
     * Get all flashcard stats for a version
     */
    suspend fun getAllFlashcardStats(version: CivicVersion): List<FlashcardStats>

    /**
     * Get count of cards due for review
     */
    suspend fun getDueCardsCount(version: CivicVersion, currentTime: Long): Int

    /**
     * Get average ease factor for flashcards
     */
    suspend fun getAverageEaseFactor(version: CivicVersion): Double?

    /**
     * Get average interval for flashcards
     */
    suspend fun getAverageInterval(version: CivicVersion): Double?

    /**
     * Observe all progress changes (for triggering dashboard updates)
     */
    fun observeDashboardDataFlow(version: CivicVersion): Flow<Unit>
}

