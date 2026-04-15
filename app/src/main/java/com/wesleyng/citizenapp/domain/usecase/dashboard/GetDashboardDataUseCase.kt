package com.wesleyng.citizenapp.domain.usecase.dashboard

import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import com.wesleyng.citizenapp.data.repository.DashboardRepository
import com.wesleyng.citizenapp.domain.model.DashboardData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.transformLatest
import javax.inject.Inject

/**
 * Use case to get complete dashboard data
 * Orchestrates multiple calculation use cases
 */
class GetDashboardDataUseCase @Inject constructor(
    private val dashboardRepository: DashboardRepository,
    private val getQuizStatsUseCase: GetQuizStatsUseCase,
    private val getFlashcardStatsUseCase: GetFlashcardStatsUseCase,
    private val getCategoryMasteryUseCase: GetCategoryMasteryUseCase
) {
    suspend operator fun invoke(version: CivicVersion): DashboardData {
        return DashboardData(
            quizStats = getQuizStatsUseCase(version),
            flashcardStats = getFlashcardStatsUseCase(version),
            categoryMastery = getCategoryMasteryUseCase(version)
        )
    }

    /**
     * Observe dashboard data for real-time updates
     * Triggers recomputation when any underlying data changes
     */
    fun observe(version: CivicVersion): Flow<DashboardData> {
        return dashboardRepository.observeDashboardDataFlow(version)
            .transformLatest {
                try {
                    val data = invoke(version)
                    emit(data)
                } catch (e: Exception) {
                    // Log error but don't crash the flow
                }
            }
    }
}

