package com.wesleyng.citizenapp.data.repository

import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import com.wesleyng.citizenapp.domain.model.CategoryMastery
import com.wesleyng.citizenapp.domain.model.DashboardData
import com.wesleyng.citizenapp.domain.model.FlashcardStats
import com.wesleyng.citizenapp.domain.model.QuizStats
import kotlinx.coroutines.flow.Flow

interface DashboardRepository {
    /**
     * Get complete dashboard data including quiz stats, flashcard stats, and category mastery
     */
    suspend fun getDashboardData(version: CivicVersion): DashboardData

    /**
     * Get overall quiz statistics
     */
    suspend fun getQuizStats(version: CivicVersion): QuizStats

    /**
     * Get flashcard progress statistics
     */
    suspend fun getFlashcardStats(version: CivicVersion): FlashcardStats

    /**
     * Get mastery percentage for each category
     */
    suspend fun getCategoryMastery(version: CivicVersion): List<CategoryMastery>

    /**
     * Observe dashboard data for real-time updates
     */
    fun observeDashboardData(version: CivicVersion): Flow<DashboardData>
}

